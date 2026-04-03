import { useEffect, useMemo, useState } from 'react';
import api from '../api/client';

const initial = { amount: '', type: 'INCOME', category: '', recordDate: '', notes: '' };

function RecordsPage() {
  const [records, setRecords] = useState([]);
  const [form, setForm] = useState(initial);
  const [filters, setFilters] = useState({ type: '', category: '' });
  const [error, setError] = useState('');

  const canEdit = useMemo(() => {
    const raw = localStorage.getItem('financeCurrentUser');
    if (!raw) return false;
    const role = JSON.parse(raw)?.role;
    return role === 'ADMIN' || role === 'ANALYST';
  }, []);

  const loadRecords = async () => {
    try {
      const params = {};
      if (filters.type) params.type = filters.type;
      if (filters.category) params.category = filters.category;
      const res = await api.get('/api/records', { params });
      setRecords(res.data);
    } catch (err) {
      setError(err?.response?.data?.message || 'Failed to load records');
    }
  };

  useEffect(() => {
    loadRecords();
  }, []);

  const createRecord = async (e) => {
    e.preventDefault();
    setError('');
    try {
      await api.post('/api/records', { ...form, amount: Number(form.amount) });
      setForm(initial);
      loadRecords();
    } catch (err) {
      setError(err?.response?.data?.message || 'Failed to create record');
    }
  };

  const deleteRecord = async (id) => {
    try {
      await api.delete(`/api/records/${id}`);
      loadRecords();
    } catch (err) {
      setError(err?.response?.data?.message || 'Delete failed');
    }
  };

  return (
    <div className='container py-4'>
      <h2 className='mb-3'>Financial Records</h2>
      {error && <div className='alert alert-danger'>{error}</div>}

      <div className='card shadow-sm mb-4'>
        <div className='card-body row g-2 align-items-end'>
          <div className='col-12 col-md-4 col-lg-3'>
            <label className='form-label'>Type</label>
            <select className='form-select' value={filters.type} onChange={(e) => setFilters((f) => ({ ...f, type: e.target.value }))}>
              <option value=''>All</option><option value='INCOME'>INCOME</option><option value='EXPENSE'>EXPENSE</option>
            </select>
          </div>
          <div className='col-12 col-md-4 col-lg-3'>
            <label className='form-label'>Category</label>
            <input className='form-control' value={filters.category} onChange={(e) => setFilters((f) => ({ ...f, category: e.target.value }))} />
          </div>
          <div className='col-12 col-md-4 col-lg-2'><button className='btn btn-primary w-100' onClick={loadRecords}>Apply</button></div>
        </div>
      </div>

      {canEdit && (
        <form className='card shadow-sm mb-4' onSubmit={createRecord}>
          <div className='card-body row g-2'>
            <div className='col-12 col-sm-6 col-lg-2'><input required placeholder='Amount' className='form-control' value={form.amount} onChange={(e) => setForm((p) => ({ ...p, amount: e.target.value }))} /></div>
            <div className='col-12 col-sm-6 col-lg-2'><select className='form-select' value={form.type} onChange={(e) => setForm((p) => ({ ...p, type: e.target.value }))}><option>INCOME</option><option>EXPENSE</option></select></div>
            <div className='col-12 col-sm-6 col-lg-2'><input required placeholder='Category' className='form-control' value={form.category} onChange={(e) => setForm((p) => ({ ...p, category: e.target.value }))} /></div>
            <div className='col-12 col-sm-6 col-lg-2'><input required type='date' className='form-control' value={form.recordDate} onChange={(e) => setForm((p) => ({ ...p, recordDate: e.target.value }))} /></div>
            <div className='col-12 col-lg-3'><input placeholder='Notes' className='form-control' value={form.notes} onChange={(e) => setForm((p) => ({ ...p, notes: e.target.value }))} /></div>
            <div className='col-12 col-lg-1'><button className='btn btn-success w-100'>Add</button></div>
          </div>
        </form>
      )}

      <div className='card shadow-sm'>
        <div className='table-responsive'>
          <table className='table mb-0 responsive-table'>
            <thead><tr><th>ID</th><th>Amount</th><th>Type</th><th>Category</th><th>Date</th><th>Notes</th><th></th></tr></thead>
            <tbody>
              {records.map((r) => (
                <tr key={r.id}>
                  <td data-label='ID'>{r.id}</td>
                  <td data-label='Amount'>{r.amount}</td>
                  <td data-label='Type'>{r.type}</td>
                  <td data-label='Category'>{r.category}</td>
                  <td data-label='Date'>{r.recordDate}</td>
                  <td data-label='Notes' className='text-break'>{r.notes}</td>
                  <td data-label='Actions'>{canEdit && <button className='btn btn-sm btn-outline-danger w-100 w-sm-auto' onClick={() => deleteRecord(r.id)}>Delete</button>}</td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      </div>
    </div>
  );
}

export default RecordsPage;
