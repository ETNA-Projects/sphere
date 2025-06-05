def build_quiz_prompt(text: str, lang: str) -> str:
    if lang == "fr":
        return f"""
Tu es un assistant pédagogique. À partir du contenu ci-dessous, génère un quiz à choix multiples au format JSON.

Contenu :
{text}

Le JSON doit suivre exactement ce format :
{{
    "questions": [
        {{
            "question": "Texte de la question",
            "choices": ["Choix A", "Choix B", "Choix C", "Choix D"],
            "answer": "Choix correct exact"
        }},
        ...
    ]
}}

Génère uniquement le JSON. Les questions doivent être variées et pertinentes.
"""
    elif lang == "en":
        return f"""
You are an educational assistant. Based on the content below, generate a multiple-choice quiz in JSON format.

Content:
{text}

The JSON format must be:
{{
    "questions": [
        {{
            "question": "Question text",
            "choices": ["Option A", "Option B", "Option C", "Option D"],
            "answer": "Exact correct choice"
        }},
        ...
    ]
}}

Only return the JSON. Questions should be varied and relevant.
"""
    else:
        raise ValueError("Langue non supportée")
