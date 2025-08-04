# preprocess_books.py

import os
import pickle
import json
from datetime import datetime
from typing import List, Dict
from crew_agents import chunk_pdf, llm, extract_themes
import glob
from dotenv import load_dotenv

# Load environment variables
load_dotenv(dotenv_path="/Users/lchandran/picture_perspection/.env")

class PsychologyKnowledgeExtractor:
    def __init__(self):
        self.llm = llm  # Use existing LLM from crew_agents
        self.knowledge_base = {
            "themes": [],
            "frameworks": [],
            "evaluation_criteria": [],
            "metadata": {
                "created_at": datetime.now().isoformat(),
                "books_processed": []
            }
        }
    
    def extract_psychological_frameworks(self, book_chunks: List) -> Dict:
        """Extract key psychological frameworks from book chunks"""
        
        # Process only the most relevant chunks to save tokens
        relevant_chunks = book_chunks[:20]  # First 20 chunks usually contain key concepts
        
        frameworks = []
        themes = []
        
        for i, chunk in enumerate(relevant_chunks):
            print(f"Processing chunk {i+1}/{len(relevant_chunks)}...")
            
            # Extract themes using existing function
            theme_result = extract_themes(chunk.page_content)
            
            # Extract frameworks with a specific prompt
            framework_prompt = f"""
            From this psychology text, extract ONLY the most important psychological evaluation frameworks or methods mentioned.
            Focus on: assessment criteria, evaluation methods, psychological indicators.
            Be concise and list only key frameworks.
            
            Text: {chunk.page_content[:1000]}
            
            Return as JSON list of frameworks with their key indicators.
            """
            
            try:
                if self.llm:
                    framework_result = self.llm.invoke(framework_prompt)
                    # Store both themes and frameworks
                    themes.append(str(theme_result))
                    frameworks.append(str(framework_result))
            except Exception as e:
                print(f"Error processing chunk {i}: {e}")
                continue
        
        return {
            "themes": themes,
            "frameworks": frameworks
        }
    
    def create_evaluation_template(self) -> Dict:
        """Create a template for psychological evaluation based on extracted knowledge"""
        
        template_prompt = """
        Based on picture perception psychology principles, create a JSON template for evaluating stories.
        Include categories for: emotional tone, personality indicators, cognitive patterns, and red flags.
        Keep it concise and practical.
        """
        
        if self.llm:
            template_result = self.llm.invoke(template_prompt)
            return {"evaluation_template": str(template_result)}
        return {}
    
    def process_books(self, book_paths: List[str]) -> None:
        """Process all psychology books and extract knowledge"""
        
        for book_path in book_paths:
            if not os.path.exists(book_path):
                print(f"Book not found: {book_path}")
                continue
            
            print(f"\nProcessing: {book_path}")
            
            # Use existing chunk_pdf function
            chunks = chunk_pdf(book_path)
            print(f"Created {len(chunks)} chunks")
            
            # Extract knowledge
            knowledge = self.extract_psychological_frameworks(chunks)
            
            # Add to knowledge base
            self.knowledge_base["themes"].extend(knowledge["themes"])
            self.knowledge_base["frameworks"].extend(knowledge["frameworks"])
            self.knowledge_base["metadata"]["books_processed"].append(os.path.basename(book_path))
        
        # Create evaluation template
        template = self.create_evaluation_template()
        self.knowledge_base["evaluation_criteria"] = template
        
    def save_knowledge(self, output_path: str = "psychology_knowledge.pkl") -> None:
        """Save the knowledge base to a pickle file"""
        
        # Calculate size
        size_bytes = len(pickle.dumps(self.knowledge_base))
        size_mb = size_bytes / (1024 * 1024)
        
        print(f"\nKnowledge base size: {size_mb:.2f} MB")
        
        if size_mb > 50:
            print("WARNING: Knowledge base is larger than 50MB. Consider reducing content.")
        
        # Save to pickle file
        with open(output_path, 'wb') as f:
            pickle.dump(self.knowledge_base, f)
        
        print(f"Knowledge base saved to: {output_path}")
        
        # Also save a JSON version for inspection
        json_path = output_path.replace('.pkl', '.json')
        with open(json_path, 'w') as f:
            # Convert to JSON-serializable format
            json_data = {
                "metadata": self.knowledge_base["metadata"],
                "theme_count": len(self.knowledge_base["themes"]),
                "framework_count": len(self.knowledge_base["frameworks"]),
                "sample_themes": self.knowledge_base["themes"][:2] if self.knowledge_base["themes"] else [],
                "evaluation_criteria": self.knowledge_base["evaluation_criteria"]
            }
            json.dump(json_data, f, indent=2)
        
        print(f"Metadata saved to: {json_path}")


def main():
    """Main function to process psychology books"""
    
    # Get all PDF files from Downloads/Books directory
    books_directory = "/Users/lchandran/Downloads/Books/"
    book_paths = glob.glob(os.path.join(books_directory, "*.pdf"))
    
    if not book_paths:
        print(f"No PDF files found in {books_directory}")
        return
    
    print(f"Found {len(book_paths)} PDF files:")
    for book in book_paths:
        print(f"  - {os.path.basename(book)}")
    
    # Ask for confirmation
    print("\nThis will process all PDFs and use OpenAI API credits.")
    confirm = input("Continue? (y/n): ")
    if confirm.lower() != 'y':
        print("Cancelled.")
        return
    
    # Check if OpenAI API key is set
    if not os.getenv("OPENAI_API_KEY"):
        print("ERROR: OPENAI_API_KEY not found in environment")
        return
    
    # Create extractor and process books
    extractor = PsychologyKnowledgeExtractor()
    
    print("Starting psychology knowledge extraction...")
    print("This will process PDFs and create a knowledge base for Lambda deployment.")
    print("-" * 50)
    
    # Process all books
    extractor.process_books(book_paths)
    
    # Save the knowledge base
    output_dir = "/Users/lchandran/picture_perspection/src/picture_perspection"
    output_path = os.path.join(output_dir, "psychology_knowledge.pkl")
    extractor.save_knowledge(output_path)
    
    print("\nExtraction complete!")
    print("\nNext steps:")
    print("1. Check psychology_knowledge.json for extracted content")
    print("2. Verify the .pkl file is under 50MB")
    print("3. Use this knowledge base in the Lambda function")


if __name__ == "__main__":
    main()