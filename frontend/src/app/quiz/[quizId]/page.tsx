"use client";

import { useEffect, useState } from "react";
import { useRouter, useParams } from "next/navigation";

interface QuizQuestion {
  question: string;
  choices: string[];
  answer: string;
}

interface QuizData {
  questions: QuizQuestion[];
}

export default function QuizInteractivePage() {
  const { quizId } = useParams<{ quizId: string }>();
  const [quiz, setQuiz] = useState<QuizData | null>(null);
  const [current, setCurrent] = useState(0);
  const [selected, setSelected] = useState<string | null>(null);
  const [answers, setAnswers] = useState<string[]>([]);
  const [showResult, setShowResult] = useState(false);
  const [score, setScore] = useState(0);

  useEffect(() => {
    async function fetchQuiz() {
      const accessToken = localStorage.getItem("access_token");
      const res = await fetch(`/api/quiz/${quizId}`, {
        headers: {
          ...(accessToken ? { "x-access-token": accessToken } : {}),
        },
      });
      if (res.ok) {
        const data = await res.json();
        setQuiz(typeof data === "string" ? JSON.parse(data) : data);
      }
    }
    fetchQuiz();
  }, [quizId]);

  if (!quiz) {
    return <div className="p-6 max-w-2xl mx-auto">Chargement du quiz...</div>;
  }

  const handleValidate = () => {
    if (selected == null) return;
    setAnswers((prev) => [...prev, selected]);
    setSelected(null);
    if (current + 1 < quiz.questions.length) {
      setCurrent(current + 1);
    } else {
      // Calcul du score
      let s = 0;
      quiz.questions.forEach((q, i) => {
        if (answers[i] === q.answer) s++;
      });
      if (selected === quiz.questions[current].answer) s++;
      setScore(s);
      setShowResult(true);
    }
  };

  if (showResult) {
    return (
      <div className="p-6 max-w-2xl mx-auto text-center">
        <h2 className="text-2xl font-bold mb-4">Résultat du quiz</h2>
        <p className="mb-4">Score : {score} / {quiz.questions.length}</p>
        <div className="text-left mx-auto max-w-lg">
          {quiz.questions.map((q, i) => (
            <div key={i} className="mb-4">
              <div className="font-medium">{i + 1}. {q.question}</div>
              <div>Votre réponse : <span className={answers[i] === q.answer ? "text-green-700" : "text-red-700"}>{answers[i]}</span></div>
              <div>Bonne réponse : <span className="text-green-700">{q.answer}</span></div>
            </div>
          ))}
        </div>
      </div>
    );
  }

  const q = quiz.questions[current];

  return (
    <div className="p-6 max-w-2xl mx-auto">
      <h2 className="text-2xl font-bold mb-6">Question {current + 1} / {quiz.questions.length}</h2>
      <div className="mb-4 font-medium">{q.question}</div>
      <ul className="mb-6">
        {q.choices.map((choice, i) => (
          <li key={i} className="mb-2">
            <label className="flex items-center gap-2 cursor-pointer">
              <input
                type="radio"
                name="choice"
                value={choice}
                checked={selected === choice}
                onChange={() => setSelected(choice)}
                className="accent-blue-600"
              />
              {choice}
            </label>
          </li>
        ))}
      </ul>
      <button
        className="px-6 py-2 bg-blue-500 text-white rounded hover:bg-blue-600 disabled:opacity-50"
        onClick={handleValidate}
        disabled={selected == null}
      >
        {current + 1 === quiz.questions.length ? "Voir le résultat" : "Valider et passer à la suivante"}
      </button>
    </div>
  );
} 