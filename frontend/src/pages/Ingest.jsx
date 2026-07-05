import UploadModal from "../components/UploadModal.jsx";

export default function Ingest({ onUpload }) {
  return (
    <div className="space-y-6">
      <section className="glass-panel rounded-3xl border border-slate-200/80 bg-white/95 p-8 shadow-sm">
        <div className="mb-4">
          <p className="text-xs uppercase tracking-[0.2em] text-slate-500">Ingest</p>
          <h1 className="mt-3 text-2xl font-semibold text-slate-950">Add new memory to Cognee Cloud</h1>
          <p className="mt-2 max-w-2xl text-sm leading-6 text-slate-500">
            Choose a file, select the document type, and optionally add title, source, timestamp, or dataset name.
          </p>
        </div>
        <UploadModal onUpload={onUpload} />
      </section>
    </div>
  );
}
