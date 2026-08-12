# Implementation Plan - Project Configuration & Onboarding

Configure the Notifizy project with necessary dependencies and implement the onboarding activity with notification permission handling.

## Proposed Changes

### Project Configuration

#### [MODIFY] [libs.versions.toml](file:///Users/maurix/Projects/notizy/gradle/libs.versions.toml)
- Update Navigation 3 to `1.1.5`.
- Update Compose Material Adaptive to `1.2.0`.
- Add Jetpack Glance `1.1.1`.
- Add Jetpack Window `1.5.1`.

#### [MODIFY] [build.gradle.kts (app)](file:///Users/maurix/Projects/notizy/app/build.gradle.kts)
- Add Jetpack Glance and Window dependencies.

#### [MODIFY] [AndroidManifest.xml](file:///Users/maurix/Projects/notizy/app/src/main/AndroidManifest.xml)
- Add `BIND_NOTIFICATION_LISTENER_SERVICE` permission.
- Declare the `NotificationListenerService` (stub for now).
- Add `OnboardingActivity` if needed (or use `MainActivity` with navigation).

### Onboarding Implementation

#### [NEW] [OnboardingScreen.kt](file:///Users/maurix/Projects/notizy/app/src/main/java/it/mauriziopinotti/notizy/ui/onboarding/OnboardingScreen.kt)
- Create a M3 Expressive UI for onboarding.
- Include a button to request Notification Access (redirects to `Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS`).

#### [MODIFY] [MainActivity.kt](file:///Users/maurix/Projects/notizy/app/src/main/java/it/mauriziopinotti/notizy/MainActivity.kt)
- Integrate Navigation 3 to handle the flow between Onboarding and Main screen.
- Check for notification permission on start.

## Verification Plan

### Automated Tests
- Build the project using `./gradlew :app:assembleDebug`.

### Manual Verification
- Verify the onboarding UI renders correctly with Edge-to-Edge support.
- Verify the "Enable Notifications" button opens the correct system settings page.
