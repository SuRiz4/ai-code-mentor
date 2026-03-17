import React from 'react';
import { useAuth } from '../context/AuthContext';
import { Navigate } from 'react-router-dom';

interface RoleRouteProps {
    element: React.ReactElement;
    requiredRole: 'teacher' | 'student';
}

export const RoleRoute: React.FC<RoleRouteProps> = ({ element, requiredRole }) => {
    const { isAuthenticated, currentUser } = useAuth();
    if (!isAuthenticated || !currentUser) {
        return <Navigate to="/login" replace />;
    }
    const isTeacher = currentUser.isTeacher;
    const hasRequiredRole = (requiredRole === 'teacher' && isTeacher) || (requiredRole === 'student' && !isTeacher);

    if (!hasRequiredRole) {
        return <Navigate to="/unauthorized" replace />;
    }
    return element;
};