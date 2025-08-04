# test_api_simple.py
# Simple API test using built-in libraries only

import json
import urllib.request
import urllib.error
import time
import subprocess

def test_deployed_api(api_url: str):
    """Test the deployed API using urllib (no external dependencies)"""
    print(f"\n🌐 Testing Deployed API")
    print(f"📍 URL: {api_url}")
    print("-" * 40)
    
    # Test story
    test_data = {
        "story": "A young woman sits alone at a cafe table, staring at her phone. Her coffee has gone cold. She seems to be waiting for a message that never comes.",
        "user_id": "test_user_001",
        "picture_id": "test_pic_001"
    }
    
    try:
        # Prepare request
        data = json.dumps(test_data).encode('utf-8')
        headers = {'Content-Type': 'application/json'}
        
        request = urllib.request.Request(
            api_url,
            data=data,
            headers=headers,
            method='POST'
        )
        
        # Make request
        print("\n📤 Sending request...")
        start_time = time.time()
        
        with urllib.request.urlopen(request, timeout=30) as response:
            end_time = time.time()
            result = json.loads(response.read().decode('utf-8'))
            
        print(f"✅ Status Code: {response.status}")
        print(f"✅ Response Time: {end_time - start_time:.2f}s")
        
        if result.get('success'):
            evaluation = result['evaluation']
            print(f"\n📊 Evaluation Results:")
            print(f"   Emotional Tone: {evaluation.get('emotional_tone')}")
            print(f"   Emotional Intensity: {evaluation.get('emotional_intensity')}")
            print(f"   Key Themes: {evaluation.get('key_themes')}")
            print(f"   Confidence Score: {evaluation.get('confidence_score')}")
            print(f"\n💭 Brief Analysis:")
            print(f"   {evaluation.get('brief_analysis')}")
            
            # Pretty print personality indicators
            if 'personality_indicators' in evaluation:
                print(f"\n🧠 Personality Profile:")
                for trait, level in evaluation['personality_indicators'].items():
                    print(f"   {trait.capitalize()}: {level}")
        else:
            print(f"❌ API Error: {result.get('error')}")
            
    except urllib.error.HTTPError as e:
        print(f"❌ HTTP Error {e.code}: {e.reason}")
        print(f"Response: {e.read().decode('utf-8')[:200]}")
    except urllib.error.URLError as e:
        print(f"❌ Connection Error: {e.reason}")
    except Exception as e:
        print(f"❌ Error: {e}")

def get_api_endpoint():
    """Try to get API endpoint from CloudFormation"""
    try:
        result = subprocess.run(
            ["aws", "cloudformation", "describe-stacks", 
             "--stack-name", "psych-eval-api", 
             "--query", "Stacks[0].Outputs[?OutputKey==`PsychEvalApi`].OutputValue",
             "--output", "text"],
            capture_output=True,
            text=True
        )
        if result.returncode == 0 and result.stdout.strip():
            return result.stdout.strip()
    except:
        pass
    return None

def main():
    """Run API test"""
    print("🧪 Psychology Evaluation API Test")
    print("=" * 50)
    
    # Try to get API endpoint automatically
    api_url = get_api_endpoint()
    
    if api_url:
        print(f"✅ Found deployed API endpoint automatically!")
        test_deployed_api(api_url)
    else:
        print("❌ Could not find API endpoint automatically.")
        print("\nTo get your API URL, run:")
        print("aws cloudformation describe-stacks --stack-name psych-eval-api --query 'Stacks[0].Outputs[?OutputKey==`PsychEvalApi`].OutputValue' --output text")
        
        api_url = input("\nEnter your API Gateway URL: ").strip()
        if api_url:
            test_deployed_api(api_url)
    
    # Show cURL command
    if api_url:
        print("\n" + "=" * 50)
        print("📝 You can also test with cURL:")
        print(f"\ncurl -X POST {api_url} \\")
        print('  -H "Content-Type: application/json" \\')
        print('  -d \'{"story": "A boy stands with a broken window and looks scared."}\'')

if __name__ == "__main__":
    main()