from reportlab.lib.styles import getSampleStyleSheet, ParagraphStyle
from reportlab.lib.units import mm
from reportlab.pdfbase import pdfmetrics
from reportlab.pdfbase.ttfonts import TTFont
from reportlab.lib.colors import HexColor, white  # AJOUT: import white
from reportlab.lib.enums import TA_CENTER, TA_JUSTIFY
import logging
import os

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
            'background': HexColor('#ecf0f1'),    # Fond léger
            'white': white                        # CORRECTION: ajouter white
        }
    
    def setup_fonts(self):
        """Configure les polices avec fallback intelligent"""
        try:
            base_path = os.path.abspath(os.path.join(os.path.dirname(__file__), "../../../fonts"))  # CORRECTION: chemin ajusté
            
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
            fontSize=20,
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
            fontSize=11,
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
            fontSize=9,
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
            textColor=self.colors['white'],  # CORRECTION: utiliser self.colors['white']
            alignment=TA_CENTER,
            leading=14
        )