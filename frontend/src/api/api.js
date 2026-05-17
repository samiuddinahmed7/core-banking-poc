// Centralized API client. System 2 hosts auth + reporting (8082).
// System 1 hosts the transaction gateway (8081).

const SYSTEM2 = import.meta.env.VITE_SYSTEM2_URL || 'http://localhost:8082';
const SYSTEM1 = import.meta.env.VITE_SYSTEM1_URL || 'http://localhost:8081';

function authHeaders() {
  const token = localStorage.getItem('token');
  return token ? { Authorization: `Bearer ${token}` } : {};
}

async function handle(resp) {
  const text = await resp.text();
  const body = text ? JSON.parse(text) : {};
  if (!resp.ok) {
    const err = new Error(body.message || body.error || `HTTP ${resp.status}`);
    err.payload = body;
    err.status = resp.status;
    throw err;
  }
  return body;
}

export const api = {
  async login(username, password) {
    const r = await fetch(`${SYSTEM2}/api/auth/login`, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({ username, password })
    });
    return handle(r);
  },
  async me() {
    return handle(await fetch(`${SYSTEM2}/api/customer/me`, { headers: authHeaders() }));
  },
  async myCards() {
    return handle(await fetch(`${SYSTEM2}/api/customer/cards`, { headers: authHeaders() }));
  },
  async myTransactions() {
    return handle(await fetch(`${SYSTEM2}/api/customer/transactions`, { headers: authHeaders() }));
  },
  async allTransactions() {
    return handle(await fetch(`${SYSTEM2}/api/admin/transactions`, { headers: authHeaders() }));
  },
  // Transactions go through System 1 (the gateway), not System 2 directly.
  async submitTransaction({ cardNumber, pin, amount, type }) {
    const r = await fetch(`${SYSTEM1}/api/transactions`, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({ cardNumber, pin, amount: Number(amount), type })
    });
    return handle(r);
  }
};
