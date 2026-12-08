import axios from 'axios';

export const API_BASE_URL = import.meta.env.VITE_API_BASE_URL || 'http://localhost:8080';

const apiClient = axios.create({
  baseURL: API_BASE_URL,
  withCredentials: true
});

export function extractErrorMessage(err, fallback = 'An unexpected error occurred.') {
  if (err?.response?.data) {
    const data = err.response.data;
    if (typeof data.message === 'string' && data.message.trim().length > 0) {
      return `HTTP ${data.status || err.response.status}: ${data.message}`;
    }
  }
  if (err?.message) {
    return err.message;
  }
  return fallback;
}

export const authApi = {
  getGoogleLoginUrl: () => `${API_BASE_URL}/oauth2/authorization/google`,
  getCurrentUser: () => apiClient.get('/api/auth/me').then((res) => res.data),
  logout: () => apiClient.post('/api/auth/logout').then((res) => res.data)
};

export const studentApi = {
  getProfile: () => apiClient.get('/api/student/profile').then((res) => res.data),
  getEligiblePlacements: () =>
    apiClient.get('/api/student/placements/eligible').then((res) => res.data),
  getMyApplications: () => apiClient.get('/api/student/applications').then((res) => res.data),
  applyToOffer: (placementId, cvFile, about) => {
    const formData = new FormData();
    if (cvFile) {
      formData.append('cv', cvFile);
    }
    if (about && about.trim().length > 0) {
      formData.append('about', about.trim());
    }
    return apiClient
      .post(`/api/student/placements/${placementId}/apply`, formData)
      .then((res) => res.data);
  },
  getCvDownloadUrl: (downloadPath) => `${API_BASE_URL}${downloadPath}`
};

export const adminApi = {
  getAllPlacements: () => apiClient.get('/api/admin/placements').then((res) => res.data),
  getAllApplications: () => apiClient.get('/api/admin/applications').then((res) => res.data),
  getCvDownloadUrl: (downloadPath) => `${API_BASE_URL}${downloadPath}`
};
