import { createContext, useState, useContext } from 'react';
import type { ReactNode } from 'react';
import type User from "../types/userType.ts";

interface AuthContextType {
    currentUser: User | null;
    login: (user: User) => void;
    logout: () => void;
    isAuthenticated: boolean;
}

const AuthContext = createContext<AuthContextType | undefined>(undefined);
const STORAGE_KEY = "aicodementor_user"

export function AuthProvider({ children }: { children: ReactNode }) {
    const [currentUser, setCurrentUser] = useState<User | null>(() => {
        const storedUser = sessionStorage.getItem(STORAGE_KEY);
        if (storedUser) {
            try {
                return JSON.parse(storedUser);
            } catch (e) {
                console.error("Erreur lors de la lecture du localStorage", e);
                return null;
            }
        }
        return null;
    });

    const login = (user: User) => {
        setCurrentUser(user);
        sessionStorage.setItem(STORAGE_KEY, JSON.stringify(user));
    };

    const logout = () => {
        setCurrentUser(null);
        sessionStorage.removeItem(STORAGE_KEY);
    };

    return (
        <AuthContext.Provider value={{ currentUser, login, logout, isAuthenticated: !!currentUser }}>
            {children}
        </AuthContext.Provider>
    );
}

export function useAuth() {
    const context = useContext(AuthContext);
    if (context === undefined) {
        throw new Error('');
    }
    return context;
}