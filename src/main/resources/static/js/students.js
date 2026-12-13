'use strict';
const form = document.querySelector('#student-form');
const statusBox = document.querySelector('#status');
const dialog = document.querySelector('#delete-dialog');
const fields = ['name', 'email', 'course', 'registrationDate'];
let editingId = null;
let deletingId = null;
let busy = false;
function today() {
  const date = new Date();
  return `${date.getFullYear()}-${String(date.getMonth()+1).padStart(2,'0')}-${String(date.getDate()).padStart(2,'0')}`;
}
document.querySelector('#registrationDate').max = today();
function message(text, failure = false) { statusBox.textContent = text; statusBox.classList.toggle('failure', failure); }
async function api(path = '', options = {}) {
  const response = await fetch(`/api/students${path}`, options);
  if (!response.ok) {
    let problem;
    try { problem = await response.json(); } catch { problem = {detail: 'The server could not complete the request.'}; }
    const error = new Error(problem.detail || `Request failed (${response.status})`);
    error.fields = problem.errors;
    throw error;
  }
  return response.status === 204 ? null : response.json();
}
function reset() {
  editingId = null; form.reset();
  document.querySelector('#registrationDate').value = today();
  document.querySelector('#form-title').textContent = 'Add student';
  document.querySelector('#save').textContent = 'Add student';
  document.querySelector('#cancel').hidden = true;
  fields.forEach(field => { document.querySelector(`#${field}-error`).textContent = ''; document.querySelector(`#${field}`).removeAttribute('aria-invalid'); });
}
function edit(student) {
  if (busy) return;
  reset(); editingId = student.id;
  fields.forEach(field => { form.elements[field].value = student[field]; });
  document.querySelector('#form-title').textContent = `Edit student #${student.id}`;
  document.querySelector('#save').textContent = 'Save changes';
  document.querySelector('#cancel').hidden = false;
  document.querySelector('#name').focus();
}
async function load() {
  const students = await api();
  const body = document.querySelector('#students'); body.replaceChildren();
  document.querySelector('#count').textContent = students.length;
  document.querySelector('#empty').textContent = 'No students yet. Add your first student using the form.';
  document.querySelector('#empty').hidden = students.length > 0;
  students.forEach(student => {
    const row = document.createElement('tr');
    [student.id, student.name, student.course, student.registrationDate].forEach((value, index) => {
      const cell = document.createElement('td'); cell.textContent = value;
      if (index === 1) { const email = document.createElement('small'); email.textContent = student.email; cell.append(email); }
      row.append(cell);
    });
    const actions = document.createElement('td'); const group = document.createElement('div'); group.className = 'actions';
    const editButton = document.createElement('button'); editButton.textContent = 'Edit'; editButton.className = 'secondary'; editButton.setAttribute('aria-label', `Edit ${student.name}`); editButton.onclick = () => edit(student);
    const removeButton = document.createElement('button'); removeButton.textContent = 'Delete'; removeButton.className = 'secondary'; removeButton.setAttribute('aria-label', `Delete ${student.name}`);
    removeButton.onclick = () => { if (busy) return; deletingId = student.id; document.querySelector('#delete-message').textContent = `Delete ${student.name} (${student.email})?`; dialog.showModal(); };
    group.append(editButton, removeButton); actions.append(group); row.append(actions); body.append(row);
  });
}
form.addEventListener('submit', async event => {
  event.preventDefault(); if (busy) return;
  busy = true; document.querySelector('#save').disabled = true; document.querySelector('#cancel').disabled = true;
  fields.forEach(field => { document.querySelector(`#${field}-error`).textContent = ''; document.querySelector(`#${field}`).removeAttribute('aria-invalid'); });
  try {
    const payload = Object.fromEntries(fields.map(field => [field, form.elements[field].value]));
    await api(editingId === null ? '' : `/${editingId}`, {method: editingId === null ? 'POST' : 'PUT', headers: {'Content-Type':'application/json'}, body: JSON.stringify(payload)});
    reset(); message('Student saved.');
    try { await load(); } catch { message('Student saved, but the list could not be refreshed. Please refresh.', true); }
  } catch (error) {
    message(error.message, true);
    Object.entries(error.fields || {}).forEach(([field, text]) => { if (fields.includes(field)) { document.querySelector(`#${field}-error`).textContent = text; document.querySelector(`#${field}`).setAttribute('aria-invalid','true'); } });
  } finally { busy = false; document.querySelector('#save').disabled = false; document.querySelector('#cancel').disabled = false; }
});
document.querySelector('#confirm-delete').onclick = async () => {
  if (busy) return; busy = true; document.querySelector('#confirm-delete').disabled = true;
  try {
    await api(`/${deletingId}`, {method:'DELETE'});
    if (editingId === deletingId) reset();
    dialog.close(); message('Student deleted.');
    try { await load(); } catch { message('Student deleted, but the list could not be refreshed. Please refresh.', true); }
  } catch (error) { dialog.close(); message(error.message, true); }
  finally { busy = false; document.querySelector('#confirm-delete').disabled = false; }
};
document.querySelector('#cancel-delete').onclick = () => dialog.close();
document.querySelector('#cancel').onclick = reset;
document.querySelector('#refresh').onclick = () => load().catch(error => message(error.message, true));
reset(); load().catch(error => { document.querySelector('#empty').textContent = 'Unable to load students. Use Refresh to retry.'; message(error.message, true); });
