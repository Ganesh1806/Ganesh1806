# RidePilot Driver

A native Android MVP for bike-taxi drivers: go online/offline, review nearby requests, accept and complete rides, and track earnings.

## Run locally

1. Open this folder in Android Studio Ladybug (or newer) with Android SDK 35 installed.
2. Let Gradle sync, then run the `app` configuration on an emulator or Android device.
3. The app uses local mock rides so the complete driver flow can be demonstrated without a backend.

## Included driver flow

- Dashboard with online toggle, demand map, today’s earnings and completed trips
- Nearby ride request card with fare, pickup/drop-off, distance and ETA
- Accept → navigate → start trip → complete trip state flow
- Earnings summary and driver profile screens
- Location permission declared in the manifest

## Before a production launch

This repository is a front-end MVP, not a connected taxi service. Add authentication, a secure API, real-time ride dispatch, maps/navigation, payment/payouts, push notifications, crash reporting, and a privacy policy. Replace mock data in `MainActivity.java` and move secrets to a server.

## Build a Play Store bundle

In Android Studio choose **Build → Generate Signed Bundle / APK → Android App Bundle**, create or select a private upload keystore, and generate a release `.aab`. In Play Console create the app, complete the Data safety and content declarations, add screenshots/icon/store listing, upload the bundle to Internal testing, then promote it after testing. Never commit the keystore or API keys. Publishing requires the developer’s own Play Console account and cannot be completed from this repository without that account’s authorization.
