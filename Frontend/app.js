const API = window.API_BASE || 'http://localhost:8085';
const $ = s => document.querySelector(s);
const esc = s => String(s ?? '').replace(/[&<>"']/g, c => ({'&':'&amp;','<':'&lt;','>':'&gt;','"':'&quot;',"'":'&#39;'}[c]));
let S = JSON.parse(localStorage.getItem('lib') || 'null'); // {token, user}
let books = new Map(), Q = '', mode = 'in';
const SP = ['#8e3b3b','#5f7a4e','#b7791f','#4f6d7a','#7a5c8a','#a0522d'];

async function api(p, o = {}) {
  let r;
  try {
    r = await fetch(API + p, { method: o.method || 'GET', body: o.body ? JSON.stringify(o.body) : undefined,
      headers: { 'Content-Type': 'application/json', ...(S ? { Authorization: 'Bearer ' + S.token } : {}) } });
  } catch { throw new Error("Can't reach the library server. Check that the API Gateway is running and allows this origin (CORS)."); }
  if (r.status === 401 && S) { logout(); throw new Error('Your session ended. Please sign in again.'); }
  const t = await r.text(); let d = null; try { d = t ? JSON.parse(t) : null; } catch {}
  if (!r.ok) {
    const e = d && d.errors ? Object.values(d.errors).join(', ') : '';
    throw new Error((d && d.message || 'Something went wrong (' + r.status + ')') + (e ? ': ' + e : ''));
  }
  return d;
}
const post = p => api(p, { method: 'POST' });
function toast(m, bad) { const t = $('#toast'); t.textContent = m; t.className = 'show' + (bad ? ' bad' : ''); clearTimeout(toast.t); toast.t = setTimeout(() => t.className = '', 4000); }
const fd = d => d ? new Date(d).toLocaleDateString(undefined, { day: 'numeric', month: 'short', year: 'numeric' }) : 'n/a';
const title = id => books.get(id)?.title || 'Book #' + id;
const chip = s => `<span class="chip ${s}">${s.replace('_', ' ').toLowerCase()}</span>`;
const money = n => Number(n).toFixed(2) + ' EGP';
const empty = m => `<p class="empty">${m}</p>`;
const btn = (act, id, label, cls = '', extra = '') => `<button class="btn ${cls}" data-act="${act}" data-id="${id}" ${extra}>${label}</button>`;
const item = (l, r) => `<div class="item"><div>${l}</div><div class="side">${r}</div></div>`;

/* ---------- pages ---------- */
const bookCard = b => `<article class="book" style="--spine:${SP[b.id % SP.length]}"><div class="spine"></div><div class="bd">
  <h3>${esc(b.title)}</h3><p class="by">${esc(b.author)}</p><p><span class="tag">${esc(b.category)}</span></p>
  <p class="desc">${esc(b.description)}</p>
  <p class="avail ${b.available ? 'ok' : 'no'}">${b.available ? `${b.availableCopies} of ${b.totalCopies} on the shelf` : 'All copies are out'}</p>
  ${S.user.role === 'MEMBER' ? btn('borrow', b.id, 'Ask to borrow', '', b.available ? '' : 'disabled')
    : `<div class="row">${btn('addCopy', b.id, 'Add a copy', 'ghost')}${btn('delBook', b.id, 'Remove', 'ghost')}</div>`}
</div></article>`;

const addBookForm = `<details class="panel"><summary>Add a new book</summary><form data-form="addBook">
  <input name="title" placeholder="Title" required><input name="author" placeholder="Author" required>
  <input name="isbn" placeholder="ISBN" required><input name="category" placeholder="Category" required>
  <input name="description" placeholder="Short description"><button class="btn">Add book</button></form></details>`;

async function pBooks() {
  const l = await api('/api/books' + (Q ? '?keyword=' + encodeURIComponent(Q) : ''));
  l.forEach(b => books.set(b.id, b));
  const staff = S.user.role === 'LIBRARIAN';
  return `<h1>${staff ? 'The shelves' : 'What shall we read next?'}</h1>
  <form class="search" data-form="search"><input name="q" value="${esc(Q)}" placeholder="Search by title, author or topic"><button class="btn">Search</button></form>
  ${staff ? addBookForm : ''}<div class="grid">${l.map(bookCard).join('') || empty('No books match that search. Try a different word.')}</div>`;
}
async function pLoans() {
  const l = await api('/api/loans/my');
  l.sort((a, b) => (a.status === 'RETURNED') - (b.status === 'RETURNED') || b.id - a.id);
  return `<h1>My loans</h1>` + (l.map(x => item(
    `<h3>${esc(title(x.bookId))}</h3><p class="muted">Borrowed ${fd(x.borrowDate)}, due ${fd(x.dueDate)}${x.returnDate ? ', returned ' + fd(x.returnDate) : ''}</p>
     ${x.overdueDays > 0 && x.status !== 'RETURNED' ? `<p class="late">${x.overdueDays} days overdue</p>` : ''}`,
    chip(x.status) + (x.status === 'ACTIVE' ? btn('renew', x.id, 'Renew', 'ghost') + btn('ret', x.id, 'Return') : '')
  )).join('') || empty('Nothing borrowed yet. Browse the books and ask for one you like.'));
}
async function pReq() {
  const [b, r] = await Promise.all([api('/api/loans/borrow-requests/my'), api('/api/loans/renewal-requests/my')]);
  return `<h1>My requests</h1><h2>Borrowing</h2>` + (b.map(x => item(
    `<h3>${esc(title(x.bookId))}</h3><p class="muted">Asked on ${fd(x.requestDate)}</p>`,
    chip(x.status) + (x.status === 'PENDING' ? btn('cancel', x.id, 'Cancel request', 'ghost') : ''))).join('') || empty('No borrow requests yet.'))
    + `<h2>Renewals</h2>` + (r.map(x => item(`<h3>Loan #${x.loanId}</h3><p class="muted">Asked on ${fd(x.requestDate)}</p>`, chip(x.status))).join('') || empty('No renewal requests yet.'));
}
async function pFines() {
  const R = S.user.role;
  const f = await api(R === 'MEMBER' ? '/api/fines/member/' + S.user.id : R === 'LIBRARIAN' ? '/api/fines/unpaid' : '/api/fines');
  const due = f.filter(x => x.status === 'UNPAID').reduce((a, x) => a + x.totalAmount, 0);
  return `<h1>${R === 'MEMBER' ? 'My fines' : 'Fines'}</h1><p class="total">Outstanding: ${money(due)}</p>` + (f.map(x => item(
    `<h3>${esc(title(x.bookId))}</h3><p class="muted">${x.overdueDays} days late at ${money(x.dailyRate)} a day${R !== 'MEMBER' ? ', member #' + x.memberId : ''}</p>`,
    `<strong>${money(x.totalAmount)}</strong>${chip(x.status)}` +
    (R === 'LIBRARIAN' && x.status === 'UNPAID' ? `<input type="number" step="0.01" min="0.01" value="${x.totalAmount}" aria-label="Cash received">${btn('pay', x.id, 'Record payment')}` : '')
  )).join('') || empty(R === 'MEMBER' ? 'No fines. Thank you for returning everything on time.' : 'No fines to show.'));
}
async function pDesk() {
  const [a, b, c] = await Promise.all([api('/api/loans/borrow-requests/pending'), api('/api/loans/renewal-requests/pending'), api('/api/loans/return-requests')]);
  return `<h1>Today at the desk</h1><h2>Borrow requests</h2>` + (a.map(x => item(
    `<h3>${esc(title(x.bookId))}</h3><p class="muted">Member #${x.memberId}, asked on ${fd(x.requestDate)}</p>`,
    btn('okB', x.id, 'Approve') + btn('noB', x.id, 'Reject', 'ghost'))).join('') || empty('No one is waiting for a book.'))
    + `<h2>Renewal requests</h2>` + (b.map(x => item(
    `<h3>Loan #${x.loanId}</h3><p class="muted">Member #${x.memberId}, asked on ${fd(x.requestDate)}</p>`,
    btn('okR', x.id, 'Approve') + btn('noR', x.id, 'Reject', 'ghost'))).join('') || empty('No renewals to look at.'))
    + `<h2>Books coming back</h2>` + (c.map(x => item(
    `<h3>${esc(title(x.bookId))}</h3><p class="muted">Member #${x.memberId}, due ${fd(x.dueDate)}</p>${x.overdueDays > 0 ? `<p class="late">${x.overdueDays} days overdue, a fine will be created</p>` : ''}`,
    btn('confirm', x.id, 'Confirm return'))).join('') || empty('No returns are waiting.'));
}
async function pPeople() {
  const u = await api('/api/members');
  return `<h1>People</h1><details class="panel"><summary>Create an account</summary><form data-form="addUser">
    <input name="name" placeholder="Full name" required><input name="email" type="email" placeholder="Email" required>
    <input name="password" type="password" placeholder="Password (8+ characters)" minlength="8" required>
    <select name="role"><option>MEMBER</option><option>LIBRARIAN</option></select><button class="btn">Create account</button></form></details>`
    + u.map(x => item(`<h3>${esc(x.name)}</h3><p class="muted">${esc(x.email)}</p>`,
      chip(x.role) + chip(x.accountStatus) + (x.role !== 'ADMIN' ? btn('toggle', x.id, x.accountStatus === 'ACTIVE' ? 'Disable' : 'Enable', 'ghost', `data-to="${x.accountStatus === 'ACTIVE' ? 'disable' : 'enable'}"`) : ''))).join('');
}
async function pSettings() {
  const r = await api('/api/fines/settings/daily-rate');
  return `<h1>Library settings</h1><div class="panel"><h2 style="margin-top:0">Daily fine</h2>
    <p class="muted">Late returns are charged per day overdue. Updated ${fd(r.updatedAt)}.</p>
    <form class="inline" data-form="rate"><input name="dailyRate" type="number" step="0.01" min="0.01" value="${r.dailyRate}" required><button class="btn">Save rate</button></form></div>`;
}

/* ---------- shell ---------- */
const NAV = { MEMBER: [['books', 'Browse books'], ['loans', 'My loans'], ['requests', 'My requests'], ['fines', 'Fines']],
  LIBRARIAN: [['desk', 'Desk'], ['books', 'Shelves'], ['fines', 'Fines']], ADMIN: [['people', 'People'], ['settings', 'Settings'], ['fines', 'Fines']] };
const PAGES = { books: pBooks, loans: pLoans, requests: pReq, fines: pFines, desk: pDesk, people: pPeople, settings: pSettings };

function logout() { localStorage.removeItem('lib'); S = null; books.clear(); route(); }
function showAuth() {
  $('#top').innerHTML = ''; const up = mode === 'up';
  $('#main').innerHTML = `<section class="auth"><h1>The Reading Room</h1><p class="muted">${up ? 'Join the library and start borrowing.' : 'Welcome back. Sign in to find your next book.'}</p>
  <form data-form="${up ? 'register' : 'login'}">${up ? '<input name="name" placeholder="Your name" required>' : ''}
  <input name="email" type="email" placeholder="Email" required><input name="password" type="password" placeholder="Password" ${up ? 'minlength="8"' : ''} required>
  <button class="btn">${up ? 'Create my account' : 'Sign in'}</button></form>
  <div class="tabs"><button class="link" data-act="mode">${up ? 'I already have an account' : 'Create an account'}</button></div></section>`;
}
async function route() {
  if (!S) return showAuth();
  const nav = NAV[S.user.role]; let p = location.hash.slice(1);
  if (!nav.some(n => n[0] === p)) p = nav[0][0];
  $('#top').innerHTML = `<span class="brand">The Reading Room</span><nav>${nav.map(n => `<a href="#${n[0]}" class="${n[0] === p ? 'on' : ''}">${n[1]}</a>`).join('')}</nav>
    <span class="who">${esc(S.user.name)} <button class="btn ghost" data-act="logout">Sign out</button></span>`;
  try { if (!books.size) (await api('/api/books')).forEach(b => books.set(b.id, b)); $('#main').innerHTML = await PAGES[p](); }
  catch (e) { if (S) $('#main').innerHTML = empty(esc(e.message)); }
}

/* ---------- actions ---------- */
const decide = (kind, verb, msg, clear) => async id => { await post(`/api/loans/${kind}/${id}/${verb}`); if (clear) books.clear(); return msg; };
const ACT = {
  mode() { mode = mode === 'in' ? 'up' : 'in'; },
  logout,
  async borrow(id) {
    const c = (await api(`/api/books/${id}/copies`)).find(c => c.status === 'AVAILABLE');
    if (!c) throw new Error('No copy is on the shelf right now.');
    await api('/api/loans/borrow-requests', { method: 'POST', body: { bookCopyId: c.id } }); books.clear();
    return 'Request sent. A librarian will look at it soon.';
  },
  async cancel(id) { await post(`/api/loans/borrow-requests/${id}/cancel`); return 'Request cancelled.'; },
  async ret(id) { await post(`/api/loans/${id}/return-request`); return 'Return requested. Bring the book to the desk.'; },
  async renew(id) { await post(`/api/loans/${id}/renewal-requests`); return 'Renewal requested.'; },
  okB: decide('borrow-requests', 'approve', 'Approved. The loan has started.', 1),
  noB: decide('borrow-requests', 'reject', 'Request rejected.'),
  okR: decide('renewal-requests', 'approve', 'Renewal approved.'),
  noR: decide('renewal-requests', 'reject', 'Renewal rejected.'),
  async confirm(id) { await post(`/api/loans/${id}/confirm-return`); books.clear(); return 'Return confirmed. The copy is back on the shelf.'; },
  async pay(id, b) { await api(`/api/fines/${id}/payments`, { method: 'POST', body: { amount: Number(b.parentElement.querySelector('input').value) } }); return 'Payment recorded.'; },
  async delBook(id) { if (!confirm('Remove this book and all its copies?')) return; await api('/api/books/' + id, { method: 'DELETE' }); books.clear(); return 'Book removed.'; },
  async addCopy(id) {
    const barcode = prompt('Barcode for the new copy?'); if (!barcode) return;
    await api(`/api/books/${id}/copies`, { method: 'POST', body: { barcode, shelfLocation: prompt('Shelf location (optional)') || null } }); books.clear(); return 'Copy added.';
  },
  async toggle(id, b) { await api(`/api/members/${id}/${b.dataset.to}`, { method: 'PATCH' }); return 'Account updated.'; },
};
async function signIn(d) {
  const r = await api('/api/auth/login', { method: 'POST', body: { email: d.email, password: d.password } });
  S = { token: r.accessToken, user: r.user }; localStorage.setItem('lib', JSON.stringify(S)); location.hash = '';
  return 'Welcome, ' + r.user.name + '.';
}
const FORM = {
  login: signIn,
  async register(d) { await api('/api/auth/register', { method: 'POST', body: d }); return signIn(d); },
  async search(d) { Q = d.q.trim(); },
  async addBook(d) { await api('/api/books', { method: 'POST', body: d }); books.clear(); return 'Book added. Now add its first copy.'; },
  async addUser(d) { await api('/api/members', { method: 'POST', body: d }); return 'Account created.'; },
  async rate(d) { await api('/api/fines/settings/daily-rate', { method: 'PUT', body: { dailyRate: Number(d.dailyRate) } }); return 'Daily fine updated.'; },
};
document.addEventListener('click', async e => {
  const b = e.target.closest('[data-act]'); if (!b) return;
  b.disabled = true;
  try { const m = await ACT[b.dataset.act](b.dataset.id, b); if (m) toast(m); route(); }
  catch (x) { toast(x.message, 1); b.disabled = false; }
});
document.addEventListener('submit', async e => {
  const f = e.target.closest('[data-form]'); if (!f) return; e.preventDefault();
  try { const m = await FORM[f.dataset.form](Object.fromEntries(new FormData(f))); if (m) toast(m); route(); }
  catch (x) { toast(x.message, 1); }
});
addEventListener('hashchange', route);
route();
