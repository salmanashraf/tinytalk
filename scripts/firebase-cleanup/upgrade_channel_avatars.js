"use strict";

// One-time script to upgrade /channels avatars to Firebase Storage download URLs.
// For each channel: if avatarPathLowRes or avatarPath is a non-http path,
// it reads the object metadata to obtain the download token and constructs
// a permanent download URL. If no token exists, it falls back to a long-lived
// signed URL.

// Usage
// 1) npm i firebase-admin @google-cloud/storage
// 2) export GOOGLE_APPLICATION_CREDENTIALS=/abs/path/to/serviceAccount.json
// 3) export DATABASE_URL=https://<project-id>-default-rtdb.firebaseio.com
// 4) export STORAGE_BUCKET=<project-id>.appspot.com   (optional if default set)
// 5) Dry run:  node upgrade_channel_avatars.js
// 6) Apply:    node upgrade_channel_avatars.js --write

const admin = require("firebase-admin");
const { Storage } = require("@google-cloud/storage");

function getDatabaseURL() {
  const url = process.env.DATABASE_URL || process.env.FIREBASE_DATABASE_URL;
  if (!url) throw new Error("DATABASE_URL env var is required");
  return url;
}

function getBucketName() {
  return (
    process.env.STORAGE_BUCKET ||
    (admin.app().options && admin.app().options.storageBucket) ||
    null
  );
}

function isHttp(u) {
  return typeof u === "string" && /^https?:\/\//i.test(u);
}

function isBlank(v) {
  return !v || String(v).trim().length === 0;
}

async function getDownloadUrlFromToken(bucket, path) {
  const [metadata] = await bucket.file(path).getMetadata();
  const token =
    metadata.metadata && metadata.metadata.firebaseStorageDownloadTokens
      ? String(metadata.metadata.firebaseStorageDownloadTokens).split(",")[0]
      : null;
  if (!token) return null;
  const encodedPath = encodeURIComponent(path);
  return `https://firebasestorage.googleapis.com/v0/b/${bucket.name}/o/${encodedPath}?alt=media&token=${token}`;
}

async function getSignedUrl(bucket, path, days = 365) {
  const expires = new Date();
  expires.setDate(expires.getDate() + days);
  const [url] = await bucket
    .file(path)
    .getSignedUrl({ action: "read", expires });
  return url;
}

async function main() {
  const dryRun = !process.argv.includes("--write");
  admin.initializeApp({
    credential: admin.credential.applicationDefault(),
    databaseURL: getDatabaseURL(),
    storageBucket: process.env.STORAGE_BUCKET, // optional
  });

  const db = admin.database();
  const storage = new Storage();
  const bucketName = getBucketName();
  if (!bucketName) throw new Error("No storage bucket configured. Set STORAGE_BUCKET.");
  const bucket = storage.bucket(bucketName);

  const root = db.ref("channels");
  const snap = await root.get();
  if (!snap.exists()) {
    console.log("No /channels found.");
    return;
  }

  let candidates = 0;
  let updated = 0;
  const updates = {};

  snap.forEach((userSnap) => {
    const uid = userSnap.key;
    userSnap.forEach((chSnap) => {
      const ch = chSnap.val() || {};
      const id = chSnap.key;
      const preferred = !isBlank(ch.avatarPathLowRes)
        ? ch.avatarPathLowRes
        : ch.avatarPath;

      if (!isBlank(preferred) && !isHttp(preferred)) {
        candidates += 1;
        updates[`${uid}/${id}`] = { ch, path: preferred };
      }
    });
  });

  if (candidates === 0) {
    console.log("No channels need upgrading.");
    return;
  }

  for (const key of Object.keys(updates)) {
    const { ch, path } = updates[key];
    let url = null;
    try {
      url = await getDownloadUrlFromToken(bucket, path);
      if (!url) {
        // Fallback: long-lived signed URL
        url = await getSignedUrl(bucket, path, Number(process.env.LONG_EXPIRE_DAYS || 365));
      }
    } catch (e) {
      console.warn(`[WARN] Failed resolving URL for ${path}: ${e.message}`);
    }
    if (url) {
      updated += 1;
      if (dryRun) {
        console.log(`[DRY-RUN] Would set avatar URLs for ${key} -> ${url}`);
      } else {
        await root.child(key).update({ avatarPath: url, avatarPathLowRes: url });
      }
    }
  }

  console.log(
    dryRun
      ? `Dry-run complete. ${updated}/${candidates} would be updated.`
      : `Upgrade complete. Updated ${updated}/${candidates}.`
  );
}

main().catch((e) => {
  console.error(e);
  process.exit(1);
});

