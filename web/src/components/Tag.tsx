export default function Tags({ tags }: { tags: string[] }) {
    return (
        <div className="flex flex-wrap gap-2">
            {tags.map((tag, i) => (
                <span key={i} className="
                px-2 py-1 bg-indigo-100
                text-indigo-700
                dark:bg-indigo-900
                dark:text-indigo-200
                text-xs font-bold rounded uppercase whitespace-nowrap">
                    {tag}
                </span>
            ))}
        </div>
    );
}