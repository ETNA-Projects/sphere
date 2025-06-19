import { NextRequest, NextResponse } from "next/server";

export async function GET(req: NextRequest, { params }: { params: { quizId: string } }) {
  try {
    const accessToken = req.headers.get("x-access-token");
    const backendRes = await fetch(`http://127.0.0.1:8090/api/quiz/${params.quizId}`, {
      method: "GET",
      headers: {
        "Accept": "application/json",
        ...(accessToken ? { Authorization: `Bearer ${accessToken}` } : {}),
      },
      credentials: "include",
    });
    const data = await backendRes.text();
    return new NextResponse(data, {
      status: backendRes.status,
      headers: { "Content-Type": "application/json" },
    });
  } catch (e) {
    return NextResponse.json({ error: "Erreur lors de la récupération du quiz" }, { status: 500 });
  }
} 