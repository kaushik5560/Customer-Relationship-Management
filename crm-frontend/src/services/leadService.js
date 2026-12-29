import api from './api';

export const leadService = {
  list: async (params = {}) => {
    const { data } = await api.get('/leads', { params });
    return data;
  },
  getById: async (id) => {
    const { data } = await api.get(`/leads/${id}`);
    return data;
  },
  create: async (payload) => {
    const { data } = await api.post('/leads', payload);
    return data;
  },
  update: async (id, payload) => {
    const { data } = await api.put(`/leads/${id}`, payload);
    return data;
  },
  remove: async (id) => {
    await api.delete(`/leads/${id}`);
  },
};
