const API_URL = import.meta.env.PUBLIC_API_BASE_URL || 'http://localhost:8080/api/v1';

async function readResponse(response) {
  const body = await response.text();
  let data;
  try { data = body ? JSON.parse(body) : null; } catch { data = body; }
  if (!response.ok) {
    const error = new Error(data?.mensaje || data?.message || response.statusText || 'Request failed');
    error.status = response.status;
    throw error;
  }
  return data;
}

async function request(path, options = {}) {
  const token = localStorage.getItem('token');
  const response = await fetch(`${API_URL}${path}`, {
    ...options,
    headers: {
      ...(options.body ? { 'Content-Type': 'application/json' } : {}),
      ...(token ? { Authorization: `Bearer ${token}` } : {}),
      ...options.headers,
    },
  });
  if (response.status === 401 && path !== '/auth/login') {
    localStorage.removeItem('token');
    localStorage.removeItem('valora-role');
  }
  return readResponse(response);
}

export const api = {
  request,
  get: (path) => request(path),
  post: (path, body) => request(path, { method: 'POST', body: JSON.stringify(body) }),
  put: (path, body) => request(path, { method: 'PUT', body: JSON.stringify(body) }),
  patch: (path, body) => request(path, { method: 'PATCH', ...(body === undefined ? {} : { body: JSON.stringify(body) }) }),
};

async function detectRole() {
  // These protected GET routes are the available role signals: CLIENTE can only
  // read their own projects; only JEFE can list employees.
  try {
    await api.get('/proyectos/mis-proyectos');
    return 'CLIENTE';
  } catch (error) {
    if (error.status !== 403) throw error;
  }
  try {
    await api.get('/empleados');
    return 'JEFE';
  } catch (error) {
    if (error.status !== 403) throw error;
  }
  try {
    await api.get('/proyectos');
  } catch (error) {
    if (error.status === 403) {
      error.code = 'PROFILE_UNRESOLVED';
      error.message = 'PROFILE_UNRESOLVED';
    }
    throw error;
  }
  return 'EMPLEADO';
}

export const auth = {
  getToken: () => localStorage.getItem('token'),
  getRole: () => localStorage.getItem('valora-role'),
  setSession(token) { localStorage.setItem('token', token); },
  async login(correo, contrasena) {
    const response = await fetch(`${API_URL}/auth/login`, {
      method: 'POST', headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({ correo, contrasena }),
    });
    const data = await readResponse(response);
    this.setSession(data.token);
    // Temporary-password accounts may call only the password-change endpoint.
    // Resolve their role only after that required change has completed.
    if (data.requiereCambioContrasena) return data;
    try { data.rol = await this.resolveRole(); }
    catch (error) { localStorage.removeItem('token'); throw error; }
    return data;
  },
  async resolveRole() {
    const role = await detectRole();
    localStorage.setItem('valora-role', role);
    return role;
  },
  async cambiarContrasena(contrasenaActual, nuevaContrasena) {
    if (!this.getToken()) throw new Error('No hay una sesión activa');
    return api.post('/auth/cambiar-contrasena', { contrasenaActual, nuevaContrasena });
  },
  async logout() {
    try { if (this.getToken()) await api.post('/auth/logout'); } catch { /* Always clear the local session. */ }
    localStorage.removeItem('token');
    localStorage.removeItem('valora-role');
    window.location.href = '/login';
  },
};

export const apiBaseUrl = API_URL;
