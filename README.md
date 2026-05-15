# Karunada Vanya - Final Submission

Karunada Vanya is a Wildlife Education and Alert Android app for Karnataka forest-fringe communities.

## Folder Structure

```text
frontend/android-app/   Kotlin Android app built with Jetpack Compose
backend/                Backend explanation and Firestore data contract
firebase/               Firebase setup guide, Firestore rules, and config notes
apk/                    Debug APK for quick demo install, if generated
```

## Main Features

- Kannada entry screen: ಕರುನಾಡ ವನ್ಯ
- Offline Wildlife Wiki with detailed animal/tree pages
- Movement Alerts with timestamp and 6-hour expiry
- Firebase Firestore realtime alert storage
- Co-existence safety guide
- Forest Sounds using Android MediaPlayer with simulated clips

## How To Run

1. Open Android Studio.
2. Open `frontend/android-app`.
3. Wait for Gradle Sync.
4. Select emulator or phone.
5. Click Run.

## Firebase

The app package name is:

```text
com.karunada.vanya
```

Firestore collection used:

```text
movement_alerts
```

If Firebase is configured correctly, the Alerts screen shows Firebase connected and stores alerts in Firestore.
