// frontend/src/app/dashboard/create-ticket/page.tsx
"use client";

import { useState } from 'react';
import { useRouter } from 'next/navigation';
import apiClient from '../../api/client';
import AuthGuard from '../../components/AuthGuard';

export default function CreateTicketPage() {
  const [subject, setSubject] = useState('');
  const [description, setDescription] = useState('');
  const [priority, setPriority] = useState('LOW'); // Default priority
  const [error, setError] = useState('');
  const [success, setSuccess] = useState('');
  const router = useRouter();

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    try {
      await apiClient.post('/tickets', { subject, description, priority });
      setSuccess('Ticket created successfully!');
      setError('');
      router.push('/dashboard'); // Redirect to dashboard after creating ticket
    } catch (err: any) {
      setError(err.response?.data?.message || 'Failed to create ticket. Please try again.');
      setSuccess('');
    }
  };

  return (
    <AuthGuard allowedRoles={['USER', 'ADMIN', 'SUPPORT_AGENT']}>
      <div className="flex items-center justify-center p-4">
        <div className="bg-white p-8 rounded-lg shadow-xl w-full max-w-md">
          <h1 className="text-4xl font-extrabold mb-8 text-center text-gray-800">Create New Ticket</h1>
          <form onSubmit={handleSubmit} className="space-y-6">
            <div>
              <label className="block text-gray-700 text-sm font-semibold mb-2" htmlFor="subject">
                Subject
              </label>
              <input
                type="text"
                id="subject"
                className="w-full px-4 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-blue-500 focus:border-transparent transition duration-200"
                value={subject}
                onChange={(e) => setSubject(e.target.value)}
                required
              />
            </div>
            <div>
              <label className="block text-gray-700 text-sm font-semibold mb-2" htmlFor="description">
                Description
              </label>
              <textarea
                id="description"
                className="w-full px-4 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-blue-500 focus:border-transparent transition duration-200"
                value={description}
                onChange={(e) => setDescription(e.target.value)}
                rows={5}
                required
              ></textarea>
            </div>
            <div>
              <label className="block text-gray-700 text-sm font-semibold mb-2" htmlFor="priority">
                Priority
              </label>
              <select
                id="priority"
                className="w-full px-4 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-blue-500 focus:border-transparent transition duration-200"
                value={priority}
                onChange={(e) => setPriority(e.target.value)}
              >
                <option value="LOW">Low</option>
                <option value="MEDIUM">Medium</option>
                <option value="HIGH">High</option>
                <option value="URGENT">Urgent</option>
              </select>
            </div>
            {error && <p className="text-red-600 text-sm text-center mb-4">{error}</p>}
            {success && <p className="text-green-600 text-sm text-center mb-4">{success}</p>}
            <div className="flex flex-col sm:flex-row items-center justify-between space-y-4 sm:space-y-0 sm:space-x-4">
              <button
                type="submit"
                className="w-full sm:w-auto bg-blue-600 hover:bg-blue-700 text-white font-bold py-2 px-4 rounded-lg shadow-md transition duration-200"
              >
                Create Ticket
              </button>
              <button
                type="button"
                onClick={() => router.push('/dashboard')}
                className="w-full sm:w-auto bg-gray-300 hover:bg-gray-400 text-gray-800 font-bold py-2 px-4 rounded-lg shadow-md transition duration-200"
              >
                Cancel
              </button>
            </div>
          </form>
        </div>
      </div>
    </AuthGuard>
  );
}