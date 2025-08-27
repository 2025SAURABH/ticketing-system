// frontend/src/app/components/AuthGuard.tsx
"use client";

import { useEffect, useState } from 'react';
import { useRouter, usePathname } from 'next/navigation';
import { isAuthenticated, getUserRole } from '../utils/auth';

interface AuthGuardProps {
  children: React.ReactNode;
  allowedRoles?: string[];
}

export default function AuthGuard({ children, allowedRoles }: AuthGuardProps) {
  const router = useRouter();
  const pathname = usePathname();
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    const checkAuth = () => {
      const authenticated = isAuthenticated();
      const userRole = getUserRole();

      // Public routes that don't require authentication
      const publicRoutes = ['/login', '/register', '/'];

      if (!authenticated && !publicRoutes.includes(pathname)) {
        router.push('/login');
        return;
      }

      if (authenticated && (pathname === '/login' || pathname === '/register')) {
        router.push('/dashboard');
        return;
      }

      if (authenticated && allowedRoles && allowedRoles.length > 0) {
        if (!userRole || !allowedRoles.includes(userRole)) {
          // Redirect to a forbidden page or dashboard if role is not allowed
          router.push('/dashboard'); // Or a specific /forbidden page
          return;
        }
      }
      setLoading(false);
    };

    checkAuth();
  }, [pathname, router, allowedRoles]);

  if (loading) {
    return <div>Loading authentication...</div>; // Or a spinner
  }

  return <>{children}</>;
}