const API_BASE = import.meta.env.VITE_API_URL ?? 'http://localhost:8080';

async function request(path, options = {}) {
  const response = await fetch(`${API_BASE}${path}`, {
    headers: { 'Content-Type': 'application/json', ...(options.headers ?? {}) },
    ...options,
  });

  if (response.status === 204) {
    return null;
  }

  const text = await response.text();
  const payload = text ? safeJson(text) : null;

  if (!response.ok) {
    const details = payload?.details?.length ? ` (${payload.details.join(', ')})` : '';
    throw new Error((payload?.message || `Erreur HTTP ${response.status}`) + details);
  }

  return payload;
}

function safeJson(text) {
  try {
    return JSON.parse(text);
  } catch {
    return text;
  }
}

export const api = {
  beneficiaries: {
    list: (query = '') =>
      request(`/api/beneficiaries${query ? `?q=${encodeURIComponent(query)}` : ''}`),
    create: (body) =>
      request('/api/beneficiaries', { method: 'POST', body: JSON.stringify(body) }),
    update: (id, body) =>
      request(`/api/beneficiaries/${id}`, { method: 'PUT', body: JSON.stringify(body) }),
    remove: (id) => request(`/api/beneficiaries/${id}`, { method: 'DELETE' }),
    history: (id) => request(`/api/beneficiaries/${id}/history`),
  },
  transfers: {
    list: ({ status, beneficiaryId } = {}) => {
      const params = new URLSearchParams();
      if (status) params.set('status', status);
      if (beneficiaryId) params.set('beneficiaryId', beneficiaryId);
      const qs = params.toString();
      return request(`/api/transfers${qs ? `?${qs}` : ''}`);
    },
    create: (body) =>
      request('/api/transfers', { method: 'POST', body: JSON.stringify(body) }),
    execute: (id) => request(`/api/transfers/${id}/execute`, { method: 'POST' }),
    reject: (id, motif) =>
      request(`/api/transfers/${id}/reject?motif=${encodeURIComponent(motif)}`, {
        method: 'POST',
      }),
    cancel: (id) => request(`/api/transfers/${id}/cancel`, { method: 'POST' }),
    statistics: () => request('/api/transfers/statistics'),
    history: (id) => request(`/api/transfers/${id}/history`),
  },
  chat: {
    send: (message, conversationId) =>
      request('/api/chat', {
        method: 'POST',
        body: JSON.stringify({ message, conversationId }),
      }),
  },
};
