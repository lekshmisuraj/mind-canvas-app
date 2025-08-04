#!/bin/bash
# prepare_release.sh - Prepare Android app for Play Store release

set -e

echo "🚀 Preparing MindCanvas App for Play Store Release"
echo "========================================================"

# Check if API URL is updated
echo "📋 Step 1: Checking production configuration..."
if grep -q "your-api-gateway-url" app/build.gradle.kts; then
    echo "❌ Please update the API_BASE_URL in app/build.gradle.kts with your actual AWS API Gateway URL"
    echo "   Example: https://abc123def4.execute-api.us-east-1.amazonaws.com/Prod/"
    exit 1
fi

# Check if signing is configured
echo "📋 Step 2: Checking signing configuration..."
if [ ! -f "upload-keystore.jks" ]; then
    echo "⚠️  Upload keystore not found. Generating now..."
    echo "Please enter the required information for your signing key:"
    
    keytool -genkey -v -keystore upload-keystore.jks \
        -keyalg RSA -keysize 2048 -validity 10000 \
        -alias upload
    
    echo "✅ Keystore created: upload-keystore.jks"
    echo "⚠️  IMPORTANT: Backup this file securely! You'll need it for all future app updates."
fi

# Update network security config for production
echo "📋 Step 3: Updating network security config for production..."
cat > app/src/main/res/xml/network_security_config.xml << 'EOF'
<?xml version="1.0" encoding="utf-8"?>
<network-security-config>
    <!-- Production configuration - HTTPS only -->
    <base-config cleartextTrafficPermitted="false">
        <trust-anchors>
            <certificates src="system" />
        </trust-anchors>
    </base-config>
</network-security-config>
EOF

# Clean and build release
echo "📋 Step 4: Building release..."
./gradlew clean
./gradlew bundleRelease

# Check if build succeeded
if [ -f "app/build/outputs/bundle/release/app-release.aab" ]; then
    echo "✅ App Bundle created successfully!"
    echo "📍 Location: app/build/outputs/bundle/release/app-release.aab"
else
    echo "❌ Failed to create App Bundle"
    exit 1
fi

# Build APK as backup
echo "📋 Step 5: Building APK (backup)..."
./gradlew assembleRelease

if [ -f "app/build/outputs/apk/release/app-release.apk" ]; then
    echo "✅ APK created successfully!"
    echo "📍 Location: app/build/outputs/apk/release/app-release.apk"
fi

echo ""
echo "🎉 Release preparation complete!"
echo ""
echo "📋 Next steps:"
echo "1. Test the release build: ./gradlew installRelease"
echo "2. Upload app-release.aab to Google Play Console"
echo "3. Complete store listing and publish"
echo ""
echo "📁 Files ready for upload:"
echo "   - app/build/outputs/bundle/release/app-release.aab (preferred)"
echo "   - app/build/outputs/apk/release/app-release.apk (backup)"
echo ""
echo "⚠️  Remember to:"
echo "   - Backup upload-keystore.jks securely"
echo "   - Update API URL with your actual AWS endpoint"
echo "   - Test all functionality before publishing"