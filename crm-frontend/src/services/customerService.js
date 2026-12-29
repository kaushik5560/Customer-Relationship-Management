import api from './api';

export const customerService = {
  list: async (params = {}) => {
    const { data } = await api.get('/customers', { params });
    return data;
  },
  getById: async (id) => {
    const { data } = await api.get(`/customers/${id}`);
    return data;
  },
  create: async (payload) => {
    const { data } = await api.post('/customers', payload);
    return data;
  },
  update: async (id, payload) => {
    const { data } = await api.put(`/customers/${id}`, payload);
    return data;
  },
  remove: async (id) => {
    await api.delete(`/customers/${id}`);
  },
};
