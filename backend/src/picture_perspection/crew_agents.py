# crew_agents.py

from crewai import Agent, Task
from langchain_openai import ChatOpenAI  # Using chat model for cost efficiency
from langchain_community.document_loaders import PyPDFLoader
from langchain.text_splitter import RecursiveCharacterTextSplitter
from langgraph.graph import StateGraph, END
from langgraph.graph.message import add_messages
from typing import Annotated, TypedDict
import os
from dotenv import load_dotenv

# Load environment variables from .env file
load_dotenv(dotenv_path="/Users/lchandran/picture_perspection/.env")

# Initialize OpenAI with API key from environment
api_key = os.getenv("OPENAI_API_KEY", "")
if not api_key:
    print("WARNING: OPENAI_API_KEY not found in environment variables.")
    print("Please set it using: export OPENAI_API_KEY='your-api-key'")
    llm = None
else:
    llm = ChatOpenAI(model="gpt-3.5-turbo", temperature=0.7, openai_api_key=api_key)

# ------------------------
# PDF Chunking Utility
# ------------------------
def chunk_pdf(path):    
    loader = PyPDFLoader(path)
    docs = loader.load()
    splitter = RecursiveCharacterTextSplitter(chunk_size=500, chunk_overlap=50)
    chunks = splitter.split_documents(docs)
    # Limit to first 10 chunks to avoid context length issues
    return chunks[:10]

# ------------------------
# Book Learner Agent
# ------------------------
book_learner_agent = Agent(
    name="BookLearnerAgent",
    role="Psychological Framework Extractor",
    goal="Extract psychological themes and patterns from psychology books",
    backstory="An expert in psychology and narrative therapy, trained on over 10 picture perception psychology books. Specializes in identifying underlying emotional and cognitive patterns from guided narrative frameworks.",
    llm=llm
)

def extract_themes(book_text):
    prompt = f"""
    You are a psychological framework extractor. Given the following book text:

    {book_text}

    Extract recurring psychological or emotional themes (e.g., conflict, fear, ambition, loneliness, empathy).
    Return a list of themes with short definitions.
    """
    return llm.invoke(prompt) if llm else "LLM not available"

# ------------------------
# Retriever Agent
# ------------------------
retriever_agent = Agent(
    name="RetrieverAgent",
    role="Context Matcher",
    goal="Match user stories with relevant psychological contexts from books",
    backstory="A semantic search engine trained on narrative psychology and keyword extraction. Skilled at matching user content with the most relevant contextual material from preprocessed psychological texts.",
    llm=llm
)

def match_context(user_story, chunked_corpus):
    # Convert chunks to string if they're objects
    if isinstance(chunked_corpus, list) and len(chunked_corpus) > 0:
        chunk_texts = [str(chunk)[:200] for chunk in chunked_corpus[:5]]  # Limit to 5 chunks, 200 chars each
    else:
        chunk_texts = str(chunked_corpus)[:1000]
    
    prompt = f"""
    You are a context matcher. Given the user's story:
    {user_story}

    And these book excerpts:
    {chunk_texts}

    Return the most relevant themes that match the user's story.
    """
    return llm.invoke(prompt) if llm else "LLM not available"

# ------------------------
# Story Evaluator Agent
# ------------------------
evaluator_agent = Agent(
    name="StoryEvaluatorAgent",
    role="Narrative Psych Evaluator",
    goal="Analyze user stories for psychological insights and emotional patterns",
    backstory="A clinical psychology analyst trained to interpret free-form narrative storytelling for psychological evaluation. Uses established interpretation frameworks and emotional profiling to generate personality insights.",
    llm=llm
)

def analyze_tone(story):
    prompt = f"""
    Analyze the emotional tone of this story:
    {story}
    Describe the tone and explain your reasoning.
    """
    return llm.invoke(prompt) if llm else "LLM not available"

# ------------------------
# Report Agent
# ------------------------
report_agent = Agent(
    name="ReportAgent",
    role="Formatter",
    goal="Format psychological evaluation results for clear presentation",
    backstory="An assistant agent focused on formatting and user communication. Translates technical evaluation results into structured data formats like JSON and readable summaries for app users.",
    llm=llm
)

def format_results(raw_results):
    prompt = f"""
    Format the following evaluation output for display:
    {raw_results}

    Return clean JSON and a simple summary.
    """
    return llm.invoke(prompt) if llm else "LLM not available"

# ------------------------
# LangGraph Wiring
# ------------------------
class EvaluationState(TypedDict):
    user_story: str
    book_chunks: list
    evaluation: str
    report: str
    relevant_chunks: str

def learner_node(state: EvaluationState):
    return {"book_chunks": [extract_themes(c.page_content) for c in state["book_chunks"]]}

def retriever_node(state: EvaluationState):
    return {"relevant_chunks": match_context(state["user_story"], state["book_chunks"])}

def evaluator_node(state: EvaluationState):
    return {"evaluation": analyze_tone(state["user_story"]) }

def reporter_node(state: EvaluationState):
    return {"report": format_results(state["evaluation"])}

# Construct the graph
builder = StateGraph(EvaluationState)
builder.add_node("learn", learner_node)
builder.add_node("retrieve", retriever_node)
builder.add_node("evaluate", evaluator_node)
builder.add_node("report", reporter_node)

builder.set_entry_point("learn")
builder.add_edge("learn", "retrieve")
builder.add_edge("retrieve", "evaluate")
builder.add_edge("evaluate", "report")
builder.add_edge("report", END)

graph = builder.compile()

# Export agents and graph
AGENTS = [book_learner_agent, retriever_agent, evaluator_agent, report_agent]
GRAPH = graph
