import { useState } from "react";

export default function SearchBar({ onAsk }) {
  const [question, setQuestion] = useState("Why are we using PostgreSQL?");

  async function handleSubmit(event) {
    event.preventDefault();
    await onAsk(question);
  }

  return (
    <form onSubmit={handleSubmit} className="flex flex-col gap-3 sm:flex-row">
      <input
        className="material-input"
        value={question}
        onChange={(event) => setQuestion(event.target.value)}
        placeholder="Ask why a decision happened..."
      />
      <button type="submit" className="material-button material-button-contained w-full sm:w-auto">
        Ask
      </button>
    </form>
  );
}
