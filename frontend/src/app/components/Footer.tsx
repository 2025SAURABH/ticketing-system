// frontend/src/app/components/Footer.tsx
import React from 'react';

export default function Footer() {
  return (
    <footer className="bg-gray-800 text-white p-4 mt-8">
      <div className="container mx-auto text-center">
        <p>&copy; {new Date().getFullYear()} Ticketing System. All rights reserved.</p>
        <p className="text-sm mt-2">
          Built with Next.js, Spring Boot, and PostgreSQL.
        </p>
      </div>
    </footer>
  );
}