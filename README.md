# JARVIS Ultimate - Android AI Assistant

## Overview
JARVIS Ultimate is a complete Android AI assistant with online and offline AI,
voice interaction, 3D avatar, device control, task automation, encryption,
memory system, and remote connectivity.

## Features

### AI Intelligence
- **Online AI**: Gemini integration via HTTP API (requires API key)
- **Offline AI**: Local GGUF model inference via llama.cpp (requires model file)
- Automatic online/offline switching with fallback
- Conversation context and persistent memory

### Voice
- Speech recognition (SpeechRecognizer API)
- Text-to-speech (TextToSpeech API)
- Tap-to-talk voice input
- British-inspired JARVIS voice (where available)
- English, with support for additional languages depending on TTS engine

### 3D Avatar
- OpenGL ES rendered humanoid avatar
- Idle animations, blinking, speaking states
- Interactive reactions

### Device Control
- Launch installed applications
- Battery and device information monitoring
- Storage status
- Open Settings, Wi-Fi, Bluetooth
- App listing

### Task Engine
- Persistent task storage (SQLite)
- AlarmManager scheduling
- Task notifications
- Completion tracking and history

### Memory System
- Persistent conversation history
- Key-value memory storage
- Memory search and deletion
- Preferences storage

### Security
- AES-256-GCM encryption
- RSA-2048 key exchange
- E2E session management with replay protection
- Autonomy levels (1-4)
- Emergency stop
- Trusted device management
- Activity logging

### Model Manager
- GGUF model download and management
- Model selection and deletion
- Storage usage display

### Remote Connection
- Device registration
- Remote command delivery
- Status monitoring
- Requires self-hosted backend (see BACKEND.md)

## Build

### Manual Build (tested on this device)
```sh
cd jarvis
sh build.sh
```
Produces: `build/com.jarvis.ultimate.apk`

### Gradle Build
```sh
cd jarvis
./gradlew assembleDebug
```
(Requires working Gradle installation with Android plugin)

## Installation
1. Enable "Install from unknown sources" in Android settings
2. Transfer the APK to your device
3. Open the APK to install
4. Launch JARVIS Ultimate from your app drawer

## Configuration
1. Open Settings to configure:
   - Gemini API key (for online AI)
   - GGUF model path (for offline AI)
2. Download a quantized GGUF model (e.g., from Hugging Face)
3. Place it in the app's files/models directory or any accessible path

## Permissions
- INTERNET - Online AI and remote backend
- RECORD_AUDIO - Voice recognition
- POST_NOTIFICATIONS - Task notifications
- SCHEDULE_EXACT_ALARM - Task scheduling
- BLUETOOTH_CONNECT - Bluetooth settings
- WAKE_LOCK - Background operation
- FOREGROUND_SERVICE - Background tasks

## Known Limitations
- Gradle build is broken on this Android device (missing native libraries); manual build is used
- Offline AI requires a GGUF model file and the llama-cli binary (system dependency)
- Remote backend must be self-hosted (not included)
- Real 3D model assets require external asset pipeline
- Kotlin/Jetpack Compose not used (Gradle required); pure Java implementation

## GitHub
https://github.com/bigopeforce-bit/jarvis-ultimate

## License
Personal use
