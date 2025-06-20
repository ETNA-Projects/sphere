import { NextRequest } from "next/server";

export async function POST(req: NextRequest) {
  const formData = await req.formData();
  const file = formData.get("file");
  const lang = formData.get("lang") || "fr";
  const accessToken = req.headers.get("x-access-token");

  const backendForm = new FormData();
  backendForm.append("file", file);
  backendForm.append("lang", lang);

  const backendRes = await fetch("http://127.0.0.1:8090/exercise/generate", {
    method: "POST",
    body: backendForm,
    headers: {
      ...(accessToken ? { Authorization: `Bearer ${accessToken}` } : {}),
    },
  });

  const pdfBuffer = await backendRes.arrayBuffer();
  return new Response(pdfBuffer, {
    status: backendRes.status,
    headers: {
      "Content-Type": "application/pdf",
      "Content-Disposition": "attachment; filename=exercises.pdf",
    },
  });
} 