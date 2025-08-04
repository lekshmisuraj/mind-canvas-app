from crewai import Task
from agents import book_learner, summary_agent

task1 = Task(
    description="Read the book and explain the purpose of Picture Perception tests.",
    agent=book_learner
)

task2 = Task(
    description="Extract story evaluation criteria like relevance, structure, creativity, and clarity.",
    agent=book_learner,
    depends_on=[task1]
)

task3 = Task(
    description="Define a 10-point rubric to score picture-based stories based on the book’s guidance.",
    agent=book_learner,
    depends_on=[task2]
)

task4 = Task(
    description="Provide examples of good and bad storytelling from pictures, and explain using the rubric.",
    agent=book_learner,
    depends_on=[task3]
)

summary_task = Task(
        description='Create a final summary that includes the main book topics and key concepts in an easy-to-read format.',
        agent=summary_agent,
        expected_output='A well-organized summary with main topics and key concepts'
    )