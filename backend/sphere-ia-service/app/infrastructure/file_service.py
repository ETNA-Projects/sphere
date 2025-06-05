# app/infrastructure/file_service.py
from fastapi import UploadFile, HTTPException
import fitz  # alias de PyMuPDF

MAX_FILE_SIZE = 100 * 1024 * 1024  # 10 Mo

async def extract_text_from_file(file: UploadFile) -> str:
    content = await file.read()
    if len(content) > MAX_FILE_SIZE:
        raise HTTPException(status_code=400, detail="Fichier trop volumineux")
    return extract_text_from_pdf_bytes(content)

def extract_text_from_pdf_bytes(pdf_bytes: bytes) -> str:
    text = ""
    with fitz.open(stream=pdf_bytes, filetype="pdf") as doc:
        for page in doc:
            text += page.get_text()
    return text
