import { useCallback, useEffect, useMemo, useState } from "react";
import ReactFlow, { Background, Controls, MiniMap } from "reactflow";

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
  Customer: "#8b5cf6",
  TextSummary: "#7c3aed",
  DocumentChunk: "#0ea5e9",
  Entity: "#22c55e",
  EntityType: "#64748b",
  TextDocument: "#f59e0b",
  Skill: "#14b8a6",
  NodeSet: "#ec4899"
};

const typeOrder = [
  "Project",
  "Service",
  "Technology",
  "Decision",
  "Pull Request",
  "Incident",
  "Meeting",
  "Architecture Document",
  "Engineer",
  "Customer",
  "TextSummary",
  "DocumentChunk",
  "Entity",
  "EntityType",
  "TextDocument",
  "Skill",
  "NodeSet"
];

const typeBadgeClasses = {
  Project: "border-sky-300 bg-sky-100 text-sky-700",
  Service: "border-cyan-300 bg-cyan-100 text-cyan-700",
  Technology: "border-slate-300 bg-slate-100 text-slate-700",
  Decision: "border-amber-300 bg-amber-100 text-amber-700",
  Incident: "border-rose-300 bg-rose-100 text-rose-700",
  "Pull Request": "border-emerald-300 bg-emerald-100 text-emerald-700",
  Meeting: "border-violet-300 bg-violet-100 text-violet-700",
  "Architecture Document": "border-yellow-300 bg-yellow-100 text-yellow-700",
  Engineer: "border-orange-300 bg-orange-100 text-orange-700",
  Customer: "border-fuchsia-300 bg-fuchsia-100 text-fuchsia-700"
};

function normalizeQuery(value) {
  return value?.trim().toLowerCase() || "";
}

function buildTreeLayout(nodes, edges) {
  if (!nodes.length) {
    return {};
  }

  const adjacency = new Map(nodes.map((node) => [node.id, []]));
  const visibleNodeIds = new Set(nodes.map((node) => node.id));

  edges.forEach((edge) => {
    if (visibleNodeIds.has(edge.source) && visibleNodeIds.has(edge.target)) {
      adjacency.get(edge.source)?.push(edge.target);
      adjacency.get(edge.target)?.push(edge.source);
    }
  });

  const typeGroups = new Map();
  nodes.forEach((node) => {
    const group = typeGroups.get(node.type) ?? [];
    group.push(node);
    typeGroups.set(node.type, group);
  });

  const orderedTypes = [...typeGroups.keys()].sort((a, b) => {
    const aIndex = typeOrder.indexOf(a);
    const bIndex = typeOrder.indexOf(b);
    return (aIndex === -1 ? 999 : aIndex) - (bIndex === -1 ? 999 : bIndex);
  });

  const positions = {};
  const columnWidth = 360;
  const rowHeight = 210;
  const horizontalPadding = 80;
  const verticalPadding = 70;
  const nodeWidth = 180;
  const nodeHeight = 70;
  const rowGap = 140;
  const columnGap = 120;

  orderedTypes.forEach((type, columnIndex) => {
    const groupNodes = typeGroups.get(type) ?? [];
    groupNodes.forEach((node, rowIndex) => {
      const row = Math.floor(rowIndex / 2);
      const colInRow = rowIndex % 2;
      const offsetX = colInRow === 1 ? columnGap : 0;
      const offsetY = row % 2 === 1 ? rowGap / 2 : 0;
      const xBase = columnIndex * columnWidth + horizontalPadding + offsetX;
      const yBase = row * rowHeight + verticalPadding + offsetY;

      positions[node.id] = {
        x: xBase + (columnIndex % 2 === 1 ? 30 : 0),
        y: yBase + (columnIndex % 3 === 0 ? 0 : 40)
      };
    });
  });

  const rootNode = nodes.find((node) => node.type === "Project") ?? nodes[0];
  if (rootNode) {
    positions[rootNode.id] = { x: 90, y: 70 };
  }

  return positions;
}

export default function GraphCanvas({ graph, onNodeSelect, highlightedPath = [], filterTypes = [], searchQuery = "" }) {
  const [animationStep, setAnimationStep] = useState(0);
  const [activeNodeId, setActiveNodeId] = useState(null);

  const normalizedQuery = useMemo(() => normalizeQuery(searchQuery), [searchQuery]);

  useEffect(() => {
    if (!highlightedPath.length) {
      setAnimationStep(0);
      return;
    }

    setAnimationStep(1);
    const interval = window.setInterval(() => {
      setAnimationStep((prev) => {
        if (prev >= highlightedPath.length) {
          window.clearInterval(interval);
          return prev;
        }
        return prev + 1;
      });
    }, 350);

    return () => window.clearInterval(interval);
  }, [highlightedPath.join(",")]);

  const filteredNodes = useMemo(() => {
    const activeTypes = filterTypes.length
      ? filterTypes
      : Array.from(new Set([...(graph.nodes?.map((node) => node.type) ?? []), ...Object.keys(typeColors)]));
    return graph.nodes.filter((node) => {
      if (!activeTypes.includes(node.type)) {
        return false;
      }

      if (!normalizedQuery) {
        return true;
      }

      const text = `${node.title} ${node.type} ${node.summary}`.toLowerCase();
      return text.includes(normalizedQuery);
    });
  }, [graph.nodes, filterTypes, normalizedQuery]);

  const filteredEdges = useMemo(() => {
    const visibleNodeIds = new Set(filteredNodes.map((node) => node.id));
    return graph.edges.filter((edge) => visibleNodeIds.has(edge.source) && visibleNodeIds.has(edge.target));
  }, [graph.edges, filteredNodes]);

  const layoutPositions = useMemo(() => buildTreeLayout(filteredNodes, filteredEdges), [filteredEdges, filteredNodes]);
  const [draggedPositions, setDraggedPositions] = useState({});

  const onNodeDragStop = useCallback((_, node) => {
    setDraggedPositions((current) => ({ ...current, [node.id]: node.position }));
  }, []);

  const selectedPath = useMemo(() => {
    if (!activeNodeId || !filteredNodes.length) {
      return [];
    }

    const visibleNodeIds = new Set(filteredNodes.map((node) => node.id));
    const adjacency = new Map(filteredNodes.map((node) => [node.id, []]));

    filteredEdges.forEach((edge) => {
      if (visibleNodeIds.has(edge.source) && visibleNodeIds.has(edge.target)) {
        adjacency.get(edge.source)?.push(edge.target);
        adjacency.get(edge.target)?.push(edge.source);
      }
    });

    const rootId = filteredNodes[0]?.id;
    if (!rootId || !visibleNodeIds.has(activeNodeId)) {
      return [];
    }

    const parentMap = new Map([[rootId, null]]);
    const queue = [rootId];
    const visited = new Set([rootId]);

    while (queue.length) {
      const current = queue.shift();
      if (!current) {
        continue;
      }

      if (current === activeNodeId) {
        break;
      }

      const neighbors = (adjacency.get(current) ?? []).filter((neighbor) => visibleNodeIds.has(neighbor) && !visited.has(neighbor));
      neighbors.forEach((neighbor) => {
        parentMap.set(neighbor, current);
        visited.add(neighbor);
        queue.push(neighbor);
      });
    }

    if (!parentMap.has(activeNodeId)) {
      return [];
    }

    const pathToSelection = [];
    let cursor = activeNodeId;
    while (cursor) {
      pathToSelection.push(cursor);
      cursor = parentMap.get(cursor);
    }
    pathToSelection.reverse();

    const leafPath = [];
    let currentNode = activeNodeId;
    const usedIds = new Set(pathToSelection);

    while (true) {
      const nextNeighbors = (adjacency.get(currentNode) ?? []).filter((neighbor) => visibleNodeIds.has(neighbor) && !usedIds.has(neighbor));
      if (!nextNeighbors.length) {
        break;
      }

      const nextNode = nextNeighbors[0];
      leafPath.push(nextNode);
      usedIds.add(nextNode);
      currentNode = nextNode;
    }

    return [...pathToSelection, ...leafPath];
  }, [activeNodeId, filteredEdges, filteredNodes]);

  const activeNodes = new Set(highlightedPath.slice(0, animationStep));
  selectedPath.forEach((id) => activeNodes.add(id));
  const activeEdges = new Set(
    highlightedPath.slice(0, Math.max(0, animationStep)).flatMap((id, index, path) => {
      if (index === path.length - 1) return [];
      return [`${id}-${path[index + 1]}`, `${path[index + 1]}-${id}`];
    })
  );

  selectedPath.forEach((id, index, path) => {
    if (index < path.length - 1) {
      activeEdges.add(`${id}-${path[index + 1]}`);
      activeEdges.add(`${path[index + 1]}-${id}`);
    }
  });

  const connectedNodeIds = useMemo(() => {
    if (!activeNodeId) {
      return new Set();
    }

    const neighbors = new Set();
    filteredEdges.forEach((edge) => {
      if (edge.source === activeNodeId) {
        neighbors.add(edge.target);
      }
      if (edge.target === activeNodeId) {
        neighbors.add(edge.source);
      }
    });

    return neighbors;
  }, [activeNodeId, filteredEdges]);

  const animatedEdgeIds = useMemo(() => {
    if (!activeNodeId) {
      return activeEdges;
    }

    const related = new Set(activeEdges);
    filteredEdges.forEach((edge) => {
      if (edge.source === activeNodeId || edge.target === activeNodeId) {
        related.add(`${edge.source}-${edge.target}`);
      }
    });

    return related;
  }, [activeEdges, activeNodeId, filteredEdges]);

  const isFocusMode = Boolean(activeNodeId);

  const nodes = filteredNodes.map((node) => {
    const highlighted = activeNodes.has(node.id) || node.id === activeNodeId || connectedNodeIds.has(node.id);
    const color = typeColors[node.type] ?? "#6ce5f7";
    const isVisible = !isFocusMode || highlighted;
    const position = draggedPositions[node.id] ?? layoutPositions[node.id] ?? { x: 0, y: 0 };

    return {
      id: node.id,
      position,
      data: { label: `${node.type}\n${node.title}` },
      style: {
        background: "#ffffff",
        border: "1px solid rgba(148, 163, 184, 0.24)",
        borderLeft: `6px solid ${color}`,
        color: "#0f172a",
        minWidth: 180,
        width: 180,
        minHeight: 70,
        padding: 12,
        borderRadius: 18,
        margin: 24,
        boxShadow: highlighted ? "0 16px 40px rgba(15, 23, 42, 0.14)" : "0 6px 18px rgba(15, 23, 42, 0.08)",
        opacity: isVisible ? 1 : 0.24,
        filter: isVisible ? "none" : "blur(1.5px)"
      }
    };
  });

  const edges = filteredEdges.map((edge, index) => {
    const edgeId = `${edge.source}-${edge.target}`;
    const isHighlighted = animatedEdgeIds.has(edgeId);
    const isVisible = !isFocusMode || isHighlighted;

    return {
      id: `${edgeId}-${index}`,
      source: edge.source,
      target: edge.target,
      label: isHighlighted ? edge.relationType : "",
      animated: isHighlighted,
      style: {
        stroke: isHighlighted ? "#f59e0b" : "#64748b",
        strokeWidth: isHighlighted ? 2.6 : 1.2,
        opacity: isVisible ? 1 : 0.16
      },
      labelStyle: {
        fill: isHighlighted ? "#0f172a" : "#475569",
        fontSize: isHighlighted ? 12 : 10,
        fontWeight: isHighlighted ? 600 : 500
      },
      labelShowBg: true,
      labelBgStyle: {
        fill: "#ffffff",
        fillOpacity: 0.95
      },
      labelBgPadding: [4, 4]
    };
  });

  if (!nodes.length) {
    return (
      <div className="flex h-[580px] items-center justify-center rounded-3xl border border-material-outline bg-white px-6 text-center text-slate-500">
        No nodes match the current filters. Try broadening your search or allowing more types.
      </div>
    );
  }

  const presentTypes = new Set(graph.nodes.map((n) => n.type));
  const sortedTypes = [...presentTypes].sort((a, b) => {
    const aIndex = typeOrder.indexOf(a);
    const bIndex = typeOrder.indexOf(b);
    return (aIndex === -1 ? 999 : aIndex) - (bIndex === -1 ? 999 : bIndex);
  });

  return (
    <div className="relative h-[580px] overflow-hidden rounded-3xl border border-material-outline bg-white shadow-sm">
      <div className="absolute top-4 right-4 z-30 rounded-lg border border-material-outline bg-white/95 p-2 shadow-sm backdrop-blur-sm max-h-50 overflow-auto">
        <div className="flex flex-col gap-2">
          {sortedTypes.map((type) => (
            <div key={type} className="flex items-center gap-2 text-xs text-slate-700 whitespace-nowrap px-2 py-0.5">
              <span className="inline-block h-2.5 w-2.5 rounded-full" style={{ background: typeColors[type] }} />
              <span>{type}</span>
            </div>
          ))}
        </div>
      </div>

      <ReactFlow
        nodes={nodes}
        edges={edges}
        fitView
        nodesDraggable={true}
        onNodeDragStop={onNodeDragStop}
        onNodeClick={(_, node) => {
          setActiveNodeId(node.id);
          onNodeSelect?.(node.id);
        }}
        onPaneClick={() => {
          setActiveNodeId(null);
          onNodeSelect?.(null);
        }}
      >
        <MiniMap nodeColor={(node) => node.style?.borderColor ?? "#6ce5f7"} />
        <Controls />
        <Background color="#f1f5f9" gap={18} />
      </ReactFlow>
    </div>
  );
}

