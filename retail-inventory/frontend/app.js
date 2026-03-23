const API = 'http://localhost:8080/retail-inventory/api/products';

// ── XSS-safe text escaping ────────────────────────────────────────────────────

function esc(value) {
  return String(value ?? '')
    .replace(/&/g, '&amp;')
    .replace(/</g, '&lt;')
    .replace(/>/g, '&gt;')
    .replace(/"/g, '&quot;')
    .replace(/'/g, '&#39;');
}

// ── helpers ───────────────────────────────────────────────────────────────────

function productTable(products, containerId) {
  const el = document.getElementById(containerId);
  if (!Array.isArray(products) || !products.length) {
    el.innerHTML = '<p class="empty">No products found.</p>';
    return;
  }
  const rows = products.map(p => `
    <tr>
      <td>${esc(p.id)}</td>
      <td>${esc(p.name)}</td>
      <td>${esc(p.description)}</td>
      <td>${Number(p.price).toLocaleString('en-IN')}</td>
      <td>${esc(p.quantity)}</td>
      <td><button class="del-btn" data-id="${esc(p.id)}">Delete</button></td>
    </tr>`).join('');

  el.innerHTML = `
    <table>
      <thead><tr><th>ID</th><th>Name</th><th>Description</th><th>Price (₹)</th><th>Qty</th><th></th></tr></thead>
      <tbody>${rows}</tbody>
    </table>`;

  el.querySelectorAll('.del-btn').forEach(btn => {
    btn.addEventListener('click', () => deleteProduct(Number(btn.dataset.id)));
  });
}

async function apiFetch(url, options = {}) {
  const res = await fetch(url, options);
  if (res.status === 204) return null;
  const data = await res.json();
  if (!res.ok) throw new Error(data.error || 'Request failed');
  return data;
}

function showError(containerId, msg) {
  document.getElementById(containerId).innerHTML =
    `<p class="empty" style="color:#e53935">${esc(msg)}</p>`;
}

// ── All Products ──────────────────────────────────────────────────────────────

async function loadAll() {
  try {
    const data = await apiFetch(API);
    productTable(data, 'allProducts');
  } catch (e) {
    showError('allProducts', e.message);
  }
}

// ── Add Product ───────────────────────────────────────────────────────────────

document.getElementById('addForm').addEventListener('submit', async e => {
  e.preventDefault();
  const body = {
    name:        document.getElementById('name').value.trim(),
    description: document.getElementById('description').value.trim(),
    price:       parseFloat(document.getElementById('price').value),
    quantity:    parseInt(document.getElementById('quantity').value, 10)
  };
  try {
    await apiFetch(API, {
      method:  'POST',
      headers: { 'Content-Type': 'application/json' },
      body:    JSON.stringify(body)
    });
    e.target.reset();
    loadAll();
  } catch (err) {
    showError('allProducts', 'Failed to add product: ' + err.message);
  }
});

// ── Delete ────────────────────────────────────────────────────────────────────

async function deleteProduct(id) {
  try {
    await apiFetch(`${API}/${id}`, { method: 'DELETE' });
    loadAll();
  } catch (e) {
    alert('Delete failed: ' + e.message);
  }
}

// ── Sorting ───────────────────────────────────────────────────────────────────

async function sort(by, order) {
  try {
    const data = await apiFetch(`${API}/sort?by=${encodeURIComponent(by)}&order=${encodeURIComponent(order)}`);
    productTable(data, 'sortResult');
  } catch (e) {
    showError('sortResult', e.message);
  }
}

// ── Pagination ────────────────────────────────────────────────────────────────

async function paginate(page) {
  try {
    const data = await apiFetch(`${API}/page?page=${page}`);
    productTable(data, 'pageResult');
  } catch (e) {
    showError('pageResult', e.message);
  }
}

// ── Stats / Aggregates ────────────────────────────────────────────────────────

async function loadStats() {
  const el = document.getElementById('statsResult');
  try {
    const s = await apiFetch(`${API}/stats`);
    const groupRows = (s.groupByDescription || []).map(g =>
      `<tr><td>${esc(g.description)}</td><td>${esc(g.count)}</td><td>₹${Number(g.avgPrice).toFixed(2)}</td></tr>`
    ).join('');

    el.innerHTML = `
      <div class="stats-grid">
        <div class="stat-box"><div class="val">${esc(s.totalCount)}</div><div class="lbl">Total Products</div></div>
        <div class="stat-box"><div class="val">${esc(s.inStockCount)}</div><div class="lbl">In Stock (qty &gt; 0)</div></div>
        <div class="stat-box"><div class="val">₹${esc(s.minPrice)}</div><div class="lbl">Min Price</div></div>
        <div class="stat-box"><div class="val">₹${esc(s.maxPrice)}</div><div class="lbl">Max Price</div></div>
      </div>
      <h3 style="margin-top:18px;font-size:0.95rem;color:#555">GROUP BY Description</h3>
      <table>
        <thead><tr><th>Description</th><th>Count</th><th>Avg Price</th></tr></thead>
        <tbody>${groupRows}</tbody>
      </table>`;
  } catch (e) {
    showError('statsResult', e.message);
  }
}

// ── Price Range Filter ────────────────────────────────────────────────────────

async function filterByPrice() {
  const min = document.getElementById('minPrice').value;
  const max = document.getElementById('maxPrice').value;
  try {
    const data = await apiFetch(`${API}/filter?minPrice=${encodeURIComponent(min)}&maxPrice=${encodeURIComponent(max)}`);
    productTable(data, 'filterResult');
  } catch (e) {
    showError('filterResult', e.message);
  }
}

// ── LIKE Search ───────────────────────────────────────────────────────────────

async function searchByName() {
  const type  = document.getElementById('searchType').value;
  const value = document.getElementById('searchValue').value.trim();
  try {
    const data = await apiFetch(`${API}/search?type=${encodeURIComponent(type)}&value=${encodeURIComponent(value)}`);
    productTable(data, 'searchResult');
  } catch (e) {
    showError('searchResult', e.message);
  }
}
