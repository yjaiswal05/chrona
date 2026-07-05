import { useState } from "react";

const documentTypes = [
  "Meeting Transcript",
  "Architecture Decision Record",
  "Incident Report",
  "Pull Request Summary"
];

export default function UploadModal({ onUpload }) {
  const [file, setFile] = useState(null);
  const [documentType, setDocumentType] = useState(documentTypes[0]);
  const [title, setTitle] = useState("");
  const [source, setSource] = useState("");
  const [datasetName, setDatasetName] = useState("");
  const [timestamp, setTimestamp] = useState("");

  async function handleSubmit(event) {
    event.preventDefault();
    if (!file) {
      return;
    }
    const metadata = {
      title,
      sourceDocument: source,
      timestamp,
      datasetName
    };
    await onUpload(file, documentType, metadata);
    setFile(null);
    setTitle("");
    setSource("");
    setDatasetName("");
    setTimestamp("");
  }

  return (
    <form onSubmit={handleSubmit} className="glass-panel p-6">
      <div className="material-card-header">
        <h2 className="text-xl font-semibold text-slate-950">Ingest memory</h2>
        <p className="text-sm text-slate-500">Upload a meeting, ADR, incident report, or PR summary.</p>
      </div>
      <div className="space-y-3">
        <select className="material-select" value={documentType} onChange={(event) => setDocumentType(event.target.value)}>
          {documentTypes.map((type) => (
            <option key={type}>{type}</option>
          ))}
        </select>
        <input className="material-input" placeholder="Title (optional)" value={title} onChange={(e) => setTitle(e.target.value)} />
        <input className="material-input" placeholder="Source document or URL (optional)" value={source} onChange={(e) => setSource(e.target.value)} />
        <input className="material-input" type="datetime-local" placeholder="Timestamp (optional)" value={timestamp} onChange={(e) => setTimestamp(e.target.value)} />
        <input className="material-input" placeholder="Dataset name (optional)" value={datasetName} onChange={(e) => setDatasetName(e.target.value)} />
        <input className="material-input border-dashed" type="file" onChange={(event) => setFile(event.target.files?.[0])} />
        <button className="material-button material-button-contained w-full disabled:opacity-50" disabled={!file}>
          Store in graph
        </button>
      </div>
    </form>
  );
}
