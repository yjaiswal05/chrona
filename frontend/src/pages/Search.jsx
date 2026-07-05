import ChatPanel from "../components/ChatPanel.jsx";
import GraphCanvas from "../components/GraphCanvas.jsx";
import SearchBar from "../components/SearchBar.jsx";

export default function Search({ onAsk, result, graph, onNodeSelect }) {
  return (
    <div className="space-y-5">
      <section className="glass-panel p-6">
        <div className="material-card-header">
          <h2 className="text-2xl font-semibold text-slate-950">Ask why</h2>
        </div>
        <SearchBar onAsk={onAsk} />
      </section>
      <div className="grid gap-5 lg:grid-cols-[420px_1fr]">
        <ChatPanel result={result} />
        <section className="glass-panel p-6">
          <div className="material-card-header">
            <h2 className="text-xl font-semibold text-slate-950">Supporting graph</h2>
          </div>
          <GraphCanvas graph={graph} onNodeSelect={onNodeSelect} highlightedPath={result?.graphPath ?? []} />
        </section>
      </div>
    </div>
  );
}
