from reportlab.lib.pagesizes import A4
from reportlab.platypus import SimpleDocTemplate, Paragraph, Spacer, Table, TableStyle, PageBreak
from reportlab.lib.styles import getSampleStyleSheet, ParagraphStyle
from reportlab.lib.units import mm, cm
from reportlab.pdfbase import pdfmetrics
from reportlab.pdfbase.ttfonts import TTFont
from reportlab.lib.colors import HexColor, black, white
from reportlab.lib.enums import TA_LEFT, TA_CENTER, TA_JUSTIFY
from reportlab.platypus.flowables import HRFlowable
from io import BytesIO
import logging
import os
from datetime import datetime

logger = logging.getLogger(__name__)

class ModernPDFGenerator:
    def __init__(self):
        # 1. D'abord définir les couleurs
        self.setup_colors()
        # 2. Puis les polices
        self.setup_fonts()
        # 3. Puis les styles (qui dépendent des couleurs)
        self.styles = getSampleStyleSheet()
        self.setup_modern_styles()
    
    def setup_colors(self):
        """Définit la palette de couleurs moderne"""
        self.colors = {
            'primary': HexColor('#2c3e50'),      # Bleu foncé élégant
            'secondary': HexColor('#34495e'),     # Gris bleu
            'accent': HexColor('#3498db'),        # Bleu clair
            'success': HexColor('#27ae60'),       # Vert
            'text': HexColor('#2c3e50'),          # Texte principal
            'text_light': HexColor('#7f8c8d'),    # Texte secondaire
            'border': HexColor('#bdc3c7'),        # Bordures
            'background': HexColor('#ecf0f1')     # Fond léger
        }
    
    def setup_fonts(self):
        """Configure les polices avec fallback intelligent"""
        try:
            base_path = os.path.abspath(os.path.join(os.path.dirname(__file__), "../../fonts"))
            
            # Tentative de chargement DejaVu (meilleur pour les maths)
            dejavu_regular = os.path.join(base_path, "DejaVuSerif.ttf")
            dejavu_bold = os.path.join(base_path, "DejaVuSerif-Bold.ttf")
            
            if os.path.exists(dejavu_regular) and os.path.exists(dejavu_bold):
                pdfmetrics.registerFont(TTFont('DejaVu', dejavu_regular))
                pdfmetrics.registerFont(TTFont('DejaVu-Bold', dejavu_bold))
                self.font_family = 'DejaVu'
                self.font_bold = 'DejaVu-Bold'
                logger.info("✅ DejaVu fonts loaded successfully")
            else:
                self.font_family = 'Helvetica'
                self.font_bold = 'Helvetica-Bold'
                logger.info("📝 Using Helvetica fonts (fallback)")
                
        except Exception as e:
            logger.warning(f"⚠️ Font loading failed: {e}, using Helvetica")
            self.font_family = 'Helvetica'
            self.font_bold = 'Helvetica-Bold'
    
    def setup_modern_styles(self):
        """Styles modernes et élégants"""
        
        # Style pour le titre principal
        self.header_style = ParagraphStyle(
            'ModernHeader',
            parent=self.styles['Title'],
            fontName=self.font_bold,
            fontSize=20,  # Réduit pour éviter les problèmes
            textColor=self.colors['primary'],
            spaceAfter=6*mm,
            alignment=TA_CENTER,
            leading=24
        )
        
        # Style pour les sous-titres d'exercices
        self.exercise_title_style = ParagraphStyle(
            'ExerciseTitle',
            parent=self.styles['Heading2'],
            fontName=self.font_bold,
            fontSize=11,  # Police plus petite
            textColor=self.colors['primary'],
            spaceAfter=3*mm,
            spaceBefore=3*mm,
            leftIndent=0,
            leading=13
        )
        
        # Style pour les instructions avec justification
        self.instruction_style = ParagraphStyle(
            'ModernInstruction',
            parent=self.styles['Normal'],
            fontName=self.font_family,
            fontSize=9,  # Police plus petite pour plus de contenu
            textColor=self.colors['text'],
            spaceAfter=5*mm,
            leftIndent=3*mm,
            rightIndent=2*mm,
            alignment=TA_JUSTIFY,
            leading=11,
            firstLineIndent=0
        )
        
        # Style pour les métadonnées
        self.metadata_style = ParagraphStyle(
            'Metadata',
            parent=self.styles['Normal'],
            fontName=self.font_family,
            fontSize=8,
            textColor=self.colors['text_light'],
            alignment=TA_CENTER,
            spaceAfter=3*mm,
            leading=9
        )
        
        # Style pour les numéros d'exercices
        self.number_style = ParagraphStyle(
            'ExerciseNumber',
            parent=self.styles['Normal'],
            fontName=self.font_bold,
            fontSize=12,
            textColor=white,  # Texte blanc sur fond coloré
            alignment=TA_CENTER,
            leading=14
        )

def generate_exercises_pdf(exercises: list[dict]) -> BytesIO:
    """Génère un PDF moderne et élégant"""
    logger.info(f"🎨 Generating modern PDF for {len(exercises)} exercises")
    
    buffer = BytesIO()
    
    try:
        generator = ModernPDFGenerator()
        
        # Configuration du document avec marges optimisées
        doc = SimpleDocTemplate(
            buffer,
            pagesize=A4,
            rightMargin=15*mm,
            leftMargin=15*mm,
            topMargin=18*mm,
            bottomMargin=18*mm,
            title="Fiche d'exercices"
        )
        
        story = []
        
        # === EN-TÊTE MODERNE ===
        story.extend(create_header(generator))
        
        # === MÉTADONNÉES ===
        story.append(create_metadata(generator, len(exercises)))
        
        # === EXERCICES ===
        for idx, exercise in enumerate(exercises, start=1):
            story.extend(create_exercise_block(generator, exercise, idx))
            
            # Saut de page tous les 4 exercices (optimisé)
            if idx % 4 == 0 and idx < len(exercises):
                story.append(PageBreak())
        
        # === PIED DE PAGE ===
        story.append(Spacer(1, 8*mm))
        story.append(create_footer(generator))
        
        doc.build(story)
        buffer.seek(0)
        logger.info(f"✅ Modern PDF generated: {len(buffer.getvalue())} bytes")
        return buffer
        
    except Exception as e:
        logger.error(f"❌ Modern PDF generation failed: {e}", exc_info=True)
        return create_simple_fallback_pdf(exercises)

def create_header(generator) -> list:
    """Crée un en-tête moderne avec design"""
    elements = []
    
    # Titre principal avec style
    header_text = "📚 Fiche d'Exercices Mathématiques"
    header = Paragraph(header_text, generator.header_style)
    elements.append(header)
    
    # Ligne de séparation élégante
    try:
        line = HRFlowable(
            width="100%", 
            thickness=1, 
            color=generator.colors['accent'],
            spaceBefore=2*mm,
            spaceAfter=6*mm
        )
        elements.append(line)
    except Exception as e:
        logger.warning(f"Line creation failed: {e}")
        elements.append(Spacer(1, 4*mm))
    
    return elements

def create_metadata(generator, exercise_count) -> Paragraph:
    """Crée une section métadonnées"""
    current_time = datetime.utcnow().strftime("%d/%m/%Y à %H:%M UTC")
    metadata_text = f"📅 Généré le {current_time} • {exercise_count} exercices • Format A4"
    return Paragraph(metadata_text, generator.metadata_style)

def create_exercise_block(generator, exercise, idx) -> list:
    """Crée un bloc exercice moderne simplifié"""
    elements = []
    
    title = exercise.get("title", f"Exercice {idx}")
    instruction = exercise.get("instruction", "")
    
    try:
        # === NUMÉRO ET TITRE SUR FOND COLORÉ ===
        
        # Numéro de l'exercice
        number_cell = Paragraph(f"<b>{idx}</b>", generator.number_style)
        
        # Titre de l'exercice
        title_cell = Paragraph(f"<b>{title}</b>", generator.exercise_title_style)
        
        # Tableau pour mise en page
        header_data = [[number_cell, title_cell]]
        header_table = Table(
            header_data,
            colWidths=[10*mm, None],  # Colonne numéro plus petite
            style=TableStyle([
                # Style du numéro (cellule colorée)
                ('BACKGROUND', (0, 0), (0, 0), generator.colors['accent']),
                ('TEXTCOLOR', (0, 0), (0, 0), white),
                ('ALIGN', (0, 0), (0, 0), 'CENTER'),
                ('VALIGN', (0, 0), (0, 0), 'MIDDLE'),
                ('LEFTPADDING', (0, 0), (0, 0), 2*mm),
                ('RIGHTPADDING', (0, 0), (0, 0), 2*mm),
                ('TOPPADDING', (0, 0), (0, 0), 1.5*mm),
                ('BOTTOMPADDING', (0, 0), (0, 0), 1.5*mm),
                
                # Style du titre
                ('BACKGROUND', (1, 0), (1, 0), generator.colors['background']),
                ('TEXTCOLOR', (1, 0), (1, 0), generator.colors['primary']),
                ('ALIGN', (1, 0), (1, 0), 'LEFT'),
                ('VALIGN', (1, 0), (1, 0), 'MIDDLE'),
                ('LEFTPADDING', (1, 0), (1, 0), 3*mm),
                ('TOPPADDING', (1, 0), (1, 0), 1.5*mm),
                ('BOTTOMPADDING', (1, 0), (1, 0), 1.5*mm),
                
                # Bordures
                ('GRID', (0, 0), (-1, -1), 0.5, generator.colors['border']),
            ])
        )
        
        elements.append(header_table)
        elements.append(Spacer(1, 2*mm))
        
    except Exception as e:
        logger.error(f"Header creation failed for exercise {idx}: {e}")
        # Fallback simple
        simple_title = Paragraph(f"<b>{idx}. {title}</b>", generator.exercise_title_style)
        elements.append(simple_title)
    
    # === INSTRUCTIONS ===
    try:
        if instruction and instruction.strip():
            formatted_instruction = format_mathematical_text(instruction)
            instruction_para = Paragraph(formatted_instruction, generator.instruction_style)
            elements.append(instruction_para)
        else:
            no_instruction = Paragraph(
                "<i>🔍 Aucune instruction spécifiée.</i>", 
                generator.instruction_style
            )
            elements.append(no_instruction)
    except Exception as e:
        logger.error(f"Instruction creation failed for exercise {idx}: {e}")
        fallback_text = Paragraph("Instruction non disponible.", generator.instruction_style)
        elements.append(fallback_text)
    
    # Espacement
    elements.append(Spacer(1, 6*mm))
    
    return elements

def format_mathematical_text(text: str) -> str:
    """Améliore le formatage du texte mathématique"""
    if not text:
        return ""
    
    formatted = text
    
    # Formatage simple et sûr
    try:
        # Variables mathématiques en italique
        simple_replacements = {
            ' x ': ' <i>x</i> ',
            ' f ': ' <i>f</i> ',
            ' R ': ' <b>ℝ</b> ',
            'dans R': 'dans <b>ℝ</b>',
            '= 0': ' = <b>0</b>',
        }
        
        for original, replacement in simple_replacements.items():
            formatted = formatted.replace(original, replacement)
            
    except Exception as e:
        logger.warning(f"Text formatting failed: {e}")
        return text
    
    return formatted

def create_footer(generator) -> Paragraph:
    """Crée un pied de page élégant"""
    footer_text = "✨ Document généré par Sphere IA"
    return Paragraph(footer_text, generator.metadata_style)

def create_simple_fallback_pdf(exercises) -> BytesIO:
    """PDF de fallback ultra-simple en cas d'erreur"""
    logger.info("Creating simple fallback PDF")
    buffer = BytesIO()
    
    try:
        doc = SimpleDocTemplate(buffer, pagesize=A4)
        styles = getSampleStyleSheet()
        
        story = [
            Paragraph("Fiche d'Exercices", styles['Title']),
            Spacer(1, 5*mm)
        ]
        
        for idx, exercise in enumerate(exercises, start=1):
            title = exercise.get("title", f"Exercice {idx}")
            instruction = exercise.get("instruction", "")
            
            story.append(Paragraph(f"{idx}. {title}", styles['Heading2']))
            if instruction:
                story.append(Paragraph(instruction, styles['Normal']))
            story.append(Spacer(1, 3*mm))
        
        doc.build(story)
        buffer.seek(0)
        logger.info("✅ Fallback PDF created successfully")
        
    except Exception as e:
        logger.error(f"Even fallback PDF failed: {e}")
        # PDF ultra-minimal
        buffer = BytesIO()
        doc = SimpleDocTemplate(buffer, pagesize=A4)
        story = [Paragraph("Erreur de génération PDF", getSampleStyleSheet()['Title'])]
        doc.build(story)
        buffer.seek(0)
    
    return buffer