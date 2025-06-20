export async function sendExerciseFile(file: File, lang: string = "fr") {
  const formData = new FormData();
  formData.append("file", file);
  formData.append("lang", lang);
  const accessToken = localStorage.getItem("access_token");
  try {
    const res = await fetch("/api/exercise", {
      method: "POST",
      body: formData,
      credentials: "include",
      headers: {
        ...(accessToken ? { "x-access-token": accessToken } : {}),
      },
    });
    if (!res.ok) {
      if (res.status === 401) {
        throw new Error(
          "Vous devez être connecté pour utiliser cette fonctionnalité."
        );
      }
      throw new Error("Erreur serveur");
    }
    // Récupère le PDF en blob
    const blob = await res.blob();
    // Crée une URL temporaire pour le téléchargement
    const url = window.URL.createObjectURL(blob);
    // Déclenche le téléchargement
    const a = document.createElement("a");
    a.href = url;
    a.download = "exercises.pdf";
    document.body.appendChild(a);
    a.click();
    a.remove();
    window.URL.revokeObjectURL(url);
    return true;
  } catch (error) {
    console.error("Error sending exercise:", error);
    throw error;
  }
}
