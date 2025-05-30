from fastapi import FastAPI, File, UploadFile
import openai
import os
import fitz
from dotenv import load_dotenv

load_dotenv()

client = openai.OpenAI(api_key=os.getenv("OPENAI_API_KEY"))

app = FastAPI()

@app.post("/resume/")
async def resume_file(file: UploadFile = File(...)):
    content = await file.read()

    # Ouvre le PDF depuis les bytes
    with fitz.open(stream=content, filetype="pdf") as doc:
        text = ""
        for page in doc:
            text += page.get_text()

    # Si le fichier est trop long, tronque le texte
    max_input_length = 8000  # tokens ≈ 4 * chars
    if len(text) > max_input_length:
        text = text[:max_input_length]

    # Appel à l’API OpenAI
    response = client.chat.completions.create(
        model="gpt-3.5-turbo",
        messages=[
            {"role": "system", "content": "Tu es un expert en résumé."},
            {"role": "user", "content": f"Fais un résumé du texte suivant : {text}"}
        ],
        temperature=0.7,
        max_tokens=500
    )

    summary = response.choices[0].message.content
    return {"summary": summary}
