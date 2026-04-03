import { useEffect, useState } from 'react';
import api from '../api/client';

function UsersPage() {
  const [users, setUsers] = useState([]);
  const [error, setError] = useState('');
  const [form, setForm] = useState({ username: '', email: '', role: 'VIEWER', status: 'ACTIVE' });

  const load = async () => {
    try {
      const res = await api.get('/api/users');
      setUsers(res.data);
    } catch (err) {
      setError(err?.response?.data?.message || 'Failed to load users');
    }
  };

  useEffect(() => {
    load();
  }, []);

  const createUser = async (e) => {
    e.preventDefault();
    setError('');
    try {
      await api.post('/api/users', form);
      setForm({ username: '', email: '', role: 'VIEWER', status: 'ACTIVE' });
      load();
    } catch (err) {
      setError(err?.response?.data?.message || 'Failed to create user');
    }
  };

  return (
    <div className='container py-4'>
      <h2 className='mb-3'>User Management (Admin)</h2>
      {error && <div className='alert alert-danger'>{error}</div>}

      <form className='card shadow-sm mb-4' onSubmit={createUser}>
        <div className='card-body row g-2'>
          <div className='col-12 col-sm-6 col-lg-3'><input required placeholder='Username' className='form-control' value={form.username} onChange={(e) => setForm((f) => ({ ...f, username: e.target.value }))} /></div>
          <div className='col-12 col-sm-6 col-lg-3'><input required type='email' placeholder='Email' className='form-control' value={form.email} onChange={(e) => setForm((f) => ({ ...f, email: e.target.value }))} /></div>
          <div className='col-12 col-sm-6 col-lg-2'><select className='form-select' value={form.role} onChange={(e) => setForm((f) => ({ ...f, role: e.target.value }))}><option>VIEWER</option><option>ANALYST</option><option>ADMIN</option></select></div>
          <div className='col-12 col-sm-6 col-lg-2'><select className='form-select' value={form.status} onChange={(e) => setForm((f) => ({ ...f, status: e.target.value }))}><option>ACTIVE</option><option>INACTIVE</option></select></div>
          <div className='col-12 col-lg-2'><button className='btn btn-success w-100'>Create</button></div>
        </div>
      </form>

      <div className='card shadow-sm'>
        <div className='table-responsive'>
          <table className='table mb-0 responsive-table'>
            <thead><tr><th>ID</th><th>Username</th><th>Email</th><th>Role</th><th>Status</th></tr></thead>
            <tbody>
              {users.map((u) => (
                <tr key={u.id}>
                  <td data-label='ID'>{u.id}</td>
                  <td data-label='Username'>{u.username}</td>
                  <td data-label='Email' className='text-break'>{u.email}</td>
                  <td data-label='Role'>{u.role}</td>
                  <td data-label='Status'>{u.status}</td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      </div>
    </div>
  );
}

export default UsersPage;
