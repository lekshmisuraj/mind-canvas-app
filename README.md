# MindCanvas - Picture Perception Psychology App

A full-stack application that analyzes users' stories about pictures to provide psychological personality evaluations using AI.

> **Status**: Production-ready with live API deployment

## 📱 Project Structure

```
mind-canvas-app/
├── backend/                 # AWS Lambda + API Gateway
│   ├── src/                # Python source code
│   ├── requirements.txt    # Python dependencies
│   └── template.yaml       # AWS SAM template
├── android/                # Android mobile app
│   ├── app/               # Main application module
│   ├── gradle/            # Gradle wrapper
│   └── build.gradle       # Build configuration
├── docs/                  # Documentation
└── pictures/              # TAT test images
```

## 🎯 Overview

Users record stories about carefully selected pictures, and the app provides psychological analysis based on established frameworks like TAT (Thematic Apperception Test). The system analyzes personality traits, cognitive patterns, and emotional indicators.

## 🏗️ Architecture

```
┌─────────────┐    ┌──────────────┐    ┌─────────────┐
│   Android   │    │     AWS      │    │   OpenAI    │
│     App     │◄──►│   Lambda     │◄──►│  GPT-3.5    │
│  (Kotlin)   │    │ (Python 3.10)│    │   Turbo     │
└─────────────┘    └──────────────┘    └─────────────┘
```

- **Frontend**: Android app (Kotlin, XML Layouts, MVVM)
- **Backend**: AWS Lambda + API Gateway (Serverless)
- **AI**: OpenAI GPT-3.5-turbo for psychological evaluation
- **Infrastructure**: AWS SAM (Serverless Application Model)
- **Database**: Room (local) + No persistent storage (privacy-focused)

## Features

- Voice/text story recording
- Real-time psychological evaluation
- Personality trait analysis (Big Five)
- Emotional tone detection
- Cognitive pattern identification
- Zero data storage (privacy-focused)
- API key authentication (secure access)

## API Endpoint

```
POST https://[api-gateway-url]/evaluate
```

### Request Format
```json
{
  "story": "User's story about the picture",
  "user_id": "optional_user_id",
  "picture_id": "optional_picture_id"
}
```

### Response Format
```json
{
  "success": true,
  "evaluation": {
    "emotional_tone": "contemplative",
    "emotional_intensity": 0.7,
    "personality_indicators": {
      "openness": "high",
      "conscientiousness": "moderate",
      "extraversion": "low",
      "agreeableness": "moderate", 
      "neuroticism": "low"
    },
    "key_themes": ["solitude", "reflection"],
    "brief_analysis": "Analysis text here"
  }
}
```

## 🚀 Quick Start

### Prerequisites
- **Backend**: AWS CLI, AWS SAM CLI, Python 3.10+, OpenAI API key
- **Android**: Android Studio, JDK 11+, Android SDK 24+

### Backend Setup

```bash
# Clone and setup backend
git clone https://github.com/yourusername/mind-canvas-app.git
cd mind-canvas-app/backend

# Install dependencies
pip install -r src/picture_perspection/requirements.txt

# Deploy secured API to AWS
cd src/picture_perspection
./secure_api.sh
```

### Android Setup

```bash
# Open Android project
cd ../../android
# Open in Android Studio

# Configure API endpoint in local.properties:
echo "api.base.url=\"https://your-api-gateway-url/\"" >> local.properties
echo "api.key=\"your-api-key-from-deployment\"" >> local.properties
```

### Development Workflow

1. **Backend Changes**: Edit in `backend/src/`, deploy with `sam deploy`
2. **Android Changes**: Edit in Android Studio, test on device/emulator
3. **Full Testing**: Use `backend/src/picture_perspection/test_api.py`

## 💰 Cost Analysis

- **AWS Lambda**: ~$0.20 per 1000 requests
- **API Gateway**: ~$3.50 per 1000 requests  
- **OpenAI API**: ~$2.00 per 1000 evaluations
- **Total**: ~$5.70 per 1000 evaluations (AWS Free Tier eligible)

## 📊 Testing

```bash
# Test backend API
cd backend/src/picture_perspection
python3 test_api.py

# Test Android app
# Run from Android Studio on device/emulator
```

## 📁 Key Files

- **Backend API**: `backend/src/picture_perspection/lambda_handler_openai.py`
- **Security Deployment**: `backend/src/picture_perspection/secure_api.sh`
- **Android App**: `android/app/src/main/java/com/pictureperception/app/`
- **Documentation**: `ANDROID_IMPLEMENTATION_GUIDE.md`, `PRODUCTION_GUIDE.md`
- **Secured Template**: `backend/src/picture_perspection/template_secured_simple.yaml`

## 📄 License

MIT