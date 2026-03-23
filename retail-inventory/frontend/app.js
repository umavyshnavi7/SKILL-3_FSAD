const API = 'http://localhost:8080/retail-inventory/api/products';

// ── helpers ──────────────────────────────────────────────────────────────────

function productTable(products, containerId) {
  const el = document.getElementById(containerId);
  if (!products.length) { el.innerHTML = '<p class="empty">No products found.</p>'; return; }
  el.innerHTML = `
    <table>
      <thead><tr><th>ID</th><th>Name</th><th>Description</th><th>Price (₹)</th><th>Qty</th><th></th></tr></thead>
      <tbody>
        ${products.map(p => `
          <tr>
            <td>${p.id}</td>
            <td>${p.name}</td>
            <td>${p.description}</td>
            <td>${p.price.toLocaleString('en-IN')}</td>
            <td>${p.quantity}</td>
            <td><button class="del-btn" onclick="deleteProduct(${p.id})">Delete</button></td>
          </tr>`).join('')}
      </tbody>
    </table>`;
}

async function apiFetch(url, options = {}) {
  const res = await fetch(url, options);
  if (res.status === 204) return null;
  return res.json();
}

// ── All Products ──────────────────────────────────────────────────────────────

async function loadAll() {
  const data = await apiFetch(API);
  productTable(data, 'allProducts');
}

// ── Add Product ───────────────────────────────────────────────────────────────

document.getElementById('addForm').addEventListener('submit', async e => {
  e.preventDefault();
  const body = {
    name:        document.getElementById('name').value,
    description: document.getElementById('description').value,
    price:       parseFloat(document.getElementById('price').value),
    quantity:    parseInt(document.getElementById('quantity').value)
  };
  await apiFetch(API, {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify(body)
  });
  e.target.reset();
  loadAll();
});

// ── Delete ────────────────────────────────────────────────────────────────────

async function deleteProduct(id) {
  await apiFetch(`${API}/${id}`, { method: 'DELETE' });
  loadAll();
}

// ── Sorting ───────────────────────────────────────────────────────────────────

async function sort(by, order) {
  const data = await apiFetch(`${API}/sort?by=${by}&order=${order}`);
  productTable(data, 'sortResult');
}

// ── Pagination ────────────────────────────────────────────────────────────────

async function paginate(page) {
  const data = await apiFetch(`${API}/page?page=${page}`);
  productTable(data, 'pageResult');
}

// ── Stats / Aggregates ────────────────────────────────────────────────────────

async function loadStats() {
  const s = await apiFetch(`${API}/stats`);
  const el = document.getElementById('statsResult');

  const groupRows = s.groupByDescription.map(g =>
    `<tr><td>${g.description}</td><td>${g.count}</td><td>₹${Number(g.avgPrice).toFixed(2)}</td></tr>`
  ).join('');

  el.innerHTML = `
    <div class="stats-grid">
      <div class="stat-box"><div class="val">${s.totalCount}</div><div class="lbl">Total Products</div></div>
      <div class="stat-box"><div class="val">${s.inStockCount}</div><div class="lbl">In Stock (qty &gt; 0)</div></div>
      <div class="stat-box"><div class="val">₹${s.minPrice}</div><div class="lbl">Min Price</div></div>
      <div class="stat-box"><div class="val">₹${s.maxPrice}</div><div class="lbl">Max Price</div></div>
    </div>
    <h3 style="margin-top:18px;font-size:0.95rem;color:#555">GROUP BY Description</h3>
    <table>
      <thead><tr><th>Description</th><th>Count</th><th>Avg Price</th></tr></thead>
      <tbody>${groupRows}</tbody>
    </table>`;
}

// ── Price Range Filter ────────────────────────────────────────────────────────

async function filterByPrice() {
  const min = document.getElementById('minPrice').value;
  const max = document.getElementById('maxPrice').value;
  const data = await apiFetch(`${API}/filter?minPrice=${min}&maxPrice=${max}`);
  productTable(data, 'filterResult');
}

// ── LIKE Search ───────────────────────────────────────────────────────────────

async function searchByName() {
  const type  = document.getElementById('searchType').value;
  const value = document.getElementById('searchValue').value;
  const data  = await apiFetch(`${API}/search?type=${type}&value=${encodeURIComponent(value)}`);
  productTable(data, 'searchResult');
}
