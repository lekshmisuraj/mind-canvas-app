#!/bin/bash
# secure_api.sh - Deploy secured API and create API key

set -e

echo "🔒 Securing MindCanvas API with API key authentication..."
echo "=================================================="

# Deploy the secured template
echo "📦 Deploying secured API..."
# Get OpenAI API key from existing Lambda
OPENAI_KEY=$(aws lambda get-function-configuration --function-name psych-eval-api --query 'Environment.Variables.OPENAI_API_KEY' --output text)

sam deploy --template-file template_secured_simple.yaml \
    --stack-name psych-eval-api-secured \
    --capabilities CAPABILITY_IAM \
    --parameter-overrides OpenAIApiKey="$OPENAI_KEY" \
    --resolve-s3 \
    --no-confirm-changeset

# Wait for deployment to complete
echo "⏳ Waiting for deployment to complete..."
sleep 10

# Get the API key ID from stack outputs
API_KEY_ID=$(aws cloudformation describe-stacks \
    --stack-name psych-eval-api-secured \
    --query "Stacks[0].Outputs[?OutputKey=='ApiKeyId'].OutputValue" \
    --output text)

echo "✅ API deployed with API Key ID: $API_KEY_ID"

# Get the actual API key value
echo "🔑 Retrieving API key value..."
API_KEY_VALUE=$(aws apigateway get-api-key \
    --api-key "$API_KEY_ID" \
    --include-value \
    --query 'value' \
    --output text)

# Get the new endpoint URL
ENDPOINT_URL=$(aws cloudformation describe-stacks \
    --stack-name psych-eval-api-secured \
    --query "Stacks[0].Outputs[?OutputKey=='ApiEndpoint'].OutputValue" \
    --output text)

echo ""
echo "✅ API SECURED SUCCESSFULLY!"
echo "=================================================="
echo "🔐 API Endpoint: $ENDPOINT_URL"
echo "🔑 API Key: $API_KEY_VALUE"
echo ""
echo "⚠️  IMPORTANT: Save this API key securely!"
echo "    Add it to your Android app's local.properties:"
echo "    api.key=$API_KEY_VALUE"
echo ""
echo "📱 To test the secured API:"
echo "curl -X POST $ENDPOINT_URL \\"
echo "  -H 'Content-Type: application/json' \\"
echo "  -H 'X-Api-Key: $API_KEY_VALUE' \\"
echo "  -d '{\"story\": \"Test story\"}'"
echo ""
echo "🚫 Without API key (should fail with 403):"
echo "curl -X POST $ENDPOINT_URL \\"
echo "  -H 'Content-Type: application/json' \\"
echo "  -d '{\"story\": \"Test story\"}'"