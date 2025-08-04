# lambda_handler.py
# AWS Lambda handler for psychological evaluation API

import json
import pickle
import os
import time
from typing import Dict, Any
from crew_agents_lambda import evaluate_story_with_knowledge, init_llm

# Global variables for caching (persist across Lambda invocations)
PSYCHOLOGY_KNOWLEDGE = None
KNOWLEDGE_LOADED_AT = None
CACHE_DURATION = 3600  # 1 hour cache

def load_psychology_knowledge():
    """Load psychology knowledge from pickle file (cached in Lambda memory)"""
    global PSYCHOLOGY_KNOWLEDGE, KNOWLEDGE_LOADED_AT
    
    # Check if already loaded and cache is valid
    if PSYCHOLOGY_KNOWLEDGE and KNOWLEDGE_LOADED_AT:
        if time.time() - KNOWLEDGE_LOADED_AT < CACHE_DURATION:
            return PSYCHOLOGY_KNOWLEDGE
    
    try:
        # Lambda layers are mounted at /opt
        knowledge_path = os.environ.get('KNOWLEDGE_PATH', '/opt/psychology_knowledge.pkl')
        
        # For local testing, check current directory
        if not os.path.exists(knowledge_path):
            knowledge_path = 'psychology_knowledge.pkl'
        
        if os.path.exists(knowledge_path):
            with open(knowledge_path, 'rb') as f:
                PSYCHOLOGY_KNOWLEDGE = pickle.load(f)
                KNOWLEDGE_LOADED_AT = time.time()
            print(f"Loaded psychology knowledge from {knowledge_path}")
        else:
            # Use default minimal knowledge if file not found
            PSYCHOLOGY_KNOWLEDGE = {
                "themes": ["emotional", "cognitive", "behavioral", "social"],
                "frameworks": ["picture perception", "narrative analysis"],
                "evaluation_criteria": {},
                "metadata": {"created_at": "default", "books_processed": []}
            }
            print("Using default psychology knowledge")
    except Exception as e:
        print(f"Error loading knowledge: {e}")
        PSYCHOLOGY_KNOWLEDGE = None
    
    return PSYCHOLOGY_KNOWLEDGE


def create_response(status_code: int, body: Dict[str, Any]) -> Dict[str, Any]:
    """Create Lambda response with CORS headers"""
    return {
        'statusCode': status_code,
        'headers': {
            'Content-Type': 'application/json',
            'Access-Control-Allow-Origin': '*',
            'Access-Control-Allow-Methods': 'POST, OPTIONS',
            'Access-Control-Allow-Headers': 'Content-Type'
        },
        'body': json.dumps(body)
    }


def lambda_handler(event: Dict[str, Any], context: Any) -> Dict[str, Any]:
    """
    Main Lambda handler function
    
    Expected event body:
    {
        "story": "User's story text",
        "user_id": "optional_user_id",
        "picture_id": "optional_picture_id"
    }
    """
    
    # Handle preflight OPTIONS request for CORS
    if event.get('httpMethod') == 'OPTIONS':
        return create_response(200, {'message': 'OK'})
    
    # Initialize LLM on cold start
    init_llm()
    
    # Load psychology knowledge
    knowledge = load_psychology_knowledge()
    if not knowledge:
        return create_response(500, {
            'success': False,
            'error': 'Failed to load psychology knowledge'
        })
    
    try:
        # Parse request body
        if isinstance(event.get('body'), str):
            body = json.loads(event['body'])
        else:
            body = event.get('body', {})
        
        # Validate required fields
        story = body.get('story', '').strip()
        if not story:
            return create_response(400, {
                'success': False,
                'error': 'Missing required field: story'
            })
        
        # Optional fields
        user_id = body.get('user_id', 'anonymous')
        picture_id = body.get('picture_id', 'unknown')
        
        # Log request (CloudWatch)
        print(f"Processing evaluation for user: {user_id}, picture: {picture_id}")
        
        # Perform evaluation
        start_time = time.time()
        result = evaluate_story_with_knowledge(story, knowledge)
        evaluation_time = time.time() - start_time
        
        if result.get('success'):
            # Add request metadata to response
            result['metadata'] = {
                'user_id': user_id,
                'picture_id': picture_id,
                'evaluation_time_seconds': round(evaluation_time, 2),
                'lambda_request_id': context.request_id if context else 'local'
            }
            
            return create_response(200, result)
        else:
            return create_response(500, {
                'success': False,
                'error': result.get('error', 'Evaluation failed')
            })
            
    except json.JSONDecodeError:
        return create_response(400, {
            'success': False,
            'error': 'Invalid JSON in request body'
        })
    except Exception as e:
        print(f"Lambda error: {str(e)}")
        return create_response(500, {
            'success': False,
            'error': f'Internal server error: {str(e)}'
        })


# For local testing
if __name__ == "__main__":
    # Test event
    test_event = {
        'httpMethod': 'POST',
        'body': json.dumps({
            'story': 'A boy is standing in front of a broken window with a ball in his hand. He looks frightened as an older man approaches.',
            'user_id': 'test_user',
            'picture_id': 'pic_001'
        })
    }
    
    # Mock context
    class MockContext:
        request_id = 'test-request-123'
    
    # Load environment variables for local testing
    from dotenv import load_dotenv
    load_dotenv(dotenv_path="/Users/lchandran/picture_perspection/.env")
    
    # Test the handler
    print("Testing Lambda handler locally...")
    response = lambda_handler(test_event, MockContext())
    
    print(f"\nStatus Code: {response['statusCode']}")
    print(f"Headers: {response['headers']}")
    print(f"Body: {json.dumps(json.loads(response['body']), indent=2)}")