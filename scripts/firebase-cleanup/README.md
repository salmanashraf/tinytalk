Firebase Realtime Database Cleanup — Malformed Channels

This one‑time script removes malformed entries under `/channels/{uid}/{channelId}`.

What it deletes by default
- `name` is blank
- Both `avatarPath` and `avatarPathLowRes` are blank
- `createdAt` is missing or not a number

You can tweak the criteria in `isMalformed()` inside `clean_channels.js`.

Prerequisites
- Node.js 18+
- A Firebase service account JSON with Database Admin permission
- Your Realtime Database URL (e.g., `https://<project-id>-default-rtdb.firebaseio.com`)

Setup
1) Install dependencies
   npm i firebase-admin

2) Provide credentials
   Option A (recommended): set env var to your service account JSON
   export GOOGLE_APPLICATION_CREDENTIALS=/abs/path/to/serviceAccount.json

   Option B: place `serviceAccount.json` next to the script
   scripts/firebase-cleanup/serviceAccount.json

3) Provide Database URL
   export DATABASE_URL=https://<project-id>-default-rtdb.firebaseio.com

Backup first (recommended)
- If you have Firebase CLI installed:
  firebase database:get /channels > channels_backup_$(date +%Y%m%d).json

Dry run (shows what would be deleted)
  node clean_channels.js

Actually delete
  node clean_channels.js --delete

Notes
- The script batches deletions using a single `update()` call per run.
- If you want stricter or looser criteria, edit `isMalformed()` and re‑run.
- To limit cleanup to a specific user, you can modify the code to operate at `/channels/<uid>`.


Upgrade channel avatars to download URLs

Why
- Some channel records may store relative Storage paths instead of full `https://` download URLs, which can cause images to fail in some screens until resolved.

Script
- `upgrade_channel_avatars.js` resolves non-HTTP paths to Firebase Storage download URLs and writes them back to `/channels`.

Usage
1) Install deps
   npm i firebase-admin @google-cloud/storage

2) Env vars
   export GOOGLE_APPLICATION_CREDENTIALS=/abs/path/to/serviceAccount.json
   export DATABASE_URL=https://<project-id>-default-rtdb.firebaseio.com
   export STORAGE_BUCKET=<project-id>.appspot.com

3) Dry run
   node upgrade_channel_avatars.js

4) Apply changes
   node upgrade_channel_avatars.js --write

How it builds URLs
- It first tries to read the object metadata token and constructs the same URL the client SDK returns.
- If no token exists, it falls back to a long-lived signed URL (default 365 days; override with LONG_EXPIRE_DAYS).
