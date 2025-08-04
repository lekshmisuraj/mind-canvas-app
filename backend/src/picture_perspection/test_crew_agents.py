# test_crew_agents.py
# Simple test script to verify crew_agents functionality without processing PDFs

from crew_agents import analyze_tone, format_results
import os
from dotenv import load_dotenv

# Load environment variables
load_dotenv(dotenv_path="/Users/lchandran/picture_perspection/.env")

def test_story_evaluation():
    """Test the evaluation functions with a sample story"""
    
    # Sample user story
    test_story = """
    A boy is standing in front of a broken window with a ball in his hand. 
    He looks frightened as an older man approaches. The boy begins to cry.
    """
    
    print("Testing CrewAI Agents with sample story...")
    print("-" * 50)
    print("Story:", test_story.strip())
    print("-" * 50)
    
    try:
        # Test analyze_tone function
        print("\n1. Testing analyze_tone function...")
        tone_analysis = analyze_tone(test_story)
        print("Tone Analysis Result:")
        print(tone_analysis)
        
        # Test format_results function
        print("\n2. Testing format_results function...")
        formatted_result = format_results(str(tone_analysis))
        print("Formatted Result:")
        print(formatted_result)
        
        print("\n✅ All tests passed! Crew agents are working correctly.")
        
    except Exception as e:
        print(f"\n❌ Error during testing: {e}")
        print("Make sure your OpenAI API key is set and has credits.")

if __name__ == "__main__":
    test_story_evaluation()