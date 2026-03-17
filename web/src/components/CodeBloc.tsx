import Editor from "@monaco-editor/react";

export default function CodeBlock({
      code,
      language = "java",
      readOnly = true,
      maxHeight = 600,
      onChange,
  }: {
    code: string;
    language?: string;
    readOnly?: boolean;
    maxHeight?: number;
    onChange?: (value: string | undefined) => void;
}) {

    const lineCount = code.split("\n").length;
    const estimatedHeight = Math.min(lineCount * 19 + 20, maxHeight);

    return (
        <div
            className="border dark:border-gray-600 rounded-lg overflow-hidden transition-all"
            style={{ height: `${estimatedHeight}px` }}
        >
            <Editor
                height="100%"
                language={language}
                value={code}
                theme="vs-dark"
                onChange={readOnly ? undefined : onChange}
                options={{
                    readOnly,
                    minimap: { enabled: false },
                    lineNumbers: "on",
                    scrollBeyondLastLine: false,
                    wordWrap: "on",
                    automaticLayout: true,
                    scrollbar: {
                        vertical: "auto",
                        alwaysConsumeMouseWheel: false
                    }
                }}
            />
        </div>
    );
}