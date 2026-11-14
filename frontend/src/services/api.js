import axios from 'axios';

// ============================================================
// Axios Instance — Central API Client
// ============================================================
// All API calls go through this instance so we can:
//   1. Set a consistent base URL
//   2. Attach the JWT access token to every request
//   3. Handle 401 responses globally (token expired → refresh or redirect)

const API_BASE_URL = import.meta.env.VITE_API_BASE_URL || '/api';

const api = axios.create({
  baseURL: API_BASE_URL,
  headers: {
    'Content-Type': 'application/json',
  },
  withCredentials: true, // Send cookies (refresh token) with requests
});

// ── Request Interceptor ──
// Attach the access token from memory (set by AuthContext after login)
api.interceptors.request.use(
  (config) => {
    const token = localStorage.getItem('accessToken'); // Will migrate to in-memory in Phase 7
    if (token) {
      config.headers.Authorization = `Bearer ${token}`;
    }
    return config;
  },
  (error) => Promise.reject(error)
);

// ── Response Interceptor ──
// Handle 401 globally: attempt token refresh, or redirect to login
api.interceptors.response.use(
  (response) => response,
  async (error) => {
    const originalRequest = error.config;

    // If 401 and we haven't already retried, attempt refresh
    if (error.response?.status === 401 && !originalRequest._retry) {
      originalRequest._retry = true;
      try {
        const { data } = await axios.post(`${API_BASE_URL}/auth/refresh`, null, {
          withCredentials: true,
        });
        localStorage.setItem('accessToken', data.accessToken);
        originalRequest.headers.Authorization = `Bearer ${data.accessToken}`;
        return api(originalRequest);
      } catch (refreshError) {
        // Refresh failed — clear auth state and redirect to login
        localStorage.removeItem('accessToken');
        window.location.href = '/login';
        return Promise.reject(refreshError);
      }
    }

    return Promise.reject(error);
  }
);

export default api;
