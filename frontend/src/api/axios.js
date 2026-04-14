/**
 * Axios instance configured for the Zakat App API.
 * 
 * Features:
 * - Base URL from environment variable (VITE_API_URL) or default to localhost:8080
 * - Request interceptor: Automatically adds JWT token to Authorization header
 * - Response interceptor: Handles 401 errors by redirecting to login
 * 
 * Usage:
 *   import api from './api/axios';
 *   api.get('/api/assets')
 *   api.post('/api/assets', { ... })
 */
import axios from 'axios';

// API base URL - defaults to localhost:8080 for development
// In production via Docker, this would be the backend service name
const API_URL = import.meta.env.VITE_API_URL || 'http://localhost:8080';

// Create axios instance with default config
const api = axios.create({
  baseURL: API_URL,
  headers: {
    'Content-Type': 'application/json',
  },
});

// REQUEST INTERCEPTOR: Add JWT token to every request
// This runs before each API call
api.interceptors.request.use((config) => {
  // Get token from localStorage (set on login/register)
  const token = localStorage.getItem('token');
  if (token) {
    // Add Bearer token to Authorization header
    config.headers.Authorization = `Bearer ${token}`;
  }
  return config;
});

// RESPONSE INTERCEPTOR: Handle errors globally
// If server returns 401 (Unauthorized), redirect to login
api.interceptors.response.use(
  (response) => response,  // Pass through successful responses
  (error) => {
    // Check if error is a 401 (token expired/invalid)
    if (error.response?.status === 401) {
      // Clear stored auth data
      localStorage.removeItem('token');
      localStorage.removeItem('user');
      // Redirect to login page
      window.location.href = '/login';
    }
    // Pass error to calling code (so they can handle it too)
    return Promise.reject(error);
  }
);

export default api;
