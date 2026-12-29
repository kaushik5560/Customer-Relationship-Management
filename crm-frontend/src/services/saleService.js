import api from './api';

export const saleService = {
  list: async (params = {}) => {
    const { data } = await api.get('/sales', { params });
    return data;
  },
  getById: async (id) => {
    const { data } = await api.get(`/sales/${id}`);
    return data;
  },
  create: async (payload) => {
    const { data } = await api.post('/sales', payload);
    return data;
  },
  update: async (id, payload) => {
    const { data } = await api.put(`/sales/${id}`, payload);
    return data;
  },
};
