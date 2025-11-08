# FreeNet Setup Guide

This guide will help you set up and run the FreeNet project.

## Prerequisites

### For Android Development
- Android Studio (Arctic Fox or later)
- Android SDK (API 21+)
- Java JDK 17 or later
- Android device with Bluetooth support (or emulator with Bluetooth enabled)

### For Backend (Optional)
- Python 3.8 or later
- pip (Python package manager)
- NewsAPI key (optional, for news sync feature)

## Android App Setup

1. **Open the project in Android Studio**
   - Open Android Studio
   - Select "Open an Existing Project"
   - Navigate to the `android` folder and select it

2. **Sync Gradle**
   - Android Studio should automatically sync Gradle
   - If not, click "Sync Now" when prompted
   - Wait for dependencies to download

3. **Configure NewsAPI (Optional)**
   - Open `android/app/src/main/java/com/freenet/viewmodel/MainViewModel.kt`
   - Find the line: `private val newsApiKey = "YOUR_NEWS_API_KEY_HERE"`
   - Replace with your actual NewsAPI key
   - Or leave it as is if you don't need news sync

4. **Build the project**
   - Click "Build" → "Make Project" (Ctrl+F9 / Cmd+F9)
   - Wait for the build to complete

5. **Run on device/emulator**
   - Connect an Android device via USB (enable USB debugging)
   - Or start an Android emulator
   - Click "Run" → "Run 'app'" (Shift+F10)
   - Select your device/emulator

6. **Grant permissions**
   - When the app launches, grant Bluetooth and Location permissions
   - Enable Bluetooth if prompted

## Backend Setup (Optional)

The backend is only needed for online news synchronization. The app works completely offline via Bluetooth.

1. **Navigate to backend directory**
   ```bash
   cd backend
   ```

2. **Create virtual environment (recommended)**
   ```bash
   python -m venv venv
   
   # On Windows
   venv\Scripts\activate
   
   # On macOS/Linux
   source venv/bin/activate
   ```

3. **Install dependencies**
   ```bash
   pip install -r requirements.txt
   ```

4. **Configure environment**
   - Copy `.env.example` to `.env`
   - Edit `.env` and add your NewsAPI key:
     ```
     NEWS_API_KEY=your_actual_api_key_here
     PORT=5000
     FLASK_ENV=development
     ```

5. **Run the server**
   ```bash
   python app.py
   ```

   The server will start on `http://localhost:5000`

## Getting a NewsAPI Key

1. Visit https://newsapi.org/
2. Sign up for a free account
3. Navigate to the API keys section
4. Copy your API key
5. Add it to the Android app (MainViewModel.kt) or backend (.env file)

**Note:** Free tier has rate limits (100 requests/day for development)

## Testing the App

### Basic Functionality Test

1. **Install on two devices**
   - Install the app on at least two Android devices
   - Make sure both have Bluetooth enabled

2. **Device Discovery**
   - Open the app on both devices
   - Tap the search FAB button on one device
   - The other device should appear in the discovered devices list

3. **Connect Devices**
   - Tap on a discovered device to connect
   - Wait for connection status to show "Connected"

4. **Send Messages**
   - Type a message in the text field
   - Tap "Send Message"
   - The message should appear on the other device

5. **Test Mesh Network**
   - Connect 3+ devices
   - Send a message from one device
   - It should propagate to all connected devices

### News Sync Test

1. **Configure NewsAPI key** (see above)
2. **Ensure internet connection**
3. **Tap "Sync News" button**
4. **Check messages** - News headlines should appear

## Troubleshooting

### Bluetooth Issues

- **"Bluetooth not supported"**: Your device doesn't have Bluetooth hardware
- **"No devices found"**: 
  - Make sure both devices have Bluetooth enabled
  - Ensure devices are within 10 meters
  - Check that both devices are running FreeNet
  - Try restarting Bluetooth on both devices

### Permission Issues

- **Location permission denied**: Required for Bluetooth discovery on Android 6.0+
- **Bluetooth permission denied**: Required for Bluetooth operations
- Solution: Go to Settings → Apps → FreeNet → Permissions and grant all required permissions

### Connection Issues

- **"Failed to connect"**: 
  - Devices may be too far apart
  - Try disconnecting and reconnecting
  - Restart the app on both devices

### Build Issues

- **Gradle sync failed**: 
  - Check internet connection
  - Try "File" → "Invalidate Caches / Restart"
  - Update Android Studio

- **Missing dependencies**: 
  - Ensure you have internet connection
  - Try "Build" → "Clean Project" then "Rebuild Project"

## Project Structure

```
FreeNet/
├── android/                    # Android application
│   ├── app/
│   │   ├── src/main/
│   │   │   ├── java/com/freenet/
│   │   │   │   ├── MainActivity.kt
│   │   │   │   ├── adapter/      # RecyclerView adapters
│   │   │   │   ├── bluetooth/    # Bluetooth management
│   │   │   │   ├── data/         # Database entities & DAOs
│   │   │   │   ├── network/      # API services
│   │   │   │   ├── util/         # Utilities (encryption)
│   │   │   │   └── viewmodel/    # ViewModels
│   │   │   └── res/              # Resources (layouts, strings, etc.)
│   │   └── build.gradle
│   └── build.gradle
├── backend/                     # Flask backend (optional)
│   ├── app.py
│   ├── requirements.txt
│   └── README.md
├── README.md
└── SETUP.md
```

## Features Implemented

✅ **FR1**: Device discovery and listing  
✅ **FR2**: Automatic Bluetooth pairing  
✅ **FR3**: Send/receive data packets  
✅ **FR4**: Local SQLite caching  
✅ **FR5**: Automatic message forwarding (mesh network)  
✅ **FR6**: Optional online sync with NewsAPI  
✅ **FR7**: Message deduplication  

✅ **NFR1**: Bluetooth connectivity within 10m  
✅ **NFR2**: Low battery consumption (optimized)  
✅ **NFR3**: Up to 10 concurrent connections  
✅ **NFR4**: Material Design UI  
✅ **NFR5**: AES-GCM encryption  

## Next Steps

- Test on multiple devices
- Customize the UI theme
- Add more message types (images, files)
- Implement Wi-Fi Direct for faster transfers
- Add user authentication
- Implement blockchain-based validation

## Support

For issues or questions, please refer to the main README.md or create an issue in the project repository.

