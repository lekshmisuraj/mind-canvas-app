from crewai import Crew, Process
from agents import book_learner, summary_agent
from tasks import task1, task2, task3, task4, summary_task

crew = Crew(
    agents=[book_learner, summary_agent],
    tasks=[task1,task2,task3,task4,summary_task],
    process=Process.sequential,
    verbose=2
)