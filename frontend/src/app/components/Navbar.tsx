// frontend/src/app/components/Navbar.tsx
"use client";

import Link from 'next/link';
import { useRouter } from 'next/navigation';
import { isAuthenticated, getUserRole, logout } from '../utils/auth';
import { useState, useEffect } from 'react';

export default function Navbar() {
  const router = useRouter();
  const [loggedIn, setLoggedIn] = useState(false);
  const [userRole, setUserRole] = useState<string | null>(null);

  useEffect(() => {
    setLoggedIn(isAuthenticated());
    setUserRole(getUserRole());
  }, []);

  const handleLogout = () => {
    logout();
    setLoggedIn(false);
    setUserRole(null);
  };

  return (
    <nav className="bg-gradient-to-r from-blue-600 to-purple-700 p-4 shadow-lg">
      <div className="container mx-auto flex justify-between items-center">
        <Link href="/" className="text-2xl font-extrabold text-white hover:text-gray-100 transition duration-300">
          Ticketing System
        </Link>
        <div className="flex items-center space-x-6">
          {loggedIn ? (
            <>
              <Link href="/dashboard" className="text-white hover:text-blue-200 transition duration-300 font-medium">
                Dashboard
              </Link>
              {userRole === 'ADMIN' && (
                <>
                  <Link href="/admin/users" className="text-white hover:text-blue-200 transition duration-300 font-medium">
                    Users
                  </Link>
                  <Link href="/admin/tickets" className="text-white hover:text-blue-200 transition duration-300 font-medium">
                    All Tickets
                  </Link>
                </>
              )}
              <button onClick={handleLogout} className="bg-white text-blue-600 px-4 py-2 rounded-full shadow-md hover:bg-blue-100 transition duration-300 font-semibold">
                Logout
              </button>
            </>
          ) : (
            <>
              <Link href="/login" className="text-white hover:text-blue-200 transition duration-300 font-medium">
                Login
              </Link>
              <Link href="/register" className="bg-white text-blue-600 px-4 py-2 rounded-full shadow-md hover:bg-blue-100 transition duration-300 font-semibold">
                Register
              </Link>
            </>
          )}
        </div>
      </div>
    </nav>
  );
}