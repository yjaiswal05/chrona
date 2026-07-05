const items = [
  ["Project", "bg-sky-400"],
  ["Service", "bg-cyan-400"],
  ["Technology", "bg-slate-400"],
  ["Decision", "bg-yellow-400"],
  ["Pull Request", "bg-emerald-400"],
  ["Incident", "bg-rose-400"],
  ["Meeting", "bg-violet-400"],
  ["Architecture Document", "bg-amber-400"],
  ["Engineer", "bg-orange-400"],
  ["Customer", "bg-fuchsia-400"]
];

export default function GraphLegend() {
  return (
    <div className="rounded-2xl border border-material-outline bg-white p-3 shadow-sm">
      <div className="mb-2 flex items-center justify-between">
        <h4 className="text-sm font-semibold text-slate-900">Legend</h4>
      </div>
      <div className="grid gap-2 text-sm text-slate-700">
        {items.map(([label, color]) => (
          <div key={label} className="flex items-center gap-3">
            <span className={`h-3 w-3 rounded-full ${color}`} />
            <span>{label}</span>
          </div>
        ))}
      </div>
    </div>
  );
}
