// frontend/src/app/utils/auth.ts
import { jwtDecode } from 'jwt-decode';
import { logout as apiLogout } from '../api/auth'; // Renamed to avoid conflict
import { redirect } from 'next/navigation';

export const logout = () => {
  apiLogout();
  redirect('/login');
};

interface DecodedToken {
  sub: string; // username
  role: string; // Role of the user
  exp: number;
  iat: number;
}

export const getUserRole = (): string | null => {
  const token = localStorage.getItem('jwtToken');
  if (token) {
    try {
      const decoded: DecodedToken = jwtDecode(token);
      // The role claim from the backend is directly the role string (e.g., "ADMIN", "USER")
      return decoded.role;
    } catch (error) {
      console.error('Error decoding JWT token:', error);
      return null;
    }
  }
  return null;
};

export const getUsername = (): string | null => {
  const token = localStorage.getItem('jwtToken');
  if (token) {
    try {
      const decoded: DecodedToken = jwtDecode(token);
      return decoded.sub;
    } catch (error) {
      console.error('Error decoding JWT token:', error);
      return null;
    }
  }
  return null;
};

export const isAuthenticated = (): boolean => {
  const token = localStorage.getItem('jwtToken');
  if (token) {
    try {
      const decoded: DecodedToken = jwtDecode(token);
      const currentTime = Date.now() / 1000;
      return decoded.exp > currentTime;
    } catch (error) {
      return false;
    }
  }
  return false;
};