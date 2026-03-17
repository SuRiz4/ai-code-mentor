import { Link } from "react-router-dom";
import { useAuth } from "../context/AuthContext"; //c'est le module pr avoir l'etat de l user, s'il est connecté ou nn etc

export default function Navbar() {
    const { currentUser, logout } = useAuth();
    const isTeacher = currentUser?.isTeacher;

    return (
        <nav className="bg-indigo-600 text-white p-4 flex justify-between items-center">
            <div className="flex space-x-4">
                <Link className="hover:bg-indigo-500 px-3 py-2 rounded-md" to="/">
                    ACCUEIL
                </Link>
                {isTeacher && (
                    <>
                        <Link className="hover:bg-indigo-500 px-3 py-2 rounded-md" to="/users">
                            UTILISATEUR
                        </Link>
                        <Link className="hover:bg-indigo-500 px-3 py-2 rounded-md" to="/create">
                            CREER UN EXERCICE
                        </Link>
                        <Link className="hover:bg-indigo-500 px-3 py-2 rounded-md" to="/exercises">
                            VOS EXERCICES
                        </Link>
                    </>
                )}
            </div>
            <div className="flex items-center gap-4">
                <span className="text-sm text-indigo-200 uppercase">
                    {currentUser?.firstName} {currentUser?.lastName} ({isTeacher ? "Prof" : "Étudiant"})
                </span>

                <button
                    onClick={logout}
                    className="bg-red-500 hover:bg-red-600 px-3 py-2 rounded-md text-sm font-bold"
                >
                    DECONNEXION
                </button>
            </div>
        </nav>
    );
}
