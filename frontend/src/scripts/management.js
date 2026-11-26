import { api, auth } from './auth.js';

const definitions = {
  projects: { path: '/proyectos', roles: ['JEFE', 'EMPLEADO'], addRole: ['JEFE', 'EMPLEADO'], columns: [['nombre','name'],['nombreCliente','customer'],['nombreEmpleadoResponsable','responsible'],['estado','status'],['porcentajeProgreso','progress'],['fechaFinEstimada','endDate']], fields: [
    ['nombre','name','text',true], ['descripcion','description','textarea'], ['direccion','address','text'], ['idCliente','customer','clients',true], ['idEmpleadoResponsable','responsible','employees',true], ['fechaInicio','startDate','date',true], ['fechaFinEstimada','endDate','date'], ['fechaFinReal','actualEndDate','date'],
  ] },
  clients: { path: '/clientes', roles: ['JEFE','EMPLEADO'], addRole: ['JEFE'], columns: [['nombre','name'],['correo','email'],['telefono','phone'],['estadoCuenta','status']], fields: [['nombre','name','text',true],['correo','email','email',true],['telefono','phone','tel'],['direccion','address','text']] },
  employees: { path: '/empleados', roles: ['JEFE'], addRole: ['JEFE'], columns: [['nombre','name'],['correo','email'],['puesto','position'],['telefono','phone'],['estadoUsuario','status']], fields: [['idUsuario','employeeUser','users',true],['puesto','position','text',true],['telefono','phone','tel'],['fechaContratacion','hireDate','date',true]] },
  users: { path: '/usuarios', roles: ['JEFE'], addRole: ['JEFE'], columns: [['nombre','name'],['correo','email'],['estado','status'],['requiereCambioContrasena','status']], fields: [['nombre','name','text',true],['correo','email','email',true]] },
  roles: { path: '/roles', roles: ['JEFE'], addRole: ['JEFE'], columns: [['nombre','name'],['descripcion','roleDescription'],['estado','status']], fields: [['nombre','name','text',true],['descripcion','roleDescription','textarea']] },
};

const escapeHtml = (value = '') => String(value ?? '').replace(/[&<>"']/g, (char) => ({ '&':'&amp;', '<':'&lt;', '>':'&gt;', '"':'&quot;', "'":'&#39;' })[char]);
const dateLabel = (value, locale) => {
  if (!value) return '—';
  const date = new Date(`${String(value).slice(0, 10)}T12:00:00`);
  return Number.isNaN(date.getTime()) ? escapeHtml(value) : new Intl.DateTimeFormat(locale, { day:'numeric', month:'short', year:'numeric' }).format(date);
};

document.querySelectorAll('[data-management-page]').forEach((root) => initialize(root));

async function initialize(root) {
  const view = root.dataset.view;
  const role = auth.getRole();
  const t = JSON.parse(root.dataset.i18n || '{}');
  const locale = document.documentElement.lang || 'es';
  const backdrop = document.querySelector('[data-dialog-backdrop]');
  const toast = document.querySelector('[data-toast]');
  let toastTimer;
  let records = [];
  let lookups = {};

  const notify = (message, error = false) => {
    if (!toast) return;
    toast.textContent = message;
    toast.classList.toggle('error', error);
    toast.hidden = false;
    clearTimeout(toastTimer);
    toastTimer = setTimeout(() => { toast.hidden = true; }, 3600);
  };

  const fail = (error) => {
    if (error.status === 401) window.location.href = '/login';
    else if (error.status === 403) renderError(root, t.accessDenied);
    else notify(error.message || t.apiError, true);
  };

  function openDialog(title, body, subtitle = '') {
    if (!backdrop) return;
    backdrop.querySelector('#dialog-title').textContent = title;
    backdrop.querySelector('[data-dialog-subtitle]').textContent = subtitle;
    backdrop.querySelector('[data-dialog-body]').innerHTML = body;
    backdrop.hidden = false;
    backdrop.querySelector('input,select,textarea,button')?.focus();
  }

  function closeDialog() { if (backdrop) backdrop.hidden = true; }
  backdrop?.querySelector('[data-dialog-close]')?.addEventListener('click', closeDialog);
  backdrop?.addEventListener('click', (event) => { if (event.target === backdrop) closeDialog(); });
  document.addEventListener('keydown', (event) => { if (event.key === 'Escape') closeDialog(); });

  if (view === 'dashboard') {
    await renderDashboard(root, role, t, locale, fail);
    return;
  }
  if (view === 'portal') {
    await renderPortal(root, t, locale, fail, openDialog);
    return;
  }

  const def = definitions[view];
  if (!def) return;
  if (!def.roles.includes(role)) { renderError(root, t.accessDenied); return; }
  const heading = document.querySelector('.page-heading');
  if (heading && def.addRole.includes(role)) {
    const button = document.createElement('button');
    button.className = 'primary-button'; button.type = 'button'; button.dataset.addRecord = '';
    button.textContent = `＋ ${t.add}`;
    heading.append(button);
    button.addEventListener('click', () => showForm());
  }
  await loadList();

  document.querySelector('[data-list-search]')?.addEventListener('input', (event) => renderTable(event.target.value));
  root.addEventListener('click', async (event) => {
    const button = event.target.closest('[data-action]');
    if (!button) return;
    const row = records.find((item) => String(item.id) === button.dataset.id);
    if (!row) return;
    if (button.dataset.action === 'edit') showForm(row);
    if (button.dataset.action === 'deactivate') {
      if (!window.confirm(t.confirmDeactivate)) return;
      try {
        const path = view === 'roles' || view === 'permissions' ? `${def.path}/${row.id}` : `${def.path}/${row.id}/desactivar`;
        await api.patch(path);
        notify(t.deactivated); await loadList();
      } catch (error) { fail(error); }
    }
    if (button.dataset.action === 'assign') showAssignment(row);
    if (button.dataset.action === 'progress') showProgress(row);
    if (button.dataset.action === 'detail') showProjectDetail(row);
  });

  async function loadList() {
    const table = root.querySelector('[data-list-table]');
    if (table) table.innerHTML = `<div class="table-wrap"><table class="data-table skeleton-table"><thead><tr>${def.columns.map(() => `<th><span class="skeleton skeleton-text" style="width: 70px;"></span></th>`).join('')}<th><span class="skeleton skeleton-text" style="width: 50px;"></span></th></tr></thead><tbody>${[1, 2, 3, 4].map(() => `<tr>${def.columns.map(() => `<td><span class="skeleton skeleton-text" style="width: 80%;"></span></td>`).join('')}<td><span class="skeleton skeleton-text" style="width: 60px;"></span></td></tr>`).join('')}</tbody></table></div>`;
    try { records = await api.get(def.path) || []; renderTable(root.querySelector('[data-list-search]')?.value || ''); }
    catch (error) { fail(error); }
  }

  function renderTable(query = '') {
    const container = root.querySelector('[data-list-table]');
    if (!container) return;
    const needle = query.trim().toLocaleLowerCase(locale);
    const rows = records.filter((record) => Object.values(record).some((value) => String(value ?? '').toLocaleLowerCase(locale).includes(needle)));
    root.querySelector('[data-record-count]').textContent = String(rows.length);
    if (!rows.length) { container.innerHTML = `<div class="empty-state">${escapeHtml(needle ? t.noResults : t.empty)}</div>`; return; }
    const columns = view === 'projects' ? def.columns : def.columns;
    const headers = columns.map(([, label]) => `<th>${escapeHtml(t[label])}</th>`).join('');
    const body = rows.map((record) => `<tr>${columns.map(([key]) => `<td>${renderCell(key, record[key], t, locale)}</td>`).join('')}<td><div class="actions-wrap">${rowActions(record, role, view, t)}</div></td></tr>`).join('');
    container.innerHTML = `<div class="table-wrap"><table class="data-table"><thead><tr>${headers}<th>${escapeHtml(t.actions)}</th></tr></thead><tbody>${body}</tbody></table></div>`;
  }

  async function showForm(record = null) {
    const titleMap = { projects: record ? t.editProject : t.addProject, clients: record ? t.editClient : t.addClient, employees: record ? t.editEmployee : t.addEmployee, users: record ? t.editUser : t.addUser, roles: record ? t.editRole : t.addRole };
    const title = titleMap[view] || t.add;

    if (['projects', 'employees'].includes(view)) {
      openDialog(title, `<div class="spinner-standalone"><div class="spinner-circle"></div><span>${escapeHtml(t.loading)}</span></div>`);
      try {
        if (view === 'projects') {
          const [clients, employees] = await Promise.all([api.get('/clientes'), api.get('/empleados')]);
          lookups = { clients, employees };
        } else lookups.users = await api.get('/usuarios');
      } catch (error) { fail(error); closeDialog(); return; }
    }

    let fields = '';
    const items = def.fields;
    for (let i = 0; i < items.length; i++) {
      const [key, label, type, required] = items[i];
      let value = record?.[key];
      if (view === 'employees' && key === 'idUsuario' && !value) value = lookups.users?.find((item) => item.correo === record?.correo)?.id;

      const next = items[i + 1];
      const isDatePair = key === 'fechaInicio' && next?.[0] === 'fechaFinEstimada';
      const isContactPair = key === 'correo' && next?.[0] === 'telefono';

      if (isDatePair || isContactPair) {
        let nextVal = record?.[next[0]];
        fields += `<div class="form-row-2">${fieldMarkup(key, label, type, required, value, lookups, t)}${fieldMarkup(next[0], next[1], next[2], next[3], nextVal, lookups, t)}</div>`;
        i++;
      } else {
        fields += fieldMarkup(key, label, type, required, value, lookups, t);
      }
    }

    openDialog(title, `<form data-dialog-form><div class="form-grid">${fields}</div><div class="dialog-footer"><button type="button" class="secondary-button" data-dialog-cancel>${escapeHtml(t.cancel)}</button><button class="primary-button" type="submit">${escapeHtml(t.save)}</button></div></form>`);
    backdrop.querySelector('[data-dialog-cancel]')?.addEventListener('click', closeDialog);
    backdrop.querySelector('[data-dialog-form]')?.addEventListener('submit', async (event) => {
      event.preventDefault();
      const form = event.currentTarget;
      const payload = {};
      for (const [key, , type] of def.fields) {
        const input = form.elements.namedItem(key);
        if (input) {
          payload[key] = input.value.trim();
          if (type === 'date' && !payload[key]) payload[key] = null;
        }
      }
      if (view === 'projects' && !record) payload.confirmarVinculacionCuentaExistente = false;
      const submit = form.querySelector('[type="submit"]');
      const originalText = submit.innerHTML;
      submit.disabled = true;
      submit.innerHTML = `<span class="spinner" aria-hidden="true"></span> ${escapeHtml(t.save)}`;
      try {
        await (record ? api.put(`${def.path}/${record.id}`, payload) : api.post(def.path, payload));
        closeDialog(); notify(record ? t.updated : t.created); await loadList();
      } catch (error) {
        submit.disabled = false;
        submit.innerHTML = originalText;
        if (view === 'projects' && !record && error.code === 'CONFIRMACION_VINCULACION_REQUERIDA') {
          showExistingAccountConfirmation(form, payload, submit, originalText);
          return;
        }
        notify(error.message || t.saveFailed, true);
      }
    });

    function showExistingAccountConfirmation(form, payload, submit, originalText) {
      if (form.querySelector('[data-account-link-confirmation]')) return;
      const panel = document.createElement('section');
      panel.className = 'panel';
      panel.setAttribute('data-account-link-confirmation', '');
      panel.setAttribute('role', 'alertdialog');
      panel.setAttribute('aria-live', 'polite');
      panel.innerHTML = `<p>${escapeHtml(t.existingClientAccount)}</p><div class="dialog-footer"><button type="button" class="secondary-button" data-cancel-account-link>${escapeHtml(t.cancelAndCorrectEmail)}</button><button type="button" class="primary-button" data-confirm-account-link>${escapeHtml(t.linkExistingAccount)}</button></div>`;
      form.querySelector('.form-grid')?.after(panel);
      submit.disabled = true;

      panel.querySelector('[data-cancel-account-link]')?.addEventListener('click', () => {
        panel.remove();
        submit.disabled = false;
        submit.innerHTML = originalText;
        form.querySelector('select[name="idCliente"]')?.focus();
      });
      panel.querySelector('[data-confirm-account-link]')?.addEventListener('click', async (event) => {
        const confirmButton = event.currentTarget;
        payload.confirmarVinculacionCuentaExistente = true;
        confirmButton.disabled = true;
        confirmButton.innerHTML = `<span class="spinner" aria-hidden="true"></span> ${escapeHtml(t.linkExistingAccount)}`;
        try {
          await api.post(def.path, payload);
          closeDialog();
          notify(t.created);
          await loadList();
        } catch (retryError) {
          panel.remove();
          submit.disabled = false;
          submit.innerHTML = originalText;
          notify(retryError.message || t.saveFailed, true);
        }
      });
    }
  }

  async function showAssignment(record) {
    const isUser = view === 'users';
    const resource = isUser ? 'roles' : 'permisos';
    const label = isUser ? t.rolesLabel : t.permissionsLabel;
    const title = isUser ? t.assignRoles : t.assignPermissions;
    const hint = isUser ? (t.chooseSingleRole || t.chooseRoles) : t.choosePermissions;
    let choices;
    try { choices = await api.get(`/${resource}`); } catch (error) { fail(error); return; }
    const activeChoices = choices.filter((item) => item.estado === 'ACTIVO');

    const listMarkup = isUser
      ? `<div class="role-choice-wrap"><table class="role-choice-table"><thead><tr><th></th><th>${escapeHtml(t.name)}</th><th>${escapeHtml(t.description)}</th></tr></thead><tbody>${activeChoices.map((item) => `<tr><td><input type="checkbox" name="ids" value="${escapeHtml(item.id)}"></td><td class="role-choice-name">${escapeHtml(item.nombre)}</td><td class="role-choice-desc">${escapeHtml(item.descripcion || t.noDescription)}</td></tr>`).join('')}</tbody></table></div>`
      : `<div class="checkbox-list">${activeChoices.map((item) => `<label><input type="checkbox" name="ids" value="${escapeHtml(item.id)}"> <span>${escapeHtml(item.nombre)} <small>· ${escapeHtml(item.descripcion || item.modulo || '')}</small></span></label>`).join('')}</div>`;

    openDialog(title, `<form data-assign-form><div class="form-field"><label>${escapeHtml(label)}</label><p>${escapeHtml(hint)}</p><p class="cell-sub">${escapeHtml(isUser ? (t.roleSingleHint || t.assignmentReplace) : t.assignmentReplace)}</p>${activeChoices.length ? listMarkup : `<span class="cell-sub">${escapeHtml(t.empty)}</span>`}</div><div class="dialog-footer"><button type="button" class="secondary-button" data-dialog-cancel>${escapeHtml(t.cancel)}</button><button type="submit" class="primary-button">${escapeHtml(title)}</button></div></form>`, record.nombre);

    if (isUser) {
      const formEl = backdrop.querySelector('[data-assign-form]');
      const checkboxes = [...formEl.querySelectorAll('input[type="checkbox"][name="ids"]')];
      checkboxes.forEach((cb) => {
        cb.addEventListener('change', () => {
          if (cb.checked) {
            checkboxes.forEach((other) => { if (other !== cb) other.checked = false; });
          }
        });
      });
      formEl.querySelectorAll('.role-choice-table tbody tr').forEach((tr) => {
        tr.addEventListener('click', (event) => {
          if (event.target.tagName === 'INPUT') return;
          const cb = tr.querySelector('input[type="checkbox"]');
          if (!cb) return;
          cb.checked = !cb.checked;
          cb.dispatchEvent(new Event('change'));
        });
      });
    }

    backdrop.querySelector('[data-dialog-cancel]')?.addEventListener('click', closeDialog);
    backdrop.querySelector('[data-assign-form]')?.addEventListener('submit', async (event) => {
      event.preventDefault();
      const ids = [...event.currentTarget.querySelectorAll('input:checked')].map((input) => input.value);
      if (!ids.length) { notify(hint, true); return; }
      const submit = event.currentTarget.querySelector('[type="submit"]');
      const originalText = submit.innerHTML;
      submit.disabled = true;
      submit.innerHTML = `<span class="spinner" aria-hidden="true"></span> ${escapeHtml(title)}`;
      try {
        await api.post(`${def.path}/${record.id}/${isUser ? 'roles' : 'permisos'}`, { [isUser ? 'rolesIds' : 'permisosIds']: isUser ? [ids[0]] : ids });
        closeDialog();
        notify(t.updated);
      } catch (error) {
        submit.disabled = false;
        submit.innerHTML = originalText;
        notify(error.message || t.saveFailed, true);
      }
    });
  }

  function showProgress(project) {
    const options = statusOptions(t, project.estado);
    openDialog(t.updateProgress, `<form data-progress-form><div class="form-grid"><div class="form-row-2"><div class="form-field"><label for="progress-status">${escapeHtml(t.status)}</label><select id="progress-status" name="estado">${options}</select></div><div class="form-field"><label for="progress-value">${escapeHtml(t.progress)} (%)</label><input id="progress-value" name="porcentajeProgreso" type="number" min="0" max="100" value="${Number(project.porcentajeProgreso) || 0}" required></div></div><div class="form-field full"><label for="progress-comment">${escapeHtml(t.comment)}</label><textarea id="progress-comment" name="comentario" maxlength="500"></textarea></div></div><div class="dialog-footer"><button type="button" class="secondary-button" data-dialog-cancel>${escapeHtml(t.cancel)}</button><button type="submit" class="primary-button">${escapeHtml(t.saveProgress)}</button></div></form>`, project.nombre);
    backdrop.querySelector('[data-dialog-cancel]')?.addEventListener('click', closeDialog);
    backdrop.querySelector('[data-progress-form]')?.addEventListener('submit', async (event) => {
      event.preventDefault(); const form = event.currentTarget;
      const submit = form.querySelector('[type="submit"]');
      const originalText = submit.innerHTML;
      submit.disabled = true;
      submit.innerHTML = `<span class="spinner" aria-hidden="true"></span> ${escapeHtml(t.saveProgress)}`;
      try {
        await api.patch(`${def.path}/${project.id}/avance`, { estado: form.elements.estado.value, porcentajeProgreso: Number(form.elements.porcentajeProgreso.value), comentario: form.elements.comentario.value.trim() });
        closeDialog();
        notify(t.updated);
        await loadList();
      } catch (error) {
        submit.disabled = false;
        submit.innerHTML = originalText;
        notify(error.message || t.saveFailed, true);
      }
    });
  }

  async function showProjectDetail(project) {
    openDialog(t.projectDetails, `<div class="spinner-standalone"><div class="spinner-circle"></div><span>${escapeHtml(t.loading)}</span></div>`, project.nombre);
    try {
      const [detail, history] = await Promise.all([api.get(`${def.path}/${project.id}`), api.get(`${def.path}/${project.id}/historial`)]);
      const events = history.map((event) => `<div class="timeline-item">${escapeHtml(statusLabel(event.estado, t))} · ${Number(event.porcentajeProgreso)}%${event.comentario ? `<div>${escapeHtml(event.comentario)}</div>` : ''}<span class="timeline-date">${escapeHtml(event.nombreResponsableCambio || '')} · ${dateLabel(event.fechaCambio, locale)}</span></div>`).join('');
      root.querySelector('[data-project-detail-panel]').hidden = false;
      openDialog(t.projectDetails, `<div class="project-detail"><section class="panel detail-body"><div class="status-badge">${escapeHtml(statusLabel(detail.estado, t))}</div><h2>${escapeHtml(detail.nombre)}</h2><p>${escapeHtml(detail.descripcion || t.noDescription)}</p>${detail.direccion ? `<p><strong>${escapeHtml(t.address)}:</strong> ${escapeHtml(detail.direccion)}</p>` : ''}<div class="progress-cell"><div class="progress-label"><span>${escapeHtml(t.progress)}</span><span>${Number(detail.porcentajeProgreso)}%</span></div><div class="progress-track"><div class="progress-fill" style="width:${Math.min(100, Math.max(0, Number(detail.porcentajeProgreso)))}%"></div></div></div></section><section class="panel"><header class="panel-header"><h2>${escapeHtml(t.history)}</h2></header><div class="timeline">${events || `<div class="empty-state">${escapeHtml(t.noHistory)}</div>`}</div></section></div>`, detail.nombre);
    } catch (error) { fail(error); closeDialog(); }
  }
}

async function renderDashboard(root, role, t, locale, fail) {
  try {
    const isClient = role === 'CLIENTE';
    const [projects, clients, employees] = isClient
      ? [await api.get('/proyectos/mis-proyectos'), [], []]
      : await Promise.all([api.get('/proyectos'), api.get('/clientes'), role === 'JEFE' ? api.get('/empleados') : Promise.resolve([])]);
    const activeStates = ['PENDIENTE', 'EN_PROGRESO'];
    const activeList = projects.filter((item) => activeStates.includes(item.estado));

    // Progreso promedio de los proyectos no cancelados
    const tracked = projects.filter((item) => item.estado !== 'CANCELADO');
    const averageProgress = tracked.length
      ? Math.round(tracked.reduce((sum, item) => sum + (Number(item.porcentajeProgreso) || 0), 0) / tracked.length)
      : null;

    const now = new Date();
    const todayKey = `${now.getFullYear()}-${String(now.getMonth() + 1).padStart(2, '0')}-${String(now.getDate()).padStart(2, '0')}`;
    const upcoming = activeList
      .filter((item) => item.fechaFinEstimada && String(item.fechaFinEstimada).slice(0, 10) >= todayKey)
      .sort((a, b) => String(a.fechaFinEstimada).localeCompare(String(b.fechaFinEstimada)))[0];

    const counts = {
      activeProjects: activeList.length,
      completedProjects: projects.filter((item) => item.estado === 'FINALIZADO').length,
      clientsCount: isClient ? '—' : clients.length,
      teamCount: role === 'JEFE' ? employees.length : '—',
      averageProgress: averageProgress === null ? '—' : `${averageProgress}%`,
      nextDelivery: upcoming ? dateLabel(upcoming.fechaFinEstimada, locale) : '—',
    };
    Object.entries(counts).forEach(([key, value]) => { const el = root.querySelector(`[data-metric="${key}"]`); if (el) el.textContent = value; });
    const rows = projects.slice(0, 5).map((project) => `<tr><td class="table-primary">${escapeHtml(project.nombre)}${project.nombreCliente ? `<span class="cell-sub">${escapeHtml(project.nombreCliente)}</span>` : ''}</td><td><span class="status-badge ${statusClass(project.estado)}">${escapeHtml(statusLabel(project.estado, t))}</span></td><td><div class="progress-cell"><div class="progress-label"><span>${escapeHtml(t.progress)}</span><span>${Number(project.porcentajeProgreso)}%</span></div><div class="progress-track"><div class="progress-fill" style="width:${Math.min(100, Math.max(0, Number(project.porcentajeProgreso)))}%"></div></div></div></td></tr>`).join('');
    const table = root.querySelector('[data-dashboard-projects]');
    table.innerHTML = rows ? `<div class="table-wrap"><table class="data-table"><thead><tr><th>${escapeHtml(t.name)}</th><th>${escapeHtml(t.status)}</th><th>${escapeHtml(t.progress)}</th></tr></thead><tbody>${rows}</tbody></table></div>` : `<div class="empty-state">${escapeHtml(t.empty)}</div>`;
    const states = ['PENDIENTE','EN_PROGRESO','FINALIZADO','CANCELADO'];
    const countsByState = states.map((state) => projects.filter((item) => item.estado === state).length);
    const max = Math.max(1, ...countsByState);
    root.querySelector('[data-dashboard-chart]').innerHTML = states.map((state, index) => `<div class="bar-column"><div class="bar-value" title="${countsByState[index]}" style="height:${Math.max(4, countsByState[index] / max * 100)}%"></div><span class="bar-label">${escapeHtml(statusLabel(state,t))}</span></div>`).join('');
    root.querySelector('[data-dashboard-summary]').innerHTML = states.map((state,index) => `<div class="summary-row"><span>${escapeHtml(statusLabel(state,t))}</span><strong>${countsByState[index]}</strong></div>`).join('');
    const viewAll = root.querySelector('.panel-link');
    if (isClient && viewAll) { viewAll.href = locale === 'es' ? '/mis-proyectos' : `/${locale}/mis-proyectos`; viewAll.textContent = t.viewAll; }
  } catch (error) { fail(error); }
}

async function renderPortal(root, t, locale, fail, openDialog) {
  try {
    const projects = await api.get('/proyectos/mis-proyectos');
    const container = root.querySelector('[data-project-cards]');
    if (!projects.length) { container.innerHTML = `<div class="panel empty-state" style="grid-column:1/-1">${escapeHtml(t.noProjects)}</div>`; return; }
    container.innerHTML = projects.map((project) => `<article class="panel metric-card"><div class="metric-top"><span>${escapeHtml(statusLabel(project.estado,t))}</span><span class="metric-icon"><svg xmlns="http://www.w3.org/2000/svg" width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round"><path d="m6 14 1.5-2.9A2 2 0 0 1 9.24 10H20a2 2 0 0 1 1.94 2.5l-1.54 6a2 2 0 0 1-1.95 1.5H4a2 2 0 0 1-2-2V5a2 2 0 0 1 2-2h3.9a2 2 0 0 1 1.69.9l.81 1.2a2 2 0 0 0 1.67.9H18a2 2 0 0 1 2 2v2"/></svg></span></div><h2 style="margin:18px 0 7px;font-family:Georgia,serif;font-size:21px;font-weight:400">${escapeHtml(project.nombre)}</h2><p style="min-height:35px;margin:0;color:#7c8797;font-size:11px;line-height:1.5">${escapeHtml(project.descripcion || t.noDescription)}</p><div class="progress-cell" style="margin-top:18px"><div class="progress-label"><span>${escapeHtml(t.progress)}</span><span>${Number(project.porcentajeProgreso)}%</span></div><div class="progress-track"><div class="progress-fill" style="width:${Math.min(100,Math.max(0,Number(project.porcentajeProgreso)))}%"></div></div></div><div class="summary-row"><span>${escapeHtml(t.startDate)}</span><strong>${dateLabel(project.fechaInicio,locale)}</strong></div><div class="summary-row"><span>${escapeHtml(t.endDate)}</span><strong>${dateLabel(project.fechaFinEstimada,locale)}</strong></div><button class="secondary-button" type="button" data-client-project="${escapeHtml(project.id)}">${escapeHtml(t.details)}</button></article>`).join('');
    container.querySelectorAll('[data-client-project]').forEach((button) => button.addEventListener('click', async () => {
      openDialog(t.projectDetails, `<div class="spinner-standalone"><div class="spinner-circle"></div><span>${escapeHtml(t.loading)}</span></div>`);
      try {
        const project = await api.get(`/proyectos/mis-proyectos/${button.dataset.clientProject}`);
        openDialog(t.projectDetails, `<div class="detail-body"><div class="status-badge">${escapeHtml(statusLabel(project.estado,t))}</div><h2>${escapeHtml(project.nombre)}</h2><p>${escapeHtml(project.descripcion || t.noDescription)}</p>${project.direccion ? `<p><strong>${escapeHtml(t.address)}:</strong> ${escapeHtml(project.direccion)}</p>` : ''}<div class="progress-cell"><div class="progress-label"><span>${escapeHtml(t.progress)}</span><span>${Number(project.porcentajeProgreso)}%</span></div><div class="progress-track"><div class="progress-fill" style="width:${Math.min(100,Math.max(0,Number(project.porcentajeProgreso)))}%"></div></div></div></div>`, project.nombre);
      } catch (error) { fail(error); closeDialog(); }
    }));
  } catch (error) { fail(error); }
}

function renderError(root, message) { root.innerHTML = `<div class="panel empty-state" role="alert">${escapeHtml(message)}</div>`; }

function statusLabel(status, t) {
  const labels = { PENDIENTE:t.pending, EN_PROGRESO:t.inProgress, FINALIZADO:t.completed, CANCELADO:t.cancelled, ACTIVO:t.active, INACTIVO:t.inactive };
  return labels[status] ?? (status === true ? t.active : status === false ? t.inactive : status ?? '—');
}
function statusClass(status) { return status === 'PENDIENTE' ? 'pending' : ['CANCELADO','INACTIVO'].includes(status) ? 'neutral' : ''; }
function renderCell(key, value, t, locale) {
  if (key === 'porcentajeProgreso') return `<div class="progress-cell"><div class="progress-label"><span>${escapeHtml(t.progress)}</span><span>${Number(value)}%</span></div><div class="progress-track"><div class="progress-fill" style="width:${Math.min(100,Math.max(0,Number(value)))}%"></div></div></div>`;
  if (/^fecha/.test(key)) return dateLabel(value, locale);
  if (key === 'estado' || key === 'estadoCuenta' || key === 'estadoUsuario') return `<span class="status-badge ${statusClass(value)}">${escapeHtml(statusLabel(value,t))}</span>`;
  if (key === 'requiereCambioContrasena') return `<span class="status-badge ${value ? 'pending' : ''}">${escapeHtml(value ? t.pending : t.completed)}</span>`;
  return escapeHtml(value || '—');
}
function rowActions(record, role, view, t) {
  const parts = [`<button class="table-action" data-action="edit" data-id="${escapeHtml(record.id)}">${escapeHtml(t.edit)}</button>`];
  if (view === 'projects') parts.push(`<button class="table-action" data-action="detail" data-id="${escapeHtml(record.id)}">${escapeHtml(t.details)}</button>`, `<button class="table-action" data-action="progress" data-id="${escapeHtml(record.id)}">${escapeHtml(t.updateProgress)}</button>`);
  if (['users','roles'].includes(view)) parts.push(`<button class="table-action" data-action="assign" data-id="${escapeHtml(record.id)}">${escapeHtml(view === 'users' ? t.assignRoles : t.assignPermissions)}</button>`);
  if ((view === 'clients' && role === 'JEFE') || ['employees','users','roles','permissions'].includes(view)) parts.push(`<button class="table-action danger-button" data-action="deactivate" data-id="${escapeHtml(record.id)}">${escapeHtml(t.deactivate)}</button>`);
  return parts.join('');
}
function statusOptions(t, selected) { return [['PENDIENTE',t.pending],['EN_PROGRESO',t.inProgress],['FINALIZADO',t.completed],['CANCELADO',t.cancelled]].map(([value,label]) => `<option value="${value}" ${selected === value ? 'selected' : ''}>${escapeHtml(label)}</option>`).join(''); }
function fieldMarkup(key, labelKey, type, required, value, lookups, t) {
  const label = t[labelKey] || labelKey;
  const id = `field-${key}`;
  const req = required ? 'required' : '';
  let control;
  if (type === 'textarea') control = `<textarea id="${id}" name="${key}" ${req}>${escapeHtml(value || '')}</textarea>`;
  else if (['clients','employees','users'].includes(type)) {
    const items = lookups[type] || [];
    const selected = value || '';
    const options = items.map((item) => {
      const optionLabel = type === 'clients' ? item.nombre : type === 'employees' ? `${item.nombre} · ${item.puesto}` : `${item.nombre} · ${item.correo}`;
      return `<option value="${escapeHtml(type === 'employees' ? item.id : item.id)}" ${String(item.id) === String(selected) ? 'selected' : ''}>${escapeHtml(optionLabel)}</option>`;
    }).join('');
    const empty = type === 'clients' ? t.selectClient : type === 'employees' ? t.selectEmployee : t.selectUser;
    control = `<select id="${id}" name="${key}" ${req}><option value="">${escapeHtml(empty)}</option>${options}</select>`;
  } else control = `<input id="${id}" name="${key}" type="${type}" value="${escapeHtml(value || '')}" ${req} ${type === 'email' ? 'autocomplete="email"' : ''}>`;
  return `<div class="form-field ${type === 'textarea' ? 'full' : ''}"><label for="${id}">${escapeHtml(label)}${required ? ' *' : ''}</label>${control}</div>`;
}
