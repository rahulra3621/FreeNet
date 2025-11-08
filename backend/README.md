# FreeNet Backend API

Backend service for FreeNet that provides optional online synchronization and news fetching capabilities.

## Setup

1. Install dependencies:
```bash
pip install -r requirements.txt
```

2. Create a `.env` file (copy from `.env.example`):
```bash
cp .env.example .env
```

3. Add your NewsAPI key to `.env`:
```
NEWS_API_KEY=your_actual_api_key_here
```

4. Run the server:
```bash
python app.py
```

The server will start on `http://localhost:5000`

## API Endpoints

### Health Check
- **GET** `/api/health`
- Returns server status

### Get News
- **GET** `/api/news?country=us&pageSize=10`
- Fetches news headlines from NewsAPI
- Parameters:
  - `country`: Country code (default: us)
  - `pageSize`: Number of articles (default: 10)

### Get Messages
- **GET** `/api/messages`
- Returns stored messages (last 50)

### Store Message
- **POST** `/api/messages`
- Body: `{ "content": "message text", "id": "optional_id", "timestamp": "optional_timestamp", "sender": "optional_sender" }`

### Sync Data
- **POST** `/api/sync`
- Body: `{ "messages": [{ "content": "msg1" }, { "content": "msg2" }] }`
- Bulk sync messages

## Getting a NewsAPI Key

1. Visit https://newsapi.org/
2. Sign up for a free account
3. Get your API key from the dashboard
4. Add it to your `.env` file

## Notes

- The backend is optional - FreeNet works completely offline via Bluetooth
- The backend only provides online synchronization features
- In production, use a proper database instead of in-memory storage

