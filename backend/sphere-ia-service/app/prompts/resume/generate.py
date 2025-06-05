def build_summary_prompt(text: str, lang: str) -> str:
    if lang == "fr":
        return f"""
Tu es un assistant IA spécialisé dans la compréhension de documents. Résume le contenu ci-dessous de manière claire, fidèle et concise, en français.

Contenu :
{text}

Retourne uniquement le résumé, sans introduction, sans conclusion, sans remarques, et sans balises JSON.
"""
    elif lang == "en":
        return f"""
You are an AI assistant specialized in understanding documents. Summarize the content below clearly, accurately, and concisely in English.

Content:
{text}

Return only the summary, without any introduction, conclusion, remarks, or JSON formatting.
"""
    else:
        raise ValueError("Langue non prise en charge")
