import axios from 'axios';

const api = axios.create({
  baseURL: import.meta.env.VITE_API_URL || '/api',
});

export const jobsApi = {
  list: (params) => api.get('/jobs', { params }),
  get: (id) => api.get(`/jobs/${id}`),
  scrape: () => api.post('/jobs/scrape'),
};

export const matchApi = {
  top: (limit = 20) => api.get('/match/top', { params: { limit } }),
  scoreBatch: () => api.post('/match/batch'),
  rescoreAll: () => api.post('/match/rescore'),
};

export const resumeApi = {
  generate: (jobId) => api.post('/resumes/generate', { jobId }),
  list: () => api.get('/resumes'),
  downloadPdf: (id) => api.get(`/resumes/${id}/pdf`, { responseType: 'blob' }),
};

export const applicationsApi = {
  list: () => api.get('/applications'),
  create: (data) => api.post('/applications', data),
  update: (id, data) => api.put(`/applications/${id}`, data),
};

export const dashboardApi = {
  stats: () => api.get('/dashboard/stats'),
};

export const userApi = {
  getProfile: () => api.get('/user/profile'),
  updateProfile: (data) => api.put('/user/profile', data),
};

export default api;
