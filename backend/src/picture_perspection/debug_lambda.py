# debug_lambda.py
# Minimal Lambda test to debug 502 errors

import json
import os

def lambda_handler(event, context):
    """Minimal handler to test Lambda is working"""
    
    # Log environment info
    print(f"Python version: {os.sys.version}")
    print(f"Environment variables: {list(os.environ.keys())}")
    print(f"Event: {json.dumps(event)}")
    
    # Check critical environment variables
    has_api_key = 'OPENAI_API_KEY' in os.environ
    knowledge_path = os.environ.get('KNOWLEDGE_PATH', 'Not set')
    
    # Try imports
    import_status = {}
    try:
        import langchain_openai
        import_status['langchain_openai'] = 'OK'
    except Exception as e:
        import_status['langchain_openai'] = str(e)
    
    try:
        import crew_agents_lambda
        import_status['crew_agents_lambda'] = 'OK'
    except Exception as e:
        import_status['crew_agents_lambda'] = str(e)
    
    # Check knowledge file
    knowledge_exists = False
    if knowledge_path != 'Not set':
        knowledge_exists = os.path.exists(knowledge_path)
    
    # Return debug info
    return {
        'statusCode': 200,
        'headers': {
            'Content-Type': 'application/json',
            'Access-Control-Allow-Origin': '*'
        },
        'body': json.dumps({
            'debug_info': {
                'has_openai_key': has_api_key,
                'knowledge_path': knowledge_path,
                'knowledge_exists': knowledge_exists,
                'imports': import_status,
                'cwd': os.getcwd(),
                'files_in_cwd': os.listdir('.')[:10]  # First 10 files
            }
        })
    }