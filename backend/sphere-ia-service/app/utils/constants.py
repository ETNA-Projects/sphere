"""
Fichier central des constantes utilisées dans tout le projet Sphere.
"""

# === INFOS GÉNÉRALES === #
APP_NAME = "Sphere IA"
APP_VERSION = "1.0.0"
DEFAULT_LANGUAGE = "fr"
DEFAULT_ENCODING = "utf-8"

# === FORMATS === #
PDF_PAGE_SIZE = "A4"
PDF_MARGIN_MM = 15
PDF_SPACING_MM = 6
DATETIME_FORMAT = "%d/%m/%Y à %H:%M UTC"

# === MODELS OPENAI === #
OPENAI_4O_MODEL = "gpt-4o"
OPENAI_4O_MINI_MODEL = "gpt-4o-mini"
OPENAI_3_5_TURBO_MODEL = "gpt-3.5-turbo"

# === TEMPERATURE === #
OPENAI_TEMPERATURE = 0.7

# === API ET ERREURS === #
ERROR_MESSAGE_OPENAI = "Erreur lors de l'appel à l'API OpenAI"
ERROR_MESSAGE_JSON = "Réponse non JSON : {content}"
ERROR_NETWORK_OR_LIMIT = "Erreur réseau ou quota OpenAI : {error}"

# === CHEMINS FONTS === #
FONTS_DIR = "app/fonts"
FONT_DEFAULT = "DejaVuSerif.ttf"
FONT_BOLD = "DejaVuSerif-Bold.ttf"
FALLBACK_FONT = "Helvetica"

# === PDF TEXTS === #
PDF_HEADER_TEXT = "📚 Fiche d'Exercices Mathématiques"
PDF_FOOTER_TEXT = "✨ Document généré par Sphere IA"
PDF_NO_INSTRUCTION_TEXT = "<i>🔍 Aucune instruction spécifiée.</i>"
PDF_INSTRUCTION_ERROR_TEXT = "Instruction non disponible."

# === LIMITES OU CONTRAINTES === #
MAX_EXERCISES_PER_PAGE = 4
MAX_CHARACTERS_EXERCISE = 1000
LANG_FR = "fr"
LANG_EN = "en"
SUPPORTED_LANGUAGES = [LANG_FR, LANG_EN]
MAX_FILE_SIZE = 100 * 1024 * 1024  # 10 Mo
OPENAI_TIMEOUT = 30
OPENAI_MAX_RETRIES = 3
OPENAI_RETRY_DELAY = 1.0

# === COULEURS (si besoin dans d'autres contextes que PDF) === #
COLORS = {
    "primary": "#2c3e50",
    "secondary": "#34495e",
    "accent": "#3498db",
    "success": "#27ae60",
    "text": "#2c3e50",
    "text_light": "#7f8c8d",
    "border": "#bdc3c7",
    "background": "#ecf0f1",
    "white": "#FFFFFF"
}
