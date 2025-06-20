export async function sendQuizFile(file: File, lang: string = "fr") {
  const formData = new FormData();
  formData.append("file", file);
  formData.append("language", lang);

  // Récupère le token du localStorage
  const accessToken = localStorage.getItem("access_token");

  try {
    const res = await fetch("/api/quiz", {
      method: "POST",
      body: formData,
      credentials: "include",
      headers: {
        Accept: "application/json",
        ...(accessToken ? { "x-access-token": accessToken } : {}),
      },
    });

    if (!res.ok) {
      if (res.status === 401) {
        throw new Error(
          "Vous devez être connecté pour utiliser cette fonctionnalité."
        );
      }
      const error = await res
        .json()
        .catch(() => ({ message: "Erreur serveur" }));
      throw new Error(error.message || "Erreur serveur");
    }

    return await res.json();
  } catch (error) {
    console.error("Error sending quiz:", error);
    throw error;
  }
}
