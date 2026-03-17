import React from "react";
import {findExercice, submitSolution, type TestResult} from "../services/exerciseService.ts";
import CodeBlock from "../components/CodeBloc.tsx";
import {useParams} from "react-router-dom";
import type Exercise from "../types/exerciseType.ts";
import {useAuth} from "../context/AuthContext.tsx";
import CodeBloc from "../components/CodeBloc.tsx";
import Tags from "../components/Tag.tsx";

export default function SolveExercise() {
    const { id } = useParams();
    const user = useAuth();
    const [teacherMode] = React.useState(user.currentUser?.isTeacher);
    const [exercise, setExercise] = React.useState<Exercise>();
    const [userCode , setUserCode] = React.useState<string>("");
    const [testResult, setTestResult] = React.useState<TestResult | null>(null);
    const [isSubmitting, setIsSubmitting] = React.useState(false);
    const [error, setError] = React.useState<string | null>(null);

    React.useEffect(() => {
        document.title = "Exercise"
        if (!id) return;
        findExercice(id).then((ex) => {
            setExercise(ex);
            setUserCode(ex.signature);
        });
    }, [id]);

    const handleSubmit = async () => {
        if (!id) return;
        setIsSubmitting(true);
        setTestResult(null);
        setError(null);

        try {
            const result: TestResult = await submitSolution(Number(id), userCode);
            setTestResult(result);
        } catch (e: any) {
            console.error(e);
            let msg = "Une erreur est survenue.";
            if (e.message) msg = e.message;
            msg = msg.replace("java.lang.IllegalArgumentException:", "").trim();
            setError(msg);
        } finally {
            setIsSubmitting(false);
        }
    };
    const formatErrorMessage = (msg: string | undefined) => {
        if (!msg) return "Erreur inconnue";
        if (msg.includes("expected:") || msg.includes("but was:")) {
            return "Le résultat retourné n'est pas celui attendu.";
        }
        return msg;
    };

    if(!exercise) {
        return <div className="text-center text-2xl text-gray-500">
            Chargement de l'exercice...
        </div>;
    }

    const submissionSuccess = testResult && testResult.found > 0 && testResult.failed === 0;

    return (
        <div className="max-w-6xl mx-auto px-6 py-10 space-y-10">
            {teacherMode && (
                <div className="p-4 mb-4 bg-yellow-100 text-yellow-800 rounded-md border border-yellow-200">
                    <span className="font-bold">Mode Enseignant :</span> Vous pouvez voir la solution et les tests ci-dessous.
                </div>
            )}
            <div className="flex gap-2 mb-4">
                <Tags tags={exercise.tags}></Tags>
            </div>
            <h1 className="text-2xl dark:text-white mb-6">
                {exercise.description}
            </h1>
            <CodeBlock
                code={userCode}
                readOnly={isSubmitting}
                onChange={(v) => setUserCode(v ?? "")}
            />
            {testResult && (
                <div className={`p-4 mb-4 rounded-md ${submissionSuccess ? 'bg-green-100 text-green-800' : 'bg-red-100 text-red-800'}`}>
                    <h3 className="font-bold text-lg mb-2">
                        {submissionSuccess ? "Soumission réussie ! Votre code est correct." : "Échec. Le code ne passe pas tous les tests."}
                    </h3>

                    <ul className="list-disc list-inside ml-4 space-y-1 text-sm">
                        <li>
                            <span className="font-bold">Tests trouvés :</span> {testResult.found}
                        </li>
                        <li>
                            <span className="font-bold">Tests réussis :</span>{' '}
                            <span className="font-semibold text-green-700">{testResult.succeeded}</span>
                        </li>
                        <li>
                            <span className="font-bold">Tests échoués :</span>{' '}
                            <span className="font-semibold text-red-700">{testResult.failed}</span>
                        </li>
                    </ul>
                    {testResult && (
                        <div className={`p-4 mb-4 rounded-md ${submissionSuccess ? 'bg-green-100' : 'bg-red-100'}`}>

                            {testResult.failures && testResult.failures.length > 0 && (
                                <div className="mt-6">
                                    <h4 className="font-bold mb-3 text-red-900">Analyses des échecs :</h4>
                                    <div className="space-y-3">
                                        {testResult.failures.map((failure, i) => (
                                            <div key={i} className="bg-white/60 p-3 rounded border border-red-200 flex flex-col gap-2">
                                                <div className="flex items-center justify-between">
                                            <span className="font-bold text-red-800">
                                                Test #{i + 1}
                                            </span>
                                                </div>

                                                <div className="text-sm font-mono text-red-700 bg-red-50 p-2 rounded">
                                                    {formatErrorMessage(failure.message)}
                                                </div>
                                                {failure.hint && (
                                                    <div className="mt-2 p-3 bg-indigo-50 border-l-4 border-indigo-400 text-indigo-900 text-sm animate-fade-in">
                                                        <div className="flex items-start gap-2">
                                                            <span className="text-xl">INDICE</span>
                                                            <div>
                                                                <strong>Indice :</strong> {failure.hint}
                                                            </div>
                                                        </div>
                                                    </div>
                                                )}
                                            </div>
                                        ))}
                                    </div>
                                </div>
                            )}
                        </div>
                    )}

                    {testResult.found === 0 && (
                        <p className="mt-3 font-medium text-gray-700">
                            Attention : Aucun test n'a été exécuté. Veuillez vérifier votre structure de fonction/classe.
                        </p>
                    )}
                </div>
            )}

            {error && (
                <div className="p-4 mb-4 bg-red-100 text-red-700 rounded-md border border-red-200">
                    <span className="font-bold">Erreur de Soumission :</span> {error}
                </div>
            )}
            <button
                onClick={handleSubmit}
                disabled={isSubmitting}
                className={`w-full sm:w-auto px-6 py-3 rounded-md text-white font-semibold transition shadow-md uppercase
                    ${isSubmitting
                    ? 'bg-gray-400 cursor-not-allowed'
                    : 'bg-indigo-600 hover:bg-indigo-500'
                }`}
            >
                {isSubmitting ? "Test en cours..." : "Soumettre le code"}
            </button>
            {teacherMode && (
                <div className="space-y-4">
                    <p className="dark:text-white text-xl"><strong>Solution :</strong></p>
                    <CodeBloc code={exercise.solution} />
                    <p className="dark:text-white text-xl"><strong>Test :</strong></p>
                    <CodeBloc code={exercise.jUnit} />
                </div>
            )}
        </div>
    );
}