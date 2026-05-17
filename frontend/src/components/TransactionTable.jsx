export default function TransactionTable({ rows, showCustomer = false }) {
  if (!rows || rows.length === 0) {
    return <p style={{ color: '#64748b' }}>No transactions yet.</p>;
  }
  return (
    <table>
      <thead>
        <tr>
          <th>When</th>
          {showCustomer && <th>Customer</th>}
          <th>Card</th>
          <th>Type</th>
          <th>Amount</th>
          <th>Status</th>
          <th>Message</th>
          <th>Balance After</th>
        </tr>
      </thead>
      <tbody>
        {rows.map(t => (
          <tr key={t.id}>
            <td>{new Date(t.createdAt).toLocaleString()}</td>
            {showCustomer && <td>{t.customerName || '(unknown)'}</td>}
            <td>**** {t.cardLastFour}</td>
            <td>{t.type}</td>
            <td>{Number(t.amount).toFixed(2)}</td>
            <td>
              <span className={`badge ${t.status === 'SUCCESS' ? 'success' : 'declined'}`}>
                {t.status}
              </span>
            </td>
            <td>{t.message}</td>
            <td>{t.balanceAfter != null ? Number(t.balanceAfter).toFixed(2) : ''}</td>
          </tr>
        ))}
      </tbody>
    </table>
  );
}
