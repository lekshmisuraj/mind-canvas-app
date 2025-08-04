# create_deployment_package.py
# Create a Lambda deployment package with all dependencies

import os
import sys
import shutil
import subprocess
import zipfile
import tempfile
from pathlib import Path

def create_lambda_package():
    """Create a deployment package for AWS Lambda"""
    
    print("Creating Lambda Deployment Package...")
    print("=" * 50)
    
    # Create deployment directory
    deploy_dir = "lambda_deployment"
    if os.path.exists(deploy_dir):
        shutil.rmtree(deploy_dir)
    os.makedirs(deploy_dir)
    
    print(f"Created deployment directory: {deploy_dir}")
    
    # Step 1: Install dependencies to deployment directory
    print("\n1. Installing Python dependencies...")
    install_cmd = [
        sys.executable, '-m', 'pip', 'install',
        '-r', 'requirements.txt',
        '--target', deploy_dir,
        '--no-cache-dir',
        '--upgrade'
    ]
    
    result = subprocess.run(install_cmd, capture_output=True, text=True)
    if result.returncode != 0:
        print(f"❌ Error installing dependencies: {result.stderr}")
        return False
    
    print("✅ Dependencies installed successfully")
    
    # Step 2: Copy Lambda function files
    print("\n2. Copying Lambda function files...")
    
    # Files to include in Lambda package
    lambda_files = [
        'lambda_handler.py',
        'crew_agents_lambda.py',
        'psychology_knowledge.pkl'
    ]
    
    for file in lambda_files:
        if os.path.exists(file):
            shutil.copy2(file, deploy_dir)
            print(f"   Copied: {file}")
        else:
            print(f"   ⚠️  Missing: {file}")
    
    # Step 3: Calculate package size
    print("\n3. Calculating package size...")
    total_size = 0
    for dirpath, dirnames, filenames in os.walk(deploy_dir):
        for filename in filenames:
            filepath = os.path.join(dirpath, filename)
            total_size += os.path.getsize(filepath)
    
    size_mb = total_size / (1024 * 1024)
    print(f"   Total package size: {size_mb:.1f} MB")
    
    # Check Lambda limits
    if size_mb > 250:
        print("   ⚠️  Warning: Package exceeds 250MB direct upload limit")
        print("   Use S3 upload for packages > 50MB")
    elif size_mb > 50:
        print("   ⚠️  Package > 50MB, use S3 for upload")
    else:
        print("   ✅ Package size is within direct upload limits")
    
    # Step 4: Create ZIP file
    print("\n4. Creating deployment ZIP...")
    zip_name = "lambda_function.zip"
    
    if os.path.exists(zip_name):
        os.remove(zip_name)
    
    with zipfile.ZipFile(zip_name, 'w', zipfile.ZIP_DEFLATED) as zipf:
        for root, dirs, files in os.walk(deploy_dir):
            for file in files:
                file_path = os.path.join(root, file)
                arcname = os.path.relpath(file_path, deploy_dir)
                zipf.write(file_path, arcname)
    
    zip_size_mb = os.path.getsize(zip_name) / (1024 * 1024)
    print(f"✅ Created {zip_name} ({zip_size_mb:.1f} MB)")
    
    # Step 5: Create layer package for psychology knowledge
    print("\n5. Creating Lambda Layer for psychology knowledge...")
    layer_dir = "layer"
    if os.path.exists(layer_dir):
        shutil.rmtree(layer_dir)
    os.makedirs(layer_dir)
    
    # Copy knowledge file to layer
    if os.path.exists('psychology_knowledge.pkl'):
        shutil.copy2('psychology_knowledge.pkl', layer_dir)
        
        # Create layer ZIP
        layer_zip = "psychology_knowledge_layer.zip"
        if os.path.exists(layer_zip):
            os.remove(layer_zip)
        
        with zipfile.ZipFile(layer_zip, 'w', zipfile.ZIP_DEFLATED) as zipf:
            zipf.write(os.path.join(layer_dir, 'psychology_knowledge.pkl'), 'psychology_knowledge.pkl')
        
        layer_size_mb = os.path.getsize(layer_zip) / (1024 * 1024)
        print(f"✅ Created {layer_zip} ({layer_size_mb:.3f} MB)")
    
    # Step 6: Create deployment instructions
    print("\n6. Creating deployment instructions...")
    
    instructions = f"""
# Lambda Deployment Instructions

## Package Information
- Function ZIP: {zip_name} ({zip_size_mb:.1f} MB)
- Layer ZIP: psychology_knowledge_layer.zip ({layer_size_mb:.3f} MB)
- Total size: {size_mb:.1f} MB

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
aws lambda publish-layer-version \\
    --layer-name psychology-knowledge \\
    --zip-file fileb://psychology_knowledge_layer.zip \\
    --compatible-runtimes python3.10
```

### 2. Create Lambda Function
```bash
aws lambda create-function \\
    --function-name psych-eval-api \\
    --runtime python3.10 \\
    --role arn:aws:iam::YOUR_ACCOUNT:role/lambda-execution-role \\
    --handler lambda_handler.lambda_handler \\
    --zip-file fileb://{zip_name} \\
    --timeout 30 \\
    --memory-size 512 \\
    --environment Variables='{{OPENAI_API_KEY=your_key_here}}'
```

### 3. Add Layer to Function
```bash
aws lambda update-function-configuration \\
    --function-name psych-eval-api \\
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
"""
    
    with open('DEPLOYMENT_INSTRUCTIONS.md', 'w') as f:
        f.write(instructions)
    
    print("✅ Created DEPLOYMENT_INSTRUCTIONS.md")
    
    # Cleanup
    shutil.rmtree(deploy_dir)
    shutil.rmtree(layer_dir)
    
    print("\n" + "=" * 50)
    print("Deployment package created successfully!")
    print(f"\nFiles created:")
    print(f"- {zip_name} (Lambda function)")
    print(f"- psychology_knowledge_layer.zip (Lambda layer)")
    print(f"- DEPLOYMENT_INSTRUCTIONS.md (setup guide)")
    
    return True

if __name__ == "__main__":
    create_lambda_package()