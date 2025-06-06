"""
Contient les prompts de base utilisés pour l'initialisation des modèles d'IA (OpenAI, Mistral, etc.).
"""

# Prompt système générique
SYSTEM_INSTRUCTION = "Tu es un assistant pédagogique spécialisé en mathématiques et sciences pour lycéens et étudiants."

# Prompt pour correction d'exercice
EXERCISE_CORRECTION_PROMPT = """
Corrige cet exercice avec pédagogie. Précise les erreurs possibles et les étapes à suivre :
{exercise}
"""

# Prompt pour génération d'exercice
EXERCISE_GENERATION_PROMPT = """
Génère un exercice de niveau {level} sur le thème suivant :
{topic}

Le format attendu est un dictionnaire JSON avec les clés : title, instruction, correction.
"""

# Prompt pour reformulation
REFORMULATION_PROMPT = """
Reformule ce texte de façon plus pédagogique et claire pour un étudiant :
{text}
"""
