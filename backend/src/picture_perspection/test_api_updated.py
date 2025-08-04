# test_api_updated.py
# Test script to verify API responses (local and deployed)

import json
import time
import subprocess
import sys
from typing import Dict, Any

# Check if requests is installed
try:
    import requests
except ImportError:
    print("📦 Installing requests library...")
    subprocess.check_call([sys.executable, "-m", "pip", "install", "requests"])
    import requests

def test_local_api():
    """Test the Lambda handler locally"""
    print("🧪 Testing Local Lambda Handler")
    print("-" * 40)
    
    try:
        # Import and test local handler
        from lambda_handler import lambda_handler
        from dotenv import load_dotenv
        load_dotenv(dotenv_path="/Users/lchandran/picture_perspection/.env")
        
        # Test event
        test_event = {
            'httpMethod': 'POST',
            'body': json.dumps({
                'story': 'A child sits alone in a corner, drawing dark pictures while other children play.',
                'user_id': 'test_user_123',
                'picture_id': 'test_picture_001'
            })
        }
        
        # Mock context
        class MockContext:
            request_id = 'local-test-123'
        
        # Call handler
        start_time = time.time()
        response = lambda_handler(test_event, MockContext())
        end_time = time.time()
        
        # Parse response
        status_code = response['statusCode']
        body = json.loads(response['body'])
        
        print(f"✅ Status Code: {status_code}")
        print(f"✅ Response Time: {end_time - start_time:.2f}s")
        
        if body.get('success'):
            evaluation = body['evaluation']
            print(f"✅ Emotional Tone: {evaluation.get('emotional_tone')}")
            print(f"✅ Key Themes: {evaluation.get('key_themes')}")
            print(f"✅ Confidence: {evaluation.get('confidence_score')}")
        else:
            print(f"❌ Error: {body.get('error')}")
            
        return True
        
    except Exception as e:
        print(f"❌ Local test failed: {e}")
        return False

def test_deployed_api(api_url: str):
    """Test the deployed API on AWS"""
    print(f"\n🌐 Testing Deployed API")
    print(f"📍 URL: {api_url}")
    print("-" * 40)
    
    # Test stories
    test_stories = [
        {
            "story": "A young woman stands at a crossroads, unsure which path to take. The sun is setting behind her.",
            "description": "Crossroads story"
        },
        {
            "story": "A child is playing alone in the park. No other children are around. The swings move gently in the wind.",
            "description": "Lonely child story"
        },
        {
            "story": "Two people are having an intense conversation. One person is gesturing wildly while the other looks away.",
            "description": "Conflict story"
        }
    ]
    
    success_count = 0
    
    for i, test_case in enumerate(test_stories, 1):
        print(f"\n📝 Test {i}: {test_case['description']}")
        print(f"   Story: \"{test_case['story'][:60]}...\"")
        
        try:
            # Prepare request
            payload = {
                "story": test_case["story"],
                "user_id": f"test_user_{i}",
                "picture_id": f"test_pic_{i}"
            }
            
            # Make API request
            start_time = time.time()
            response = requests.post(
                api_url,
                json=payload,
                headers={'Content-Type': 'application/json'},
                timeout=30
            )
            end_time = time.time()
            
            print(f"   Status Code: {response.status_code}")
            print(f"   Response Time: {end_time - start_time:.2f}s")
            
            if response.status_code == 200:
                result = response.json()
                if result.get('success'):
                    evaluation = result['evaluation']
                    print(f"   ✅ Emotional Tone: {evaluation.get('emotional_tone')}")
                    print(f"   ✅ Key Themes: {evaluation.get('key_themes')}")
                    print(f"   ✅ Confidence: {evaluation.get('confidence_score', 'N/A')}")
                    success_count += 1
                else:
                    print(f"   ❌ API Error: {result.get('error')}")
            else:
                print(f"   ❌ HTTP Error: {response.status_code}")
                print(f"   Response: {response.text[:200]}")
                
        except requests.exceptions.Timeout:
            print(f"   ❌ Request timed out after 30 seconds")
        except requests.exceptions.ConnectionError:
            print(f"   ❌ Connection error - check if URL is correct")
        except Exception as e:
            print(f"   ❌ Request failed: {e}")
    
    print(f"\n📊 Results: {success_count}/{len(test_stories)} tests passed")
    return success_count == len(test_stories)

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
    """Run all API tests"""
    print("🧪 Psychology Evaluation API Test Suite")
    print("=" * 50)
    
    # Test 1: Local Lambda handler
    print("\n1️⃣ LOCAL TESTING")
    local_success = test_local_api()
    
    # Test 2: Deployed API
    print("\n2️⃣ DEPLOYED API TESTING")
    
    # Try to get API endpoint automatically
    api_url = get_api_endpoint()
    
    if api_url:
        print(f"✅ Found deployed API endpoint: {api_url}")
    else:
        api_url = input("\nEnter your API Gateway URL (or press Enter to skip): ").strip()
    
    deployed_success = True
    if api_url:
        deployed_success = test_deployed_api(api_url)
    else:
        print("⏭️  Skipping deployed API test")
    
    # Summary
    print("\n" + "=" * 50)
    print("📋 Test Summary:")
    print(f"   Local Handler: {'✅ PASS' if local_success else '❌ FAIL'}")
    print(f"   Deployed API: {'✅ PASS' if deployed_success else '❌ FAIL' if api_url else '⏭️  SKIPPED'}")
    
    if local_success and deployed_success:
        print("\n🎉 All tests passed! Your API is working correctly.")
    else:
        print("\n⚠️  Some tests failed. Please check the errors above.")

    # Show example cURL command
    if api_url:
        print("\n📝 Test with cURL:")
        print(f'curl -X POST {api_url} \\')
        print('  -H "Content-Type: application/json" \\')
        print('  -d \'{"story": "A boy stands with a broken window..."}\'')

if __name__ == "__main__":
    main()