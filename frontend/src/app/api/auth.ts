// frontend/src/app/api/auth.ts
import apiClient from './client';

export const login = async (username: string, password: string): Promise<{ token: string }> => {
  try {
    const response = await apiClient.post<{ token: string }>('/auth/login', { username, password });
    localStorage.setItem('jwtToken', response.data.token);
    return response.data;
  } catch (error) {
    throw error;
  }
};

export const register = async (username: string, password: string, role: string): Promise<any> => {
  try {
    const response = await apiClient.post<any>('/auth/register', { username, password, role });
    return response.data;
  } catch (error) {
    throw error;
  }
};

export const logout = () => {
  localStorage.removeItem('jwtToken');
};