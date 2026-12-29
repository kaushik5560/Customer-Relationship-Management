import api from './api';

export const userService = {
  getAll: async (role) => {
    const params = role ? { role } : {};
    const { data } = await api.get('/users', { params });
    return data;
  },
};
