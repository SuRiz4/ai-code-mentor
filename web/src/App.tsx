import { BrowserRouter, Routes, Route, Navigate, Outlet } from "react-router-dom";
import Home from "./pages/Home";
import Login from "./pages/Login";
import Users from "./pages/Users";
import Navbar from "./components/Navbar.tsx";
import CreateExercise from "./pages/CreateExercise.tsx";
import {AuthProvider, useAuth } from "./context/AuthContext";
import {RoleRoute } from "./components/RoleRoute";
import Unauthorized from "./pages/Unauthorized.tsx";
import SolveExercise from "./pages/SolveExercise.tsx";
import TeacherExercise from "./pages/TeacherExercise.tsx";

const ProtectedLayout = () => {
    const { isAuthenticated } = useAuth();
    if (!isAuthenticated) {
        return <Navigate to="/login" replace />;
    }
    return (
        <>
            <Navbar />
            <div className="p-4">
                <Outlet />
            </div>
        </>
    );
};

function App() {
    return (
        <AuthProvider>
            <BrowserRouter>
                <Routes>
                    <Route path="/login" element={<Login />} />
                    <Route element={<ProtectedLayout />}>
                        <Route path="/" element={<Home />} />
                        <Route
                            path="/users"
                            element={
                                <RoleRoute
                                    element={<Users />}
                                    requiredRole="teacher"
                                />
                            }
                        />
                        <Route
                            path="/create"
                            element={
                                <RoleRoute
                                    element={<CreateExercise />}
                                    requiredRole="teacher"
                                />
                            }
                        />
                        <Route
                            path="/exercise/:id"
                            element={<SolveExercise />}
                        />
                        <Route
                            path="/exercises"
                            element={
                                <RoleRoute
                                    element={<TeacherExercise />}
                                    requiredRole="teacher"
                                />
                            }
                        />
                    </Route>
                    <Route path="*" element={<Navigate to="/login" replace />} />
                    <Route path="/unauthorized" element={<Unauthorized />} />
                </Routes>
            </BrowserRouter>
        </AuthProvider>
    );
}

export default App;
