import { createContext, useContext, useMemo, useState } from 'react';
import { api } from './api';

const AuthContext = createContext(null);

export function AuthProvider({ children }) {
  const [session, setSession] = useState(() => {
    const stored = localStorage.getItem('careconnect_session');
    return stored ? JSON.parse(stored) : null;
  });

  const login = async (email, password) => {
    const data = await api('/api/auth/login', {
      method: 'POST',
      body: JSON.stringify({ email, password }),
    });
    localStorage.setItem('careconnect_token', data.accessToken);
    localStorage.setItem('careconnect_session', JSON.stringify(data));
    setSession(data);
  };

  const register = async (payload) => {
    const data = await api('/api/auth/register', {
      method: 'POST',
      body: JSON.stringify(payload),
    });
    localStorage.setItem('careconnect_token', data.accessToken);
    localStorage.setItem('careconnect_session', JSON.stringify(data));
    setSession(data);
  };

  const logout = () => {
    localStorage.removeItem('careconnect_token');
    localStorage.removeItem('careconnect_session');
    setSession(null);
  };

  const value = useMemo(() => ({ session, login, register, logout }), [session]);
  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>;
}

export function useAuth() {
  return useContext(AuthContext);
}
