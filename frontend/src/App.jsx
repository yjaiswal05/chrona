import { useEffect, useMemo, useState } from "react";
import { motion } from "framer-motion";
import { askQuestion, fetchGraph, fetchNode, uploadDocument } from "./api/client.js";
import Dashboard from "./pages/Dashboard.jsx";
import GraphExplorer from "./pages/GraphExplorer.jsx";
import Ingest from "./pages/Ingest.jsx";
import Search from "./pages/Search.jsx";

const navItems = [
  { key: "Dashboard", label: "Dashboard", icon: "dashboard" },
  { key: "Graph", label: "Graph", icon: "graph" },
  { key: "Reasoning", label: "Reasoning", icon: "reasoning" },
  { key: "Ingest", label: "Ingest", icon: "ingest" },
  { key: "Timeline", label: "Timeline", icon: "timeline" }
];

function NavIcon({ type, active }) {
  const stroke = active ? "#ffffff" : "#475569";
  const size = 18;

  switch (type) {
    case "dashboard":
      return (
        <svg width={size} height={size} viewBox="0 0 24 24" fill="none" stroke={stroke} strokeWidth="2" strokeLinecap="round" strokeLinejoin="round">
          <rect x="3" y="3" width="18" height="18" rx="2" />
          <path d="M8 3v18" />
          <path d="M16 3v18" />
          <path d="M3 8h18" />
        </svg>
      );
    case "graph":
      return (
        <svg width={size} height={size} viewBox="0 0 24 24" fill="none" stroke={stroke} strokeWidth="2" strokeLinecap="round" strokeLinejoin="round">
          <circle cx="6" cy="18" r="2" />
          <circle cx="12" cy="6" r="2" />
          <circle cx="18" cy="14" r="2" />
          <path d="M7.7 16.1L11.3 7.9" />
          <path d="M12.7 8.1L17.3 13.9" />
        </svg>
      );
    case "reasoning":
      return (
        <svg width={size} height={size} viewBox="0 0 24 24" fill="none" stroke={stroke} strokeWidth="2" strokeLinecap="round" strokeLinejoin="round">
          <path d="M9 18h6" />
          <path d="M12 18v3" />
          <path d="M10 9a2 2 0 1 1 4 0c0 1.5-.9 2.4-1.5 3.1C12.5 13.6 12 14 12 15" />
          <path d="M12 4a4 4 0 0 0-4 4c0 2.22 2 4 2 4" />
        </svg>
      );
    case "ingest":
      return (
        <svg width={size} height={size} viewBox="0 0 24 24" fill="none" stroke={stroke} strokeWidth="2" strokeLinecap="round" strokeLinejoin="round">
          <path d="M12 3v12" />
          <path d="M8 11l4 4 4-4" />
          <rect x="4" y="17" width="16" height="4" rx="1" />
        </svg>
      );
    case "timeline":
      return (
        <svg width={size} height={size} viewBox="0 0 24 24" fill="none" stroke={stroke} strokeWidth="2" strokeLinecap="round" strokeLinejoin="round">
          <circle cx="12" cy="12" r="8" />
          <path d="M12 8v4l3 2" />
        </svg>
      );
    default:
      return null;
  }
}

export default function App() {
  const [activeTab, setActiveTab] = useState("Dashboard");
  const [graph, setGraph] = useState({ nodes: [], edges: [] });
  const [selectedNode, setSelectedNode] = useState(null);
  const [queryResult, setQueryResult] = useState(null);
  const [status, setStatus] = useState("Ready to remember.");

  useEffect(() => {
    refreshGraph();
  }, []);

  async function refreshGraph() {
    const nextGraph = await fetchGraph();
    setGraph(nextGraph);
    setStatus(`${nextGraph.nodes.length} memories visible.`);
  }

  async function handleUpload(file, documentType, metadata = {}) {
    setStatus("Ingesting memory...");
    await uploadDocument(file, documentType, metadata);
    await refreshGraph();
  }

  async function handleQuestion(question) {
    setStatus("Tracing graph evidence...");
    const result = await askQuestion(question);
    setQueryResult(result);
    setStatus(result.graphPath.length ? "Answer backed by graph evidence." : "No supporting memory found.");
  }

  async function handleNodeSelect(nodeId) {
    if (!nodeId) {
      setSelectedNode(null);
      return;
    }

    setSelectedNode(await fetchNode(nodeId));
  }

  const page = useMemo(() => {
    if (activeTab === "Graph") {
      return <GraphExplorer graph={graph} onNodeSelect={handleNodeSelect} selectedNode={selectedNode} />;
    }
    if (activeTab === "Reasoning") {
      return <Search onAsk={handleQuestion} result={queryResult} graph={graph} onNodeSelect={handleNodeSelect} />;
    }
    if (activeTab === "Ingest") {
      return <Ingest onUpload={handleUpload} />;
    }
    return <Dashboard graph={graph} status={status} />;
  }, [activeTab, graph, selectedNode, queryResult, status]);

  return (
    <main className="min-h-screen bg-material-background text-material-onSurface">
      <div className="mx-auto flex min-h-screen max-w-7xl gap-6 px-6 py-6">
<aside className="flex w-64 flex-col gap-5 rounded-3xl bg-white/95 p-4 shadow-[0_12px_36px_rgba(15,23,42,0.08)] backdrop-blur-sm">
            <div>
              <p className="text-[10px] font-semibold uppercase tracking-[0.35em] text-slate-500">Chrona</p>
              <h2 className="mt-3 text-lg font-semibold text-slate-950">Enterprise Ops</h2>
            </div>
            <nav className="space-y-1">
              {navItems.map((item) => (
                <button
                  key={item.key}
                  className={`flex w-full items-center gap-3 rounded-2xl px-3 py-2 text-left text-sm font-medium transition ${activeTab === item.key ? "bg-material-primary text-white shadow-sm" : "text-slate-700 hover:bg-slate-100"}`}
                  onClick={() => setActiveTab(item.key)}
                >
                  <span className="flex h-9 w-9 items-center justify-center rounded-2xl bg-slate-100" aria-hidden="true">
                    <NavIcon type={item.icon} active={activeTab === item.key} />
                  </span>
                <span>{item.label}</span>
              </button>
            ))}
          </nav>
        </aside>

        <div className="flex-1">
          <header className="mb-6 rounded-3xl bg-white p-6 shadow-[0_12px_36px_rgba(15,23,42,0.08)]">
            <p className="text-xs uppercase tracking-[0.2em] text-slate-500">{activeTab}</p>
            <h1 className="mt-3 text-3xl font-semibold text-slate-950">{activeTab === "Dashboard" ? "Hi Yash" : activeTab === "Graph" ? "Explore the graph" : activeTab === "Reasoning" ? "Trace reasoning" : activeTab === "Ingest" ? "Ingest new memories" : "Browse the timeline"}</h1>
            <p className="mt-2 max-w-2xl text-sm leading-6 text-slate-500">{activeTab === "Dashboard" ? "Good Morning" : activeTab === "Graph" ? "Inspect the memory graph and relationships." : activeTab === "Reasoning" ? "Ask questions and see graph-backed evidence." : activeTab === "Ingest" ? "Add new meeting transcripts, ADRs, incidents, or PR summaries." : "Filter the memory timeline by date."}</p>
          </header>
          <motion.section initial={{ opacity: 0, y: 12 }} animate={{ opacity: 1, y: 0 }} className="flex-1">
            {page}
          </motion.section>
        </div>
      </div>
    </main>
  );
}
