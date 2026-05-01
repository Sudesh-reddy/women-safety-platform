const API_BASE = "/api";

async function request(path, options = {}, token) {
  const response = await fetch(`${API_BASE}${path}`, {
    ...options,
    headers: {
      "Content-Type": "application/json",
      ...(token ? { "X-Auth-Token": token } : {}),
      ...(options.headers || {})
    }
  });

  if (!response.ok) {
    let message = "Something went wrong.";

    try {
      const payload = await response.json();
      message = payload.message || payload.error || message;
    } catch (error) {
      message = response.statusText || message;
    }

    throw new Error(message);
  }

  return response.json();
}

export function register(payload) {
  return request(
    "/auth/register",
    {
      method: "POST",
      body: JSON.stringify(payload)
    }
  );
}

export function login(payload) {
  return request(
    "/auth/login",
    {
      method: "POST",
      body: JSON.stringify(payload)
    }
  );
}

export function fetchDashboard(token) {
  return request("/dashboard", {}, token);
}

export function fetchMapFeed(token) {
  return request("/map", {}, token);
}

export function createAlert(payload, token) {
  return request(
    "/alerts",
    {
      method: "POST",
      body: JSON.stringify(payload)
    },
    token
  );
}

export function createIncidentReport(payload, token) {
  return request(
    "/reports",
    {
      method: "POST",
      body: JSON.stringify(payload)
    },
    token
  );
}

export function updateLocation(payload, token) {
  return request(
    "/location",
    {
      method: "POST",
      body: JSON.stringify(payload)
    },
    token
  );
}

export function fetchAdminOverview(token) {
  return request("/admin/overview", {}, token);
}

export function updateAlertStatus(id, status, token) {
  return request(
    `/admin/alerts/${id}/status`,
    {
      method: "PUT",
      body: JSON.stringify({ status })
    },
    token
  );
}

export function updateReportStatus(id, status, token) {
  return request(
    `/admin/reports/${id}/status`,
    {
      method: "PUT",
      body: JSON.stringify({ status })
    },
    token
  );
}
