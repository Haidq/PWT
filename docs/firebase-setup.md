# Firebase Cloud Messaging Setup for PWT

This guide covers Firebase project setup required for push notifications in PWT.
The actual server-side FCM integration code is part of Story 2.3.

## Step 1: Create Firebase Project

1. Go to [Firebase Console](https://console.firebase.google.com/)
2. Click **Create a project**
3. Enter project name: **PWT - Project Working Time**
4. Disable Google Analytics (not needed for this project)
5. Click **Create project**

## Step 2: Register Android App

1. In the Firebase project dashboard, click the **Android** icon to add an Android app
2. Package name: `com.qizhi.pwt`
3. App nickname: `PWT Android`
4. Debug signing certificate SHA-1: Leave blank (not needed for FCM)
5. Click **Register app**

## Step 3: Download Configuration File

1. Download `google-services.json` from the setup instructions
2. Place it at: `pwt-android/app/google-services.json`
3. This file is required for the Android app to receive FCM messages

## Step 4: Enable Cloud Messaging API

1. In Firebase Console, go to **Project Settings → Cloud Messaging**
2. Note the **Server key** (also called FCM server key or legacy server key)
3. If using Firebase Cloud Messaging API (V1), generate a new private key in **Project Settings → Service Accounts**

## Step 5: Store Credentials

### Server Key (for FCM HTTP API)
Copy the server key and store it:

**On ECS:** Add to `/opt/pwt-server/.env`:
```
FCM_SERVER_KEY=<your-fcm-server-key>
```

**GitHub Secrets:** Add as `FCM_SERVER_KEY` secret

### Firebase Admin SDK (for server-side push, Story 2.3)
1. In Firebase Console → **Project Settings → Service Accounts**
2. Click **Generate new private key**
3. Download the JSON file as `firebase-adminsdk.json`
4. Store securely — it contains sensitive credentials
5. On ECS: Place at `/opt/pwt-server/firebase-adminsdk.json`

## Step 6: Verify Setup

1. Confirm `google-services.json` exists in `pwt-android/app/`
2. Confirm `FCM_SERVER_KEY` is set in `.env` on ECS
3. Confirm `firebase-adminsdk.json` is available for server-side use

## References

- [Firebase Cloud Messaging documentation](https://firebase.google.com/docs/cloud-messaging)
- [FCM server setup](https://firebase.google.com/docs/cloud-messaging/server)
- Story 2.3 implements the actual notification sending logic
