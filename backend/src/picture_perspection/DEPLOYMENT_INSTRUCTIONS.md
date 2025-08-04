
# Lambda Deployment Instructions

## Package Information
- Function ZIP: lambda_function.zip (11.4 MB)
- Layer ZIP: psychology_knowledge_layer.zip (0.005 MB)
- Total size: 32.4 MB

## AWS Lambda Configuration
- Runtime: python3.10
- Handler: lambda_handler.lambda_handler
- Memory: 512 MB (minimum for AI workloads)
- Timeout: 30 seconds
- Environment Variables:
  - OPENAI_API_KEY: your_openai_api_key
  - KNOWLEDGE_PATH: /opt/psychology_knowledge.pkl

## Deployment Steps

### 1. Create Lambda Layer (for psychology knowledge)
```bash
aws lambda publish-layer-version \
    --layer-name psychology-knowledge \
    --zip-file fileb://psychology_knowledge_layer.zip \
    --compatible-runtimes python3.10
```

### 2. Create Lambda Function
```bash
aws lambda create-function \
    --function-name psych-eval-api \
    --runtime python3.10 \
    --role arn:aws:iam::YOUR_ACCOUNT:role/lambda-execution-role \
    --handler lambda_handler.lambda_handler \
    --zip-file fileb://lambda_function.zip \
    --timeout 30 \
    --memory-size 512 \
    --environment Variables='{OPENAI_API_KEY=your_key_here}'
```

### 3. Add Layer to Function
```bash
aws lambda update-function-configuration \
    --function-name psych-eval-api \
    --layers arn:aws:lambda:region:account:layer:psychology-knowledge:1
```

### 4. Create API Gateway
```bash
aws apigateway create-rest-api --name psych-eval-api
```

## Local Testing
```bash
python3 lambda_handler.py
```

## Package Contents
- lambda_handler.py (main handler)
- crew_agents_lambda.py (evaluation logic)
- psychology_knowledge.pkl (knowledge base)
- Python dependencies from requirements.txt
