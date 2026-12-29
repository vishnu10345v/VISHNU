# Hostel Food Management — Setup & Cloud Migration Guide

This app currently runs completely offline using an **on-device Room SQLite database** because Firebase setup was declined during project creation. All three role-based dashboards (Super Admin, Hostel Warden, Student), salted PBKDF2 password hashing, deterministic daily records, deadline locking, CSV export, and audit logging work locally on the device.

## First-Time Setup (Local Mode)
1. Launch **Hostel Food** on your Android device or emulator.
2. Complete the **First-Time Super Admin Setup** using an `@velhightech.com` email and a password of at least 8 characters. This setup locks permanently once created.
3. Open **Hostels** to add your college hostels.
4. Open **Users → + Warden** to create and assign Hostel Wardens.
5. Students can register on the Sign In screen with their `@velhightech.com` email, roll number, and hostel; approve them from the Super Admin **Users → Pending** tab.
6. Wardens or Super Admin publish daily menus and separate meal deadlines in the **Menu / Menus** tab.

## Connecting Firebase Cloud Sync Later
When you are ready for 1,000+ students syncing across devices:

1. Create a free-tier Firebase project in the [Firebase Console](https://console.firebase.google.com/).
2. Register this Android app with package name `com.aistudio.hostelfood.vhtkmq` and download `google-services.json` into `app/`.
3. Enable **Authentication → Email/Password** (and/or Google Sign-In) in Firebase Console. Email verification and password reset links require Firebase Authentication.
4. Create a **Cloud Firestore** database (Enterprise or Standard mode) in your preferred region.
5. Deploy the included security rules and indexes:
   ```bash
   firebase deploy --only firestore:rules,firestore:indexes
   ```
   - `firestore.rules` enforces `@velhightech.com` emails, role-based access, hostel isolation, deterministic IDs (`hostelId_date`, `studentUid_date`), immutable `auditLogs`, and **trusted server-time (`request.time`) meal deadlines**.
6. Create the **first Super Admin** securely:
   - Create the user in Firebase Console → Authentication.
   - Add a document at `users/{UID}` in Firestore with:
     ```json
     {
       "name": "Chief Admin",
       "email": "admin@velhightech.com",
       "role": "SUPER_ADMIN",
       "approvalStatus": "APPROVED",
       "hostelId": null,
       "emailVerified": true
     }
     ```
   - Never embed Admin SDK credentials or service account JSON keys inside the mobile app.
7. Swap the DAO backing inside `HostelFoodRepository.kt` for Firebase Auth + Firestore SDK calls.
