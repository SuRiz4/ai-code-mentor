import { Link } from 'react-router-dom';
import React from "react";

export default function Unauthorized() {
    React.useEffect(() => {
        document.title = "Accès Interdit";
    }, []);

    return (
        <div className="flex flex-col items-center justify-center h-[50vh] text-center">
            <h1 className="text-4xl font-bold text-red-600 mb-4">Accès Interdit</h1>
            <p className="text-lg text-gray-700 mb-6">
                Vous n'avez pas les droits nécessaires pour accéder à cette page.
            </p>
            <Link
                to="/"
                className="bg-indigo-600 text-white px-4 py-2 rounded hover:bg-indigo-500 transition-colors"
            >
                Retour à l'accueil
            </Link>
        </div>
    );
}