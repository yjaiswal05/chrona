export default function Dashboard({ graph, status }) {
  const typeMeta = {
    Project: { icon: "◧", chip: "bg-sky-50 text-sky-700 border-sky-200", accent: "text-sky-600" },
    Service: { icon: "◨", chip: "bg-cyan-50 text-cyan-700 border-cyan-200", accent: "text-cyan-600" },
    Technology: { icon: "⚙", chip: "bg-slate-50 text-slate-700 border-slate-200", accent: "text-slate-600" },
    Decision: { icon: "◈", chip: "bg-amber-50 text-amber-700 border-amber-200", accent: "text-amber-600" },
    Incident: { icon: "!", chip: "bg-rose-50 text-rose-700 border-rose-200", accent: "text-rose-600" },
    "Pull Request": { icon: "⇄", chip: "bg-emerald-50 text-emerald-700 border-emerald-200", accent: "text-emerald-600" },
    Meeting: { icon: "◷", chip: "bg-violet-50 text-violet-700 border-violet-200", accent: "text-violet-600" },
    "Architecture Document": { icon: "▤", chip: "bg-yellow-50 text-yellow-700 border-yellow-200", accent: "text-yellow-600" },
    Engineer: { icon: "⟡", chip: "bg-orange-50 text-orange-700 border-orange-200", accent: "text-orange-600" },
    Customer: { icon: "◍", chip: "bg-fuchsia-50 text-fuchsia-700 border-fuchsia-200", accent: "text-fuchsia-600" }
  };

  const metrics = [
    { label: "Total memories", value: graph.nodes.length, accent: "text-sky-600" },
    { label: "Relations", value: graph.edges.length, accent: "text-emerald-600" },
    { label: "Memory types", value: new Set(graph.nodes.map((node) => node.type)).size, accent: "text-amber-600" },
    { label: "Cognee link", value: graph.nodes.length ? "Online" : "Offline", accent: graph.nodes.length ? "text-emerald-600" : "text-rose-600" }
  ];

  const typeBreakdown = Object.entries(
    graph.nodes.reduce((acc, node) => {
      acc[node.type] = (acc[node.type] ?? 0) + 1;
      return acc;
    }, {})
  ).sort((a, b) => b[1] - a[1]);

  const recentMemories = [...graph.nodes].slice(-6).reverse();

  return (
    <div className="space-y-4">
      <section className="glass-panel rounded-3xl border border-slate-200/80 bg-white/95 p-5 shadow-sm">
        <div className="flex flex-col gap-4 lg:flex-row lg:items-center lg:justify-between">
          <div>
            <p className="text-xs uppercase tracking-[0.2em] text-slate-500">Overview</p>
            <h1 className="mt-1 text-2xl font-semibold text-slate-950">Operational dashboard</h1>
            <p className="mt-2 max-w-2xl text-sm leading-6 text-slate-500">A compact enterprise view of memory volume, relationship density, memory types, and recent activity.</p>
          </div>
          </div>

        <div className="mt-5 grid gap-3 sm:grid-cols-2 xl:grid-cols-4">
          {metrics.map((metric) => (
            <div key={metric.label} className="rounded-2xl border border-slate-200 bg-slate-50 px-4 py-3">
              <p className="text-[10px] font-semibold uppercase tracking-[0.25em] text-slate-500">{metric.label}</p>
              <p className={`mt-2 text-2xl font-semibold ${metric.accent}`}>{metric.value}</p>
            </div>
          ))}
        </div>

        <div className="mt-5 grid gap-4 xl:grid-cols-2">
          <div className="rounded-2xl border border-slate-200 bg-white p-4">
            <div className="flex items-center justify-between gap-4">
              <div>
                <h2 className="text-sm font-semibold text-slate-900">Memory types</h2>
                <p className="mt-1 text-xs text-slate-500">Counts by category</p>
              </div>
              <span className="rounded-full border border-slate-200 bg-slate-50 px-2 py-1 text-[11px] font-semibold uppercase tracking-[0.2em] text-slate-500">{typeBreakdown.length} types</span>
            </div>
            <div className="mt-4 space-y-2">
              {typeBreakdown.length ? (
                typeBreakdown.map(([type, count]) => {
                  const meta = typeMeta[type] ?? { icon: type.slice(0, 2).toUpperCase(), chip: "bg-slate-50 text-slate-700 border-slate-200", accent: "text-slate-600" };
                  return (
                    <div key={type} className="flex items-center justify-between rounded-xl border border-slate-200 bg-slate-50 px-3 py-2">
                      <div className="flex items-center gap-3">
                        <div className={`flex h-9 w-9 items-center justify-center rounded-xl border text-xs font-semibold ${meta.chip}`}>
                          {meta.icon}
                        </div>
                        <div>
                          <p className="text-sm font-medium text-slate-900">{type}</p>
                          <p className="text-xs text-slate-500">{count} memories</p>
                        </div>
                      </div>
                      <span className={`rounded-full border bg-white px-2.5 py-1 text-xs font-semibold ${meta.accent}`}>{count}</span>
                    </div>
                  );
                })
              ) : (
                <p className="rounded-xl border border-dashed border-slate-200 bg-slate-50 p-3 text-sm text-slate-500">No memory types available yet.</p>
              )}
            </div>
          </div>

          <div className="rounded-2xl border border-slate-200 bg-white p-4">
            <div className="flex items-center justify-between gap-4">
              <div>
                <h2 className="text-sm font-semibold text-slate-900">Recent memories</h2>
                <p className="mt-1 text-xs text-slate-500">Latest additions</p>
              </div>
              <span className="rounded-full border border-slate-200 bg-slate-50 px-2 py-1 text-[11px] font-semibold uppercase tracking-[0.2em] text-slate-500">{recentMemories.length}</span>
            </div>
            <div className="mt-4 space-y-2">
              {recentMemories.length ? (
                recentMemories.map((node) => {
                  const meta = typeMeta[node.type] ?? { icon: node.type.slice(0, 2).toUpperCase(), chip: "bg-slate-50 text-slate-700 border-slate-200", accent: "text-slate-600" };
                  return (
                    <div key={node.id} className="rounded-xl border border-slate-200 bg-slate-50 px-3 py-2">
                      <div className="flex items-start justify-between gap-3">
                        <div className="flex items-start gap-2.5">
                          <div className={`mt-0.5 flex h-9 w-9 items-center justify-center rounded-xl border text-xs font-semibold ${meta.chip}`}>
                            {meta.icon}
                          </div>
                          <div>
                            <p className="text-sm font-medium text-slate-900">{node.title}</p>
                            <p className="mt-0.5 text-xs text-slate-500">{node.type}</p>
                          </div>
                        </div>
                        <span className={`rounded-full border bg-white px-2 py-1 text-[11px] font-semibold uppercase tracking-[0.18em] ${meta.accent}`}>{node.type}</span>
                      </div>
                    </div>
                  );
                })
              ) : (
                <p className="rounded-xl border border-dashed border-slate-200 bg-slate-50 p-3 text-sm text-slate-500">No recent memories yet.</p>
              )}
            </div>
          </div>
        </div>
      </section>
    </div>
  );
}
