import React from "react";
import {fetchExercisesFromTeacher} from "../services/exerciseService.ts";
import type Exercise from "../types/exerciseType.ts";
import {Exercises} from "../components/Exercises.tsx";
import {useAuth} from "../context/AuthContext.tsx";

export default function TeacherExercise() {
    const [exercises, setExercises] = React.useState<Exercise[]>([]);
    const user = useAuth();

    React.useEffect(() => {
        document.title = "Vos exercices"
        fetchExercisesFromTeacher(user.currentUser?.id)
            .then(setExercises)
            .catch(console.error);
    }, []);

    return (
        <div>
            <div className="flex min-h-full px-6 py-12 lg:px-8">
                <h1 className="text-4xl text-indigo-600">
                    Liste de vos exercices
                </h1>
            </div>
            {exercises.length > 0 ? (
                <div className="px-6 py-12 lg:px-8">
                    <Exercises exercises={exercises}/>
                </div>
            ) : (
                <p className="text-center text-3xl text-gray-500">
                    Vous n'avez pas encore créé d'exercice
                </p>
            )}
        </div>
    );
}