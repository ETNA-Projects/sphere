export async function sendResumeFile(file: File, lang: string = "fr") {
  const formData = new FormData();
  formData.append("file", file);
  formData.append("language", lang);

  try {
    const res = await fetch("http://127.0.0.1:8090/api/resume", {
      method: "POST",
      body: formData,
      credentials: "include",
      headers: {
        Accept: "application/json",
      },
    });

    if (!res.ok) {
      const error = await res
        .json()
        .catch(() => ({ message: "Erreur serveur" }));
      throw new Error(error.message || "Erreur serveur");
    }

    return await res.json();
  } catch (error) {
    console.error("Error sending resume:", error);
    throw error;
  }
}
