const API_BASE = import.meta.env.VITE_API_BASE_URL ?? "";

export async function fetchGraph() {
  const response = await fetch(`${API_BASE}/api/graph`);
  return parseResponse(response);
}

export async function fetchTimeline(date) {
  const response = await fetch(`${API_BASE}/api/timeline?date=${date}`);
  return parseResponse(response);
}

export async function fetchNode(id) {
  const response = await fetch(`${API_BASE}/api/node/${id}`);
  return parseResponse(response);
}

export async function seedDemoData() {
  const response = await fetch(`${API_BASE}/api/demo/seed`, {
    method: "POST"
  });
  return parseResponse(response);
}

export async function uploadDocument(file, documentType, metadata = {}) {
  const formData = new FormData();
  formData.append("document", file);
  if (documentType) {
    formData.append("documentType", documentType);
  }
  Object.entries(metadata).forEach(([k, v]) => {
    if (v !== undefined && v !== null && String(v).length > 0) {
      formData.append(k, String(v));
    }
  });
  const response = await fetch(`${API_BASE}/api/upload`, {
    method: "POST",
    body: formData
  });
  return parseResponse(response);
}

export async function askQuestion(question) {
  const response = await fetch(`${API_BASE}/api/query`, {
    method: "POST",
    headers: { "Content-Type": "application/json" },
    body: JSON.stringify({ question })
  });
  return parseResponse(response);
}

async function parseResponse(response) {
  if (!response.ok) {
    throw new Error(`Chrona API returned ${response.status}`);
  }
  return response.json();
}
