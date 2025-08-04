# Android App + Python Backend Integration Guide

## Overview
This guide explains how to connect the Picture Perception Android app with the Python backend API that uses CrewAI and LangGraph for psychological evaluation.

## Architecture

```
┌─────────────────┐     HTTP/REST      ┌──────────────────┐
│  Android App    │ ◄─────────────────► │  Python Backend  │
│  (Kotlin/MVVM)  │                     │  (CrewAI/Lambda) │
└─────────────────┘                     └──────────────────┘
        │                                        │
        ▼                                        ▼
┌─────────────────┐                     ┌──────────────────┐
│  Local Storage  │                     │  OpenAI API      │
│  (Room DB)      │                     │  (GPT-3.5)       │
└─────────────────┘                     └──────────────────┘
```

## Quick Start

### 1. Start the Python Backend

```bash
# In Terminal 1
cd /Users/lchandran/picture_perspection
./start_local_server.sh

# You should see:
# 🚀 Starting Psychology Evaluation API on http://localhost:5000
```

### 2. Run the Android App

```bash
# In Terminal 2
cd /Users/lchandran/AndroidStudioProjects/CharacterApp
./gradlew installDebug

# Or open in Android Studio and click Run
```

### 3. Test the Connection

```bash
# In Terminal 3
cd /Users/lchandran/AndroidStudioProjects/CharacterApp
./test_api_connection.sh
```

## API Integration Details

### Android Configuration

The app is configured to connect to the local Python server:
- **Debug Build**: `http://10.0.2.2:5000/` (Android emulator localhost)
- **Release Build**: Update in `app/build.gradle.kts` with your production URL

### API Endpoints

#### POST /evaluate
Analyzes a user's story and returns psychological evaluation.

**Request:**
```json
{
  "story": "User's story about the picture",
  "user_id": "user_123",
  "picture_id": "pic_001"
}
```

**Response:**
```json
{
  "success": true,
  "evaluation": {
    "emotional_tone": "fear",
    "emotional_intensity": 0.8,
    "personality_indicators": {
      "openness": "low",
      "conscientiousness": "moderate",
      "extraversion": "low",
      "agreeableness": "moderate",
      "neuroticism": "high"
    },
    "cognitive_patterns": ["catastrophizing", "hypervigilance"],
    "key_themes": ["fear", "anxiety", "vulnerability"],
    "brief_analysis": "The story reveals...",
    "confidence_score": 0.85,
    "red_flags": ["high neuroticism"],
    "metadata": {
      "model": "gpt-3.5-turbo",
      "knowledge_version": "default"
    }
  },
  "metadata": {
    "user_id": "user_123",
    "picture_id": "pic_001",
    "evaluation_time_seconds": 2.51,
    "lambda_request_id": "local-dev-123"
  }
}
```

## Usage Flow

1. **User selects a picture** in the Android app
2. **User records/types their story** about the picture
3. **App sends story to Python backend** via REST API
4. **Backend analyzes story** using CrewAI agents:
   - Psychological Analyst Agent
   - Personality Assessor Agent
   - Report Writer Agent
5. **Backend returns evaluation** with psychological insights
6. **App displays results** in a user-friendly format
7. **Results are cached locally** for offline viewing

## Troubleshooting

### Connection Refused
- Ensure Python server is running: `ps aux | grep local_dev_server.py`
- Check firewall settings
- For real device: Use computer's IP instead of 10.0.2.2

### API Errors
- Check Python server logs in Terminal 1
- Verify OpenAI API key is set in `.env` file
- Check network permissions in AndroidManifest.xml

### Slow Response
- First request may be slow (loading AI models)
- Subsequent requests should be faster (cached)
- Consider increasing Lambda timeout for production

## Production Deployment

### Backend Deployment (AWS Lambda)
```bash
cd /Users/lchandran/picture_perspection/src/picture_perspection
./deploy.sh
```

### Update Android App
1. Get the API Gateway URL from AWS Console
2. Update `app/build.gradle.kts`:
```kotlin
buildConfigField("String", "API_BASE_URL", "\"https://your-api-gateway-url/Prod/\"")
```
3. Build release APK

## Development Tips

### Testing Different Stories
The backend analyzes various psychological aspects:
- **Emotional stories**: Trigger emotion analysis
- **Action stories**: Reveal personality traits
- **Symbolic stories**: Show cognitive patterns

### Mock Data
If backend is unavailable, the app queues stories locally and shows cached results.

### Logging
- Android logs: `adb logcat | grep PicturePerception`
- Python logs: Check terminal running the server

## Next Steps

1. **Add Authentication**: Implement user authentication
2. **Enhance Analysis**: Train custom models for better accuracy
3. **Add Features**: 
   - Voice transcription
   - Multi-language support
   - Report export
4. **Optimize**: 
   - Implement caching
   - Reduce API calls
   - Compress images

## Resources

- [Android App README](/Users/lchandran/AndroidStudioProjects/CharacterApp/README.md)
- [Python Backend README](/Users/lchandran/picture_perspection/README.md)
- [API Documentation](/Users/lchandran/picture_perspection/API_DOCUMENTATION.md)
- [Deployment Guide](/Users/lchandran/picture_perspection/src/picture_perspection/DEPLOYMENT_INSTRUCTIONS.md)