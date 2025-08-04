# 
# main.py

from crew_agents import chunk_pdf, GRAPH
import os

def main():
    # Example story narrated by user from Android app
    user_story = """
    The picture showed a lonely child standing at the edge of a lake.
    The child looked like he was waiting for someone who never showed up.
    I felt like the child had been abandoned and was trying to be brave.
    """

    # Load and chunk the PDF from your Downloads/Books folder
    book_path = os.path.expanduser("~/Downloads/Books/picture_perception_book.pdf")
    print("Chunking PDF...")
    book_chunks = chunk_pdf(book_path)

    # Execute the LangGraph pipeline
    print("Running evaluation graph...")
    final_state = GRAPH.invoke({
        "user_story": user_story,
        "book_chunks": book_chunks
    })

    # Output result
    print("\n=== Psychological Evaluation ===")
    print(final_state["report"])

if __name__ == "__main__":
    main()
