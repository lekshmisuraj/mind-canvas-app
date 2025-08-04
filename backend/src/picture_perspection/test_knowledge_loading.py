# test_knowledge_loading.py
# Test loading and using the psychology knowledge pickle file

import pickle
import json
import os
from crew_agents_lambda import evaluate_story_with_knowledge
from dotenv import load_dotenv

# Load environment
load_dotenv(dotenv_path="/Users/lchandran/picture_perspection/.env")

def test_knowledge_loading():
    """Test loading the generated psychology knowledge"""
    
    print("Testing Psychology Knowledge Loading...")
    print("=" * 50)
    
    # Load the pickle file
    pickle_path = "psychology_knowledge.pkl"
    
    try:
        with open(pickle_path, 'rb') as f:
            knowledge = pickle.load(f)
        
        print("✅ Successfully loaded psychology_knowledge.pkl")
        print(f"\nKnowledge base contents:")
        print(f"- Themes extracted: {len(knowledge.get('themes', []))}")
        print(f"- Frameworks extracted: {len(knowledge.get('frameworks', []))}")
        print(f"- Books processed: {knowledge['metadata']['books_processed']}")
        print(f"- Created at: {knowledge['metadata']['created_at']}")
        
        # Test evaluation with loaded knowledge
        test_story = """
        A young woman sits alone at a cafe table, staring at her phone. 
        Her coffee has gone cold. She seems to be waiting for a message that never comes.
        """
        
        print(f"\nTesting evaluation with story:")
        print(test_story.strip())
        
        result = evaluate_story_with_knowledge(test_story, knowledge)
        
        if result['success']:
            print("\n✅ Evaluation successful!")
            evaluation = result['evaluation']
            print(f"\nResults:")
            print(f"- Emotional tone: {evaluation.get('emotional_tone')}")
            print(f"- Key themes: {evaluation.get('key_themes')}")
            print(f"- Brief analysis: {evaluation.get('brief_analysis')}")
            print(f"- Confidence: {evaluation.get('confidence_score')}")
        else:
            print(f"\n❌ Evaluation failed: {result.get('error')}")
            
    except FileNotFoundError:
        print(f"❌ File not found: {pickle_path}")
        print("   Run preprocess_books.py first to generate the knowledge base")
    except Exception as e:
        print(f"❌ Error: {e}")
    
    # Check file size
    if os.path.exists(pickle_path):
        size_mb = os.path.getsize(pickle_path) / (1024 * 1024)
        print(f"\n📦 Pickle file size: {size_mb:.2f} MB")
        print(f"{'✅' if size_mb < 50 else '⚠️'} Lambda layer limit: 50 MB")

if __name__ == "__main__":
    test_knowledge_loading()