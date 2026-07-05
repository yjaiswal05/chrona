import { useMemo, useState } from "react";
import GraphCanvas from "../components/GraphCanvas.jsx";
import NodeDetails from "../components/NodeDetails.jsx";

export default function GraphExplorer({ graph, onNodeSelect, selectedNode }) {
  const [isFullscreen, setIsFullscreen] = useState(false);
  const [refreshKey, setRefreshKey] = useState(0);

  const nodeCount = useMemo(() => graph.nodes?.length ?? 0, [graph.nodes]);
  const edgeCount = useMemo(() => graph.edges?.length ?? 0, [graph.edges]);

  function resetView() {
    // bumping the key remounts the GraphCanvas, causing ReactFlow to refit
    setRefreshKey((k) => k + 1);
  }

  function exportGraph() {
    const payload = { nodes: graph.nodes ?? [], edges: graph.edges ?? [] };
    const blob = new Blob([JSON.stringify(payload, null, 2)], { type: "application/json" });
    const url = URL.createObjectURL(blob);
    const a = document.createElement("a");
    a.href = url;
    a.download = `chrona-graph-${new Date().toISOString()}.json`;
    document.body.appendChild(a);
    a.click();
    a.remove();
    URL.revokeObjectURL(url);
  }

  return (
    <>
      <div className={selectedNode ? "grid gap-5 lg:grid-cols-[1fr_360px]" : "grid gap-5"}>
        <section className="glass-panel p-6">
          <div className="mb-4 flex flex-col gap-4 lg:flex-row lg:items-center lg:justify-between">
            <div>
              <h2 className="text-2xl font-semibold text-slate-950">Graph Explorer</h2>
            </div>

            <div className="flex items-center gap-3">
              <div className="hidden gap-3 sm:flex">
                <button type="button" onClick={resetView} className="material-button material-button-outlined text-sm">
                  Reset view
                </button>
                <button type="button" onClick={exportGraph} className="material-button text-sm">
                  Export JSON
                </button>
              </div>
              <button type="button" onClick={() => setIsFullscreen(true)} className="material-button material-button-outlined text-sm">
                Full screen
              </button>
            </div>
          </div>

                  <div className="mb-4 flex items-center gap-3">
            <div className="inline-flex items-center gap-3 rounded-full border border-material-outline bg-white px-3 py-2 text-sm shadow-sm">
              <div className="text-xs text-slate-500">Nodes</div>
              <div className="text-sm font-semibold text-slate-900">{nodeCount}</div>
            </div>

            <div className="inline-flex items-center gap-3 rounded-full border border-material-outline bg-white px-3 py-2 text-sm shadow-sm">
              <div className="text-xs text-slate-500">Relationships</div>
              <div className="text-sm font-semibold text-slate-900">{edgeCount}</div>
            </div>

            <div className="inline-flex items-center gap-3 rounded-full border border-material-outline bg-white px-3 py-2 text-sm shadow-sm">
              <div className="text-xs text-slate-500">Updated</div>
              <div className="text-sm font-semibold text-slate-900">{new Date().toLocaleString()}</div>
            </div>
          </div>

          <GraphCanvas key={refreshKey} graph={graph} onNodeSelect={onNodeSelect} />
        </section>

        {selectedNode && (
          <aside className="sticky top-6">
            <NodeDetails node={selectedNode} />
          </aside>
        )}
      </div>

      {isFullscreen && (
        <div className="fixed inset-0 z-50 flex flex-col bg-slate-950/80 p-4 backdrop-blur-sm">
          <div className="mb-3 flex items-center justify-between rounded-2xl bg-white px-4 py-3 shadow-lg">
            <div>
              <h3 className="text-lg font-semibold text-slate-950">Graph Explorer</h3>
            </div>
            <button type="button" onClick={() => setIsFullscreen(false)} className="material-button material-button-outlined text-sm">
              Close
            </button>
          </div>
          <div className="flex-1 rounded-3xl border border-material-outline bg-white p-4 shadow-xl">
            <GraphCanvas graph={graph} onNodeSelect={onNodeSelect} />
          </div>
        </div>
      )}
    </>
  );
}
