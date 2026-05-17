# Mane-Kelsa Android App

Native Kotlin Android project for a hyper-local self-employment directory.

## What is included

- 100% Kannada visible UI text.
- Worker profile with skill, avatar, daily rate, area, availability, and rating.
- Availability switches that update the whole screen instantly through a shared repository.
- Worker list sorted by nearest selected street/area.
- One-tap calling through `Intent.ACTION_DIAL`.
- Local thumbs-up rating to build trust.
- Large buttons and high-contrast text for easy use.

## Open in Android Studio

1. Open Android Studio.
2. Choose **Open**.
3. Select this folder:
   `C:\Users\chira\OneDrive\GAGAN\Desktop\Documents\Self Employment (Mane kelsa)`
4. Let Gradle sync.
5. Run the `app` configuration on an emulator or Android phone.

## Firebase note

The current project runs immediately without a Firebase account by using an in-memory realtime repository. For production Firebase syncing:

1. Create a Firebase Android app for package `com.manekelsa.app`.
2. Add the downloaded `google-services.json` file to `app/`.
3. Add Firebase Realtime Database dependencies and replace `WorkerRepository` with a database-backed implementation that listens to worker records and writes availability/rating updates.

The app logic is already separated around `WorkerRepository`, so this swap is small once Firebase project credentials are available.
