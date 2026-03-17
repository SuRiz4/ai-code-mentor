import type User from "../types/userType.ts";

export async function fetchUsers() : Promise<User[]> {
    const studentResponse = await fetch("/students");
    const teacherResponse = await fetch("/teachers");
    if (!studentResponse.ok || !teacherResponse.ok) {
        throw new Error("Failed to fetch users");
    }
    const students = (await studentResponse.json()).map((s: User) => ({
        ...s,
        isTeacher: false,
    }));
    const teachers = (await teacherResponse.json()).map((t: User) => ({
        ...t,
        isTeacher: true,
    }));
    return [...students, ...teachers];
}

export async function createUser(firstname: string, lastname: string, isTeacher: boolean): Promise<User> {
    const endpoint = isTeacher ? "/teachers" : "/students";

    const response = await fetch(endpoint, {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({ firstName: firstname, lastName: lastname }),
    });

    if (!response.ok) {
        throw new Error(`Failed to create ${isTeacher ? "teacher" : "student"}`);
    }
    return await response.json();
}

export async function getUser(id: number, isTeacher: boolean): Promise<User | null> {
    const response = await fetch(isTeacher ? `/teachers/${id}` : `/students/${id}`);
    if (!response.ok) {
        return null;
    }
    return await response.json().then(u => ({...u, isTeacher}));
}

export async function findUser(firstname: string, lastname: string, isTeacher: boolean): Promise<User | null> {
    const baseEndpoint = isTeacher ? "/teachers" : "/students";
    const params = new URLSearchParams({
        firstName: firstname,
        lastName: lastname
    });
    const url = `${baseEndpoint}/search?${params.toString()}`;
    try {
        const response = await fetch(url);
        if (response.ok) {
            const userFromDb: User = await response.json();
            return { ...userFromDb, isTeacher };
        }
        return null;
    } catch (error) {
        console.error("Erreur lors de la recherche de l'utilisateur", error);
        return null;
    }
}