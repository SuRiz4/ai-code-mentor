import type User from "./userType.ts";

export default interface Exercise {
    id: number;
    description: string;
    difficulty: "L1" | "L2" | "L3" | "M1" | "M2";
    signature: string;
    solution: string;
    jUnit : string;
    creator: User
    hints: Record<string, string>;
    tags: string[];
}