import React from "react";
import { createExercise } from "../services/exerciseService";
import type Exercise from "../types/exerciseType.ts";
import CodeBloc from "../components/CodeBloc.tsx"
import { useAuth } from "../context/AuthContext.tsx";
import Tags from "../components/Tag.tsx";

type StatusMessage = {
    msg: string;
    type: "info" | "success" | "error";
} | null;

export default function CreateExercise() {
    const [prompt, setPrompt] = React.useState("");
    const [loading, setLoading] = React.useState(false);
    const [solutionStatus, setSolutionStatus] = React.useState<StatusMessage>(null);
    const [testsStatus, setTestsStatus] = React.useState<StatusMessage>(null);
    const [exercise, setExercise] = React.useState<Exercise | null>(null);
    const { currentUser } = useAuth();
    const abortControllerRef = React.useRef<AbortController | null>(null);

    React.useEffect(() => {
        document.title = "Créer un exercice";
    }, []);

    const extractStreamedValue = (fullText: string, key: string): string => {
        const regex = new RegExp(`"${key}"\\s*:\\s*"`);
        const match = regex.exec(fullText);
        if (!match) return "";

        const startIndex = match.index + match[0].length;
        let result = "";

        for (let i = startIndex; i < fullText.length; i++) {
            const char = fullText[i];

            if (char === "\\") {
                const nextChar = fullText[i + 1];
                if (nextChar === "n") {
                    result += "\n";
                    i++;
                } else if (nextChar === "t") {
                    result += "\t";
                    i++;
                } else if (nextChar === '"') {
                    result += '"';
                    i++;
                } else if (nextChar === "\\") {
                    result += "\\";
                    i++;
                }
            } else if (char === '"') {
                break;
            } else {
                result += char;
            }
        }
        return result;
    };

    const extractTags = (fullText: string): string[] => {
        const regex = /"tags"\s*:\s*\[([^\]]*)\]/;
        const match = regex.exec(fullText);

        if (!match || !match[1]) return [];
        return match[1]
            .split(",")
            .map(s => s.trim().replace(/^"|"$/g, ''))
            .filter(s => s.length > 0);
    };

    const VALID_DIFFICULTIES = ["L1", "L2", "L3", "M1", "M2"] as const;
    const isDifficulty = (value: string): value is typeof VALID_DIFFICULTIES[number] => {
        return VALID_DIFFICULTIES.includes(value as any);
    };

    const handleGenerateStream = async () => {
        if (!currentUser) return;
        const controller = new AbortController();
        abortControllerRef.current = controller;
        setLoading(true);
        setExercise(null);
        setSolutionStatus({ msg: "Rédaction en cours...", type: "info" });
        setTestsStatus(null);

        let accumulatedJson = "";

        try {
            const response = await fetch('/teachers/stream/exercise', {
                method: 'POST',
                headers: { 'Content-Type': 'application/json' },
                body: JSON.stringify({ prompt: prompt })
            });

            if (!response.body) throw new Error("Pas de flux de réponse");

            const reader = response.body.getReader();
            const decoder = new TextDecoder();

            while (true) {
                const { done, value } = await reader.read();
                if (done) break;

                const chunk = decoder.decode(value, { stream: true });
                accumulatedJson += chunk;

                const diff = extractStreamedValue(accumulatedJson, "difficulty");
                const desc = extractStreamedValue(accumulatedJson, "description");
                const sig = extractStreamedValue(accumulatedJson, "signature");
                const sol = extractStreamedValue(accumulatedJson, "solution");
                const tags = extractTags(accumulatedJson);

                if (diff || desc || sig || sol) {
                    setExercise({
                        id: 0,
                        difficulty: isDifficulty(diff) ? diff : "L1",
                        description: desc || "Rédaction en cours...",
                        signature: sig || "",
                        solution: sol || "",
                        jUnit: "",
                        tags: tags,
                        hints: {},
                        creator: currentUser
                    }as Exercise);
                }
            }

            const finalExoData = {
                difficulty: extractStreamedValue(accumulatedJson, "difficulty"),
                description: extractStreamedValue(accumulatedJson, "description"),
                signature: extractStreamedValue(accumulatedJson, "signature"),
                solution: extractStreamedValue(accumulatedJson, "solution"),
                tags: extractTags(accumulatedJson),
                hints: {},
                jUnit: "",
                creator: currentUser,
                id: 0
            };

            await runValidationPipeline(finalExoData);

        } catch (error) {
            console.error("Erreur génération:", error);
            setSolutionStatus({ msg: "Erreur critique lors de la génération.", type: "error" });
            setLoading(false);
        }
    };

    const runValidationPipeline = async (exoData: any) => {
        setSolutionStatus({ msg: "Vérification de la compilation...", type: "info" });
        let validSolution = false;
        let attempts = 0;
        let currentSolution = exoData.solution;

        while (!validSolution && attempts < 3) {
            try {
                const res = await fetch("/teachers/verify-solution", {
                    method: "POST",
                    headers: { "Content-Type": "application/json" },
                    body: JSON.stringify({ solution: currentSolution })
                });
                const report = await res.json();

                if (report.success) {
                    validSolution = true;
                    setSolutionStatus({ msg: "Solution compilable et valide.", type: "success" });
                } else {
                    attempts++;
                    setSolutionStatus({
                        msg: `Erreur compilation. Tentative de correction ${attempts}/3...`,
                        type: "info"
                    });
                    currentSolution = await requestFix("SOLUTION", currentSolution, exoData.signature, report.message);

                    exoData.solution = currentSolution;
                    setExercise(prev => prev ? { ...prev, solution: currentSolution } : null);
                }
            } catch (e) {
                console.error(e);
                break;
            }
        }

        if (!validSolution) {
            setSolutionStatus({ msg: "Impossible de compiler la solution après 3 essais.", type: "error" });
            setLoading(false);
            return;
        }
        setTestsStatus({ msg: "Génération des tests JUnit...", type: "info" });
        try {
            const resTests = await fetch("/teachers/generate-tests", {
                method: "POST",
                headers: { "Content-Type": "application/json" },
                body: JSON.stringify(exoData)
            });
            if (!resTests.ok) {
                const errorText = await resTests.text();
                throw new Error("Erreur serveur (" + resTests.status + "): " + errorText);
            }
            const rawText = await resTests.text();
            console.log("Réponse brute du serveur (Tests):", rawText);
            const generatedData = JSON.parse(rawText)
            exoData.jUnit = generatedData.jUnit;
            exoData.hints = generatedData.hints;
            setExercise(prev => prev ? {
                ...prev,
                jUnit: generatedData.jUnit,
                hints: generatedData.hints
            } : null);
        } catch (e : any) {
            console.error("Détail de l'erreur génération tests :", e);
            setTestsStatus({ msg: "Erreur : " + e.message, type: "error" });
            setLoading(false);
            return;
        }
        setTestsStatus({ msg: "Vérification de la cohérence Solution/Tests...", type: "info" });
        let validTests = false;
        attempts = 0;
        let currentTests = exoData.jUnit;

        while (!validTests && attempts < 3) {
            try {
                const resFull = await fetch("/teachers/verify-full", {
                    method: "POST",
                    headers: { "Content-Type": "application/json" },
                    body: JSON.stringify({ solution: currentSolution, jUnit: currentTests, hints: exoData.hints })
                });
                const report = await resFull.json();

                if (report.success) {
                    validTests = true;
                    setTestsStatus({ msg: "Tests validés et fonctionnels.", type: "success" });
                } else {
                    attempts++;
                    setTestsStatus({
                        msg: `Analyse et correction intelligente (Tentative ${attempts}/3)...`,
                        type: "info"
                    });

                    try {
                        const fixRes = await fetch("/teachers/smart-fix", {
                            method: "POST",
                            headers: {"Content-Type": "application/json"},
                            body: JSON.stringify({
                                solution: currentSolution,
                                jUnit: currentTests,
                                errorMessage: report.message
                            })
                        });

                        const decision = await fixRes.json();
                        if (decision.target === "SOLUTION") {
                            console.log("L'IA a décidé de corriger la SOLUTION");
                            currentSolution = decision.fixedCode;
                            exoData.solution = currentSolution;
                            setExercise(prev => prev ? {...prev, solution: currentSolution} : null);
                        } else {
                            console.log("L'IA a décidé de corriger le TEST (mauvaise assertion probable)");
                            currentTests = decision.fixedCode;
                            exoData.jUnit = currentTests;
                            setExercise(prev => prev ? {...prev, jUnit: currentTests} : null);
                        }

                    } catch (e) {
                        console.error("Echec du smart-fix", e);
                        break;
                    }
                }
            } catch (e) {
                console.error(e);
                break;
            }
        }

        setLoading(false);
        if (!validTests) {
            setTestsStatus({ msg: "Attention : Les tests contiennent encore des incohérences.", type: "error" });
        }
    };

    const requestFix = async (type: "SOLUTION" | "JUNIT", currentCode: string, context: string, error: string) => {
        try {
            const res = await fetch("/teachers/fix-code", {
                method: "POST",
                headers: { "Content-Type": "application/json" },
                body: JSON.stringify({
                    codeType: type,
                    currentCode: currentCode,
                    contextCode: context,
                    errorMessage: error
                })
            });
            return await res.text();
        } catch (e) {
            console.error("Erreur fix-code", e);
            return currentCode;
        }
    };

    const sendExercise = async () => {
        if (!exercise) return;
        try {
            await createExercise(
                exercise.difficulty,
                exercise.description,
                exercise.signature,
                exercise.solution,
                exercise.jUnit,
                exercise.creator,
                exercise.hints,
                exercise.tags
            );
            alert("Exercice enregistré avec succès !");
        } catch (error) {
            console.error(error);
            alert("Erreur lors de l'enregistrement.");
        }
    }

    const StatusAlert = ({ status }: { status: StatusMessage }) => {
        if (!status) return null;
        const colorClass =
            status.type === "success" ? "bg-green-100 text-green-800 border-green-300" :
                status.type === "error" ? "bg-red-100 text-red-800 border-red-300" :
                    "bg-blue-100 text-blue-800 border-blue-300";

        return (
            <div className={`mt-2 p-3 rounded border text-sm font-medium animate-pulse-once ${colorClass}`}>
                {status.msg}
            </div>
        );
    };

    if (!currentUser) {
        return <div className="p-4">Veuillez vous connecter.</div>;
    }

    return (
        <div className="max-w-[1600px] mx-auto p-4 dark:text-white flex flex-row gap-8 items-start">
            <div className="w-1/3 sticky top-4 space-y-6">
                <section>
                    <h1 className="text-3xl font-bold mb-6">Créer un exercice</h1>
                    <textarea
                        className="w-full h-40 p-3 border rounded-lg dark:bg-gray-800 dark:border-gray-600 focus:ring-2 focus:ring-indigo-500 outline-none"
                        value={prompt}
                        onChange={(e) => setPrompt(e.target.value)}
                        placeholder="Ex: Crée un exercice sur les streams Java..."
                    />

                    <button
                        className="w-full mt-4 px-4 py-2 bg-indigo-600 text-white rounded-lg hover:bg-indigo-500 disabled:opacity-50 transition-colors"
                        onClick={handleGenerateStream}
                        disabled={loading || prompt.trim() === ""}
                    >
                        {loading ? "Rédaction..." : "Générer l'exercice"}
                    </button>
                </section>
                {exercise && (
                    <div className="p-4 border rounded-lg dark:border-gray-600 bg-gray-50 dark:bg-gray-800 shadow-sm animate-fade-in">
                        <div className="space-y-3">
                            <div className="flex items-center gap-2">
                                <span className="text-sm font-bold">Tags:</span>
                                <Tags tags={exercise.tags} />
                            </div>
                            <div>
                                <span className="text-sm font-bold">Difficulté:</span>
                                <span className="ml-2 px-2 py-1 bg-indigo-100 dark:bg-indigo-900 text-indigo-700 dark:text-indigo-200 text-xs rounded">
                                {exercise.difficulty}
                            </span>
                            </div>
                            <div>
                                <span className="text-sm font-bold">Description:</span>
                                <p className="text-sm mt-1 text-gray-600 dark:text-gray-300 leading-relaxed">
                                    {exercise.description}
                                </p>
                            </div>

                            {/* Bouton d'enregistrement déplacé ici pour plus de visibilité */}
                            {testsStatus?.type === "success" && !loading && (
                                <button
                                    className="w-full mt-4 px-4 py-2 bg-green-600 text-white rounded hover:bg-green-500 shadow transition-all active:scale-95 flex items-center justify-center gap-2"
                                    onClick={sendExercise}
                                >
                                    <span>💾 Enregistrer l'exercice</span>
                                </button>
                            )}
                        </div>
                    </div>
                )}
            </div>
            <div className="flex-1 min-w-0">
                {!exercise && !loading ? (
                    <div className="h-64 border-2 border-dashed border-gray-300 dark:border-gray-700 rounded-lg flex items-center justify-center text-gray-500">
                        En attente du prompt...
                    </div>
                ) : (
                    <div className="space-y-6">
                        <section>
                            <h3 className="text-xl font-bold mb-3 border-b dark:border-gray-700 pb-2">Implémentation Java</h3>
                            <div className="space-y-4">
                                <div>
                                    <p className="text-xs font-semibold text-gray-500 uppercase mb-1">Signature</p>
                                    <CodeBloc code={exercise?.signature || ""} />
                                </div>
                                <div>
                                    <p className="text-xs font-semibold text-gray-500 uppercase mb-1">Solution attendue</p>
                                    <CodeBloc code={exercise?.solution || ""} />
                                </div>
                            </div>
                            <StatusAlert status={solutionStatus} />
                        </section>

                        {(exercise?.jUnit || testsStatus) && (
                            <section className="pt-4 border-t dark:border-gray-700">
                                <h3 className="text-xl font-bold mb-3">Tests Unitaires (JUnit)</h3>
                                {exercise?.jUnit ? (
                                    <CodeBloc code={exercise.jUnit} />
                                ) : (
                                    <div className="h-32 bg-gray-50 dark:bg-gray-800/50 rounded flex items-center justify-center text-gray-400 italic border border-dashed border-gray-600">
                                        {loading ? "Génération des tests..." : "En attente du code..."}
                                    </div>
                                )}
                                <StatusAlert status={testsStatus} />
                            </section>
                        )}
                    </div>
                )}
            </div>
        </div>
    );
}
