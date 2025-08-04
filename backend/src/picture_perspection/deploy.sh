#!/bin/bash
# deploy.sh - Deploy the psychology evaluation API to AWS

set -e

echo "🚀 Deploying Psychology Evaluation API to AWS"
echo "=============================================="

# Check if SAM CLI is installed
if ! command -v sam &> /dev/null; then
    echo "❌ AWS SAM CLI is not installed"
    echo "Install it from: https://docs.aws.amazon.com/serverless-application-model/latest/developerguide/install-sam-cli.html"
    exit 1
fi

# Check if AWS CLI is configured
if ! aws sts get-caller-identity &> /dev/null; then
    echo "❌ AWS CLI is not configured"
    echo "Run: aws configure"
    exit 1
fi

# Check if required files exist
if [ ! -f "lambda_function.zip" ]; then
    echo "❌ lambda_function.zip not found"
    echo "Run: python3 create_deployment_package.py"
    exit 1
fi

if [ ! -f "psychology_knowledge_layer.zip" ]; then
    echo "❌ psychology_knowledge_layer.zip not found"
    echo "Run: python3 create_deployment_package.py"
    exit 1
fi

# Prompt for OpenAI API Key
if [ -z "$OPENAI_API_KEY" ]; then
    echo "Enter your OpenAI API Key:"
    read -s OPENAI_API_KEY
    if [ -z "$OPENAI_API_KEY" ]; then
        echo "❌ OpenAI API Key is required"
        exit 1
    fi
fi

echo "✅ Prerequisites check passed"

# Build and deploy with SAM
echo ""
echo "📦 Building SAM application..."
sam build

echo ""
echo "🚀 Deploying to AWS..."
sam deploy \
    --guided \
    --parameter-overrides \
    OpenAIApiKey="$OPENAI_API_KEY"

echo ""
echo "✅ Deployment complete!"
echo ""
echo "📋 Get your API endpoint with:"
echo "aws cloudformation describe-stacks --stack-name psych-eval-api --query 'Stacks[0].Outputs'"

echo ""
echo "🧪 Test your API with:"
echo "curl -X POST https://your-api-gateway-url/Prod/evaluate \\"
echo "  -H 'Content-Type: application/json' \\"
echo "  -d '{\"story\": \"A boy stands with a broken window...\"}'"