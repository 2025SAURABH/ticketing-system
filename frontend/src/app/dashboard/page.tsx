// frontend/src/app/dashboard/page.tsx
"use client";

import { useState, useEffect } from 'react';
import { useRouter } from 'next/navigation';
import apiClient from '../api/client';
import Link from 'next/link';

interface Ticket {
  id: number;
  subject: string;
  description: string;
  priority: string;
  status: string;
  createdAt: string;
  updatedAt: string;
  owner: {
    username: string;
  };
  assignee: {
    username: string;
  };
}

import AuthGuard from '../components/AuthGuard';

export default function DashboardPage() {
  const [tickets, setTickets] = useState<Ticket[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const router = useRouter();

  useEffect(() => {
    const fetchTickets = async () => {
      try {
        const response = await apiClient.get('/tickets');
        setTickets(response.data as Ticket[]);
      } catch (err: any) {
        setError(err.response?.data?.message || 'Failed to fetch tickets.');
      } finally {
        setLoading(false);
      }
    };

    fetchTickets();
  }, []);

  if (loading) {
    return (
      <div className="flex items-center justify-center min-h-screen bg-gradient-to-r from-blue-500 to-purple-600 text-white text-xl">
        Loading tickets...
      </div>
    );
  }

  if (error) {
    return (
      <div className="flex items-center justify-center min-h-screen bg-gradient-to-r from-blue-500 to-purple-600 text-red-300 text-xl">
        {error}
      </div>
    );
  }

  return (
    <AuthGuard allowedRoles={['USER', 'ADMIN', 'SUPPORT_AGENT']}>
      <div className="container mx-auto p-8">
        <div className="bg-white p-8 rounded-lg shadow-xl">
          <h1 className="text-4xl font-extrabold mb-8 text-center text-gray-800">My Tickets</h1>
          <div className="flex justify-end mb-6">
            <Link href="/dashboard/create-ticket" className="bg-blue-600 hover:bg-blue-700 text-white font-bold py-2 px-4 rounded-lg shadow-md transition duration-200">
              Create New Ticket
            </Link>
          </div>
          {tickets.length === 0 ? (
            <p className="text-center text-gray-600 text-lg">No tickets found. Create one to get started!</p>
          ) : (
            <div className="overflow-x-auto">
              <table className="min-w-full bg-white border border-gray-200 rounded-lg shadow-sm">
                <thead>
                  <tr className="bg-gray-100 border-b border-gray-200">
                    <th className="py-3 px-6 text-left text-xs font-medium text-gray-600 uppercase tracking-wider">ID</th>
                    <th className="py-3 px-6 text-left text-xs font-medium text-gray-600 uppercase tracking-wider">Subject</th>
                    <th className="py-3 px-6 text-left text-xs font-medium text-gray-600 uppercase tracking-wider">Priority</th>
                    <th className="py-3 px-6 text-left text-xs font-medium text-gray-600 uppercase tracking-wider">Status</th>
                    <th className="py-3 px-6 text-left text-xs font-medium text-gray-600 uppercase tracking-wider">Owner</th>
                    <th className="py-3 px-6 text-left text-xs font-medium text-gray-600 uppercase tracking-wider">Assignee</th>
                    <th className="py-3 px-6 text-left text-xs font-medium text-gray-600 uppercase tracking-wider">Created At</th>
                    <th className="py-3 px-6 text-left text-xs font-medium text-gray-600 uppercase tracking-wider">Actions</th>
                  </tr>
                </thead>
                <tbody className="divide-y divide-gray-200">
                  {tickets.map((ticket) => (
                    <tr key={ticket.id} className="hover:bg-gray-50 transition duration-150 ease-in-out">
                      <td className="py-3 px-6 whitespace-nowrap text-sm text-gray-800">{ticket.id}</td>
                      <td className="py-3 px-6 whitespace-nowrap text-sm text-gray-800">{ticket.subject}</td>
                      <td className="py-3 px-6 whitespace-nowrap text-sm text-gray-800">{ticket.priority}</td>
                      <td className="py-3 px-6 whitespace-nowrap text-sm text-gray-800">{ticket.status}</td>
                      <td className="py-3 px-6 whitespace-nowrap text-sm text-gray-800">{ticket.owner?.username || 'N/A'}</td>
                      <td className="py-3 px-6 whitespace-nowrap text-sm text-gray-800">{ticket.assignee?.username || 'N/A'}</td>
                      <td className="py-3 px-6 whitespace-nowrap text-sm text-gray-800">{new Date(ticket.createdAt).toLocaleString()}</td>
                      <td className="py-3 px-6 whitespace-nowrap text-sm">
                        <Link href={`/dashboard/tickets/${ticket.id}`} className="text-blue-600 hover:text-blue-800 font-medium transition duration-200">
                          View
                        </Link>
                      </td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
          )}
        </div>
      </div>
    </AuthGuard>
  );
}