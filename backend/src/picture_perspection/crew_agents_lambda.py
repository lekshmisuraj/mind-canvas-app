# crew_agents_lambda.py
# Simplified version of crew_agents for Lambda deployment with pre-loaded knowledge

from langchain_openai import ChatOpenAI
from typing import Dict, List, Optional
import os
import json

# Initialize LLM (will be loaded once during Lambda cold start)
llm = None

def init_llm():
    """Initialize LLM with API key"""
    global llm
    api_key = os.getenv("OPENAI_API_KEY", "")
    if api_key and not llm:
        llm = ChatOpenAI(model="gpt-3.5-turbo", temperature=0.7, openai_api_key=api_key)
    return llm


def evaluate_story_with_knowledge(user_story: str, psychology_knowledge: Dict) -> Dict:
    """
    Evaluate a user's story using pre-loaded psychological knowledge.
    This is the main function for Lambda execution.
    """
    
    # Ensure LLM is initialized
    init_llm()
    if not llm:
        return {"error": "LLM not initialized. Check OPENAI_API_KEY."}
    
    # Extract relevant themes from pre-loaded knowledge
    themes = psychology_knowledge.get("themes", [])
    frameworks = psychology_knowledge.get("frameworks", [])
    evaluation_template = psychology_knowledge.get("evaluation_criteria", {})
    
    # Create a concise context from pre-loaded knowledge
    knowledge_context = f"""
    Based on established psychological frameworks including:
    - Picture perception analysis
    - Thematic Apperception Test (TAT) principles
    - Emotional and cognitive pattern recognition
    
    Key evaluation themes: {', '.join(themes[:5]) if themes else 'emotional tone, personality traits, cognitive patterns'}
    """
    
    # Main evaluation prompt
    evaluation_prompt = f"""
    You are a psychological evaluator analyzing a story told about a picture.
    
    {knowledge_context}
    
    User's Story: {user_story}
    
    Provide a psychological evaluation in the following JSON format:
    {{
        "emotional_tone": "primary emotion identified",
        "emotional_intensity": 0.0-1.0,
        "personality_indicators": {{
            "openness": "high/moderate/low",
            "conscientiousness": "high/moderate/low",
            "extraversion": "high/moderate/low",
            "agreeableness": "high/moderate/low",
            "neuroticism": "high/moderate/low"
        }},
        "cognitive_patterns": ["list", "of", "patterns"],
        "key_themes": ["identified", "themes"],
        "brief_analysis": "2-3 sentence analysis",
        "confidence_score": 0.0-1.0,
        "red_flags": []
    }}
    
    Be concise and focus on the most significant psychological indicators.
    """
    
    try:
        # Get evaluation from LLM
        response = llm.invoke(evaluation_prompt)
        
        # Parse the response
        response_text = response.content if hasattr(response, 'content') else str(response)
        
        # Try to extract JSON from response
        try:
            # Find JSON in the response
            json_start = response_text.find('{')
            json_end = response_text.rfind('}') + 1
            if json_start >= 0 and json_end > json_start:
                json_str = response_text[json_start:json_end]
                evaluation_result = json.loads(json_str)
            else:
                # Fallback if no JSON found
                evaluation_result = {
                    "emotional_tone": "unknown",
                    "brief_analysis": response_text[:200],
                    "error": "Could not parse structured response"
                }
        except json.JSONDecodeError:
            evaluation_result = {
                "emotional_tone": "unknown",
                "brief_analysis": response_text[:200],
                "error": "JSON parsing failed"
            }
        
        # Add metadata
        evaluation_result["metadata"] = {
            "model": "gpt-3.5-turbo",
            "knowledge_version": psychology_knowledge.get("metadata", {}).get("created_at", "unknown")
        }
        
        return {
            "success": True,
            "evaluation": evaluation_result
        }
        
    except Exception as e:
        return {
            "success": False,
            "error": str(e),
            "evaluation": None
        }


def simple_evaluate(user_story: str) -> Dict:
    """
    Simple evaluation without pre-loaded knowledge for testing.
    Uses minimal prompting to analyze the story.
    """
    
    init_llm()
    if not llm:
        return {"error": "LLM not initialized"}
    
    prompt = f"""
    Analyze this story for psychological indicators:
    
    Story: {user_story}
    
    Return a JSON with:
    - emotional_tone
    - key_themes (list)
    - brief_analysis (2-3 sentences)
    - confidence_score (0.0-1.0)
    """
    
    try:
        response = llm.invoke(prompt)
        response_text = response.content if hasattr(response, 'content') else str(response)
        
        # Simple parsing
        return {
            "success": True,
            "raw_analysis": response_text,
            "emotional_tone": "analyzed"  # Would be parsed from response
        }
    except Exception as e:
        return {"success": False, "error": str(e)}


# For backward compatibility with existing code
def analyze_tone(story: str) -> str:
    """Backward compatible function"""
    result = simple_evaluate(story)
    return result.get("raw_analysis", "Analysis failed")


def format_results(evaluation: str) -> str:
    """Backward compatible function"""
    return json.dumps({"evaluation": evaluation}, indent=2)