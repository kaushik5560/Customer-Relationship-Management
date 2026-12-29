import api from './api';

export const taskService = {
  list: async (params = {}) => {
    const { data } = await api.get('/tasks', { params });
    return data;
  },
  getById: async (id) => {
    const { data } = await api.get(`/tasks/${id}`);
    return data;
  },
  create: async (payload) => {
    const { data } = await api.post('/tasks', payload);
    return data;
  },
  update: async (id, payload) => {
    const { data } = await api.put(`/tasks/${id}`, payload);
    return data;
  },
  remove: async (id) => {
    await api.delete(`/tasks/${id}`);
  },
};
