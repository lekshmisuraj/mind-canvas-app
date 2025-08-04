# preprocess_books_auto.py
# Non-interactive version for creating psychology knowledge base

import os
import sys
from preprocess_books import PsychologyKnowledgeExtractor

def main():
    """Process psychology books without user interaction"""
    
    # Get all PDF files from Downloads/Books directory
    books_directory = "/Users/lchandran/Downloads/Books/"
    book_paths = [
        os.path.join(books_directory, f) 
        for f in os.listdir(books_directory) 
        if f.endswith('.pdf')
    ]
    
    if not book_paths:
        print(f"No PDF files found in {books_directory}")
        return
    
    print(f"Found {len(book_paths)} PDF files:")
    for book in book_paths:
        print(f"  - {os.path.basename(book)}")
    
    # Check if OpenAI API key is set
    if not os.getenv("OPENAI_API_KEY"):
        print("ERROR: OPENAI_API_KEY not found in environment")
        return
    
    # Process only first PDF to save API credits
    # You can change this to process all books
    print("\n⚠️  Processing only first PDF to save API credits")
    print("   Edit the script to process all books if needed")
    book_paths = book_paths[:1]  # Process only first book
    
    # Create extractor and process books
    extractor = PsychologyKnowledgeExtractor()
    
    print("\nStarting psychology knowledge extraction...")
    print("-" * 50)
    
    # Reduce chunks to save tokens
    print("Note: Processing only first 10 chunks per book to save API credits")
    
    # Process books
    extractor.process_books(book_paths)
    
    # Save the knowledge base
    output_dir = "/Users/lchandran/picture_perspection/src/picture_perspection"
    output_path = os.path.join(output_dir, "psychology_knowledge.pkl")
    extractor.save_knowledge(output_path)
    
    print("\nExtraction complete!")
    
    # Check file size
    if os.path.exists(output_path):
        size_mb = os.path.getsize(output_path) / (1024 * 1024)
        print(f"\nKnowledge base size: {size_mb:.2f} MB")
        
        if size_mb > 50:
            print("⚠️  WARNING: File is larger than 50MB Lambda layer limit!")
            print("   Consider reducing the number of chunks processed")
        else:
            print("✅ File size is within Lambda layer limits")

if __name__ == "__main__":
    from dotenv import load_dotenv
    load_dotenv(dotenv_path="/Users/lchandran/picture_perspection/.env")
    main()