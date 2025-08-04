# lambda_handler_minimal.py
# Minimal Lambda handler without heavy dependencies

import json
import os
import pickle

def lambda_handler(event, context):
    """
    Minimal Lambda handler that works without pydantic
    """
    
    # Parse request
    try:
        if isinstance(event.get('body'), str):
            body = json.loads(event['body'])
        else:
            body = event.get('body', {})
        
        story = body.get('story', '').strip()
        
        if not story:
            return {
                'statusCode': 400,
                'headers': {
                    'Content-Type': 'application/json',
                    'Access-Control-Allow-Origin': '*'
                },
                'body': json.dumps({
                    'success': False,
                    'error': 'Missing required field: story'
                })
            }
        
        # For now, return a mock response to test the API
        # In production, this would call the actual evaluation logic
        mock_evaluation = {
            "emotional_tone": "contemplative",
            "emotional_intensity": 0.7,
            "personality_indicators": {
                "openness": "moderate",
                "conscientiousness": "moderate",
                "extraversion": "low",
                "agreeableness": "moderate",
                "neuroticism": "moderate"
            },
            "cognitive_patterns": ["reflection", "waiting"],
            "key_themes": ["solitude", "anticipation", "uncertainty"],
            "brief_analysis": "The story suggests a contemplative mood with themes of waiting and uncertainty.",
            "confidence_score": 0.85,
            "red_flags": []
        }
        
        return {
            'statusCode': 200,
            'headers': {
                'Content-Type': 'application/json',
                'Access-Control-Allow-Origin': '*',
                'Access-Control-Allow-Methods': 'POST, OPTIONS',
                'Access-Control-Allow-Headers': 'Content-Type'
            },
            'body': json.dumps({
                'success': True,
                'evaluation': mock_evaluation,
                'metadata': {
                    'user_id': body.get('user_id', 'anonymous'),
                    'picture_id': body.get('picture_id', 'unknown'),
                    'evaluation_time_seconds': 0.1,
                    'lambda_request_id': context.aws_request_id if hasattr(context, 'aws_request_id') else 'local'
                }
            })
        }
        
    except Exception as e:
        print(f"Error: {str(e)}")
        return {
            'statusCode': 500,
            'headers': {
                'Content-Type': 'application/json',
                'Access-Control-Allow-Origin': '*'
            },
            'body': json.dumps({
                'success': False,
                'error': f'Internal server error: {str(e)}'
            })
        }