def build_exercise_prompt(text: str, lang: str = "fr") -> str:
    if lang == "fr":
        return f"""
Tu es un assistant pédagogique. À partir du contenu ou de la consigne ci-dessous, génère une fiche de 5 exercices pédagogiques pour des étudiants.

Retourne uniquement un objet JSON avec la structure suivante, sans texte additionnel ni balises Markdown :

{{
  "exercises": [
    {{
      "title": "Titre de l'exercice 1",
      "instruction": "Consigne claire de l'exercice 1"
    }},
    {{
      "title": "Titre de l'exercice 2",
      "instruction": "Consigne claire de l'exercice 2"
    }},
    ...
  ]
}}

Contenu :
{text}
"""
    elif lang == "en":
        return f"""
You are an educational assistant. Based on the content or instruction below, generate 5 educational exercises for students.

Return only a JSON object with the following structure, without any extra text or Markdown:

{{
  "exercises": [
    {{
      "title": "Title of Exercise 1",
      "instruction": "Clear instruction for Exercise 1"
    }},
    {{
      "title": "Title of Exercise 2",
      "instruction": "Clear instruction for Exercise 2"
    }},
    ...
  ]
}}

Content:
{text}
"""
    else:
        raise ValueError("Langue non supportée")
