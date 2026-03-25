# Shadow Shield

A comprehensive Android security and device monitoring application that tracks and logs various device activities including network, location, audio/video, contacts, and phone state information.

## Features

🔒 **Security Monitoring**
- Real-time device monitoring and logging
- Network connectivity tracking
- Location services tracking (GPS & network-based)
- Audio and video recording detection
- Contact access monitoring
- Phone state monitoring (calls, SMS, network type)

📱 **Device Information**
- Comprehensive device hardware and software information
- Telephony state monitoring
- Camera and microphone access tracking
- Network capabilities detection

⚙️ **Technical Stack**
- **Language**: Java/Kotlin
- **Platform**: Android 8.0+ (API Level 26)
- **Build System**: Gradle with Kotlin DSL
- **Target SDK**: Android 14 (API Level 34)
- **Architecture**: Model-View-Controller (MVC)

## Project Structure

```
Shadow_shield/
├── app/                          # Main application module
│   ├── src/
│   │   ├── main/
│   │   │   ├── AndroidManifest.xml
│   │   │   ├── java/            # Java/Kotlin source code
│   │   │   └── res/             # Resources (layouts, strings, etc.)
│   │   ├── androidTest/         # Android instrumentation tests
│   │   └── test/                # Unit tests
│   ├── build.gradle.kts         # App-level build configuration
│   └── proguard-rules.pro       # ProGuard obfuscation rules
├── gradle/
│   └── libs.versions.toml       # Centralized dependency versions
├── build.gradle.kts             # Root build configuration
├── settings.gradle.kts          # Project settings
├── gradle.properties            # Gradle configuration properties
└── gradlew / gradlew.bat        # Gradle wrapper scripts

```

## Requirements

- **Java**: JDK 8 or higher
- **Android Studio**: Latest version recommended
- **Gradle**: 8.0+ (uses Gradle wrapper)
- **Android SDK**: API Level 34 minimum

## Getting Started

### Prerequisites

1. Install [Android Studio](https://developer.android.com/studio)
2. Install Java Development Kit (JDK 8+)
3. Ensure Android SDK is properly installed

### Installation

1. **Clone the repository**
   ```bash
   git clone https://github.com/yourusername/Shadow_shield.git
   cd Shadow_shield
   ```

2. **Open in Android Studio**
   - Launch Android Studio
   - Select "Open an Existing Project"
   - Navigate to the cloned `Shadow_shield` directory
   - Click "Open"

3. **Build the project**
   - Android Studio will automatically sync Gradle dependencies
   - Click "Build" → "Make Project" or press `Ctrl+F9`

4. **Run the application**
   - Connect an Android device or start an emulator (API 26+)
   - Click "Run" → "Run 'app'" or press `Shift+F10`

## Permissions

This application requests the following Android permissions:

- `INTERNET` - Network access
- `SEND_SMS` - SMS functionality
- `ACCESS_FINE_LOCATION` - GPS location
- `ACCESS_COARSE_LOCATION` - Network-based location
- `RECORD_AUDIO` - Audio recording detection
- `CAMERA` - Camera access
- `READ_CONTACTS` - Contact information
- `ACCESS_NETWORK_STATE` - Network state information
- `READ_PHONE_STATE` - Phone state monitoring

## Building

### Debug Build
```bash
./gradlew build
```

### Release Build
```bash
./gradlew assembleRelease
```

### Generate APK
```bash
./gradlew assembleDebug
```

The APK will be generated in: `app/build/outputs/apk/debug/app-debug.apk`

## Development

### Project Configuration Files

- **build.gradle.kts** - Root project build configuration
- **app/build.gradle.kts** - App module build configuration
- **gradle/libs.versions.toml** - Centralized dependency management
- **gradle.properties** - Gradle system properties

### Key Dependencies

- **AppCompat** - Android compatibility library
- **Material** - Material Design components
- **Activity** - Android Activity library
- **AndroidJUnitRunner** - Testing framework

## Contributing

Contributions are welcome! Please follow these steps:

1. Fork the repository
2. Create a feature branch (`git checkout -b feature/AmazingFeature`)
3. Commit your changes (`git commit -m 'Add some AmazingFeature'`)
4. Push to the branch (`git push origin feature/AmazingFeature`)
5. Open a Pull Request

## License

This project is licensed under the MIT License - see the LICENSE file for details.

## Support

For support, issues, or questions:
- Open an issue on GitHub
- Contact the development team
- Check existing issues for solutions

## Authors

- Shadow Shield Development Team

## Changelog

### Version 1.0
- Initial release
- Core monitoring features
- Device information tracking

## Disclaimer

This application is designed for legitimate security and monitoring purposes. Users must ensure compliance with applicable laws and regulations when using this application. Unauthorized access to device information may be illegal in your jurisdiction.

---

**Last Updated**: March 2026

