import React from "react";
import UserTable from "../components/UserTable.tsx";
import {fetchUsers} from "../services/userService.ts"
import type User from "../types/userType.ts";

export default function Users() {
    React.useEffect(() => {
        document.title = "Liste utilisateurs";
    }, []);

    const [users, setUsers] = React.useState<User[]>([]);
    React.useEffect(() => {
        fetchUsers()
            .then(setUsers)
            .catch(console.error);
    }, []);

    return (
        <div className="flex min-h-full flex-col justify-center px-6 py-12 lg:px-8">
            <h1 className="text-4xl text-indigo-600 mb-4">Liste des utilisateurs</h1>
            <UserTable users={users} />
        </div>
    );
}