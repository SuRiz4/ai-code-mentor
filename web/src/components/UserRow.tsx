import type User from "../types/userType";

export default function UserRow({ user }: { user: User }) {
    return (
        <tr
            className="
                transition-all duration-200 cursor-pointer

                hover:bg-indigo-50 dark:hover:bg-indigo-900/30
                hover:shadow-[0_0_10px_rgba(99,102,241,0.35)]
                hover:scale-[1.01]
            "
        >
            <td className="px-6 py-4 whitespace-nowrap text-sm font-medium dark:text-white">
                {user.id}
            </td>
            <td className="px-6 py-4 whitespace-nowrap text-sm dark:text-white">
                {user.firstName}
            </td>
            <td className="px-6 py-4 whitespace-nowrap text-sm dark:text-white">
                {user.lastName}
            </td>
            <td className="px-6 py-4 whitespace-nowrap text-sm dark:text-white">
                {user.isTeacher ? "Teacher" : "Student"}
            </td>
        </tr>
    );
}
