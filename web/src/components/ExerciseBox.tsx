import type Exercise from "../types/exerciseType";
import { deleteExercise } from "../services/exerciseService.ts";
import { Link } from "react-router-dom";
import React from "react";
import Tags from "./Tag.tsx";

export default function ExerciseBox({ exercise }: { exercise: Exercise }) {

    const handleDelete = async (e: React.MouseEvent) => {
        e.preventDefault();
        e.stopPropagation();
        if (confirm("Êtes-vous sûr de vouloir supprimer cet exercice ?")) {
            try {
                await deleteExercise(exercise.id);
                alert("Exercice supprimé avec succès.");
                window.location.reload();
            } catch (error) {
                console.error("Erreur lors de la suppression de l'exercice :", error);
                alert("Une erreur est survenue lors de la suppression de l'exercice.");
            }
        }
    }

    return (
        <Link to={`/exercise/${exercise.id}`}>
            <div
                className="
                    bg-white dark:bg-gray-900/50
                    border border-gray-200 dark:border-gray-700
                    rounded-2xl p-5
                    w-90 h-70
                    flex flex-col
                    cursor-pointer
                    transition-all duration-300
                    hover:-translate-y-1
                    hover:shadow-[0_20px_40px_rgba(0,0,0,0.1)]
                    dark:hover:shadow-[0_20px_40px_rgba(99,102,241,0.1)]
                    hover:border-indigo-500/50
                    group
                "
            >
                <div className="flex-1">
                    <div className="text-gray-900 dark:text-gray-100 text-lg font-bold line-clamp-3 leading-snug tracking-tight">
                        {exercise.description}
                    </div>
                </div>
                <div className="mb-3">
                    <Tags tags={exercise.tags} />
                </div>
                <div className="flex items-end justify-between mt-4 pt-4 border-t border-gray-100 dark:border-gray-800">
                    <div className="flex flex-col gap-0.5">
                        <div className="flex items-center gap-2">
                            <span className="w-2 h-2 rounded-full bg-indigo-500"></span>
                            <span className="text-sm font-bold text-indigo-600 dark:text-indigo-400">
                                {exercise.difficulty}
                            </span>
                        </div>
                        {exercise.creator && (
                            <div className="text-[11px] text-gray-400 dark:text-gray-500 font-medium">
                                par {exercise.creator.firstName} {exercise.creator.lastName}
                            </div>
                        )}
                    </div>

                    <button
                        type="button"
                        onClick={handleDelete}
                        className="
                            p-2.5 rounded-xl
                            bg-gray-50 dark:bg-gray-800
                            text-gray-400 dark:text-gray-500
                            hover:bg-red-50 dark:hover:bg-red-900/30
                            hover:text-red-600 dark:hover:text-red-400
                            transition-all duration-200
                            cursor-pointer
                            z-10
                        "
                    >
                        <svg xmlns="http://www.w3.org/2000/svg" className="w-5 h-5" fill="none" viewBox="0 0 24 24" stroke="currentColor">
                            <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M19 7l-.867 12.142A2 2 0 0116.138 21H7.862a2 2 0 01-1.995-1.858L5 7m5 4v6m4-6v6m1-10V4a1 1 0 00-1-1h-4a1 1 0 00-1 1v3M4 7h16" />
                        </svg>
                    </button>
                </div>
            </div>
        </Link>
    );
}