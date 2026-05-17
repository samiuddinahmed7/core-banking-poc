import { useEffect, useState } from 'react';
import { api } from '../api/api.js';
import TransactionTable from './TransactionTable.jsx';

export default function CustomerDashboard() {
  const [cards, setCards] = useState([]);
  const [txns, setTxns] = useState([]);
  const [error, setError] = useState('');
  const [success, setSuccess] = useState('');
  const [submitting, setSubmitting] = useState(false);

  // Top-up form state
  const [cardNumber, setCardNumber] = useState('');
  const [pin, setPin] = useState('');
  const [amount, setAmount] = useState('');
  const [type, setType] = useState('topup');

  async function load() {
    try {
      const [c, t] = await Promise.all([api.myCards(), api.myTransactions()]);
      setCards(c); setTxns(t);
    } catch (e) { setError(e.message); }
  }

  useEffect(() => { load(); }, []);

  async function submit(e) {
    e.preventDefault();
    setError(''); setSuccess(''); setSubmitting(true);
    try {
      const r = await api.submitTransaction({ cardNumber, pin, amount, type });
      if (r.success) {
        setSuccess(`${type === 'topup' ? 'Top up' : 'Withdrawal'} successful. New balance: ${Number(r.balanceAfter).toFixed(2)}`);
        setCardNumber(''); setPin(''); setAmount('');
        await load();
      } else {
        setError(r.message || 'Transaction declined');
      }
    } catch (err) {
      const msg = err.payload?.message || err.payload?.error || err.message;
      setError(msg || 'Transaction failed');
    } finally { setSubmitting(false); }
  }

  return (
    <div className="container">
      <div className="grid-2">
        <div className="card">
          <h2>My Cards</h2>
          {cards.length === 0 && <p style={{ color: '#64748b' }}>No cards.</p>}
          {cards.map(c => (
            <div key={c.id} style={{ marginBottom: 14 }}>
              <div className="balance-label">Card **** {c.lastFour}</div>
              <div className="balance">{Number(c.balance).toFixed(2)}</div>
              <div style={{ fontSize: '0.8rem', color: c.active ? '#166534' : '#991b1b' }}>
                {c.active ? 'Active' : 'Inactive'}
              </div>
            </div>
          ))}
        </div>
        <div className="card">
          <h2>New Transaction</h2>
          {error && <div className="alert error">{error}</div>}
          {success && <div className="alert success">{success}</div>}
          <form onSubmit={submit}>
            <div className="form-row">
              <label>Type</label>
              <select value={type} onChange={e => setType(e.target.value)}>
                <option value="topup">Top up</option>
                <option value="withdraw">Withdraw</option>
              </select>
            </div>
            <div className="form-row">
              <label>Card number</label>
              <input value={cardNumber} onChange={e => setCardNumber(e.target.value)}
                     placeholder="4111111111111111" required pattern="\d{13,19}" />
            </div>
            <div className="form-row">
              <label>PIN</label>
              <input type="password" value={pin} onChange={e => setPin(e.target.value)}
                     placeholder="1234" required pattern="\d{4,6}" />
            </div>
            <div className="form-row">
              <label>Amount</label>
              <input type="number" step="0.01" min="0.01" value={amount}
                     onChange={e => setAmount(e.target.value)} required />
            </div>
            <button className="primary" type="submit" disabled={submitting}>
              {submitting ? 'Processing...' : 'Submit'}
            </button>
          </form>
        </div>
      </div>
      <div className="card">
        <h2>My Transaction History</h2>
        <TransactionTable rows={txns} />
      </div>
    </div>
  );
}
