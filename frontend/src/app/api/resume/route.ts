import { NextRequest, NextResponse } from "next/server";

export async function POST(req: NextRequest) {
  try {
    const formData = await req.formData();
    const file = formData.get("file");
    const language = formData.get("language") || "fr";

    if (!file || typeof file === "string") {
      return NextResponse.json({ error: "Aucun fichier reçu" }, { status: 400 });
    }

    // Récupère le token d'authentification envoyé par le front (header personnalisé)
    const accessToken = req.headers.get("x-access-token");

    const backendForm = new FormData();
    backendForm.append("file", file);
    backendForm.append("language", language);

    const backendRes = await fetch("http://127.0.0.1:8090/api/resume", {
      method: "POST",
      body: backendForm,
      headers: {
        Accept: "application/json",
        ...(accessToken ? { Authorization: `Bearer ${accessToken}` } : {}),
      },
      credentials: "include",
    });

    const data = await backendRes.json();
    return NextResponse.json(data, { status: backendRes.status });
  } catch (e) {
    return NextResponse.json({ error: "Erreur lors de la génération du résumé" }, { status: 500 });
  }
} 