# Secure Android Floating Assistant

An Android app with floating overlay, end-to-end encryption, anti-detection protection, and AI-powered coding help.

## Features
- **Floating overlay window** - Stays above browser apps without disappearing
- **End-to-end encryption** - RSA/AES hybrid encryption for secure communication
- **Anti-detection protection** - Root, debugger, emulator, and proxy detection to prevent piggybacking
- **Network security** - Blocks WiFi snooping and cleartext traffic
- **Voice grammar correction** - Real-time grammar fixing via voice toggle button
- **AI coding help** - Built-in coding assistance for common questions
- **Secure reminders** - Encrypted local storage for private reminders

## Building
```bash
# Requires Android SDK
./gradlew assembleRelease
```

## APK Description
Secure Android floating assistant with end-to-end encryption and anti-hacker protection. Helps remote workers stay private while coding - keeps typing secure from network snoopers, provides floating reminders over any browser, and offers voice-powered grammar correction with toggle on/off button.

## Installation
1. Enable "Install from Unknown Sources" on your Android device
2. Download the APK from releases or build from source
3. Grant overlay permission when prompted
4. Grant microphone permission for voice features

## Security Highlights
- No cleartext traffic (network_security_config.xml)
- Encrypted shared preferences for key storage
- RSA-2048 / AES-256 hybrid encryption
- Anti-tampering, root, debugger, emulator detection
- Application not debuggable, no backup, native libs not extractable
