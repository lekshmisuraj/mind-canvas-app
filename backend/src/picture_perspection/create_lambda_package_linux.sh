#!/bin/bash
# create_lambda_package_linux.sh
# Creates a Lambda deployment package with Linux-compatible dependencies

set -e

echo "🚀 Creating Lambda Deployment Package (Linux-compatible)"
echo "========================================================"

# Clean up previous builds
rm -rf lambda_package lambda_function.zip

# Create package directory
mkdir -p lambda_package

# Use Docker to install Linux-compatible dependencies
echo "📦 Installing Linux-compatible dependencies using Docker..."

# Create a temporary requirements file with minimal dependencies
cat > requirements-lambda-minimal.txt << EOF
langchain-openai==0.2.14
openai==1.75.0
EOF

# Use Docker to install dependencies for Lambda runtime
docker run --rm \
  -v "$PWD":/var/task \
  -w /var/task \
  public.ecr.aws/lambda/python:3.10 \
  pip install -r requirements-lambda-minimal.txt -t lambda_package/ --no-cache-dir

# Copy Lambda function files
echo "📄 Copying Lambda function files..."
cp lambda_handler.py lambda_package/
cp crew_agents_lambda.py lambda_package/

# Copy psychology knowledge
if [ -f "psychology_knowledge.pkl" ]; then
    cp psychology_knowledge.pkl lambda_package/
    echo "✅ Copied psychology_knowledge.pkl"
fi

# Create deployment package
echo "📦 Creating ZIP file..."
cd lambda_package
zip -r ../lambda_function.zip . -x "*.pyc" "__pycache__/*" "*.dist-info/*" > /dev/null
cd ..

# Check package size
SIZE=$(du -h lambda_function.zip | cut -f1)
echo "✅ Created lambda_function.zip ($SIZE)"

# Create layer for psychology knowledge separately
if [ -f "psychology_knowledge.pkl" ]; then
    rm -f psychology_knowledge_layer.zip
    zip psychology_knowledge_layer.zip psychology_knowledge.pkl
    echo "✅ Created psychology_knowledge_layer.zip"
fi

echo ""
echo "🎉 Package created successfully!"
echo ""
echo "Next steps:"
echo "1. Upload the new package to Lambda:"
echo "   aws lambda update-function-code --function-name YOUR_FUNCTION_NAME --zip-file fileb://lambda_function.zip"
echo ""
echo "2. Or redeploy with SAM:"
echo "   sam deploy"

# Cleanup
rm -rf lambda_package requirements-lambda-minimal.txt