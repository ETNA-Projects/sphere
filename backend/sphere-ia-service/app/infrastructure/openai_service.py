from openai import OpenAI, APIError, RateLimitError, Timeout
from app.config.settings import settings
import json, re

client = OpenAI(api_key=settings.OPENAI_API_KEY)

def ask_openai_json(prompt: str) -> dict:
    try:
        response = ask_openai_raw(prompt)
        cleaned = re.sub(r"^```json\s*|\s*```$", "", response.strip(), flags=re.IGNORECASE)
        return json.loads(cleaned)
    except json.JSONDecodeError:
        raise ValueError(f"Réponse non JSON : {response}")
    except Exception as e:
        raise RuntimeError(f"Erreur lors de l'appel à l'API OpenAI : {e}")

def ask_openai_raw(prompt: str) -> str:
    try:
        response = client.chat.completions.create(
            model="gpt-4o",
            messages=[
                {"role": "system", "content": "Tu es un assistant pédagogique."},
                {"role": "user", "content": prompt}
            ],
            temperature=0.7
        )
        return response.choices[0].message.content.strip()
    except (APIError, RateLimitError, Timeout) as e:
        raise RuntimeError(f"Erreur réseau ou quota OpenAI : {e}")
