import UserRow from "./UserRow";
import type User from "../types/userType";

export default function UserTable({ users }: { users: User[] }) {
    return (
        <div className="overflow-hidden rounded-xl shadow-xl border dark:border-gray-700">
            <table className="min-w-full divide-y divide-gray-300 dark:divide-gray-700">
                <thead className="bg-indigo-600">
                <tr>
                    {["ID", "First Name", "Last Name", "Type"].map((title) => (
                        <th
                            key={title}
                            scope="col"
                            className="px-6 py-3 text-left text-xs font-semibold text-white uppercase tracking-wider"
                        >
                            {title}
                        </th>
                    ))}
                </tr>
                </thead>

                <tbody className="divide-y divide-gray-200 dark:divide-gray-700 bg-white dark:bg-gray-900">
                {users.map((user: User) => (
                    <UserRow key={`${user.isTeacher}-${user.id}`} user={user} />
                ))}
                </tbody>
            </table>
        </div>
    );
}
