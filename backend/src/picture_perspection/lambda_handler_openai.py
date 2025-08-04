# lambda_handler_openai.py
# Simple Lambda handler using OpenAI directly (no heavy dependencies)

import json
import os
import urllib.request
import urllib.error
import time

def lambda_handler(event, context):
    """
    Lambda handler that uses OpenAI API directly for psychological evaluation
    """
    
    # Handle CORS preflight
    if event.get('httpMethod') == 'OPTIONS':
        return {
            'statusCode': 200,
            'headers': {
                'Access-Control-Allow-Origin': '*',
                'Access-Control-Allow-Methods': 'POST, OPTIONS',
                'Access-Control-Allow-Headers': 'Content-Type'
            },
            'body': json.dumps({'message': 'OK'})
        }
    
    # Get OpenAI API key
    api_key = os.environ.get('OPENAI_API_KEY', '')
    if not api_key or api_key == 'not-needed-for-minimal':
        return {
            'statusCode': 500,
            'headers': {
                'Content-Type': 'application/json',
                'Access-Control-Allow-Origin': '*'
            },
            'body': json.dumps({
                'success': False,
                'error': 'OpenAI API key not configured'
            })
        }
    
    try:
        # Parse request body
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
        
        # Call OpenAI API
        start_time = time.time()
        evaluation = call_openai_for_evaluation(story, api_key)
        evaluation_time = time.time() - start_time
        
        # Return response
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
                'evaluation': evaluation,
                'metadata': {
                    'user_id': body.get('user_id', 'anonymous'),
                    'picture_id': body.get('picture_id', 'unknown'),
                    'evaluation_time_seconds': round(evaluation_time, 2),
                    'lambda_request_id': getattr(context, 'aws_request_id', 'local')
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


def call_openai_for_evaluation(story, api_key):
    """
    Call OpenAI API directly using urllib (no external dependencies)
    """
    
    # Prepare the prompt
    prompt = f"""You are a psychological evaluator analyzing a story told about a picture.
Based on established psychological frameworks including picture perception analysis and TAT principles:

Story: {story}

Provide a psychological evaluation in this exact JSON format:
{{
    "emotional_tone": "primary emotion (one word)",
    "emotional_intensity": 0.0-1.0,
    "personality_indicators": {{
        "openness": "high/moderate/low",
        "conscientiousness": "high/moderate/low",
        "extraversion": "high/moderate/low",
        "agreeableness": "high/moderate/low",
        "neuroticism": "high/moderate/low"
    }},
    "cognitive_patterns": ["pattern1", "pattern2"],
    "key_themes": ["theme1", "theme2", "theme3"],
    "brief_analysis": "2-3 sentence analysis",
    "confidence_score": 0.0-1.0,
    "red_flags": []
}}

Return ONLY the JSON, no other text."""

    # Prepare API request
    api_url = "https://api.openai.com/v1/chat/completions"
    
    data = {
        "model": "gpt-3.5-turbo",
        "messages": [
            {"role": "system", "content": "You are a psychological assessment expert."},
            {"role": "user", "content": prompt}
        ],
        "temperature": 0.7,
        "max_tokens": 500
    }
    
    headers = {
        'Content-Type': 'application/json',
        'Authorization': f'Bearer {api_key}'
    }
    
    # Make request
    req = urllib.request.Request(
        api_url,
        data=json.dumps(data).encode('utf-8'),
        headers=headers,
        method='POST'
    )
    
    try:
        with urllib.request.urlopen(req, timeout=20) as response:
            result = json.loads(response.read().decode('utf-8'))
            
        # Extract the content from OpenAI response
        ai_response = result['choices'][0]['message']['content']
        
        # Parse JSON from the response
        try:
            # Try to find JSON in the response
            json_start = ai_response.find('{')
            json_end = ai_response.rfind('}') + 1
            if json_start >= 0 and json_end > json_start:
                json_str = ai_response[json_start:json_end]
                evaluation = json.loads(json_str)
            else:
                # Fallback if no JSON found
                evaluation = {
                    "emotional_tone": "uncertain",
                    "emotional_intensity": 0.5,
                    "personality_indicators": {
                        "openness": "moderate",
                        "conscientiousness": "moderate",
                        "extraversion": "moderate",
                        "agreeableness": "moderate",
                        "neuroticism": "moderate"
                    },
                    "cognitive_patterns": ["narrative"],
                    "key_themes": ["storytelling"],
                    "brief_analysis": ai_response[:200],
                    "confidence_score": 0.5,
                    "red_flags": []
                }
        except json.JSONDecodeError:
            # If JSON parsing fails, create a basic response
            evaluation = {
                "emotional_tone": "analyzed",
                "emotional_intensity": 0.7,
                "personality_indicators": {
                    "openness": "moderate",
                    "conscientiousness": "moderate", 
                    "extraversion": "moderate",
                    "agreeableness": "moderate",
                    "neuroticism": "moderate"
                },
                "cognitive_patterns": ["complex"],
                "key_themes": ["narrative", "emotion"],
                "brief_analysis": "Analysis completed. Response parsing encountered an issue.",
                "confidence_score": 0.6,
                "red_flags": []
            }
        
        return evaluation
        
    except urllib.error.HTTPError as e:
        error_body = e.read().decode('utf-8')
        print(f"OpenAI API Error: {e.code} - {error_body}")
        raise Exception(f"OpenAI API error: {e.code}")
    except Exception as e:
        print(f"Error calling OpenAI: {str(e)}")
        raise