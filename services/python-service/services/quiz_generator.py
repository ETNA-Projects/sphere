from config.settings import client
import json

def generate_quiz(text: str):
    prompt = f"""
Lis ce cours et génère un quiz au format JSON strict suivant :

{{
  "questions": [
    {{
      "question": "<texte de la question>",
      "type": "single" ou "multiple",
      "choices": ["choix A", "choix B", "choix C", "choix D"],
      "answer": "<bonne réponse (exactement l'un des choix)>",
      "explanation": "<courte explication de la bonne réponse>"
    }},
    ...
  ]
}}

Indique :
- "type": "single" si une seule réponse est correcte
- "type": "multiple" si plusieurs réponses sont valides
- Génére 3 questions maximum

Cours :
{text[:5000]}
"""
    response = client.chat.completions.create(
        model="gpt-3.5-turbo",
        messages=[{"role": "user", "content": prompt}],
        temperature=0.7,
        max_tokens=1000
    )

    raw = response.choices[0].message.content
    print("🧠 Réponse brute GPT:\n", raw)

    try:
        parsed = json.loads(raw)
        return parsed
    except json.JSONDecodeError:
        print("⚠️ JSON malformé, retour brut.")
        return {"error": "Invalid JSON format", "raw": raw}

