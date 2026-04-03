import { createContext, useEffect, useMemo, useState } from 'react';

export const AuthContext = createContext(null);

export function AuthProvider({ children }) {
  const [currentUser, setCurrentUser] = useState(null);

  useEffect(() => {
    const raw = localStorage.getItem('financeCurrentUser');
    if (raw) {
      setCurrentUser(JSON.parse(raw));
    }
  }, []);

  const login = (user) => {
    localStorage.setItem('financeCurrentUser', JSON.stringify(user));
    setCurrentUser(user);
  };

  const logout = () => {
    localStorage.removeItem('financeCurrentUser');
    setCurrentUser(null);
  };

  const value = useMemo(() => ({ currentUser, login, logout }), [currentUser]);
  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>;
}
