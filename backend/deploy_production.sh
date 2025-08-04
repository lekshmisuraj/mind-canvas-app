#!/bin/bash
# deploy_production.sh - Deploy backend to AWS for production

set -e

echo "🚀 Deploying Picture Perception Backend to AWS Lambda"
echo "===================================================="

# Check prerequisites
echo "📋 Checking prerequisites..."

# Check if in correct directory
if [ ! -f "src/picture_perspection/lambda_handler.py" ]; then
    echo "❌ Please run this script from the picture_perspection root directory"
    exit 1
fi

# Check AWS CLI
if ! command -v aws &> /dev/null; then
    echo "❌ AWS CLI not found. Install with: pip install awscli"
    exit 1
fi

# Check AWS credentials
if ! aws sts get-caller-identity &> /dev/null; then
    echo "❌ AWS CLI not configured. Run: aws configure"
    exit 1
fi

# Check SAM CLI
if ! command -v sam &> /dev/null; then
    echo "❌ AWS SAM CLI not found."
    echo "Install from: https://docs.aws.amazon.com/serverless-application-model/latest/developerguide/install-sam-cli.html"
    exit 1
fi

# Check OpenAI API Key
if [ -z "$OPENAI_API_KEY" ]; then
    echo "Enter your OpenAI API Key:"
    read -s OPENAI_API_KEY
    if [ -z "$OPENAI_API_KEY" ]; then
        echo "❌ OpenAI API Key is required"
        exit 1
    fi
    export OPENAI_API_KEY
fi

echo "✅ Prerequisites check passed"

# Navigate to deployment directory
cd src/picture_perspection

# Create deployment packages if they don't exist
if [ ! -f "lambda_function.zip" ] || [ ! -f "psychology_knowledge_layer.zip" ]; then
    echo "📦 Creating deployment packages..."
    python3 create_deployment_package.py
fi

# Verify deployment files
if [ ! -f "lambda_function.zip" ]; then
    echo "❌ lambda_function.zip not found"
    exit 1
fi

if [ ! -f "psychology_knowledge_layer.zip" ]; then
    echo "❌ psychology_knowledge_layer.zip not found"  
    exit 1
fi

echo "✅ Deployment packages ready"

# Build SAM application
echo "📦 Building SAM application..."
sam build

# Deploy with guided setup
echo "🚀 Deploying to AWS..."
echo ""
echo "During deployment setup, use these recommended values:"
echo "  Stack Name: picture-perception-api"
echo "  AWS Region: us-east-1 (or your preferred region)"
echo "  Parameter OpenAIApiKey: [will be set automatically]"
echo "  Confirm changes before deploy: Y"
echo "  Allow SAM CLI IAM role creation: Y"
echo "  Save parameters to config file: Y"
echo ""

sam deploy \
    --guided \
    --parameter-overrides \
    OpenAIApiKey="$OPENAI_API_KEY"

# Get API endpoint
echo ""
echo "📋 Getting API endpoint..."
API_URL=$(aws cloudformation describe-stacks \
    --stack-name picture-perception-api \
    --query 'Stacks[0].Outputs[?OutputKey==`PsychEvalApi`].OutputValue' \
    --output text 2>/dev/null || echo "")

if [ -n "$API_URL" ]; then
    echo "✅ Deployment successful!"
    echo ""
    echo "🌐 Your API endpoint:"
    echo "$API_URL"
    echo ""
    echo "📝 Update your Android app with this URL:"
    echo "Edit: app/build.gradle.kts"
    echo "Change: buildConfigField(\"String\", \"API_BASE_URL\", \"$API_URL\")"
    echo ""
    echo "🧪 Test your API:"
    echo "curl -X POST $API_URL \\"
    echo "  -H 'Content-Type: application/json' \\"
    echo "  -d '{\"story\": \"A child plays alone in the playground\"}'"
    
    # Save endpoint to file for Android app
    echo "$API_URL" > ../../AndroidStudioProjects/CharacterApp/production_api_url.txt
    echo ""
    echo "💾 API URL saved to: AndroidStudioProjects/CharacterApp/production_api_url.txt"
else
    echo "⚠️  Deployment completed but couldn't retrieve API URL"
    echo "Run this command to get it manually:"
    echo "aws cloudformation describe-stacks --stack-name picture-perception-api --query 'Stacks[0].Outputs'"
fi

echo ""
echo "🎉 Backend deployment complete!"
echo ""
echo "📋 Next steps:"
echo "1. Test the API with the curl command above"
echo "2. Update Android app with the new API URL"
echo "3. Build and test Android release"
echo "4. Upload to Google Play Store"