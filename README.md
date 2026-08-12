# Notifizy

**Notifizy** is a specialized notification widget designed specifically for the **Samsung Galaxy Z Flip's external screen (Flex Window)**. It provides a seamless way to stay updated with your notifications without needing to flip open your device.

## 🚀 Features

- **Adaptive Widget Layouts:** Choose between 4x4 and 4x2 interactive widgets optimized for the Flex Window.
- **Real-Time Streaming:** Notifications are streamed to the cover screen as they arrive.
- **Transparent UI:** Designed to blend beautifully with your cover screen backgrounds and wallpapers.
- **Smart App Resolution:** Automatically resolves and displays app names and icons for quick identification.
- **Quick Access:** One-tap interaction to jump directly into the source app.

## 🛠 Technical Stack

- **Language:** [Kotlin](https://kotlinlang.org/)
- **UI Framework:** [Jetpack Compose](https://developer.android.com/jetpack/compose)
- **Widget Engine:** [Jetpack Glance](https://developer.android.com/jetpack/last-guide/glance)
- **SDKs:** Samsung Flex Window SDK
- **Core Service:** `NotificationListenerService` for secure and efficient notification handling.

## ⚙️ Installation & Setup

1. **Install the APK:** Download and install the latest release on your Samsung Galaxy Z Flip device.
2. **Grant Notification Access:**
   - Open the app.
   - You will be prompted to grant **Notification Access**.
   - Find **Notifizy** in the list and toggle the switch to "On".
   - This permission is required to read and display incoming notifications on the widget.
3. **Add the Widget:**
   - Close your phone to access the Flex Window.
   - Long-press the screen to add a new widget.
   - Scroll and select **Notifizy**.

## 🤝 Contributing

Contributions are welcome! Please feel free to submit a Pull Request.

## 📄 License

This project is licensed under the Apache License 2.0 - see the [LICENSE](LICENSE) file for details.
