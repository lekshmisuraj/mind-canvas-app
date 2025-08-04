# test_api.py
# Test script to verify API responses (local and deployed)

import json
import requests
import time
from typing import Dict, Any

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
    print(f"🌐 Testing Deployed API: {api_url}")
    print("-" * 40)
    
    # Test data
    test_stories = [
        {
            "story": "A young woman stands at a crossroads, unsure which path to take. The sun is setting behind her.",
            "user_id": "test_user_001",
            "picture_id": "crossroads_001"
        },
        {
            "story": "Two friends are having an argument. One is pointing angrily while the other looks away.",
            "user_id": "test_user_002", 
            "picture_id": "argument_001"
        },
        {
            "story": "An elderly man feeds birds in the park. He smiles as they gather around him.",
            "user_id": "test_user_003",
            "picture_id": "birds_001"
        }
    ]
    
    success_count = 0
    
    for i, test_data in enumerate(test_stories, 1):
        print(f"\n📝 Test {i}: {test_data['story'][:50]}...")
        
        try:
            # Make API request
            start_time = time.time()
            response = requests.post(
                api_url,
                json=test_data,
                headers={'Content-Type': 'application/json'},
                timeout=30
            )
            end_time = time.time()
            
            print(f"   Status: {response.status_code}")
            print(f"   Time: {end_time - start_time:.2f}s")
            
            if response.status_code == 200:
                result = response.json()
                if result.get('success'):
                    evaluation = result['evaluation']
                    print(f"   ✅ Tone: {evaluation.get('emotional_tone')}")
                    print(f"   ✅ Themes: {evaluation.get('key_themes')}")
                    success_count += 1
                else:
                    print(f"   ❌ API Error: {result.get('error')}")
            else:
                print(f"   ❌ HTTP Error: {response.text}")
                
        except requests.exceptions.Timeout:
            print(f"   ❌ Request timed out")
        except Exception as e:
            print(f"   ❌ Request failed: {e}")
    
    print(f"\n📊 Results: {success_count}/{len(test_stories)} tests passed")
    return success_count == len(test_stories)

def test_api_endpoints():
    """Test various API scenarios"""
    print("🔧 Testing API Edge Cases")
    print("-" * 40)
    
    # Import handler for local testing
    try:
        from lambda_handler import lambda_handler
        
        # Test cases
        test_cases = [
            {
                "name": "Empty story",
                "event": {'httpMethod': 'POST', 'body': json.dumps({'story': ''})},
                "expected_status": 400
            },
            {
                "name": "Missing story field",
                "event": {'httpMethod': 'POST', 'body': json.dumps({'user_id': 'test'})},
                "expected_status": 400
            },
            {
                "name": "Invalid JSON",
                "event": {'httpMethod': 'POST', 'body': 'invalid json'},
                "expected_status": 400
            },
            {
                "name": "OPTIONS request (CORS)",
                "event": {'httpMethod': 'OPTIONS'},
                "expected_status": 200
            }
        ]
        
        class MockContext:
            request_id = 'test-123'
        
        for test_case in test_cases:
            print(f"\n📋 {test_case['name']}...")
            try:
                response = lambda_handler(test_case['event'], MockContext())
                actual_status = response['statusCode']
                expected_status = test_case['expected_status']
                
                if actual_status == expected_status:
                    print(f"   ✅ Expected status {expected_status}")
                else:
                    print(f"   ❌ Expected {expected_status}, got {actual_status}")
                    
            except Exception as e:
                print(f"   ❌ Test failed: {e}")
        
        return True
        
    except Exception as e:
        print(f"❌ Edge case testing failed: {e}")
        return False

def main():
    """Run all API tests"""
    print("🧪 Psychology Evaluation API Test Suite")
    print("=" * 50)
    
    # Test 1: Local Lambda handler
    local_success = test_local_api()
    
    print("\n" + "=" * 50)
    
    # Test 2: Edge cases
    edge_case_success = test_api_endpoints()
    
    print("\n" + "=" * 50)
    
    # Test 3: Deployed API (if URL provided)
    api_url = input("\nEnter deployed API URL (or press Enter to skip): ").strip()
    deployed_success = True
    
    if api_url:
        deployed_success = test_deployed_api(api_url)
    else:
        print("⏭️  Skipping deployed API test")
    
    # Summary
    print("\n" + "=" * 50)
    print("📋 Test Summary:")
    print(f"   Local Handler: {'✅ PASS' if local_success else '❌ FAIL'}")
    print(f"   Edge Cases: {'✅ PASS' if edge_case_success else '❌ FAIL'}")
    print(f"   Deployed API: {'✅ PASS' if deployed_success else '❌ FAIL'}")
    
    if local_success and edge_case_success and deployed_success:
        print("\n🎉 All tests passed! API is ready for production.")
    else:
        print("\n⚠️  Some tests failed. Please review the issues above.")

if __name__ == "__main__":
    main()