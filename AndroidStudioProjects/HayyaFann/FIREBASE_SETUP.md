# Firebase Setup Instructions

## Current Error: [CONFIGURATION_NOT_FOUND]

This error occurs because Firebase Authentication is not enabled in your Firebase Console.

## Steps to Fix:

### 1. Enable Firebase Authentication

1. Go to [Firebase Console](https://console.firebase.google.com/)
2. Select your project: **hayyafann-main**
3. Navigate to **Authentication** in the left sidebar
4. Click **Get Started** (if you haven't enabled it yet)
5. Go to the **Sign-in method** tab
6. Click on **Email/Password**
7. Enable the **Email/Password** provider
8. Click **Save**

### 2. Add SHA-1 Fingerprint (Optional but Recommended)

For production builds, you need to add your app's SHA-1 fingerprint:

1. Get your SHA-1 fingerprint:
   ```bash
   keytool -list -v -keystore ~/.android/debug.keystore -alias androiddebugkey -storepass android -keypass android
   ```

2. In Firebase Console:
   - Go to **Project Settings** (gear icon)
   - Scroll to **Your apps** section
   - Find your Android app (com.company.hayyafann)
   - Click **Add fingerprint**
   - Paste your SHA-1 fingerprint
   - Download the updated `google-services.json`
   - Replace the file in `app/google-services.json`

### 3. Enable Firestore Database

1. In Firebase Console, go to **Firestore Database**
2. Click **Create database**
3. Start in **test mode** (for development)
4. Choose a location (closest to your users)
5. Click **Enable**

### 4. Set Up Firestore Security Rules

1. Go to **Firestore Database** > **Rules**
2. Copy the rules from `firestore.rules` file in the project root
3. Paste and **Publish**

### 5. Enable Firebase Storage (for image uploads)

1. Go to **Storage** in Firebase Console
2. Click **Get Started**
3. Start in **test mode** (for development)
4. Choose a location
5. Click **Done**

## After Setup:

1. Rebuild the app:
   ```bash
   ./gradlew clean assembleDebug
   ```

2. Reinstall on emulator:
   ```bash
   adb install -r app/build/outputs/apk/debug/app-debug.apk
   ```

3. Test sign-up/login functionality

## Current Firebase Project Info:

- **Project ID**: hayyafann-main
- **Package Name**: com.company.hayyafann
- **Project Number**: 651180590620

