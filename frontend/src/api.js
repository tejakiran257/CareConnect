const API_BASE = import.meta.env.VITE_API_URL || 'http://localhost:8081';

export async function api(path, options = {}) {
  const token = localStorage.getItem('careconnect_token');
  const headers = {
    'Content-Type': 'application/json',
    ...(options.headers || {}),
  };
  if (token) headers.Authorization = `Bearer ${token}`;

  const response = await fetch(`${API_BASE}${path}`, { ...options, headers });
  const body = await response.json().catch(() => null);
  if (!response.ok) {
    throw new Error(body?.message || body?.errors?.[Object.keys(body.errors || {})[0]] || 'Something went wrong');
  }
  return body?.data;
}
