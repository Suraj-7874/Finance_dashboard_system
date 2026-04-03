import axios from 'axios';

const api = axios.create({
  baseURL: import.meta.env.VITE_API_BASE_URL || 'http://localhost:8080',
});

api.interceptors.request.use((config) => {
  const raw = localStorage.getItem('financeCurrentUser');
  if (raw) {
    const user = JSON.parse(raw);
    if (user?.id) {
      config.headers['X-USER-ID'] = String(user.id);
    }
  }
  return config;
});

export default api;
