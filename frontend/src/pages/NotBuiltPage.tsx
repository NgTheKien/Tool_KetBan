export function NotBuiltPage({ title, phase, note }: { title: string; phase: number; note: string }) {
  return (
    <div className="space-y-3">
      <h1 className="text-xl font-semibold">{title}</h1>
      <div className="card text-sm text-slate-600 dark:text-slate-400">
        <p><b>Chưa triển khai</b> — thuộc Phase {phase}.</p>
        <p className="mt-1">{note}</p>
      </div>
    </div>
  );
}
