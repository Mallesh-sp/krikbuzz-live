import { createContext, useContext, useEffect, useState } from 'react';
import { apiFetch } from '../services/api';

const AuthContext = createContext(null);

const STORAGE_USER_KEY = 'krikbuzz_user';
const STORAGE_TOKEN_KEY = 'krikbuzz_token';

export function AuthProvider({ children }) {
  const [user, setUser] = useState(() => {
    try {
      const raw = localStorage.getItem(STORAGE_USER_KEY);
      return raw ? JSON.parse(raw) : null;
    } catch {
      return null;
    }
  });

  const [token, setToken] = useState(() => localStorage.getItem(STORAGE_TOKEN_KEY));

  useEffect(() => {
    if (!token) return;
    apiFetch('/api/auth/me')
      .then((me) => {
        localStorage.setItem(STORAGE_USER_KEY, JSON.stringify(me));
        setUser(me);
      })
      .catch((err) => {
        if (err.status === 401 || err.status === 403) {
          localStorage.removeItem(STORAGE_USER_KEY);
          localStorage.removeItem(STORAGE_TOKEN_KEY);
          setUser(null);
          setToken(null);
        }
      });
  }, [token]);

  const persistSession = (data) => {
    localStorage.setItem(STORAGE_TOKEN_KEY, data.token);
    localStorage.setItem(STORAGE_USER_KEY, JSON.stringify(data.user));
    setToken(data.token);
    setUser(data.user);
    return data.user;
  };

  const login = async ({ email, password }) => {
    const data = await apiFetch('/api/auth/login', {
      method: 'POST',
      body: JSON.stringify({ email, password }),
    });
    return persistSession(data);
  };

  const register = async ({ username, email, password }) => {
    const data = await apiFetch('/api/auth/register', {
      method: 'POST',
      body: JSON.stringify({ username, email, password }),
    });
    return persistSession(data);
  };

  const logout = () => {
    localStorage.removeItem(STORAGE_USER_KEY);
    localStorage.removeItem(STORAGE_TOKEN_KEY);
    setUser(null);
    setToken(null);
  };

  return (
    <AuthContext.Provider value={{ user, token, isAuthenticated: Boolean(token && user), login, register, logout }}>
      {children}
    </AuthContext.Provider>
  );
}

export function useAuth() {
  const ctx = useContext(AuthContext);
  if (!ctx) throw new Error('useAuth must be used inside AuthProvider');
  return ctx;
}
