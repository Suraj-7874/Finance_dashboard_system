import { useEffect, useState } from 'react';
import api from '../api/client';

function DashboardPage() {
  const [data, setData] = useState(null);
  const [error, setError] = useState('');

  useEffect(() => {
    api.get('/api/dashboard/summary')
      .then((res) => setData(res.data))
      .catch((err) => setError(err?.response?.data?.message || 'Failed to load summary'));
  }, []);

  if (error) return <div className='container py-4'><div className='alert alert-danger'>{error}</div></div>;
  if (!data) return <div className='container py-4'>Loading summary...</div>;

  const cards = [
    { label: 'Total Income', value: data.totalIncome },
    { label: 'Total Expenses', value: data.totalExpenses },
    { label: 'Net Balance', value: data.netBalance },
  ];

  return (
    <div className='container py-4'>
      <h2 className='mb-4'>Dashboard Summary</h2>
      <div className='row g-3 mb-4'>
        {cards.map((card) => (
          <div className='col-12 col-sm-6 col-lg-4' key={card.label}>
            <div className='card shadow-sm'>
              <div className='card-body'>
                <div className='text-muted small'>{card.label}</div>
                <div className='h4 mb-0 text-break'>{card.value}</div>
              </div>
            </div>
          </div>
        ))}
      </div>

      <div className='row g-3'>
        <div className='col-lg-6'>
          <div className='card shadow-sm'>
            <div className='card-header'>Category Totals</div>
            <ul className='list-group list-group-flush'>
              {Object.entries(data.categoryTotals || {}).map(([k, v]) => (
                <li className='list-group-item d-flex justify-content-between' key={k}><span>{k}</span><span>{v}</span></li>
              ))}
            </ul>
          </div>
        </div>
        <div className='col-lg-6'>
          <div className='card shadow-sm'>
            <div className='card-header'>Recent Activity</div>
            <ul className='list-group list-group-flush'>
              {(data.recentActivity || []).map((r) => (
                <li key={r.id} className='list-group-item'>
                  <strong>{r.type}</strong> - {r.category} - {r.amount} on {r.recordDate}
                </li>
              ))}
            </ul>
          </div>
        </div>
      </div>
    </div>
  );
}

export default DashboardPage;
