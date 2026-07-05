export default function ChatPanel({ result }) {
  return (
    <section className="glass-panel p-6">
      <div className="material-card-header">
        <h2 className="text-xl font-semibold text-slate-950">Why reasoning</h2>
      </div>
      {!result ? (
        <p className="text-sm text-slate-500">Ask a question to trace graph evidence.</p>
      ) : (
        <div className="space-y-4">
          <pre className="whitespace-pre-wrap rounded-2xl bg-slate-50 p-4 text-sm leading-6 text-slate-900">{result.answer}</pre>
          <p className="text-xs uppercase tracking-[0.3em] text-slate-500">Supporting nodes: {result.supportingNodes.length}</p>
        </div>
      )}
    </section>
  );
}
