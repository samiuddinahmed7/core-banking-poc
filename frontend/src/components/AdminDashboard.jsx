import { useEffect, useState } from 'react';
import { api } from '../api/api.js';
import TransactionTable from './TransactionTable.jsx';

export default function AdminDashboard() {
  const [txns, setTxns] = useState([]);
  const [error, setError] = useState('');
  const [loading, setLoading] = useState(true);

  async function load() {
    setLoading(true); setError('');
    try { setTxns(await api.allTransactions()); }
    catch (e) { setError(e.message); }
    finally { setLoading(false); }
  }

  useEffect(() => { load(); }, []);

  const successCount = txns.filter(t => t.status === 'SUCCESS').length;
  const declinedCount = txns.length - successCount;

  return (
    <div className="container">
      <div className="card">
        <h2>Super Admin: All Transactions</h2>
        <div className="grid-2" style={{ marginBottom: 16 }}>
          <div>
            <div className="balance-label">Successful</div>
            <div className="balance" style={{ color: '#166534' }}>{successCount}</div>
          </div>
          <div>
            <div className="balance-label">Declined</div>
            <div className="balance" style={{ color: '#991b1b' }}>{declinedCount}</div>
          </div>
        </div>
        <button className="primary" onClick={load} disabled={loading}>
          {loading ? 'Refreshing...' : 'Refresh'}
        </button>
      </div>
      <div className="card">
        {error && <div className="alert error">{error}</div>}
        <TransactionTable rows={txns} showCustomer />
      </div>
    </div>
  );
}
