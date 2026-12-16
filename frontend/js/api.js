const API_BASE_URL = window.VELORA_CONFIG.API_BASE_URL;

async function apiRequest(endpoint, options = {}) {
  const method = (options.method || "GET").toUpperCase();

  const headers = {
    "Content-Type": "application/json",
    ...options.headers,
  };

  // Get a CSRF token before requests that change data.
  if (!["GET", "HEAD", "OPTIONS", "TRACE"].includes(method)) {
    const csrfResponse = await fetch(`${API_BASE_URL}/csrf`, {
      method: "GET",
      credentials: "include",
    });

    const csrfData = await csrfResponse.json().catch(() => null);

    if (!csrfResponse.ok || !csrfData?.token) {
      throw new Error("Could not obtain CSRF token.");
    }

    headers["X-XSRF-TOKEN"] = csrfData.token;
  }

  const response = await fetch(`${API_BASE_URL}${endpoint}`, {
    ...options,
    credentials: "include",
    headers,
  });

  const data = await response.json().catch(() => null);

  if (!response.ok) {
    throw new Error(data?.message || `Request failed (${response.status})`);
  }

  return data;
}
