from datetime import datetime
from reportlab.platypus import Paragraph, Spacer, HRFlowable
from reportlab.platypus import SimpleDocTemplate
from reportlab.lib.pagesizes import A4
from reportlab.lib.units import mm
from reportlab.lib.styles import getSampleStyleSheet
from io import BytesIO
import logging
from typing import Optional, Any

logger = logging.getLogger(__name__)

def create_header(generator, title: str = "📚 Document PDF") -> list:
    """Crée un en-tête moderne avec titre et ligne de séparation"""
    elements = []

    header = Paragraph(title, generator.header_style)
    elements.append(header)

    try:
        line = HRFlowable(
            width="100%",
            thickness=1,
            color=generator.colors['accent'],
            spaceBefore=2 * mm,
            spaceAfter=6 * mm
        )
        elements.append(line)
    except Exception as e:
        logger.warning(f"⚠️ Ligne de séparation échouée : {e}")
        elements.append(Spacer(1, 4 * mm))

    return elements

def create_metadata(generator, item_count: int, label: str = "éléments") -> Paragraph:
    """Crée un bloc de métadonnées"""
    current_time = datetime.utcnow().strftime("%d/%m/%Y à %H:%M UTC")
    metadata_text = f"📅 Généré le {current_time} • {item_count} {label} • Format A4"
    return Paragraph(metadata_text, generator.metadata_style)

def create_footer(generator) -> Paragraph:
    """Crée un pied de page stylisé"""
    footer_text = "✨ Document généré par Sphere IA"
    return Paragraph(footer_text, generator.metadata_style)

def format_mathematical_text(text: str) -> str:
    """Applique un formatage typographique simple à un texte mathématique"""
    if not text:
        return ""

    try:
        simple_replacements = {
            ' x ': ' <i>x</i> ',
            ' f ': ' <i>f</i> ',
            ' R ': ' <b>ℝ</b> ',
            'dans R': 'dans <b>ℝ</b>',
            '= 0': ' = <b>0</b>',
        }

        for original, replacement in simple_replacements.items():
            text = text.replace(original, replacement)

    except Exception as e:
        logger.warning(f"⚠️ Échec du formatage mathématique : {e}")
    
    return text

def create_simple_fallback_pdf(
    items: list,
    title_key: str = "title",
    content_key: str = "instruction",
    title: str = "Document",
    fallback_label: str = "Élément",
    title_style: Optional[Any] = None,
    content_style: Optional[Any] = None
) -> BytesIO:
    """
    Génère un PDF de secours minimaliste, basé sur des dictionnaires.
    Permet de personnaliser les clés et styles.
    """
    logger.info("📄 Création du PDF de secours")
    buffer = BytesIO()

    try:
        doc = SimpleDocTemplate(buffer, pagesize=A4)
        styles = getSampleStyleSheet()
        title_style = title_style or styles['Heading2']
        content_style = content_style or styles['Normal']

        story = [
            Paragraph(title, styles['Title']),
            Spacer(1, 5 * mm)
        ]

        for idx, item in enumerate(items, start=1):
            item_title = item.get(title_key, f"{fallback_label} {idx}")
            item_content = item.get(content_key, "")

            story.append(Paragraph(f"{idx}. {item_title}", title_style))
            if item_content:
                story.append(Paragraph(item_content, content_style))
            story.append(Spacer(1, 3 * mm))

        doc.build(story)
        buffer.seek(0)
        logger.info("✅ PDF de secours généré")
        return buffer

    except Exception as e:
        logger.error(f"❌ Échec du PDF de secours : {e}")
        buffer = BytesIO()
        doc = SimpleDocTemplate(buffer, pagesize=A4)
        story = [Paragraph("Erreur de génération PDF", getSampleStyleSheet()['Title'])]
        doc.build(story)
        buffer.seek(0)
        return buffer
