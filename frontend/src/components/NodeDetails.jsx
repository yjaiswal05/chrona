const typeColors = {
  Project: "#60a5fa",
  Service: "#38bdf8",
  Technology: "#6ce5f7",
  Decision: "#f5c76a",
  Incident: "#fb7185",
  "Pull Request": "#34d399",
  Meeting: "#a78bfa",
  "Architecture Document": "#fbbf24",
  Engineer: "#f97316",
  Customer: "#8b5cf6"
};

export default function NodeDetails({ node }) {
  if (!node) {
    return (
      <aside className="glass-panel p-6 text-sm text-slate-500">
        Select a graph node to inspect its memory, source, and timestamp.
      </aside>
    );
  }

  const color = typeColors[node.type] ?? "#6ce5f7";

  return (
    <aside className="glass-panel p-6 w-80">
      <div className="material-card-header flex items-start justify-between gap-4">
        <div>
          <p className="text-xs uppercase tracking-[0.3em] text-material-primary flex items-center gap-2">
            <span className="inline-block h-3 w-3 rounded-full" style={{ background: color }} />
            {node.type}
          </p>
          <h2 className="mt-2 text-2xl font-semibold text-slate-950">{node.title}</h2>
        </div>
      </div>
      <p className="mt-4 text-sm leading-6 text-slate-600">{node.summary}</p>
      <dl className="mt-5 space-y-3 text-sm text-slate-600">
        <div>
          <dt className="text-slate-500">Source</dt>
          <dd>{node.sourceDocument}</dd>
        </div>
        <div>
          <dt className="text-slate-500">Timestamp</dt>
          <dd>{new Date(node.timestamp).toLocaleString()}</dd>
        </div>
      </dl>
    </aside>
  );
}
