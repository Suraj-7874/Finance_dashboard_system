import { useContext, useEffect, useState } from 'react';
import { useNavigate } from 'react-router-dom';
import api from '../api/client';
import { AuthContext } from '../context/AuthContext';

function LoginPage() {
  const [userId, setUserId] = useState('1');
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState('');
  const { currentUser, login } = useContext(AuthContext);
  const navigate = useNavigate();

  useEffect(() => {
    if (currentUser) {
      navigate('/');
    }
  }, [currentUser, navigate]);

  const handleSubmit = async (e) => {
    e.preventDefault();
    setLoading(true);
    setError('');
    try {
      const response = await api.get(`/api/users/${userId}`, { headers: { 'X-USER-ID': userId } });
      login(response.data);
      navigate('/');
    } catch (err) {
      setError(err?.response?.data?.message || 'Unable to login with this user ID');
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className='container py-5' style={{ maxWidth: 520 }}>
      <div className='card shadow-sm'>
        <div className='card-body p-4'>
          <h3 className='mb-3'>Mock Login</h3>
          <p className='text-muted'>Use seeded IDs: 1 (admin), 2 (analyst), 3 (viewer)</p>
          <form onSubmit={handleSubmit}>
            <label className='form-label'>User ID</label>
            <input value={userId} onChange={(e) => setUserId(e.target.value)} className='form-control mb-3' required />
            {error && <div className='alert alert-danger py-2'>{error}</div>}
            <button disabled={loading} className='btn btn-primary w-100'>
              {loading ? 'Signing in...' : 'Sign in'}
            </button>
          </form>
        </div>
      </div>
    </div>
  );
}

export default LoginPage;
