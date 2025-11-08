# FreeNet Quick Start Guide

Get up and running with FreeNet in 5 minutes!

## 🚀 Quick Setup

### Step 1: Open in Android Studio
1. Open Android Studio
2. File → Open → Select the `android` folder
3. Wait for Gradle sync to complete

### Step 2: Configure (Optional)
- **For News Sync**: Edit `android/app/src/main/java/com/freenet/viewmodel/MainViewModel.kt`
  - Find: `private val newsApiKey = "YOUR_NEWS_API_KEY_HERE"`
  - Replace with your NewsAPI key (or leave as is)

### Step 3: Run
1. Connect Android device (enable USB debugging) OR start emulator
2. Click Run ▶️ (or Shift+F10)
3. Grant permissions when prompted
4. Enable Bluetooth if asked

### Step 4: Test
1. Install on 2+ devices
2. Open app on both devices
3. Tap the search button (FAB) on one device
4. Tap on discovered device to connect
5. Send a message!

## 📱 Basic Usage

1. **Discover Devices**: Tap the floating action button (search icon)
2. **Connect**: Tap on a discovered device
3. **Send Message**: Type message and tap "Send Message"
4. **Sync News**: Tap "Sync News" (requires internet + API key)

## ⚙️ Backend (Optional)

Only needed for online news sync:

```bash
cd backend
pip install -r requirements.txt
# Edit .env with your NewsAPI key
python app.py
```

## 🎯 What Works Out of the Box

✅ Bluetooth device discovery  
✅ Automatic pairing  
✅ Message sending/receiving  
✅ Local message storage  
✅ Message forwarding (mesh network)  
✅ Message deduplication  
✅ Data encryption  
✅ Material Design UI  

## ❓ Troubleshooting

**No devices found?**
- Make sure both devices have Bluetooth enabled
- Devices should be within 10 meters
- Both devices must have FreeNet installed

**Can't connect?**
- Grant all permissions
- Try restarting Bluetooth
- Restart the app

**Build errors?**
- File → Invalidate Caches / Restart
- Build → Clean Project
- Build → Rebuild Project

## 📖 More Info

- Full setup: See `SETUP.md`
- Project details: See `PROJECT_SUMMARY.md`
- Backend API: See `backend/README.md`

---

**Ready to go!** 🎉

