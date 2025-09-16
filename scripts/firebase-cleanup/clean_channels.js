"use strict";

// One-time Firebase Realtime Database cleanup for malformed channel records.
//
// How it works
// - Connects to your RTDB using a service account
// - Scans /channels/{uid}/{channelId}
// - Deletes entries that match the isMalformed() criteria (see below)
//
// Usage
// 1) Install deps:   npm i firebase-admin
// 2) Provide creds:  export GOOGLE_APPLICATION_CREDENTIALS=/abs/path/to/serviceAccount.json
// 3) Provide DB URL: export DATABASE_URL=https://<project-id>-default-rtdb.firebaseio.com
// 4) Dry run:        node clean_channels.js
// 5) Delete:         node clean_channels.js --delete
//    (or DRY_RUN=false node clean_channels.js)
//
// Optional: place a serviceAccount.json next to this script and it will be used
// automatically when GOOGLE_APPLICATION_CREDENTIALS is not set.

const path = require("path");
const fs = require("fs");
const admin = require("firebase-admin");

function loadCredentials() {
  // Prefer ADC via env var (GOOGLE_APPLICATION_CREDENTIALS)
  const adcPath = process.env.GOOGLE_APPLICATION_CREDENTIALS;
  if (adcPath && fs.existsSync(adcPath)) {
    return admin.credential.applicationDefault();
  }
  // Fallback to local file `serviceAccount.json` in the same directory
  const localJson = path.resolve(__dirname, "serviceAccount.json");
  if (fs.existsSync(localJson)) {
    // eslint-disable-next-line @typescript-eslint/no-var-requires
    const svc = require(localJson);
    return admin.credential.cert(svc);
  }
  throw new Error(
    "No credentials found. Set GOOGLE_APPLICATION_CREDENTIALS or place serviceAccount.json next to this script."
  );
}

function getDatabaseURL() {
  const url = process.env.DATABASE_URL || process.env.FIREBASE_DATABASE_URL;
  if (!url) {
    throw new Error(
      "DATABASE_URL env var is required (e.g., https://<project-id>-default-rtdb.firebaseio.com)."
    );
  }
  return url;
}

function isBlank(v) {
  return !v || String(v).trim().length === 0;
}

function isMalformed(channel) {
  // Adjust criteria as you like
  if (!channel) return true;
  const nameBlank = isBlank(channel.name);
  const bothAvatarsBlank = isBlank(channel.avatarPath) && isBlank(channel.avatarPathLowRes);
  const createdBad = typeof channel.createdAt !== "number" || Number.isNaN(channel.createdAt);
  return nameBlank || bothAvatarsBlank || createdBad;
}

async function main() {
  const dryRun = !(
    process.argv.includes("--delete") || String(process.env.DRY_RUN).toLowerCase() === "false"
  );

  admin.initializeApp({
    credential: loadCredentials(),
    databaseURL: getDatabaseURL(),
  });

  const db = admin.database();
  const root = db.ref("channels");
  const snap = await root.get();
  if (!snap.exists()) {
    console.log("No /channels found.");
    process.exit(0);
  }

  let checked = 0;
  let flagged = 0;
  const updates = {};

  snap.forEach((userSnap) => {
    const uid = userSnap.key;
    userSnap.forEach((chSnap) => {
      checked += 1;
      const ch = chSnap.val();
      if (isMalformed(ch)) {
        flagged += 1;
        if (dryRun) {
          console.log(`[DRY-RUN] Would delete: /channels/${uid}/${chSnap.key}`);
        } else {
          updates[`${uid}/${chSnap.key}`] = null; // delete
        }
      }
    });
  });

  if (!dryRun && Object.keys(updates).length > 0) {
    await root.update(updates);
    console.log(`Deleted ${flagged}/${checked} malformed channels.`);
  } else {
    console.log(`Checked ${checked}. Flagged ${flagged}. Dry-run: nothing deleted.`);
  }

  process.exit(0);
}

main().catch((e) => {
  console.error(e);
  process.exit(1);
});

