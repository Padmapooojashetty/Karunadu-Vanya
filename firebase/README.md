# Firebase Setup

## Android App

Package name:

```text
com.karunada.vanya
```

Downloaded Firebase config file must be placed here inside the Android project:

```text
frontend/android-app/app/google-services.json
```

## Firestore

1. Firebase Console > Build > Firestore Database
2. Create database
3. Choose test mode for demo
4. Location: asia-south1 Mumbai is recommended for India
5. Run the app and add an alert
6. Collection `movement_alerts` will be created automatically

## Demo Rules

Use `firestore.rules` for classroom/demo mode only. For production, add Firebase Authentication and stricter write validation.
