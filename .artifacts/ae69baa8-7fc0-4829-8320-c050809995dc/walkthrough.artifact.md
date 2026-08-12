# Notifizy Flex Window Widgets

I have implemented the 4x4 and 4x2 widgets for the Samsung Z Flip Flex Window using Jetpack Glance.

## Changes Made

### 1. Dependencies
- Added `androidx.glance:glance-material3` to support Material 3 theming in widgets.
- Synchronized the project to include new libraries.

### 2. Metadata and Configuration
- Created `res/xml/notifizy_widget_4x4_info.xml` and `res/xml/notifizy_widget_4x2_info.xml` for standard Android widget configuration.
- Created `res/xml/samsung_widget_4x4_info.xml` and `res/xml/samsung_widget_4x2_info.xml` to enable the widgets on the Samsung Flex Window (cover screen).
- Added `display="sub_screen"` to the Samsung-specific metadata as required by the Flex Window SDK.

### 3. Widget Implementation
- **[NotifizyWidgetTheme.kt](file:///Users/maurix/Projects/notizy/app/src/main/java/it/mauriziopinotti/notizy/widget/NotifizyWidgetTheme.kt)**: Defined a consistent Material 3 theme for Glance widgets using the app's vibrant color palette.
- **[NotifizyWidget.kt](file:///Users/maurix/Projects/notizy/app/src/main/java/it/mauriziopinotti/notizy/widget/NotifizyWidget.kt)**: Implemented a common base class for widgets featuring:
    - A scrollable `LazyColumn` for notifications.
    - Adaptive UI using `LocalSize.current`: the 4x4 widget shows more lines of notification text compared to the 4x2 widget.
    - Clickable items that launch the main app.
- **[NotifizyWidget4x4.kt](file:///Users/maurix/Projects/notizy/app/src/main/java/it/mauriziopinotti/notizy/widget/NotifizyWidget4x4.kt)** & **[NotifizyWidget4x2.kt](file:///Users/maurix/Projects/notizy/app/src/main/java/it/mauriziopinotti/notizy/widget/NotifizyWidget4x2.kt)**: Defined the specific classes and receivers for the two widget sizes.

### 4. Integration
- Updated **[AndroidManifest.xml](file:///Users/maurix/Projects/notizy/app/src/main/AndroidManifest.xml)** to register the widget receivers with the correct metadata.
- Updated **[NotificationService.kt](file:///Users/maurix/Projects/notizy/app/src/main/java/it/mauriziopinotti/notizy/service/NotificationService.kt)** to trigger immediate widget updates whenever a notification is posted or removed, ensuring the Flex Window shows real-time data.

## Verification
- Successfully built the application using `./gradlew app:assembleDebug`.
- Verified that all classes are correctly linked and metadata files are in the proper locations.
- The UI adapts its layout based on the widget height, providing an "expanded" view for the 4x4 size.

## Screenshots (Conceptual)
The widgets will appear in the cover screen widget picker on compatible Samsung Z Flip devices, displaying the scrollable list of active notifications with a vibrant M3 design.
