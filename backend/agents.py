from crewai import Agent, Task 
from crewai.tools import BaseTool
from dotenv import load_dotenv
load_dotenv()
import os
os.environ["OPENAI_API_KEY"] = os.getenv("OPENAI_API_KEY")
os.environ["OPENAI_MODEL_NAME"] = "gpt-4"
    
book_learner = Agent(
    role="Book Learner Agent",
    goal="Extract evaluation logic, criteria, and scoring rubric from a picture perception guidebook.",
    backstory="An expert in psychology and education with deep reading comprehension skills."
    #llm=llm
)

summary_agent = Agent(
        role='Summary Writer',
        goal='Write clear summaries of findings',
        backstory='You are excellent at taking complex information and making it easy to understand. You write clear, organized summaries.',
        verbose=True
    )



    