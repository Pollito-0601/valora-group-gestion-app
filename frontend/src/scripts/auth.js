const API_URL = import.meta.env.PUBLIC_API_BASE_URL || 'http://localhost:8080/api/v1';

async function readResponse(response) {
  const body = await response.text();
  let data;
  try { data = body ? JSON.parse(body) : null; } catch { data = body; }
  if (!response.ok) {
    const error = new Error(data?.mensaje || data?.message || response.statusText || 'Request failed');
    error.status = response.status;
    error.code = data?.codigo || data?.code;
    throw error;
  }
  return data;
}

async function request(path, options = {}) {
  const token = sessionStorage.getItem('token');
  const response = await fetch(`${API_URL}${path}`, {
    ...options,
    headers: {
      ...(options.body ? { 'Content-Type': 'application/json' } : {}),
      ...(token ? { Authorization: `Bearer ${token}` } : {}),
      ...options.headers,
    },
  });
  if (response.status === 401 && path !== '/auth/login') {
    auth.clearSession();
  }
  return readResponse(response);
}

const CACHE_TTL_MS = 120000;

function getCached(path) {
  try {
    const raw = sessionStorage.getItem(`valora_cache_${path}`);
    if (!raw) return null;
    const { time, data } = JSON.parse(raw);
    if (Date.now() - time < CACHE_TTL_MS) return data;
  } catch {}
  return null;
}

function setCached(path, data) {
  try {
    sessionStorage.setItem(`valora_cache_${path}`, JSON.stringify({ time: Date.now(), data }));
  } catch {}
}

export function clearCache() {
  try {
    Object.keys(sessionStorage).forEach((key) => {
      if (key.startsWith('valora_cache_')) sessionStorage.removeItem(key);
    });
  } catch {}
}

function clearLegacyAuthStorage() {
  try {
    ['token', 'valora-role', 'valora-user-name', 'valora-user-email', 'valora-requiere-cambio-contrasena']
      .forEach((key) => localStorage.removeItem(key));
  } catch {}
}

export const api = {
  request,
  async get(path, bypassCache = false) {
    if (!bypassCache) {
      const cached = getCached(path);
      if (cached !== null) return cached;
    }
    const data = await request(path);
    setCached(path, data);
    return data;
  },
  async post(path, body) {
    clearCache();
    return request(path, { method: 'POST', body: JSON.stringify(body) });
  },
  async put(path, body) {
    clearCache();
    return request(path, { method: 'PUT', body: JSON.stringify(body) });
  },
  async patch(path, body) {
    clearCache();
    return request(path, { method: 'PATCH', ...(body === undefined ? {} : { body: JSON.stringify(body) }) });
  },
};

async function detectRole() {
  // These protected GET routes are the available role signals: CLIENTE can only
  // read their own projects; only JEFE can list users.
  try {
    await api.get('/proyectos/mis-proyectos');
    return 'CLIENTE';
  } catch (error) {
    if (error.status !== 403) throw error;
  }
  try {
    await api.get('/usuarios');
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

export function parseJwt(token) {
  if (!token) return null;
  try {
    const base64Url = token.split('.')[1];
    if (!base64Url) return null;
    const base64 = base64Url.replace(/-/g, '+').replace(/_/g, '/');
    const jsonPayload = decodeURIComponent(
      atob(base64)
        .split('')
        .map((c) => '%' + ('00' + c.charCodeAt(0).toString(16)).slice(-2))
        .join('')
    );
    return JSON.parse(jsonPayload);
  } catch {
    return null;
  }
}

export function formatInitials(name = '') {
  if (!name) return 'VG';
  const parts = name.trim().split(/\s+/).filter(Boolean);
  if (parts.length >= 2) {
    return (parts[0][0] + parts[1][0]).toUpperCase();
  }
  return name.slice(0, 2).toUpperCase();
}

function deriveNameFromEmail(email = '') {
  if (!email) return '';
  const username = email.split('@')[0] || '';
  return username
    .split(/[._-]/)
    .filter(Boolean)
    .map((part) => part.charAt(0).toUpperCase() + part.slice(1).toLowerCase())
    .join(' ');
}

export const auth = {
  getToken: () => sessionStorage.getItem('token'),
  getRole: () => sessionStorage.getItem('valora-role'),
  getUserName: () => sessionStorage.getItem('valora-user-name'),
  requiresPasswordChange: () => sessionStorage.getItem('valora-requiere-cambio-contrasena') === 'true',
  clearSession() {
    try {
      ['token', 'valora-role', 'valora-user-name', 'valora-user-email', 'valora-requiere-cambio-contrasena']
        .forEach((key) => sessionStorage.removeItem(key));
    } catch {}
    clearLegacyAuthStorage();
    clearCache();
  },
  setUserName(name) {
    if (name) sessionStorage.setItem('valora-user-name', name);
    else sessionStorage.removeItem('valora-user-name');
  },
  getUserEmail() {
    const cached = sessionStorage.getItem('valora-user-email');
    if (cached) return cached;
    const claims = parseJwt(this.getToken());
    return claims?.sub || '';
  },
  getFallbackName(role) {
    const email = this.getUserEmail();
    const derived = deriveNameFromEmail(email);
    if (derived) return derived;
    return role === 'JEFE' ? 'Administrador' : role === 'CLIENTE' ? 'Cliente' : 'Empleado';
  },
  getInitials(name) {
    return formatInitials(name || this.getUserName() || this.getUserEmail());
  },
  async resolveUserProfile() {
    const cached = this.getUserName();
    const role = this.getRole();
    const email = this.getUserEmail();
    const claims = parseJwt(this.getToken());
    const userId = claims?.id;

    if (cached) return { name: cached, role, email };

    try {
      if (role === 'JEFE') {
        const users = await api.get('/usuarios');
        const user = users.find((u) => (userId && String(u.id) === String(userId)) || (email && u.correo?.toLowerCase() === email.toLowerCase()));
        if (user?.nombre) {
          this.setUserName(user.nombre);
          return { name: user.nombre, role, email };
        }
      } else if (role === 'EMPLEADO') {
        const projects = await api.get('/proyectos');
        const proj = projects.find((p) => (userId && String(p.idEmpleadoResponsable) === String(userId)) && p.nombreEmpleadoResponsable);
        if (proj?.nombreEmpleadoResponsable) {
          this.setUserName(proj.nombreEmpleadoResponsable);
          return { name: proj.nombreEmpleadoResponsable, role, email };
        }
      }
    } catch {
      // Fall through to fallback
    }

    const fallback = this.getFallbackName(role);
    this.setUserName(fallback);
    return { name: fallback, role, email };
  },
  setSession(token) { sessionStorage.setItem('token', token); },
  async login(correo, contrasena) {
    this.clearSession();
    const response = await fetch(`${API_URL}/auth/login`, {
      method: 'POST', headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({ correo, contrasena }),
    });
    const data = await readResponse(response);
    this.setSession(data.token);
    sessionStorage.setItem('valora-user-email', correo);
    // Temporary-password accounts may call only the password-change endpoint.
    // Resolve their role only after that required change has completed.
    if (data.requiereCambioContrasena) {
      sessionStorage.setItem('valora-requiere-cambio-contrasena', 'true');
      return data;
    }
    try {
      data.rol = await this.resolveRole();
      await this.resolveUserProfile().catch(() => {});
    } catch (error) {
      this.clearSession();
      throw error;
    }
    return data;
  },
  async resolveRole() {
    const role = await detectRole();
    sessionStorage.setItem('valora-role', role);
    sessionStorage.removeItem('valora-requiere-cambio-contrasena');
    return role;
  },
  async cambiarContrasena(contrasenaActual, nuevaContrasena) {
    if (!this.getToken()) throw new Error('No hay una sesión activa');
    return api.post('/auth/cambiar-contrasena', { contrasenaActual, nuevaContrasena });
  },
  async restablecerContrasena(correo) {
    const response = await fetch(`${API_URL}/auth/restablecer-contrasena`, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({ correo }),
    });
    return readResponse(response);
  },
  async logout() {
    try { if (this.getToken()) await api.post('/auth/logout'); } catch { /* Always clear the local session. */ }
    this.clearSession();
    window.location.href = '/login';
  },
};

export const apiBaseUrl = API_URL;
