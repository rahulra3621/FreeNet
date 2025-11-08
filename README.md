# FreeNet - Offline Bluetooth-Based Data Sharing Network

FreeNet is an offline decentralized data-sharing platform that enables devices to communicate directly using Bluetooth without requiring internet connectivity. The system automatically connects nearby devices and transmits small packets of data such as news headlines, weather alerts, or emergency notifications.

## Features

- ✅ Automatic Bluetooth device discovery and pairing
- ✅ Peer-to-peer data transmission via Bluetooth
- ✅ Local data caching with SQLite/Room Database
- ✅ Automatic message forwarding (mesh network)
- ✅ Message deduplication to prevent loops
- ✅ Data encryption for security and privacy
- ✅ Optional online synchronization with NewsAPI
- ✅ Modern Material Design UI

## Project Structure

```
FreeNet/
├── android/              # Android application
│   ├── app/
│   │   ├── src/main/
│   │   │   ├── java/com/freenet/
│   │   │   └── res/
│   │   └── build.gradle
│   └── build.gradle
├── backend/              # Flask backend for optional sync
│   ├── app.py
│   └── requirements.txt
└── README.md
```

## Requirements

### Android App
- Android Studio Arctic Fox or later
- Minimum SDK: 21 (Android 5.0)
- Target SDK: 34 (Android 14)
- Kotlin 1.9+
- Room Database
- Material Design Components

### Backend
- Python 3.8+
- Flask
- NewsAPI key (optional)

## Setup Instructions

### Android App

1. Open the project in Android Studio
2. Sync Gradle files
3. Build and run on Android device or emulator
4. Grant Bluetooth and Location permissions when prompted

### Backend (Optional)

1. Install dependencies:
```bash
cd backend
pip install -r requirements.txt
```

2. Set your NewsAPI key in `app.py`:
```python
NEWS_API_KEY = "your_api_key_here"
```

3. Run the server:
```bash
python app.py
```

## Usage

1. Launch the FreeNet app
2. Enable Bluetooth on your device
3. The app will automatically discover nearby FreeNet devices
4. Messages will be automatically shared and forwarded between connected devices
5. Use the sync button to fetch news from the internet (if available)

## Functional Requirements

- **FR1**: System detects and lists nearby Bluetooth devices running FreeNet
- **FR2**: System automatically pairs and establishes Bluetooth connections
- **FR3**: System sends and receives small data packets through Bluetooth
- **FR4**: System caches received data locally in SQLite
- **FR5**: System automatically forwards newly received data to other connected devices
- **FR6**: System allows optional online synchronization via API
- **FR7**: System ensures message uniqueness to prevent duplication

## Non-Functional Requirements

- **NFR1**: Stable Bluetooth connectivity within 10 meters
- **NFR2**: Low battery consumption
- **NFR3**: Handles up to 10 concurrent Bluetooth connections
- **NFR4**: Simple, minimal, and responsive UI
- **NFR5**: All shared data encrypted for security

## License

MIT License

