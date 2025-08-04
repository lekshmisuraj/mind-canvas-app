# run_analysis.py

from crew_agents import chunk_pdf, GRAPH

# Step 1: Load the book and chunk it
book_path = "/Users/lchandran/Downloads/Books/A_Psychology_of_Picture_Perception.pdf"  # Update this path
chunks = chunk_pdf(book_path)

# Step 2: Define user story (ideally from Android app input)
user_story = """
A boy is standing in front of a broken window with a ball in his hand. 
He looks frightened as an older man approaches. The boy begins to cry.
"""

# Step 3: Create the input state for the graph
state = {
    "user_story": user_story,
    "book_chunks": chunks,
    "evaluation": ""
}

# Step 4: Run the LangGraph
final_state = GRAPH.invoke(state)

# Step 5: Print the final report
print("\n=== Final Evaluation Report ===")
print(final_state.get("report", "No report generated"))
print("\n=== Evaluation ===")
print(final_state.get("evaluation", "No evaluation"))
print("\n=== All State Keys ===")
print(final_state.keys())
