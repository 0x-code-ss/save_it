# Installation Guide

Welcome to **save_it!** 👋

This guide explains how to set up, build, and run **save_it**, an Android personal finance application built using Kotlin and Jetpack Compose.

Follow the steps in order to get the application running on your computer. No previous Android development experience is required.

## 1. Prerequisites

Before starting, make sure you have the following software:

| Software | Purpose |
|---|---|
| Git | To download the project from GitHub |
| Android Studio Panda 2 (2025.3.2) or newer | To open, build, and run the application |
| JDK 21 | Required to run the Gradle build |
| Android SDK Platform 36 | Required to compile the application |
| Android Emulator or Android phone | To run the application |

**Note:** Older Android Studio versions may not support this project's Android Gradle Plugin (AGP 9.1.0).

You do not need to install Gradle separately. The repository includes a Gradle Wrapper that automatically downloads the required Gradle version.

### Download the required software

- Git: https://git-scm.com/downloads
- Android Studio: https://developer.android.com/studio
- JDK 21: https://adoptium.net/

Android Studio's bundled JDK is recommended. This project runs Gradle using JDK 21. If JDK 21 is not found, Gradle may offer to download the required JDK during the first synchronization.

## 2. Fork the Repository

Forking creates your own copy of the project on GitHub.

1. Visit the [save_it repository](https://github.com/opencodeiiita/save_it).
2. Sign in to your GitHub account.
3. Click the **Fork** button.
4. Select your GitHub account as the destination.
5. Wait for GitHub to create your fork.

You now have your own copy of the repository.

## 3. Clone the Repository

Cloning downloads the repository onto your computer.

1. Open Terminal on macOS/Linux or Command Prompt/PowerShell on Windows.
2. Run the following command, replacing `YOUR_USERNAME` with your GitHub username:

```bash
git clone https://github.com/YOUR_USERNAME/save_it.git
```

3. Enter the downloaded project directory:

```bash
cd save_it
```

4. Verify that the project files are present:

```bash
ls
```

On Windows, you can use:

```bat
dir
```

You should see files such as `gradlew`, `settings.gradle.kts`, and the `app` folder.

## 4. Open the Project in Android Studio

1. Launch Android Studio.
2. Select **Open** on the welcome screen.
3. Navigate to the folder where you cloned `save_it`.
4. Select the main `save_it` project folder.
5. Click **Open**.
6. Wait for Android Studio to load and index the project.

**Important:** Open the main project folder containing `settings.gradle.kts`, not just the `app` folder.

## 5. Install the Android SDK Components

The project uses the following Android SDK configuration:

- Compile SDK: 36
- Target SDK: 36
- Minimum SDK: 24

This means the application is compiled using Android API 36 and supports devices running Android 7.0 (API 24) or newer.

### Open SDK Manager

From the Android Studio welcome screen:

1. Select **More Actions**.
2. Select **SDK Manager**.

If a project is already open, navigate to:

**Tools → SDK Manager**

### Install the required SDK Platform

1. Open the **SDK Platforms** tab.
2. Find and select **Android 16.0 (API Level 36)**.

### Install the required SDK Tools

1. Open the **SDK Tools** tab.
2. Enable **Show Package Details**.
3. Find and select **Android SDK Build-Tools 36.0.0**.
4. Ensure the following components are also installed:
   - Android SDK Platform-Tools
   - Android SDK Command-line Tools
   - Android Emulator (if using an emulator)

4. Click **Apply**, accept the licenses, and wait for the installation to finish.

## 6. Configure the Gradle JDK

This project runs Gradle using **JDK 21**.

Android Studio's bundled JDK is recommended.

To check the Gradle JDK configuration:

1. Open **Settings**.
   - macOS: **Android Studio → Settings**
   - Windows/Linux: **File → Settings**
2. Navigate to **Build, Execution, Deployment → Build Tools → Gradle**.
3. Find the **Gradle JDK** option.
4. Select JDK 21.
5. Apply the changes.

If JDK 21 is not available, follow Android Studio's prompt to download or configure the required JDK.

## 7. Synchronize the Gradle Project

Gradle manages the application's build process and downloads the libraries required by the project.

The repository uses Gradle 9.3.1 through its Gradle Wrapper.

### On macOS/Linux

Before running the Gradle Wrapper for the first time, give it execution permission:

```bash
chmod +x gradlew
```

You can then check the Gradle installation:

```bash
./gradlew --version
```

### On Windows

Run:

```powershell
.\gradlew.bat --version
```

### Synchronize the project

Android Studio should automatically start Gradle synchronization after opening the project.

If it does not:

1. Select **File → Sync Project with Gradle Files**.
2. Wait until synchronization completes.
3. Follow any prompts to install missing components.

You do not need to download Gradle manually.

## 8. Set Up an Android Device

You can run the application using either an Android emulator or a physical Android phone.

### Option A: Using an Android Emulator

An emulator allows you to run an Android application on your computer without a physical phone.

1. Open **Device Manager** in Android Studio.
2. Click **Create Virtual Device**.
3. Select a phone model, such as Pixel 6.
4. Select a system image with API Level 36.
5. Download the system image if Android Studio asks.
6. Complete the device configuration.
7. Start the emulator and wait for it to boot.

### Option B: Using a Physical Android Phone

1. Open your phone's Settings.
2. Enable **Developer Options**.
3. Enable **USB Debugging**.
4. Connect your phone to your computer using a USB cable.
5. Allow the USB debugging authorization prompt on your phone.
6. Wait until your device appears in Android Studio.

The phone must run Android 7.0 (API 24) or newer.

## 9. Build and Run the Application

After completing the setup:

1. Open the project in Android Studio.
2. Wait until Gradle synchronization finishes.
3. Select the `app` run configuration.
4. Choose your emulator or connected Android phone.
5. Click the green **Run** button.
6. Wait for the application to build and install.
7. The application should launch on your selected device.

The application ID is `com.phi.nance`.

### Build using the terminal

You can also build the debug version without using the Run button.

**macOS/Linux:**

```bash
./gradlew assembleDebug
```

**Windows PowerShell/Command Prompt:**

```powershell
.\gradlew.bat assembleDebug
```

If the build succeeds, the generated debug APK will be located at:

```text
app/build/outputs/apk/debug/app-debug.apk
```

You can use this APK to install the debug application on a compatible Android device.

## 10. App Permissions

Some application features may require additional Android permissions.

If the application requests these permissions for expense detection, follow the corresponding steps:

### SMS Permission

1. Open the application.
2. When Android displays the SMS permission request, review it.
3. Allow the permission if you want to use the feature that reads supported transaction messages.

### Notification Access

1. Open your Android phone's Settings.
2. Navigate to **Apps → Special app access → Notification access**. The exact menu names may vary by Android version.
3. Find `save_it` in the list.
4. Enable notification access if the application requests it.

**Note:** SMS permission and notification access are separate permissions. Grant only the permissions required for the features you intend to use.

## 11. Troubleshooting

### Gradle Cannot Find the JDK

Open the Gradle JDK settings:

**Settings → Build, Execution, Deployment → Build Tools → Gradle**

Select JDK 21 or configure the required JDK through Android Studio.

### Android SDK 36 Is Missing

1. Open Android Studio.
2. Open **Tools → SDK Manager**.
3. Select the **SDK Platforms** tab.
4. Install **Android 16.0 (API Level 36)**.

### Build-Tools 36.0.0 Is Missing

1. Open SDK Manager.
2. Select the **SDK Tools** tab.
3. Enable **Show Package Details**.
4. Select **Android SDK Build-Tools 36.0.0**.
5. Apply the changes.

### Gradle Synchronization Fails

- Check your internet connection.
- Make sure the required Android SDK components are installed.
- Verify the configured Gradle JDK.
- Try **File → Sync Project with Gradle Files**