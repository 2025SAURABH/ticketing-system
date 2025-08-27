// frontend/src/app/admin/tickets/page.tsx
"use client";

import { useState, useEffect } from 'react';
import { useRouter } from 'next/navigation';
import apiClient from '../../api/client';
import { logout } from '../../api/auth';
import Link from 'next/link';
import AuthGuard from '../../components/AuthGuard';

interface User {
  id: number;
  username: string;
  role: string;
}

interface Ticket {
  id: number;
  subject: string;
  description: string;
  priority: string;
  status: string;
  createdAt: string;
  updatedAt: string;
  owner: User;
  assignee: User | null;
}

export default function AdminTicketsPage() {
  const [tickets, setTickets] = useState<Ticket[]>([]);
  const [users, setUsers] = useState<User[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const router = useRouter();

  useEffect(() => {
    fetchTicketsAndUsers();
  }, []);

  const fetchTicketsAndUsers = async () => {
    try {
      const [ticketsResponse, usersResponse] = await Promise.all([
        apiClient.get('/tickets/all'),
        apiClient.get('/admin/users')
      ]);
      setTickets(ticketsResponse.data as Ticket[]);
      setUsers(usersResponse.data as User[]);
    } catch (err: any) {
      setError(err.response?.data?.message || 'Failed to fetch data.');
      if (err.response?.status === 403) {
        alert('Access Denied. You do not have administrative or support agent privileges.');
        logout();
        router.push('/login');
      }
    } finally {
      setLoading(false);
    }
  };

  const handleUpdateTicketStatus = async (ticketId: number, newStatus: string) => {
    try {
      await apiClient.put(`/tickets/${ticketId}/status`, newStatus, {
        headers: {
          'Content-Type': 'text/plain'
        }
      });
      fetchTicketsAndUsers(); // Refresh data
    } catch (err: any) {
      setError(err.response?.data?.message || 'Failed to update ticket status.');
    }
  };

  const handleAssignTicket = async (ticketId: number, assigneeId: number) => {
    try {
      await apiClient.put(`/tickets/${ticketId}/assign`, assigneeId, {
        headers: {
          'Content-Type': 'application/json'
        }
      });
      fetchTicketsAndUsers(); // Refresh data
    } catch (err: any) {
      setError(err.response?.data?.message || 'Failed to assign ticket.');
    }
  };

  if (loading) {
    return (
      <div className="flex items-center justify-center min-h-screen bg-gradient-to-r from-blue-500 to-purple-600 text-white text-xl">
        Loading data...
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
    <AuthGuard allowedRoles={['ADMIN', 'SUPPORT_AGENT']}>
      <div className="container mx-auto p-8">
        <div className="bg-white p-8 rounded-lg shadow-xl">
          <h1 className="text-4xl font-extrabold mb-8 text-center text-gray-800">Admin Panel - Ticket Management</h1>
  
          <h2 className="text-2xl font-bold mb-4 text-gray-700">All Tickets</h2>
          {tickets.length === 0 ? (
            <p className="text-center text-gray-600 text-lg">No tickets found.</p>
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
                    <th className="py-3 px-6 text-left text-xs font-medium text-gray-600 uppercase tracking-wider">Actions</th>
                  </tr>
                </thead>
                <tbody className="divide-y divide-gray-200">
                  {tickets.map((ticket) => (
                    <tr key={ticket.id} className="hover:bg-gray-50 transition duration-150 ease-in-out">
                      <td className="py-3 px-6 whitespace-nowrap text-sm text-gray-800">{ticket.id}</td>
                      <td className="py-3 px-6 whitespace-nowrap text-sm text-gray-800">{ticket.subject}</td>
                      <td className="py-3 px-6 whitespace-nowrap text-sm text-gray-800">{ticket.priority}</td>
                      <td className="py-3 px-6 whitespace-nowrap text-sm text-gray-800">
                        <select
                          value={ticket.status}
                          onChange={(e) => handleUpdateTicketStatus(ticket.id, e.target.value)}
                          className="px-3 py-1 border border-gray-300 rounded-md focus:outline-none focus:ring-2 focus:ring-blue-500 focus:border-transparent transition duration-200"
                        >
                          <option value="Open">Open</option>
                          <option value="In Progress">In Progress</option>
                          <option value="Resolved">Resolved</option>
                          <option value="Closed">Closed</option>
                        </select>
                      </td>
                      <td className="py-3 px-6 whitespace-nowrap text-sm text-gray-800">{ticket.owner?.username || 'N/A'}</td>
                      <td className="py-3 px-6 whitespace-nowrap text-sm text-gray-800">
                        <select
                          value={ticket.assignee?.id || ''}
                          onChange={(e) => handleAssignTicket(ticket.id, parseInt(e.target.value))}
                          className="px-3 py-1 border border-gray-300 rounded-md focus:outline-none focus:ring-2 focus:ring-blue-500 focus:border-transparent transition duration-200"
                        >
                          <option value="">Unassigned</option>
                          {users.filter(u => u.role === 'SUPPORT_AGENT' || u.role === 'ADMIN').map(user => (
                            <option key={user.id} value={user.id}>{user.username}</option>
                          ))}
                        </select>
                      </td>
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