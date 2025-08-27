// frontend/src/app/dashboard/tickets/[id]/page.tsx
"use client";

import { useState, useEffect } from 'react';
import { useRouter } from 'next/navigation';
import apiClient from '../../../api/client';
import Link from 'next/link';
import AuthGuard from '../../../components/AuthGuard';

interface User {
  username: string;
}

interface Comment {
  id: number;
  content: string;
  createdAt: string;
  user: User;
}

interface Attachment {
  id: number;
  filename: string;
  fileType: string;
  filePath: string;
  uploadedAt: string;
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
  comments: Comment[];
  attachments: Attachment[];
  rating: Rating | null;
}

interface Rating {
  id: number;
  score: number;
  feedback: string;
  createdAt: string;
  user: User;
}

export default function TicketDetailPage({ params }: { params: { id: string } }) {
  const { id } = params;
  const [ticket, setTicket] = useState<Ticket | null>(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [success, setSuccess] = useState(''); // Added success state
  const [newComment, setNewComment] = useState('');
  const [selectedFile, setSelectedFile] = useState<File | null>(null);
  const [newRatingScore, setNewRatingScore] = useState(0);
  const [newRatingFeedback, setNewRatingFeedback] = useState('');
  const router = useRouter();

  const fetchTicket = async () => {
    try {
      const response = await apiClient.get(`/tickets/${id}`);
      const fetchedTicket = response.data as Ticket; // Explicitly cast to Ticket
      setTicket(fetchedTicket);
      if (fetchedTicket.rating) { // Use fetchedTicket
        setNewRatingScore(fetchedTicket.rating.score);
        setNewRatingFeedback(fetchedTicket.rating.feedback);
      }
    } catch (err: any) {
      setError(err.response?.data?.message || 'Failed to fetch ticket details.');
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    if (id) {
      fetchTicket();
    }
  }, [id]);

  const handleAddComment = async (e: React.FormEvent) => {
    e.preventDefault();
    if (!newComment.trim()) return;

    try {
      await apiClient.post(`/tickets/${id}/comments`, { content: newComment });
      setNewComment('');
      fetchTicket(); // Re-fetch ticket to update comments
    } catch (err: any) {
      setError(err.response?.data?.message || 'Failed to add comment.');
    }
  };

  const handleFileChange = (e: React.ChangeEvent<HTMLInputElement>) => {
    if (e.target.files && e.target.files[0]) {
      setSelectedFile(e.target.files[0]);
    } else {
      setSelectedFile(null);
    }
  };

  const handleUploadAttachment = async (e: React.FormEvent) => {
    e.preventDefault();
    if (!selectedFile) return;

    const formData = new FormData();
    formData.append('file', selectedFile);

    try {
      await apiClient.post(`/tickets/${id}/attachments`, formData, {
        headers: {
          'Content-Type': 'multipart/form-data',
        },
      });
      setSelectedFile(null);
      fetchTicket(); // Re-fetch ticket to update attachments
    } catch (err: any) {
      setError(err.response?.data?.message || 'Failed to upload attachment.');
    }
  };

  const handleDownloadAttachment = async (attachmentId: number, filename: string) => {
    try {
      const response = await apiClient.get(`/tickets/${id}/attachments/${attachmentId}`, {
        responseType: 'blob', // Important for downloading files
      });
      const url = window.URL.createObjectURL(new Blob([response.data as BlobPart]));
      const link = document.createElement('a');
      link.href = url;
      link.setAttribute('download', filename);
      document.body.appendChild(link);
      link.click();
      link.remove();
    } catch (err: any) {
      setError(err.response?.data?.message || 'Failed to download attachment.');
    }
  };

  const handleRateTicket = async (e: React.FormEvent) => {
    e.preventDefault();
    if (newRatingScore === 0) {
      setError('Please select a star rating.');
      return;
    }
    try {
      await apiClient.post(`/tickets/${id}/ratings`, { score: newRatingScore, feedback: newRatingFeedback });
      setSuccess('Rating submitted successfully!');
      setError('');
      fetchTicket();
    } catch (err: any) {
      setError(err.response?.data?.message || 'Failed to submit rating.');
    }
  };

  if (loading) {
    return (
      <div className="flex items-center justify-center min-h-screen bg-gradient-to-r from-blue-500 to-purple-600 text-white text-xl">
        Loading ticket details...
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

  if (!ticket) {
    return (
      <div className="flex items-center justify-center min-h-screen bg-gradient-to-r from-blue-500 to-purple-600 text-white text-xl">
        Ticket not found.
      </div>
    );
  }

  return (
    <AuthGuard allowedRoles={['USER', 'ADMIN', 'SUPPORT_AGENT']}>
      <div className="container mx-auto p-8">
        <div className="bg-white p-8 rounded-lg shadow-xl">
          <h1 className="text-4xl font-extrabold mb-8 text-center text-gray-800">Ticket #{ticket.id} - {ticket.subject}</h1>

          <div className="mb-8 p-6 bg-gray-50 rounded-lg border border-gray-200">
            <h2 className="text-2xl font-bold mb-4 text-gray-700">Details</h2>
            <p className="mb-2"><strong className="font-semibold text-gray-800">Description:</strong> {ticket.description}</p>
            <p className="mb-2"><strong className="font-semibold text-gray-800">Priority:</strong> <span className={`px-3 py-1 rounded-full text-sm font-medium ${
              ticket.priority === 'LOW' ? 'bg-green-100 text-green-800' :
              ticket.priority === 'MEDIUM' ? 'bg-yellow-100 text-yellow-800' :
              ticket.priority === 'HIGH' ? 'bg-orange-100 text-orange-800' :
              'bg-red-100 text-red-800'
            }`}>{ticket.priority}</span></p>
            <p className="mb-2"><strong className="font-semibold text-gray-800">Status:</strong> <span className={`px-3 py-1 rounded-full text-sm font-medium ${
              ticket.status === 'OPEN' ? 'bg-blue-100 text-blue-800' :
              ticket.status === 'IN_PROGRESS' ? 'bg-indigo-100 text-indigo-800' :
              ticket.status === 'RESOLVED' ? 'bg-purple-100 text-purple-800' :
              'bg-gray-100 text-gray-800'
            }`}>{ticket.status}</span></p>
            <p className="mb-2"><strong className="font-semibold text-gray-800">Owner:</strong> {ticket.owner?.username || 'N/A'}</p>
            <p className="mb-2"><strong className="font-semibold text-gray-800">Assignee:</strong> {ticket.assignee?.username || 'N/A'}</p>
            <p className="mb-2"><strong className="font-semibold text-gray-800">Created At:</strong> {new Date(ticket.createdAt).toLocaleString()}</p>
            <p><strong className="font-semibold text-gray-800">Last Updated:</strong> {new Date(ticket.updatedAt).toLocaleString()}</p>
          </div>

          <div className="mb-8 p-6 bg-gray-50 rounded-lg border border-gray-200">
            <h2 className="text-2xl font-bold mb-4 text-gray-700">Attachments</h2>
            {ticket.attachments && ticket.attachments.length === 0 ? (
              <p className="text-gray-600">No attachments yet.</p>
            ) : (
              <ul className="list-disc list-inside space-y-2">
                {ticket.attachments && ticket.attachments.map((attachment) => (
                  <li key={attachment.id} className="text-blue-600 hover:text-blue-800 hover:underline cursor-pointer transition duration-200" onClick={() => handleDownloadAttachment(attachment.id, attachment.filename)}>
                    {attachment.filename}
                  </li>
                ))}
              </ul>
            )}
            <form onSubmit={handleUploadAttachment} className="mt-6 flex flex-col sm:flex-row items-center space-y-4 sm:space-y-0 sm:space-x-4">
              <input type="file" onChange={handleFileChange} className="block w-full text-sm text-gray-500 file:mr-4 file:py-2 file:px-4 file:rounded-full file:border-0 file:text-sm file:font-semibold file:bg-blue-50 file:text-blue-700 hover:file:bg-blue-100 cursor-pointer" />
              <button type="submit" className="w-full sm:w-auto bg-green-600 hover:bg-green-700 text-white font-bold py-2 px-4 rounded-lg shadow-md transition duration-200">
                Upload Attachment
              </button>
            </form>
          </div>

          <div className="mb-8 p-6 bg-gray-50 rounded-lg border border-gray-200">
            <h2 className="text-2xl font-bold mb-4 text-gray-700">Comments</h2>
            {ticket.comments.length === 0 ? (
              <p className="text-gray-600">No comments yet.</p>
            ) : (
              <div className="space-y-4">
                {ticket.comments.map((comment) => (
                  <div key={comment.id} className="bg-white p-4 rounded-md shadow-sm border border-gray-200">
                    <p className="text-sm text-gray-500 mb-1">
                      <strong className="text-gray-700">{comment.user?.username || 'N/A'}</strong> on {new Date(comment.createdAt).toLocaleString()}
                    </p>
                    <p className="text-gray-800">{comment.content}</p>
                  </div>
                ))}
              </div>
            )}
          </div>

          <div className="mb-8 p-6 bg-gray-50 rounded-lg border border-gray-200">
            <h2 className="text-2xl font-bold mb-4 text-gray-700">Rate Resolution</h2>
            {ticket.rating ? (
              <div>
                <p className="mb-2"><strong className="font-semibold text-gray-800">Your Rating:</strong> {ticket.rating.score} stars</p>
                <p><strong className="font-semibold text-gray-800">Feedback:</strong> {ticket.rating.feedback}</p>
              </div>
            ) : (
              <form onSubmit={handleRateTicket}>
                <div className="flex items-center mb-4">
                  {[1, 2, 3, 4, 5].map((star) => (
                    <span
                      key={star}
                      className={`cursor-pointer text-3xl ${star <= newRatingScore ? 'text-yellow-400' : 'text-gray-300'} hover:text-yellow-500 transition duration-200`}
                      onClick={() => setNewRatingScore(star)}
                    >
                      ★
                    </span>
                  ))}
                </div>
                <textarea
                  className="w-full px-4 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-blue-500 focus:border-transparent transition duration-200 mb-4"
                  rows={3}
                  placeholder="Provide feedback (optional)..."
                  value={newRatingFeedback}
                  onChange={(e) => setNewRatingFeedback(e.target.value)}
                ></textarea>
                <button
                  type="submit"
                  className="bg-blue-600 hover:bg-blue-700 text-white font-bold py-2 px-4 rounded-lg shadow-md transition duration-200"
                >
                  Submit Rating
                </button>
              </form>
            )}
          </div>

          <div className="mb-8 p-6 bg-gray-50 rounded-lg border border-gray-200">
            <h2 className="text-2xl font-bold mb-4 text-gray-700">Add a Comment</h2>
            <form onSubmit={handleAddComment}>
              <textarea
                className="w-full px-4 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-blue-500 focus:border-transparent transition duration-200 mb-4"
                rows={3}
                placeholder="Type your comment here..."
                value={newComment}
                onChange={(e) => setNewComment(e.target.value)}
                required
              ></textarea>
              <button
                type="submit"
                className="bg-blue-600 hover:bg-blue-700 text-white font-bold py-2 px-4 rounded-lg shadow-md transition duration-200"
              >
                Add Comment
              </button>
            </form>
          </div>

          <div className="flex justify-end">
            <Link href="/dashboard" className="text-blue-600 hover:text-blue-800 font-medium transition duration-200">
              Back to Dashboard
            </Link>
          </div>
        </div>
      </div>
    </AuthGuard>
  );
}