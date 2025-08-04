from crew_agents import chunk_pdf

def load_books_from_folder(folder_path):
    import os
    all_chunks = []
    for filename in os.listdir(folder_path):
        if filename.endswith(".pdf"):
            pdf_path = os.path.join(folder_path, filename)
            print(f"Chunking: {pdf_path}")
            chunks = chunk_pdf(pdf_path)
            all_chunks.extend(chunks)
    return all_chunks

