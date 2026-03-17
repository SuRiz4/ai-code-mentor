import type Exercise from "../types/exerciseType.ts";
import ExerciseBox from "./ExerciseBox.tsx";

export function Exercises({ exercises }: { exercises: Exercise[] }) {
    return (
        <div className="flex flex-wrap gap-6 justify-start">
            {exercises.map((exercise: Exercise) => (
                <ExerciseBox exercise={exercise} key={exercise.id}/>
            ))}
        </div>
    );
}
