import React from "react";
import { fetchExercises } from "../services/exerciseService.ts";
import type Exercise from "../types/exerciseType.ts";
import { Exercises } from "../components/Exercises.tsx";
import { useAuth } from "../context/AuthContext.tsx";

const DIFFICULTIES = ["L1", "L2", "L3", "M1", "M2"];

export default function Home() {
    const user = useAuth();
    const [exercises, setExercises] = React.useState<Exercise[]>([]);
    const [selectedTags, setSelectedTags] = React.useState<string[]>([]);
    const [selectedDifficulties, setSelectedDifficulties] = React.useState<string[]>([]);
    const [searchQuery, setSearchQuery] = React.useState("");

    React.useEffect(() => {
        document.title = "Accueil";
        fetchExercises().then(setExercises).catch(console.error);
    }, []);

    const availableTags = React.useMemo(() => {
        const allTags = exercises.flatMap(ex => ex.tags || []);
        return Array.from(new Set(allTags)).sort();
    }, [exercises]);

    const toggleFilter = (list: string[], value: string, setter: (v: string[]) => void) => {
        if (list.includes(value)) {
            setter(list.filter(item => item !== value));
        } else {
            setter([...list, value]);
        }
    };

    const filteredExercises = React.useMemo(() => {
        return exercises.filter(ex => {
            const matchTag = selectedTags.length > 0
                ? selectedTags.some(tag => ex.tags?.includes(tag))
                : true;
            const matchDiff = selectedDifficulties.length > 0
                ? selectedDifficulties.includes(ex.difficulty)
                : true;
            const matchSearch = ex.description.toLowerCase().includes(searchQuery.toLowerCase());

            return matchTag && matchDiff && matchSearch;
        });
    }, [exercises, selectedTags, selectedDifficulties, searchQuery]);

    const resetFilters = () => {
        setSelectedTags([]);
        setSelectedDifficulties([]);
        setSearchQuery("");
    };

    const hasActiveFilters = selectedTags.length > 0 || selectedDifficulties.length > 0 || searchQuery !== "";

    return (
        <div className="max-w-[1600px] mx-auto px-6 py-12 lg:px-8">
            <h1 className="text-4xl text-indigo-600 mb-8">
                Bienvenue {user.currentUser?.firstName} !
            </h1>

            <div className="flex flex-col lg:flex-row gap-8 items-start">
                <aside className="w-full lg:w-80 lg:sticky lg:top-6 h-fit space-y-4">
                    <div className="bg-white dark:bg-gray-900/50 border border-gray-200 dark:border-gray-700 rounded-xl p-6">
                        <div className="flex items-center justify-between mb-6">
                            <h3 className="text-sm font-bold text-gray-900 dark:text-gray-100 uppercase tracking-widest">
                                Filtres {filteredExercises.length > 0 && `(${filteredExercises.length})`}
                            </h3>
                            {hasActiveFilters && (
                                <button onClick={resetFilters} className="text-[10px] text-red-500 hover:underline font-bold">
                                    RESET
                                </button>
                            )}
                        </div>

                        <div className="space-y-8">
                            <div>
                                <p className="text-[10px] font-bold text-gray-400 dark:text-gray-500 uppercase tracking-widest mb-3">
                                    Rechercher
                                </p>
                                <div className="relative">
                                    <input
                                        type="text"
                                        placeholder="Filtrer par texte..."
                                        value={searchQuery}
                                        onChange={(e) => setSearchQuery(e.target.value)}
                                        className="w-full p-2.5 text-xs rounded-lg border bg-gray-50 dark:bg-gray-700 dark:text-white border-gray-400 dark:border-gray-600 focus:ring-2 focus:ring-indigo-500 outline-none transition-all"
                                    />
                                    {searchQuery && (
                                        <button
                                            onClick={() => setSearchQuery("")}
                                            className="absolute right-2 top-2.5 text-gray-400 hover:text-gray-600 dark:hover:text-white transition-colors"
                                        >
                                            ✕
                                        </button>
                                    )}
                                </div>
                            </div>
                            <div>
                                <p className="text-[10px] font-bold text-gray-400 dark:text-gray-500 uppercase tracking-widest mb-3">
                                    Difficulté
                                </p>
                                <div className="flex flex-wrap gap-2">
                                    {DIFFICULTIES.map(diff => (
                                        <button
                                            key={diff}
                                            onClick={() => toggleFilter(selectedDifficulties, diff, setSelectedDifficulties)}
                                            className={`px-3 py-1.5 rounded-lg text-xs font-bold transition-all border ${
                                                selectedDifficulties.includes(diff)
                                                    ? "bg-indigo-500 text-white border-indigo-500 shadow-md"
                                                    : "bg-gray-50 dark:bg-gray-700 text-gray-600 dark:text-gray-300 border-gray-200 dark:border-gray-600 hover:border-indigo-400"
                                            }`}
                                        >
                                            {diff}
                                        </button>
                                    ))}
                                </div>
                            </div>
                            {availableTags.length > 0 && (
                                <div>
                                    <p className="text-[10px] font-bold text-gray-400 dark:text-gray-500 uppercase tracking-widest mb-3">
                                        Sujets
                                    </p>
                                    <div className="flex flex-wrap gap-2 max-h-64 overflow-y-auto pr-2 custom-scrollbar">
                                        {availableTags.map(tag => (
                                            <button
                                                key={tag}
                                                onClick={() => toggleFilter(selectedTags, tag, setSelectedTags)}
                                                className={`px-3 py-1.5 rounded-full text-[11px] font-bold transition-all border ${
                                                    selectedTags.includes(tag)
                                                        ? "bg-indigo-500 text-white border-indigo-500 shadow-md"
                                                        : "bg-gray-50 dark:bg-gray-700 text-gray-600 dark:text-gray-300 border-gray-200 dark:border-gray-600 hover:border-indigo-400"
                                                }`}
                                            >
                                                #{tag}
                                            </button>
                                        ))}
                                    </div>
                                </div>
                            )}
                        </div>
                    </div>
                </aside>
                <main className="flex-1 min-w-0">
                    {filteredExercises.length > 0 ? (
                        <Exercises exercises={filteredExercises} />
                    ) : (
                        <div className="bg-white dark:bg-gray-800 rounded-xl p-12 text-center border border-dashed border-gray-300 dark:border-gray-600">
                            <p className="text-xl text-gray-400">
                                {exercises.length === 0
                                    ? "Aucun exercice disponible."
                                    : "Aucun résultat pour ces filtres."}
                            </p>
                            {hasActiveFilters && (
                                <button onClick={resetFilters} className="mt-4 text-indigo-600 font-bold hover:underline">
                                    Effacer tous les filtres
                                </button>
                            )}
                        </div>
                    )}
                </main>
            </div>
        </div>
    );
}