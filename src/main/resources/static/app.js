let isAdmin = false;
let selectedDeptId = null;

const $ = (id) => document.getElementById(id);

function showMessage(text, type) {
    const box = $('message');
    box.textContent = text;
    box.className = type;
    clearTimeout(showMessage.timer);
    showMessage.timer = setTimeout(() => box.className = 'hidden', 5000);
}

// Wrapper around fetch that turns server errors into readable messages.
async function api(url, options = {}) {
    const res = await fetch(url, {
        headers: { 'Content-Type': 'application/json' },
        ...options
    });
    if (res.status === 401) { window.location.href = '/oauth2/authorization/google'; throw new Error('Not logged in'); }
    if (res.status === 403) throw new Error('You are not allowed to do this (Admin only)');
    if (res.status === 204) return null;
    const data = await res.json().catch(() => null);
    if (!res.ok) throw new Error((data && data.message) || ('Request failed with status ' + res.status));
    return data;
}

function escapeHtml(s) {
    return String(s ?? '').replace(/[&<>"']/g, c =>
        ({ '&': '&amp;', '<': '&lt;', '>': '&gt;', '"': '&quot;', "'": '&#39;' }[c]));
}

async function loadUser() {
    const me = await api('/api/me');
    isAdmin = me.role === 'ADMIN';
    $('user-name').textContent = me.name + ' (' + me.email + ')';
    $('user-role').textContent = isAdmin ? 'Admin' : 'Normal User';
    $('form-section').classList.toggle('hidden', !isAdmin);
}

async function loadDepartments() {
    const depts = await api('/api/departments');
    const tbody = $('dept-table');
    tbody.innerHTML = '';
    if (depts.length === 0) {
        tbody.innerHTML = '<tr><td colspan="5">No departments yet.</td></tr>';
    }
    depts.forEach(d => {
        const tr = document.createElement('tr');
        tr.className = 'selectable' + (d.departmentId === selectedDeptId ? ' selected' : '');
        tr.innerHTML = `
            <td>${d.departmentId}</td>
            <td>${escapeHtml(d.name)}</td>
            <td>${d.capacity}</td>
            <td>${d.employeeCount}</td>
            <td></td>`;
        tr.onclick = () => showEmployees(d);

        const actions = tr.lastElementChild;
        if (isAdmin) {
            const edit = document.createElement('button');
            edit.textContent = 'Edit';
            edit.onclick = (e) => { e.stopPropagation(); startEdit(d); };
            const del = document.createElement('button');
            del.textContent = 'Delete';
            del.className = 'danger';
            del.onclick = (e) => { e.stopPropagation(); deleteDepartment(d); };
            actions.append(edit, del);
        } else {
            actions.textContent = 'View only';
        }
        tbody.appendChild(tr);
    });
}

async function showEmployees(dept) {
    try {
        const emps = await api(`/api/departments/${dept.departmentId}/employees`);
        selectedDeptId = dept.departmentId;
        $('emp-dept-name').textContent = dept.name;
        const tbody = $('emp-table');
        tbody.innerHTML = emps.length === 0
            ? '<tr><td colspan="5">No employees in this department.</td></tr>'
            : emps.map(e => `<tr>
                <td>${e.employeeId}</td>
                <td>${escapeHtml(e.firstName)} ${escapeHtml(e.lastName)}</td>
                <td>${escapeHtml(e.email)}</td>
                <td>${escapeHtml(e.title)}</td>
                <td>${escapeHtml(e.photographPath)}</td></tr>`).join('');
        $('employees-section').classList.remove('hidden');
        loadDepartments();
    } catch (err) {
        showMessage(err.message, 'error');
    }
}

function startEdit(d) {
    $('dept-id').value = d.departmentId;
    $('dept-name').value = d.name;
    $('dept-capacity').value = d.capacity;
    $('form-title').textContent = 'Edit Department #' + d.departmentId;
    $('save-btn').textContent = 'Update';
    $('cancel-btn').classList.remove('hidden');
}

function resetForm() {
    $('dept-form').reset();
    $('dept-id').value = '';
    $('form-title').textContent = 'Create Department';
    $('save-btn').textContent = 'Create';
    $('cancel-btn').classList.add('hidden');
}

// Client-side validation; the server validates again.
function validate(name, capacity) {
    if (!name) return 'Department name is required';
    if (name.length > 100) return 'Department name must be at most 100 characters';
    if (capacity === '') return 'Capacity is required';
    const n = Number(capacity);
    if (!Number.isInteger(n) || n < 1) return 'Capacity must be a whole number of at least 1';
    if (n > 10000) return 'Capacity must be at most 10000';
    return null;
}

async function saveDepartment(event) {
    event.preventDefault();
    const id = $('dept-id').value;
    const name = $('dept-name').value.trim();
    const capacity = $('dept-capacity').value.trim();

    const error = validate(name, capacity);
    if (error) { showMessage(error, 'error'); return; }

    try {
        const body = JSON.stringify({ name, capacity: Number(capacity) });
        if (id) {
            await api(`/api/departments/${id}`, { method: 'PUT', body });
            showMessage('Department updated', 'success');
        } else {
            await api('/api/departments', { method: 'POST', body });
            showMessage('Department created', 'success');
        }
        resetForm();
        await loadDepartments();
    } catch (err) {
        showMessage(err.message, 'error');
    }
}

async function deleteDepartment(d) {
    if (!confirm(`Delete department "${d.name}"?`)) return;
    try {
        await api(`/api/departments/${d.departmentId}`, { method: 'DELETE' });
        showMessage('Department deleted', 'success');
        if (selectedDeptId === d.departmentId) {
            selectedDeptId = null;
            $('employees-section').classList.add('hidden');
        }
        await loadDepartments();
    } catch (err) {
        showMessage(err.message, 'error');
    }
}

$('dept-form').addEventListener('submit', saveDepartment);
$('cancel-btn').addEventListener('click', resetForm);

(async () => {
    try {
        await loadUser();
        await loadDepartments();
    } catch (err) {
        showMessage(err.message, 'error');
    }
})();
