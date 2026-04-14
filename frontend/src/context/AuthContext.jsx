/**
 * AuthContext - Authentication state management for React
 * 
 * Provides authentication state and methods to all components:
 * - user: Current user object (fullName, email)
 * - token: JWT token for API requests
 * - isAuthenticated: Boolean indicating login status
 * - loading: Boolean for initial auth check
 * - login(): Authenticate user with email/password
 * - register(): Create new account
 * - logout(): Clear auth state
 * 
 * Uses React Context to share auth state across the app.
 * Stores token in localStorage for persistence across page refreshes.
 */
import { createContext, useContext, useState, useEffect } from 'react';
import api from '../api/axios';

// Create React Context for authentication
const AuthContext = createContext(null);

/**
 * AuthProvider component that wraps the app
 * Manages authentication state and provides auth methods
 */
export const AuthProvider = ({ children }) => {
  // State for user data, token, and loading status
  const [user, setUser] = useState(null);
  const [token, setToken] = useState(localStorage.getItem('token'));
  const [loading, setLoading] = useState(true);

  // Effect: On mount, verify token if exists
  useEffect(() => {
    if (token) {
      // Validate token by fetching user profile
      api.get('/api/auth/me')
        .then(res => setUser(res.data))
        .catch(() => {
          // Token invalid/expired - clear it
          localStorage.removeItem('token');
          setToken(null);
        })
        .finally(() => setLoading(false));
    } else {
      // No token - user is not authenticated
      setLoading(false);
    }
  }, [token]);

  /**
   * Login user with email and password
   * Stores token in localStorage and updates state
   */
  const login = async (email, password) => {
    const res = await api.post('/api/auth/login', { email, password });
    // Store token for persistence
    localStorage.setItem('token', res.data.token);
    localStorage.setItem('user', JSON.stringify({ fullName: res.data.fullName, email: res.data.email }));
    setToken(res.data.token);
    setUser({ fullName: res.data.fullName, email: res.data.email });
    return res.data;
  };

  /**
   * Register new user account
   * Automatically logs in and seeds default categories
   */
  const register = async (fullName, email, password) => {
    const res = await api.post('/api/auth/register', { fullName, email, password });
    localStorage.setItem('token', res.data.token);
    localStorage.setItem('user', JSON.stringify({ fullName: res.data.fullName, email: res.data.email }));
    setToken(res.data.token);
    setUser({ fullName: res.data.fullName, email: res.data.email });
    return res.data;
  };

  /**
   * Logout user - clear all auth data
   */
  const logout = () => {
    localStorage.removeItem('token');
    localStorage.removeItem('user');
    setToken(null);
    setUser(null);
  };

  return (
    // Provide auth state and methods to all child components
    <AuthContext.Provider value={{ user, token, isAuthenticated: !!token, loading, login, register, logout }}>
      {children}
    </AuthContext.Provider>
  );
};

/**
 * Hook to access auth context in any component
 * Usage: const { user, login, logout } = useAuth();
 */
export const useAuth = () => {
  const context = useContext(AuthContext);
  if (!context) throw new Error('useAuth must be used within AuthProvider');
  return context;
};
