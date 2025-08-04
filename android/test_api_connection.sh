#!/bin/bash

echo "Testing API connection from Android emulator perspective..."
echo ""

# Test the API endpoint
echo "📱 Testing API at http://10.0.2.2:5000/evaluate"
curl -X POST http://10.0.2.2:5000/evaluate \
  -H "Content-Type: application/json" \
  -d '{
    "story": "A young child stands alone in a playground, watching other children play together. The child holds a toy but seems hesitant to join.",
    "user_id": "test_android_user",
    "picture_id": "playground_001"
  }'

echo ""
echo ""
echo "✅ If you see a JSON response with evaluation data, the connection is working!"
echo "❌ If you see an error, make sure the Python server is running with:"
echo "   /Users/lchandran/picture_perspection/start_local_server.sh"