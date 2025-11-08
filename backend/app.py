from flask import Flask, jsonify, request
from flask_cors import CORS
import requests
import os
from datetime import datetime

app = Flask(__name__)
CORS(app)  # Enable CORS for Android app

# NewsAPI configuration
NEWS_API_KEY = os.getenv('NEWS_API_KEY', 'YOUR_NEWS_API_KEY_HERE')
NEWS_API_URL = 'https://newsapi.org/v2/top-headlines'

# In-memory storage for messages (in production, use a database)
messages_store = []


@app.route('/api/health', methods=['GET'])
def health_check():
    """Health check endpoint"""
    return jsonify({
        'status': 'healthy',
        'service': 'FreeNet Backend',
        'timestamp': datetime.utcnow().isoformat()
    }), 200


@app.route('/api/news', methods=['GET'])
def get_news():
    """Fetch news headlines from NewsAPI"""
    try:
        country = request.args.get('country', 'us')
        page_size = request.args.get('pageSize', '10')
        
        if NEWS_API_KEY == 'YOUR_NEWS_API_KEY_HERE':
            return jsonify({
                'error': 'NewsAPI key not configured',
                'message': 'Please set NEWS_API_KEY environment variable'
            }), 400
        
        params = {
            'country': country,
            'pageSize': page_size,
            'apiKey': NEWS_API_KEY
        }
        
        response = requests.get(NEWS_API_URL, params=params, timeout=10)
        response.raise_for_status()
        
        data = response.json()
        
        # Format articles for FreeNet
        articles = []
        for article in data.get('articles', [])[:5]:  # Limit to 5 articles
            articles.append({
                'title': article.get('title', ''),
                'description': article.get('description', ''),
                'url': article.get('url', ''),
                'source': article.get('source', {}).get('name', ''),
                'publishedAt': article.get('publishedAt', '')
            })
        
        return jsonify({
            'status': 'success',
            'articles': articles,
            'count': len(articles)
        }), 200
        
    except requests.exceptions.RequestException as e:
        return jsonify({
            'error': 'Failed to fetch news',
            'message': str(e)
        }), 500
    except Exception as e:
        return jsonify({
            'error': 'Internal server error',
            'message': str(e)
        }), 500


@app.route('/api/messages', methods=['GET'])
def get_messages():
    """Get stored messages"""
    return jsonify({
        'status': 'success',
        'messages': messages_store[-50:],  # Return last 50 messages
        'count': len(messages_store)
    }), 200


@app.route('/api/messages', methods=['POST'])
def store_message():
    """Store a message (for logging/sync purposes)"""
    try:
        data = request.get_json()
        
        if not data or 'content' not in data:
            return jsonify({
                'error': 'Invalid request',
                'message': 'Content is required'
            }), 400
        
        message = {
            'id': data.get('id', f'msg_{len(messages_store)}'),
            'content': data['content'],
            'timestamp': data.get('timestamp', datetime.utcnow().isoformat()),
            'sender': data.get('sender', 'unknown')
        }
        
        messages_store.append(message)
        
        # Keep only last 1000 messages
        if len(messages_store) > 1000:
            messages_store.pop(0)
        
        return jsonify({
            'status': 'success',
            'message': 'Message stored',
            'data': message
        }), 201
        
    except Exception as e:
        return jsonify({
            'error': 'Internal server error',
            'message': str(e)
        }), 500


@app.route('/api/sync', methods=['POST'])
def sync_data():
    """Sync endpoint for bulk data synchronization"""
    try:
        data = request.get_json()
        
        if not data or 'messages' not in data:
            return jsonify({
                'error': 'Invalid request',
                'message': 'Messages array is required'
            }), 400
        
        synced_count = 0
        for msg in data['messages']:
            if 'content' in msg:
                message = {
                    'id': msg.get('id', f'msg_{len(messages_store)}'),
                    'content': msg['content'],
                    'timestamp': msg.get('timestamp', datetime.utcnow().isoformat()),
                    'sender': msg.get('sender', 'unknown')
                }
                messages_store.append(message)
                synced_count += 1
        
        return jsonify({
            'status': 'success',
            'message': f'Synced {synced_count} messages',
            'synced_count': synced_count
        }), 200
        
    except Exception as e:
        return jsonify({
            'error': 'Internal server error',
            'message': str(e)
        }), 500


if __name__ == '__main__':
    port = int(os.getenv('PORT', 5000))
    debug = os.getenv('FLASK_ENV', 'development') == 'development'
    
    print(f"Starting FreeNet Backend on port {port}")
    print(f"Debug mode: {debug}")
    if NEWS_API_KEY != 'YOUR_NEWS_API_KEY_HERE':
        print("NewsAPI configured")
    else:
        print("Warning: NewsAPI key not configured")
    
    app.run(host='0.0.0.0', port=port, debug=debug)

