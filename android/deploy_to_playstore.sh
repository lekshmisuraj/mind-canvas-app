#!/bin/bash
# deploy_to_playstore.sh - Complete deployment workflow

set -e

echo "🚀 MindCanvas - Complete Play Store Deployment"
echo "====================================================="

# Step 1: Deploy Backend
echo ""
echo "📋 Step 1: Deploy Python Backend to AWS"
echo "---------------------------------------"
echo "This will deploy your CrewAI/LangGraph backend to AWS Lambda"
read -p "Deploy backend? (y/n): " deploy_backend

if [[ $deploy_backend =~ ^[Yy]$ ]]; then
    cd /Users/lchandran/picture_perspection
    ./deploy_production.sh
    cd /Users/lchandran/AndroidStudioProjects/CharacterApp
    
    # Check if API URL was saved
    if [ -f "production_api_url.txt" ]; then
        API_URL=$(cat production_api_url.txt)
        echo "✅ Backend deployed successfully"
        echo "🌐 API URL: $API_URL"
        
        # Update Android app configuration
        echo "📱 Updating Android app configuration..."
        sed -i.bak "s|https://your-api-gateway-url.execute-api.us-east-1.amazonaws.com/Prod/|$API_URL|g" app/build.gradle.kts
        echo "✅ Android app updated with production API URL"
    else
        echo "⚠️  Backend deployment completed but API URL not found"
        echo "Please manually update app/build.gradle.kts with your API Gateway URL"
        read -p "Press Enter to continue..."
    fi
else
    echo "⏭️  Skipping backend deployment"
fi

# Step 2: Prepare Android Release
echo ""
echo "📋 Step 2: Prepare Android App for Release"
echo "------------------------------------------"
read -p "Prepare Android release? (y/n): " prepare_android

if [[ $prepare_android =~ ^[Yy]$ ]]; then
    ./prepare_release.sh
    
    if [ -f "app/build/outputs/bundle/release/app-release.aab" ]; then
        echo "✅ Android app bundle ready for Play Store"
    else
        echo "❌ Failed to create Android app bundle"
        exit 1
    fi
else
    echo "⏭️  Skipping Android app preparation"
fi

# Step 3: Deployment Summary
echo ""
echo "🎉 Deployment Summary"
echo "===================="

echo ""
echo "📦 Backend Status:"
if [ -f "production_api_url.txt" ]; then
    echo "   ✅ Deployed to AWS Lambda"
    echo "   🌐 URL: $(cat production_api_url.txt)"
else
    echo "   ⏭️  Skipped or manual configuration needed"
fi

echo ""
echo "📱 Android App Status:"
if [ -f "app/build/outputs/bundle/release/app-release.aab" ]; then
    echo "   ✅ Release bundle ready"
    echo "   📍 Location: app/build/outputs/bundle/release/app-release.aab"
    echo "   📏 Size: $(du -h app/build/outputs/bundle/release/app-release.aab | cut -f1)"
else
    echo "   ⏭️  Not prepared"
fi

echo ""
echo "📋 Next Steps for Google Play Store:"
echo "1. 🌐 Go to Google Play Console: https://play.google.com/console"
echo "2. 📱 Create new app or select existing app"
echo "3. 📄 Complete store listing (description, screenshots, etc.)"
echo "4. 📦 Upload app-release.aab in 'Release' section"
echo "5. 🔍 Complete content rating questionnaire"
echo "6. 💳 Set up pricing (free or paid)"
echo "7. 🚀 Submit for review"

echo ""
echo "⚠️  Important Notes:"
echo "• 🔑 Backup your upload-keystore.jks file securely"
echo "• 🧪 Test the app thoroughly before publishing"
echo "• 📊 Set up Firebase Analytics for user insights"
echo "• 💰 Review AWS costs (Lambda + API Gateway usage)"
echo "• 🔄 Plan for app updates and backend maintenance"

echo ""
echo "📞 Support Resources:"
echo "• Play Console Help: https://support.google.com/googleplay/android-developer"
echo "• AWS Lambda Pricing: https://aws.amazon.com/lambda/pricing/"
echo "• Deployment Guide: ./PLAYSTORE_DEPLOYMENT_GUIDE.md"

echo ""
echo "✨ Good luck with your app launch!"