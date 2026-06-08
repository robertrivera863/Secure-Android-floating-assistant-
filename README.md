# Secure Reminder Assistant

An Android app with floating overlay, end-to-end encryption, and anti-detection protection.

## Features
- Floating overlay window that stays above browser apps
- End-to-end encryption for secure communication
- Voice command integration with grammar correction
- Anti-detection methods (root detection, debugger detection, emulator detection)
- Network security configuration to prevent WiFi snooping

## Building
```bash
./gradlew assembleRelease
```

## Installation
1. Enable "Install from Unknown Sources" on your Android device
2. Download the APK from releases
3. Grant overlay permission when prompted
4. Grant microphone permission for voice features

## Security
- No cleartext traffic allowed
- Encrypted shared preferences for keys
- RSA/AES hybrid encryption
- Anti-tampering detection