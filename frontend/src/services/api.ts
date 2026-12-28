import axios from 'axios';

const api = axios.create({
  baseURL: import.meta.env.VITE_API_URL || 'http://localhost:8080/api',
});

api.interceptors.request.use(config => {
  const token = localStorage.getItem('campus_token');
  if (token) config.headers.Authorization = `Bearer ${token}`;
  return config;
});

api.interceptors.response.use(
  response => response,
  error => {
    if (error.response?.status === 401 && localStorage.getItem('campus_token')) {
      localStorage.removeItem('campus_token');
      localStorage.removeItem('campus_role');
      localStorage.removeItem('campus_email');
      window.dispatchEvent(new Event('campus:unauthorized'));
    }
    return Promise.reject(error);
  },
);

export const auth = {
  login: (data: any) => api.post('/auth/login', data),
  register: (data: any) => api.post('/auth/register', data),
};

export const students = {
  profile: () => api.get('/students/profile'),
  update: (data: any) => api.put('/students/profile', data),
  all: () => api.get('/students'),
};

export const complaints = {
  mine: () => api.get('/complaints/my'),
  all: () => api.get('/complaints'),
  create: (data: any) => api.post('/complaints', data),
  status: (id: number, status: string) => api.put(`/complaints/${id}/status`, { status }),
};

export const events = {
  list: () => api.get('/events'),
  create: (data: any) => api.post('/admin/events', data),
  update: (id: number, data: any) => api.put(`/admin/events/${id}`, data),
  remove: (id: number) => api.delete(`/admin/events/${id}`),
  register: (id: number, data: { phone: string }) => api.post(`/events/${id}/registrations`, data),
  registrations: (id: number) => api.get(`/events/${id}/registrations`),
  myRegistrations: () => api.get('/events/my-registrations'),
};

export const notices = {
  list: () => api.get('/notices'),
  create: (data: any) => api.post('/admin/notices', data),
  update: (id: number, data: any) => api.put(`/admin/notices/${id}`, data),
  remove: (id: number) => api.delete(`/admin/notices/${id}`),
};

export const notifications = {
  list: () => api.get('/notifications'),
  unreadCount: () => api.get('/notifications/unread-count'),
  markRead: (id: number) => api.put(`/notifications/${id}/read`),
  markAllRead: () => api.put('/notifications/read-all'),
};

export const analytics = {
  summary: () => api.get('/admin/analytics'),
};

export const serviceRequests = {
  mine: () => api.get('/service-requests/my'),
  create: (data: { serviceType: string; details: string }) => api.post('/service-requests', data),
  all: () => api.get('/admin/service-requests'),
  updateStatus: (id: number, data: { status: string; adminRemarks: string }) =>
    api.put(`/admin/service-requests/${id}/status`, data),
};

export default api;
