"use client";

import { useState } from "react";
import { sendQuizFile } from "@/services/quiz.service";
import { toast } from "sonner";
import { useRouter } from "next/navigation";

interface QuizQuestion {
  question: string;
  choices: string[];
  answer: string;
}

interface QuizResult {
  questions: QuizQuestion[];
  quizId: number;
}

export default function QuizPage() {
  const [file, setFile] = useState<File | null>(null);
  const [quizId, setQuizId] = useState<number | null>(null);
  const [isLoading, setIsLoading] = useState(false);
  const [lang, setLang] = useState("fr");
  const router = useRouter();

  const handleSubmit = async () => {
    if (!file) {
      toast.error("Veuillez sélectionner un fichier");
      return;
    }
    setIsLoading(true);
    try {
      const res = await sendQuizFile(file, lang);
      setQuizId(res.quizId);
      toast.success("Quiz généré avec succès");
    } catch (error) {
      toast.error(error instanceof Error ? error.message : "Une erreur est survenue");
    } finally {
      setIsLoading(false);
    }
  };

  return (
    <div className="p-6 max-w-2xl mx-auto">
      <h2 className="text-2xl font-bold mb-6">📝 Générer un quiz à partir d'un PDF</h2>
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
          {isLoading ? "Génération en cours..." : "Générer le quiz"}
        </button>
      </div>
      {quizId && (
        <div className="mt-8 p-4 bg-gray-50 rounded-lg text-center">
          <h3 className="text-lg font-semibold mb-4">Quiz généré !</h3>
          <button
            className="px-6 py-2 bg-green-600 text-white rounded hover:bg-green-700"
            onClick={() => router.push(`/quiz/${quizId}`)}
          >
            Commencer le quiz interactif
          </button>
        </div>
      )}
    </div>
  );
} 