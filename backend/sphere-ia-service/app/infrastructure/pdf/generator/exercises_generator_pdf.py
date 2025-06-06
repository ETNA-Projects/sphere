from io import BytesIO
from reportlab.platypus import SimpleDocTemplate, Spacer, PageBreak, Paragraph, Table, TableStyle
from reportlab.lib.pagesizes import A4
from reportlab.lib.units import mm
from app.infrastructure.pdf.generator.base_generator_pdf import ModernPDFGenerator
from app.infrastructure.pdf.generator.utils import (
    create_header,
    create_metadata,
    create_footer,
    create_simple_fallback_pdf,
    format_mathematical_text,
)
# CORRECTION: Support pour les 2 types d'entrée
from typing import Union, List, Dict
import logging

logger = logging.getLogger(__name__)

def generate_exercises_pdf(exercises_data: Union[List[Dict], object]) -> BytesIO:
    """Génère un PDF moderne - Compatible avec ExerciseList ou list[dict]"""
    
    # CORRECTION: Gérer les 2 formats d'entrée
    if hasattr(exercises_data, 'exercises'):
        # Format ExerciseList
        exercises = [
            {"title": ex.title, "instruction": ex.instruction} 
            for ex in exercises_data.exercises
        ]
    else:
        # Format list[dict] (votre format original)
        exercises = exercises_data
    
    logger.info(f"🎨 Génération du PDF avec {len(exercises)} exercices")
    buffer = BytesIO()

    try:
        generator = ModernPDFGenerator()

        doc = SimpleDocTemplate(
            buffer,
            pagesize=A4,
            rightMargin=15 * mm,
            leftMargin=15 * mm,
            topMargin=18 * mm,
            bottomMargin=18 * mm,
            title="Fiche d'exercices"
        )

        story = []
        # CORRECTION: passer le titre comme paramètre
        story.extend(create_header(generator, "📚 Fiche d'Exercices Mathématiques"))
        story.append(create_metadata(generator, len(exercises)))

        # CORRECTION: utiliser le format dict pour compatibilité
        for idx, exercise in enumerate(exercises, start=1):
            story.extend(create_exercise_block(generator, exercise, idx))
            if idx % 4 == 0 and idx < len(exercises):
                story.append(PageBreak())

        story.append(Spacer(1, 8 * mm))
        story.append(create_footer(generator))

        doc.build(story)
        buffer.seek(0)
        logger.info("✅ PDF généré avec succès")
        return buffer

    except Exception as e:
        logger.error(f"❌ Échec de la génération du PDF : {e}", exc_info=True)
        return create_simple_fallback_pdf(
            items=exercises,
            title="Fiche d'Exercices",
            fallback_label="Exercice",
            title_key="title",
            content_key="instruction"
        )

def create_exercise_block(generator: ModernPDFGenerator, exercise: Dict, idx: int) -> list:
    """Crée un bloc exercice moderne"""
    elements = []
    
    title = exercise.get("title", f"Exercice {idx}")
    instruction = exercise.get("instruction", "")

    try:
        # === NUMÉRO ET TITRE SUR FOND COLORÉ ===
        number_cell = Paragraph(f"<b>{idx}</b>", generator.number_style)
        title_cell = Paragraph(f"<b>{title}</b>", generator.exercise_title_style)

        header_data = [[number_cell, title_cell]]
        header_table = Table(
            header_data,
            colWidths=[10 * mm, None],
            style=TableStyle([
                # Style du numéro (cellule colorée)
                ('BACKGROUND', (0, 0), (0, 0), generator.colors['accent']),
                ('TEXTCOLOR', (0, 0), (0, 0), generator.colors['white']),
                ('ALIGN', (0, 0), (0, 0), 'CENTER'),
                ('VALIGN', (0, 0), (0, 0), 'MIDDLE'),
                ('LEFTPADDING', (0, 0), (0, 0), 2 * mm),
                ('RIGHTPADDING', (0, 0), (0, 0), 2 * mm),
                ('TOPPADDING', (0, 0), (0, 0), 1.5 * mm),
                ('BOTTOMPADDING', (0, 0), (0, 0), 1.5 * mm),

                # Style du titre
                ('BACKGROUND', (1, 0), (1, 0), generator.colors['background']),
                ('TEXTCOLOR', (1, 0), (1, 0), generator.colors['primary']),
                ('ALIGN', (1, 0), (1, 0), 'LEFT'),
                ('VALIGN', (1, 0), (1, 0), 'MIDDLE'),
                ('LEFTPADDING', (1, 0), (1, 0), 3 * mm),
                ('TOPPADDING', (1, 0), (1, 0), 1.5 * mm),
                ('BOTTOMPADDING', (1, 0), (1, 0), 1.5 * mm),

                # Bordures
                ('GRID', (0, 0), (-1, -1), 0.5, generator.colors['border']),
            ])
        )

        elements.append(header_table)
        elements.append(Spacer(1, 2 * mm))

    except Exception as e:
        logger.error(f"❌ Erreur création en-tête exercice {idx} : {e}")
        fallback_title = Paragraph(f"<b>{idx}. {title}</b>", generator.exercise_title_style)
        elements.append(fallback_title)

    # === INSTRUCTIONS ===
    try:
        if instruction and instruction.strip():
            formatted = format_mathematical_text(instruction)
            instruction_para = Paragraph(formatted, generator.instruction_style)
            elements.append(instruction_para)
        else:
            no_instruction = Paragraph(
                "<i>🔍 Aucune instruction spécifiée.</i>", 
                generator.instruction_style
            )
            elements.append(no_instruction)

    except Exception as e:
        logger.error(f"⚠️ Erreur de rendu instruction exercice {idx} : {e}")
        fallback_text = Paragraph("Instruction non disponible.", generator.instruction_style)
        elements.append(fallback_text)

    elements.append(Spacer(1, 6 * mm))
    return elements