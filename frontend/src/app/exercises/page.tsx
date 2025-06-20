"use client";
import { useState } from "react";
import { sendExerciseFile } from "@/services/exercise.service";
import { toast } from "sonner";
export default function ExercisePage() {
  const [file, setFile] = useState<File | null>(null);
  const [result, setResult] = useState<{ pdfUrl: string } | null>(null);
  const [isLoading, setIsLoading] = useState(false);
  const [lang, setLang] = useState("fr");
  const handleSubmit = async () => {
    if (!file) {
      toast.error("Veuillez sélectionner un fichier");
      return;
    }
    setIsLoading(true);
    try {
      await sendExerciseFile(file, lang);
      setFile(null);
      toast.success("Exercice généré et téléchargé avec succès");
    } catch (error) {
      toast.error(error instanceof Error ? error.message : "Une erreur est survenue");
    } finally {
      setIsLoading(false);
    }
  };
  return (
    <div className="p-6 max-w-2xl mx-auto">
      <h2 className="text-2xl font-bold mb-6">📝 Générer un exercice à partir d'un PDF</h2>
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
            accept=".pdf"
          />
        </div>
        <button
          className="w-full px-4 py-2 bg-blue-500 text-white rounded hover:bg-blue-600 disabled:opacity-50"
          onClick={handleSubmit}
          disabled={isLoading || !file}
        >
          {isLoading ? "Génération en cours..." : "Générer l'exercice"}
        </button>
      </div>
      {result && (
        <div className="mt-8 p-4 bg-gray-50 rounded-lg">
          <h3 className="text-lg font-semibold mb-2">📄 PDF généré</h3>
          <a href={result.pdfUrl} target="_blank" rel="noopener noreferrer" className="text-blue-600 underline">Télécharger le PDF d'exercice</a>
        </div>
      )}
    </div>
  );
} 