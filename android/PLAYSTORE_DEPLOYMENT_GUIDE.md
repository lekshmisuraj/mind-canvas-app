# Play Store Deployment Guide

## Overview
This guide covers deploying both the Python backend and Android app for production release on Google Play Store.

## Prerequisites

### For Backend Deployment
- AWS Account
- AWS CLI configured (`aws configure`)
- AWS SAM CLI installed
- OpenAI API Key
- Docker (for building Lambda layers)

### For Android App
- Google Play Console Account ($25 registration fee)
- Signing key for the app
- App Bundle/APK ready for upload

---

## Part 1: Deploy Python Backend to AWS

### Step 1: Prepare AWS Environment

```bash
# Install AWS CLI (if not installed)
pip install awscli

# Configure AWS credentials
aws configure
# Enter: Access Key ID, Secret Access Key, Region (e.g., us-east-1), Output format (json)

# Install AWS SAM CLI
# macOS:
brew tap aws/tap
brew install aws-sam-cli

# Or download from: https://docs.aws.amazon.com/serverless-application-model/latest/developerguide/install-sam-cli.html
```

### Step 2: Create Deployment Package

```bash
cd /Users/lchandran/picture_perspection/src/picture_perspection

# Create the deployment packages
python3 create_deployment_package.py

# Verify files are created
ls -la lambda_function.zip psychology_knowledge_layer.zip
```

### Step 3: Deploy to AWS

```bash
# Set your OpenAI API key
export OPENAI_API_KEY="your_openai_api_key_here"

# Deploy using the deployment script
./deploy.sh

# Follow the guided deployment prompts:
# - Stack name: psych-eval-api
# - AWS Region: us-east-1 (or your preferred region)
# - Confirm changes before deploy: Y
# - Allow SAM CLI IAM role creation: Y
# - Save parameters to samconfig.toml: Y
```

### Step 4: Get API Endpoint

After deployment, get your API Gateway URL:

```bash
# Get the API endpoint
aws cloudformation describe-stacks \
  --stack-name psych-eval-api \
  --query 'Stacks[0].Outputs[?OutputKey==`PsychEvalApi`].OutputValue' \
  --output text

# Example output: https://abc123def4.execute-api.us-east-1.amazonaws.com/Prod/evaluate
```

### Step 5: Test Production API

```bash
# Test the deployed API
curl -X POST https://your-api-gateway-url/Prod/evaluate \
  -H "Content-Type: application/json" \
  -d '{
    "story": "A child sits alone in a playground, watching other children play together.",
    "user_id": "test_user",
    "picture_id": "playground_001"
  }'
```

---

## Part 2: Prepare Android App for Play Store

### Step 1: Update API Configuration

Update the Android app to use the production API:

```kotlin
// In app/build.gradle.kts
release {
    buildConfigField("String", "API_BASE_URL", "\"https://your-api-gateway-url/Prod/\"")
}
```

### Step 2: Generate Signing Key

```bash
cd /Users/lchandran/AndroidStudioProjects/CharacterApp

# Generate upload key
keytool -genkey -v -keystore upload-keystore.jks \
  -keyalg RSA -keysize 2048 -validity 10000 \
  -alias upload

# Follow prompts to enter:
# - Keystore password
# - Key password
# - Your name and organization details
```

### Step 3: Configure Signing in Gradle

```kotlin
// In app/build.gradle.kts
android {
    signingConfigs {
        create("release") {
            keyAlias = "upload"
            keyPassword = "your_key_password"
            storeFile = file("../upload-keystore.jks")
            storePassword = "your_keystore_password"
        }
    }
    
    buildTypes {
        release {
            signingConfig = signingConfigs.getByName("release")
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }
}
```

### Step 4: Update Network Security Config

Remove development domains from network security config:

```xml
<!-- app/src/main/res/xml/network_security_config.xml -->
<?xml version="1.0" encoding="utf-8"?>
<network-security-config>
    <!-- Production configuration - HTTPS only -->
    <base-config cleartextTrafficPermitted="false">
        <trust-anchors>
            <certificates src="system" />
        </trust-anchors>
    </base-config>
</network-security-config>
```

### Step 5: Build Release APK/Bundle

```bash
# Clean and build release
./gradlew clean

# Build App Bundle (recommended for Play Store)
./gradlew bundleRelease

# Or build APK
./gradlew assembleRelease

# Output files will be in:
# app/build/outputs/bundle/release/app-release.aab
# app/build/outputs/apk/release/app-release.apk
```

### Step 6: Test Release Build

```bash
# Install release build on device
./gradlew installRelease

# Test all functionality:
# - Story submission
# - Results display
# - Offline functionality
# - Voice recording
```

---

## Part 3: Google Play Console Setup

### Step 1: Create Google Play Console Account

1. Go to [Google Play Console](https://play.google.com/console)
2. Pay $25 registration fee
3. Complete account setup

### Step 2: Create New App

1. Click "Create app"
2. Fill in app details:
   - **App name**: "Picture Perception"
   - **Default language**: English (US)
   - **App category**: Medical or Education
   - **Is your app free?**: Yes/No (based on your model)

### Step 3: Complete App Information

#### Store Listing
- **App name**: Picture Perception
- **Short description**: AI-powered psychological assessment through picture storytelling
- **Full description**: 
```
Picture Perception uses advanced AI to analyze stories you create about pictures, providing psychological insights and personality assessments. Perfect for self-reflection, therapy support, and understanding your mental patterns.

Features:
• AI-powered story analysis
• Personality trait assessment
• Emotional tone detection
• Voice recording support
• Offline story saving
• Detailed psychological reports

Discover insights about your personality, emotions, and cognitive patterns through the power of storytelling and artificial intelligence.
```

#### Graphics Assets
Required images:
- **App icon**: 512x512 px
- **Feature graphic**: 1024x500 px
- **Phone screenshots**: At least 2, up to 8 (1080x1920 px)
- **Tablet screenshots**: Optional but recommended

#### Categorization
- **Category**: Medical or Education
- **Tags**: psychology, AI, assessment, mental health, storytelling

### Step 4: Content Rating

Complete the content rating questionnaire:
- Target age group
- Content themes
- User interaction features

### Step 5: Upload App Bundle

1. Go to "Release" → "Production"
2. Click "Create new release"
3. Upload your `app-release.aab` file
4. Add release notes
5. Review and rollout

---

## Part 4: Post-Deployment Setup

### Backend Monitoring

```bash
# Monitor Lambda logs
aws logs tail /aws/lambda/psych-eval-api --follow

# Monitor API Gateway
aws logs tail API-Gateway-Execution-Logs --follow
```

### App Analytics Setup

Add Firebase Analytics to track app usage:

```kotlin
// In app/build.gradle.kts
implementation("com.google.firebase:firebase-analytics-ktx:21.5.0")

// In google-services.json (download from Firebase Console)
```

### Crash Reporting

Add Firebase Crashlytics:

```kotlin
implementation("com.google.firebase:firebase-crashlytics-ktx:18.6.1")
```

---

## Cost Estimation

### AWS Costs (Monthly)
- **Lambda**: ~$5-20 (based on usage)
- **API Gateway**: ~$3.50 per million requests
- **CloudWatch**: ~$1-5 for logs
- **Total**: ~$10-30/month for moderate usage

### Google Play Store
- **Registration**: $25 (one-time)
- **Commission**: 30% of paid app revenue or in-app purchases

---

## Production Checklist

### Backend ✅
- [ ] AWS account configured
- [ ] OpenAI API key secured
- [ ] Lambda function deployed
- [ ] API Gateway configured with CORS
- [ ] CloudWatch logging enabled
- [ ] API endpoint tested

### Android App ✅
- [ ] Production API URL configured
- [ ] Signing key generated and configured
- [ ] Network security config updated
- [ ] Release build tested
- [ ] App bundle created
- [ ] All features tested in release mode

### Play Store ✅
- [ ] Google Play Console account created
- [ ] App information completed
- [ ] Graphics assets uploaded  
- [ ] Content rating completed
- [ ] App bundle uploaded
- [ ] Release reviewed and published

---

## Support & Maintenance

### Monitoring
- Set up CloudWatch alarms for Lambda errors
- Monitor API usage and costs
- Track app crash reports in Play Console

### Updates
- Backend: Deploy updates via `./deploy.sh`
- Android: Create new releases in Play Console

### Security
- Rotate OpenAI API keys regularly
- Monitor for unusual API usage
- Keep dependencies updated

This guide will help you successfully deploy your Picture Perception app to production and the Google Play Store!