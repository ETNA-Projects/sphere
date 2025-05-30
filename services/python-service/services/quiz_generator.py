from config.settings import client

def generate_quiz(text: str):
    prompt = f"""
Lis ce cours et génère un quiz avec 5 questions. Chaque question doit contenir :
- l’énoncé de la question
- 4 réponses possibles
- la bonne réponse clairement identifiée

Cours :
{text[:5000]}
"""

    response = client.chat.completions.create(
        model="gpt-3.5-turbo",
        messages=[{"role": "user", "content": prompt}],
        temperature=0.7,
        max_tokens=1000
    )

    return response.choices[0].message.content
