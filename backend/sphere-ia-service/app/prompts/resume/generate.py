def build_summary_prompt(text: str, lang: str) -> str:
    if lang == "fr":
        return f"""
Tu es un assistant IA spécialisé dans la compréhension de documents. Résume le contenu ci-dessous de manière claire, fidèle et concise, en français.

Retourne uniquement un objet JSON avec la structure suivante, sans texte additionnel ni balises Markdown :

{{
  \"summary\": \"Le résumé ici...\"
}}

Contenu :
{text}
"""
    elif lang == "en":
        return f"""
You are an AI assistant specialized in understanding documents. Summarize the content below clearly, accurately, and concisely in English.

Return only a JSON object with the following structure, without any extra text or Markdown:

{{
  \"summary\": \"The summary here...\"
}}

Content:
{text}
"""
    else:
        raise ValueError("Langue non prise en charge")
