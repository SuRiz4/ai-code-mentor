import type Exercise from "../types/exerciseType.ts";
import type User from "../types/userType.ts";

export interface TestFailure {
    testName: string;
    message: string;
    hint?: string;
}

export interface TestResult {
    found: number;
    succeeded: number;
    failed: number;
    failures: TestFailure[];
}

export async function findExercice(id: string | undefined) : Promise<Exercise> {
    const response = await fetch("/exercises/" + id);
    if (!response.ok) {
        throw new Error("Failed to fetch exercise with id " + id);
    }
    return await response.json();
}

export async function fetchExercises() : Promise<Exercise[]> {
    const response = await fetch("/exercises");
    if (!response.ok) {
        throw new Error("Failed to fetch exercises");
    }
    return await response.json();
}

export async function fetchExercisesFromTeacher(creatorId: number | undefined) : Promise<Exercise[]> {
    const response = await fetch("/exercises/by-creator/+" + creatorId);
    if (!response.ok) {
        throw new Error("Failed to fetch exercisesFromTeacher with id " + creatorId);
    }
    return await response.json();
}

export async function deleteExercise(id: number) {
    const response = await fetch("/exercises/" + id, {
        method: "DELETE",
    });
    if (!response.ok) {
        throw new Error("Failed to delete exercise with id " + id);
    }
    return;
}

export async function createExercise(difficulty : string, description : string, signature : string, solution : string, jUnit : string, creator : User, hints: Record<string, string>,tags: string[]){
    const response = await fetch("/exercises", {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({ difficulty : difficulty,
                            description: description,
                            signature : signature,
                            solution : solution,
                            jUnit : jUnit,
                            creator : creator,
                            hints,
                            tags
                        })
    });
    if (!response.ok) {
        throw new Error("Failed to create exercise");
    }
    return await response.json();
}

//TODO
export async function submitSolution(id: number, code: string): Promise<TestResult> {
    const response = await fetch(`/exercises/${id}/submit`, {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({ solutionCode: code }),
    });
    if (!response.ok) {
        const errorText = await response.text();
        throw new Error(errorText || "Erreur lors de la soumission");
    }
    return await response.json();
}