#!/usr/bin/env python3
"""
Local development server for testing the psychology evaluation API with Android app
"""

from flask import Flask, request, jsonify
from flask_cors import CORS
import json
from lambda_handler import lambda_handler
from dotenv import load_dotenv
import os

# Load environment variables
load_dotenv(dotenv_path="/Users/lchandran/picture_perspection/.env")

app = Flask(__name__)
CORS(app)  # Enable CORS for Android app

@app.route('/evaluate', methods=['POST', 'OPTIONS'])
def evaluate():
    """Handle evaluation requests"""
    if request.method == 'OPTIONS':
        # Handle preflight
        return '', 200
    
    # Create Lambda-style event
    event = {
        'httpMethod': 'POST',
        'body': json.dumps(request.get_json())
    }
    
    # Mock Lambda context
    class MockContext:
        request_id = f'local-dev-{os.urandom(8).hex()}'
    
    # Call Lambda handler
    response = lambda_handler(event, MockContext())
    
    # Return response
    return jsonify(json.loads(response['body'])), response['statusCode']

@app.route('/health', methods=['GET'])
def health():
    """Health check endpoint"""
    return jsonify({'status': 'healthy', 'service': 'psych-eval-api'})

@app.route('/', methods=['GET'])
def index():
    """Root endpoint"""
    return jsonify({
        'service': 'Psychology Evaluation API',
        'version': '1.0.0',
        'endpoints': {
            '/evaluate': 'POST - Evaluate a story',
            '/health': 'GET - Health check'
        }
    })

if __name__ == '__main__':
    print("🚀 Starting Psychology Evaluation API on http://localhost:5000")
    print("📝 Test with: curl -X POST http://localhost:5000/evaluate -H 'Content-Type: application/json' -d '{\"story\": \"Test story\"}'")
    app.run(host='0.0.0.0', port=5000, debug=True)