from config.settings import client  # OpenAI client
import json

def summarize_text(text: str) -> tuple[str, str]:
    prompt = f"""
Lis le texte ci-dessous et renvoie uniquement un objet JSON strictement au format :
{{
  "title": "<titre du cours>".
  "summary": "<résumé en quelques phrases>"
}}

Texte :
{text[:5000]}
"""

    response = client.chat.completions.create(
        model="gpt-3.5-turbo",
        messages=[{"role": "user", "content": prompt}],
        temperature=0.7,
        max_tokens=600
    )

    raw_result = response.choices[0].message.content

    # Affiche le retour brut dans la console
    print("🧠 Réponse brute de l'API OpenAI:")
    print(raw_result)

    try:
        parsed = json.loads(raw_result)
        return parsed["title"].strip(), parsed["summary"].strip()
    except json.JSONDecodeError:
        print("⚠️ Erreur de parsing JSON — Fallback")
        lines = raw_result.strip().splitlines()
        title = lines[0] if lines else "Titre inconnu"
        summary = "\n".join(lines[1:]) if len(lines) > 1 else "Résumé non disponible"
        return title.strip(), summary.strip()
        
