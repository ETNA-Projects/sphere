"use client";

import { useState } from "react";
import { sendResumeFile } from "@/services/resume.service";
import { toast } from "sonner";

export default function ResumePage() {
  const [file, setFile] = useState<File | null>(null);
  const [result, setResult] = useState<{ title: string; summary: string } | null>(null);
  const [isLoading, setIsLoading] = useState(false);
  const [lang, setLang] = useState("fr");

  const handleSubmit = async () => {
    if (!file) {
      toast.error("Veuillez sélectionner un fichier");
      return;
    }

    setIsLoading(true);
    try {
      const res = await sendResumeFile(file, lang);
      setResult(res);
      toast.success("Résumé généré avec succès");
    } catch (error) {
      toast.error(error instanceof Error ? error.message : "Une erreur est survenue");
    } finally {
      setIsLoading(false);
    }
  };

  return (
    <div className="p-6 max-w-2xl mx-auto">
      <h2 className="text-2xl font-bold mb-6">🧠 Générer un résumé de cours</h2>
      
      <div className="space-y-4">
        <div>
          <label className="block text-sm font-medium mb-2">Langue</label>
          <select
            value={lang}
            onChange={(e) => setLang(e.target.value)}
            className="w-full p-2 border rounded"
          >
            <option value="fr">Français</option>
            <option value="en">English</option>
          </select>
        </div>

        <div>
          <label className="block text-sm font-medium mb-2">Fichier</label>
          <input
            type="file"
            onChange={(e) => setFile(e.target.files?.[0] || null)}
            className="w-full p-2 border rounded"
            accept=".pdf,.doc,.docx,.txt"
          />
        </div>

        <button
          className="w-full px-4 py-2 bg-blue-500 text-white rounded hover:bg-blue-600 disabled:opacity-50"
          onClick={handleSubmit}
          disabled={isLoading || !file}
        >
          {isLoading ? "Génération en cours..." : "Générer le résumé"}
        </button>
      </div>

      {result && (
        <div className="mt-8 p-4 bg-gray-50 rounded-lg">
          <h3 className="text-lg font-semibold mb-2">📘 {result.title}</h3>
          <p className="whitespace-pre-wrap">{result.summary}</p>
        </div>
      )}
    </div>
  );
}
