# Backend

This project uses Firebase as a serverless backend, so no separate Node/Python server is required.

## Backend Responsibilities

- Store community wildlife movement alerts.
- Provide realtime alert updates to all app users.
- Keep each alert timestamped.
- Allow the app to hide alerts older than 6 hours.

## Firestore Collection

Collection name:

```text
movement_alerts
```

Document fields:

```text
species: string
village: string
note: string
reporters: number
createdAtMillis: number
expiresAtMillis: number
```

## Why Firebase

Firebase Firestore gives realtime sync, offline cache, and easy Android integration. This matches the project requirement: "Use Firebase for Movement Alerts".
