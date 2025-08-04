# test_lambda_evaluation.py
# Test the Lambda-optimized evaluation function

import json
import pickle
import os
from crew_agents_lambda import evaluate_story_with_knowledge, simple_evaluate
from dotenv import load_dotenv

# Load environment variables
load_dotenv(dotenv_path="/Users/lchandran/picture_perspection/.env")

def test_lambda_evaluation():
    """Test the Lambda evaluation functions"""
    
    # Test story
    test_story = """
    A boy is standing in front of a broken window with a ball in his hand. 
    He looks frightened as an older man approaches. The boy begins to cry.
    """
    
    print("Testing Lambda-optimized evaluation...")
    print("=" * 50)
    
    # Test 1: Simple evaluation without knowledge base
    print("\n1. Testing simple_evaluate (no knowledge base)...")
    result = simple_evaluate(test_story)
    print(f"Success: {result.get('success')}")
    if result.get('success'):
        print(f"Analysis: {result.get('raw_analysis', '')[:200]}...")
    else:
        print(f"Error: {result.get('error')}")
    
    # Test 2: Evaluation with mock knowledge base
    print("\n2. Testing evaluate_story_with_knowledge...")
    
    # Create mock psychology knowledge (simulating pre-loaded data)
    mock_knowledge = {
        "themes": ["fear", "guilt", "responsibility", "anxiety", "conflict"],
        "frameworks": ["TAT analysis", "emotional profiling", "narrative therapy"],
        "evaluation_criteria": {
            "emotional_indicators": ["tone", "intensity", "coherence"],
            "personality_markers": ["big five traits", "defense mechanisms"]
        },
        "metadata": {
            "created_at": "2024-01-01",
            "books_processed": ["mock_book.pdf"]
        }
    }
    
    result = evaluate_story_with_knowledge(test_story, mock_knowledge)
    print(f"Success: {result.get('success')}")
    
    if result.get('success'):
        evaluation = result.get('evaluation', {})
        print("\nEvaluation Results:")
        print(f"- Emotional Tone: {evaluation.get('emotional_tone')}")
        print(f"- Key Themes: {evaluation.get('key_themes')}")
        print(f"- Brief Analysis: {evaluation.get('brief_analysis')}")
        print(f"- Confidence Score: {evaluation.get('confidence_score')}")
        
        # Pretty print full evaluation
        print("\nFull Evaluation (JSON):")
        print(json.dumps(evaluation, indent=2))
    else:
        print(f"Error: {result.get('error')}")
    
    # Test 3: Check if we can load a pickle file (if it exists)
    print("\n3. Testing pickle file loading...")
    pickle_path = "psychology_knowledge.pkl"
    if os.path.exists(pickle_path):
        with open(pickle_path, 'rb') as f:
            loaded_knowledge = pickle.load(f)
        print(f"✅ Successfully loaded pickle file")
        print(f"   - Themes count: {len(loaded_knowledge.get('themes', []))}")
        print(f"   - Frameworks count: {len(loaded_knowledge.get('frameworks', []))}")
    else:
        print(f"⚠️  Pickle file not found at {pickle_path}")
        print("   Run preprocess_books.py first to generate it")
    
    print("\n" + "=" * 50)
    print("Testing complete!")


if __name__ == "__main__":
    test_lambda_evaluation()