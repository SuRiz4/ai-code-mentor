import React from "react";
import { useNavigate } from "react-router-dom";
import {createUser, findUser} from "../services/userService";
import {useAuth} from "../context/AuthContext.tsx";

export default function Login() {
    const { login } = useAuth();
    React.useEffect(() => {
        document.title = "Connexion";
    }, []);

    const [firstname, setFirstname] = React.useState("");
    const [lastname, setLastname] = React.useState("");
    const [isTeacher, setIsTeacher] = React.useState(false);
    const [submitting, setSubmitting] = React.useState(false);

    const navigate = useNavigate();

    const handleSubmit = async (e: React.FormEvent) => {
        e.preventDefault();
        setSubmitting(true);
        try {
            const foundUser = await findUser(firstname, lastname, isTeacher);
            if (foundUser) {
                login(foundUser);
                navigate("/");
            } else {
                const newUser = await createUser(firstname, lastname, isTeacher);
                const userWithRole = { ...newUser, isTeacher };
                login(userWithRole);
                navigate("/");
            }
        } catch (error) {
            alert(error instanceof Error ? error.message : "Unknown error");
        } finally {
            setFirstname("");
            setLastname("");
            setIsTeacher(false);
            setSubmitting(false);
        }
    };

    return (
        <div className="flex min-h-full flex-col justify-center px-6 py-12 lg:px-8">
            <div className="sm:mx-auto sm:w-full sm:max-w-sm">
                <h2 className="mt-10 text-center text-2xl/9 font-bold tracking-tight uppercase dark:text-white">Login</h2>
            </div>
            <div className="mt-10 sm:mx-auto sm:w-full sm:max-w-sm bg-amber-400 border-amber-400 border p-4 rounded-md">
                <span className="dark:text-white">
                    Si un compte avec votre nom et prénom existe déjà, vous serez automatiquement connecté
                </span>
            </div>
            <div className="mt-10 sm:mx-auto sm:w-full sm:max-w-sm uppercase">
                <form onSubmit={handleSubmit} className="space-y-6">
                    <div>
                        <label htmlFor="firstname" className="block text-sm/6 font-medium dark:text-gray-100">
                            Prénom
                        </label>
                        <div className="mt-2">
                            <input
                                id="firstname"
                                name="firstname"
                                type="text"
                                required
                                value={firstname}
                                onChange={(e) => setFirstname(e.target.value)}
                                className="block w-full rounded-md bg-white px-3 py-1.5 text-base text-gray-900 outline-1 -outline-offset-1 outline-gray-300 placeholder:text-gray-400 focus:outline-2 focus:-outline-offset-2 focus:outline-indigo-600 sm:text-sm/6 dark:bg-white/5 dark:text-white dark:outline-white/10 dark:placeholder:text-gray-500 dark:focus:outline-indigo-500"
                            />
                        </div>
                    </div>

                    <div>
                        <label htmlFor="lastname" className="block text-sm/6 font-medium dark:text-gray-100">
                            Nom
                        </label>
                        <div className="mt-2">
                            <input
                                id="lastname"
                                name="lastname"
                                type="text"
                                required
                                value={lastname}
                                onChange={(e) => setLastname(e.target.value)}
                                className="block w-full rounded-md bg-white px-3 py-1.5 text-base text-gray-900 outline-1 -outline-offset-1 outline-gray-300 placeholder:text-gray-400 focus:outline-2 focus:-outline-offset-2 focus:outline-indigo-600 sm:text-sm/6 dark:bg-white/5 dark:text-white dark:outline-white/10 dark:placeholder:text-gray-500 dark:focus:outline-indigo-500"
                            />
                        </div>
                    </div>
                    <div className="flex items-center justify-between">
                        <label className="inline-flex items-center cursor-pointer">
                            <span className="me-3 text-sm font-medium text-gray-900 dark:text-gray-300">Êtes-vous enseignant ?</span>

                            <div className="relative w-14 h-7">
                                <input
                                    type="checkbox"
                                    className="absolute inset-0 w-full h-full opacity-0 z-10 cursor-pointer peer"
                                    checked={isTeacher}
                                    onChange={(e) => setIsTeacher(e.target.checked)}
                                />

                                <div className="w-14 h-7 bg-gray-200 rounded-full transition-colors peer-checked:bg-blue-600 dark:bg-gray-700 dark:peer-checked:bg-blue-600" />

                                <span className="absolute top-0.5 left-0.5 w-6 h-6 bg-white rounded-full shadow transform transition-transform peer-checked:translate-x-7 dark:bg-gray-200 flex items-center justify-center pointer-events-none">
                                    {isTeacher ? (
                                        <svg xmlns="http://www.w3.org/2000/svg" className="w-4 h-4 text-blue-600 dark:text-blue-400" fill="none" viewBox="0 0 24 24" stroke="currentColor" strokeWidth="2" aria-hidden>
                                            <path strokeLinecap="round" strokeLinejoin="round" d="M5 13l4 4L19 7" />
                                        </svg>
                                    ) : (
                                        <svg xmlns="http://www.w3.org/2000/svg" className="w-4 h-4 text-gray-600 dark:text-black" fill="none" viewBox="0 0 24 24" stroke="currentColor" strokeWidth="2" aria-hidden>
                                            <path strokeLinecap="round" strokeLinejoin="round" d="M6 6l12 12" />
                                            <path strokeLinecap="round" strokeLinejoin="round" d="M18 6L6 18" />
                                        </svg>
                                    )}
                                </span>
                            </div>
                        </label>
                    </div>

                    <div>
                        <button
                            type="submit"
                            disabled={submitting}
                            className="flex w-full justify-center rounded-md bg-indigo-600 px-3 py-1.5 text-sm/6 font-semibold text-white shadow-xs hover:bg-indigo-500 focus-visible:outline-2 focus-visible:outline-offset-2 focus-visible:outline-indigo-600 dark:bg-indigo-500 dark:shadow-none dark:hover:bg-indigo-400 dark:focus-visible:outline-indigo-500 disabled:opacity-50 uppercase"
                        >
                            {submitting ? "Connexion..." : "Créer / Se connecter"}
                        </button>
                    </div>
                </form>
            </div>
        </div>
    );
}
