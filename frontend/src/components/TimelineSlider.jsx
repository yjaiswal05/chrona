import { useEffect, useState } from "react";

export default function TimelineSlider({ onChange }) {
  const [date, setDate] = useState(new Date().toISOString().slice(0, 10));
  const [isPending, setIsPending] = useState(false);

  useEffect(() => {
    const timer = window.setTimeout(() => {
      setIsPending(true);
      Promise.resolve(onChange(date)).finally(() => setIsPending(false));
    }, 250);

    return () => window.clearTimeout(timer);
  }, [date, onChange]);

  return (
    <section className="glass-panel p-6">
      <div className="mb-4 flex flex-col gap-3 sm:flex-row sm:items-center sm:justify-between">
        <div>
          <h2 className="text-xl font-semibold text-slate-950">Historical timeline</h2>
          <p className="text-sm text-slate-500">Render only memories known on or before the selected date.</p>
        </div>
        <span className="rounded-full bg-slate-100 px-3 py-1 text-xs text-slate-500">
          {isPending ? "Updating…" : `As of ${date}`}
        </span>
      </div>
      <input
        className="material-input"
        type="date"
        value={date}
        onChange={(event) => setDate(event.target.value)}
      />
    </section>
  );
}
