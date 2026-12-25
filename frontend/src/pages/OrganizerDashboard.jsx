import React, { useState, useEffect } from 'react';
import { Link } from 'react-router-dom';
import api from '../api/axios';
import { Toast } from '../components/Toast';
import { Modal } from '../components/Modal';
import { LayoutDashboard, PlusCircle, Calendar, Users, Edit3, XCircle, BarChart3, AlertCircle, Sparkles, CheckCircle2 } from 'lucide-react';

export const OrganizerDashboard = () => {
  const [stats, setStats] = useState(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [toast, setToast] = useState({ type: '', message: '' });

  // Cancel Modal state
  const [cancelModal, setCancelModal] = useState({ open: false, eventId: null, eventName: '' });
  const [actionLoading, setActionLoading] = useState(false);

  const fetchDashboard = async () => {
    setLoading(true);
    setError('');
    try {
      const response = await api.get('/organizer/dashboard');
      setStats(response.data);
    } catch (err) {
      setError('Failed to fetch organizer dashboard statistics.');
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    fetchDashboard();
  }, []);

  const openCancelModal = (eventId, eventName) => {
    setCancelModal({ open: true, eventId, eventName });
  };

  const handleConfirmCancelEvent = async () => {
    if (!cancelModal.eventId) return;

    setActionLoading(true);
    try {
      await api.patch(`/events/${cancelModal.eventId}/cancel`);
      setToast({ type: 'success', message: 'Event has been cancelled successfully.' });
      setCancelModal({ open: false, eventId: null, eventName: '' });
      fetchDashboard();
    } catch (err) {
      const msg = err.response?.data?.message || 'Failed to cancel event.';
      setToast({ type: 'error', message: msg });
    } finally {
      setActionLoading(false);
    }
  };

  return (
    <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-8 space-y-8">
      <Toast type={toast.type} message={toast.message} onClose={() => setToast({ type: '', message: '' })} />

      <Modal
        isOpen={cancelModal.open}
        title="Cancel Event"
        message={`Are you sure you want to cancel "${cancelModal.eventName}"? All participants will see this event marked as CANCELLED.`}
        confirmText="Yes, Cancel Event"
        confirmVariant="danger"
        loading={actionLoading}
        onConfirm={handleConfirmCancelEvent}
        onClose={() => setCancelModal({ open: false, eventId: null, eventName: '' })}
      />

      {/* Header Banner */}
      <div className="flex flex-col sm:flex-row items-start sm:items-center justify-between gap-4 glass-panel p-6 sm:p-8 rounded-3xl border border-slate-800">
        <div>
          <div className="flex items-center gap-2 text-purple-400 text-xs font-bold font-mono tracking-wider uppercase mb-1">
            <LayoutDashboard className="w-4 h-4" /> Organizer Control Center
          </div>
          <h1 className="text-2xl sm:text-3xl font-black text-white">Organizer Dashboard</h1>
        </div>

        <Link
          to="/organizer/create-event"
          className="px-5 py-3 bg-gradient-to-r from-purple-600 to-indigo-600 hover:from-purple-500 hover:to-indigo-500 text-white font-bold rounded-2xl text-xs transition-all shadow-lg shadow-purple-600/30 flex items-center gap-2 hover:scale-105 active:scale-95"
        >
          <PlusCircle className="w-4 h-4" />
          <span>Create New Event</span>
        </Link>
      </div>

      {loading ? (
        <div className="py-20 text-center space-y-3">
          <div className="w-10 h-10 border-4 border-purple-500 border-t-transparent rounded-full animate-spin mx-auto"></div>
          <p className="text-slate-400 text-sm font-medium">Loading metrics...</p>
        </div>
      ) : error ? (
        <div className="p-6 rounded-2xl bg-rose-950/50 border border-rose-500/30 text-center space-y-2">
          <AlertCircle className="w-8 h-8 text-rose-400 mx-auto" />
          <h3 className="font-bold text-rose-200">Failed to load metrics</h3>
          <p className="text-slate-400 text-sm">{error}</p>
        </div>
      ) : (
        <>
          {/* Summary Stat Cards */}
          <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-4 gap-4">
            <div className="glass-panel p-5 rounded-2xl border border-slate-800 space-y-2">
              <div className="flex items-center justify-between">
                <span className="text-xs font-semibold text-slate-400">Total Events</span>
                <Calendar className="w-5 h-5 text-indigo-400" />
              </div>
              <div className="text-3xl font-black text-white">{stats?.totalEvents || 0}</div>
            </div>

            <div className="glass-panel p-5 rounded-2xl border border-slate-800 space-y-2">
              <div className="flex items-center justify-between">
                <span className="text-xs font-semibold text-slate-400">Upcoming Events</span>
                <Sparkles className="w-5 h-5 text-emerald-400" />
              </div>
              <div className="text-3xl font-black text-white">{stats?.upcomingEvents || 0}</div>
            </div>

            <div className="glass-panel p-5 rounded-2xl border border-slate-800 space-y-2">
              <div className="flex items-center justify-between">
                <span className="text-xs font-semibold text-slate-400">Cancelled Events</span>
                <XCircle className="w-5 h-5 text-rose-400" />
              </div>
              <div className="text-3xl font-black text-white">{stats?.cancelledEvents || 0}</div>
            </div>

            <div className="glass-panel p-5 rounded-2xl border border-slate-800 space-y-2">
              <div className="flex items-center justify-between">
                <span className="text-xs font-semibold text-slate-400">Total Registrations</span>
                <Users className="w-5 h-5 text-purple-400" />
              </div>
              <div className="text-3xl font-black text-white">{stats?.totalRegistrations || 0}</div>
            </div>
          </div>

          {/* Organizer Events Table / Cards */}
          <div className="glass-panel p-6 rounded-3xl border border-slate-800 space-y-6">
            <div className="flex items-center justify-between">
              <h2 className="text-lg font-extrabold text-white">Your Events</h2>
              <span className="text-xs font-semibold text-slate-400 font-mono">
                {stats?.events?.length || 0} Events Total
              </span>
            </div>

            {stats?.events?.length === 0 ? (
              <div className="py-12 text-center space-y-3">
                <Calendar className="w-10 h-10 text-slate-600 mx-auto" />
                <p className="text-slate-400 text-sm">You haven't created any events yet.</p>
                <Link
                  to="/organizer/create-event"
                  className="inline-flex items-center gap-2 px-4 py-2 bg-indigo-600 text-white font-semibold rounded-xl text-xs"
                >
                  Create Your First Event
                </Link>
              </div>
            ) : (
              <div className="overflow-x-auto">
                <table className="w-full text-left text-sm">
                  <thead className="bg-slate-900/80 text-xs uppercase font-mono text-slate-400 border-b border-slate-800">
                    <tr>
                      <th className="py-3.5 px-4 font-bold">Event Details</th>
                      <th className="py-3.5 px-4 font-bold">Category</th>
                      <th className="py-3.5 px-4 font-bold">Date & Time</th>
                      <th className="py-3.5 px-4 font-bold text-center">Registrations / Capacity</th>
                      <th className="py-3.5 px-4 font-bold">Status</th>
                      <th className="py-3.5 px-4 font-bold text-right">Actions</th>
                    </tr>
                  </thead>
                  <tbody className="divide-y divide-slate-800/60">
                    {stats?.events?.map((ev) => {
                      const isCancelled = ev.status === 'CANCELLED';

                      return (
                        <tr key={ev.id} className="hover:bg-slate-900/50 transition-colors">
                          <td className="py-4 px-4 font-bold text-white">
                            <Link to={`/events/${ev.id}`} className="hover:text-purple-300">
                              {ev.name}
                            </Link>
                            <div className="text-xs text-slate-400 font-normal truncate max-w-xs">
                              {ev.location}
                            </div>
                          </td>

                          <td className="py-4 px-4">
                            <span className="px-2.5 py-1 rounded-full bg-indigo-500/10 text-indigo-400 border border-indigo-500/20 text-xs font-semibold">
                              {ev.category}
                            </span>
                          </td>

                          <td className="py-4 px-4 text-xs text-slate-300">
                            <div>{ev.date}</div>
                            <div className="text-slate-500">{ev.startTime} - {ev.endTime}</div>
                          </td>

                          <td className="py-4 px-4 text-center">
                            <div className="font-bold text-white text-sm">
                              {ev.registeredCount} / {ev.registrationCapacity}
                            </div>
                            <div className="text-xs text-slate-400 font-mono">
                              {ev.availableSeats} seats left
                            </div>
                          </td>

                          <td className="py-4 px-4">
                            {isCancelled ? (
                              <span className="px-2 py-0.5 rounded-full bg-rose-500/10 text-rose-400 border border-rose-500/20 text-xs font-bold">
                                CANCELLED
                              </span>
                            ) : (
                              <span className="px-2 py-0.5 rounded-full bg-emerald-500/10 text-emerald-400 border border-emerald-500/20 text-xs font-bold">
                                UPCOMING
                              </span>
                            )}
                          </td>

                          <td className="py-4 px-4 text-right">
                            <div className="flex items-center justify-end gap-1.5">
                              {/* View Participants */}
                              <Link
                                to={`/organizer/events/${ev.id}/participants`}
                                title="View Participants"
                                className="p-2 text-slate-400 hover:text-indigo-300 hover:bg-indigo-500/10 rounded-lg transition-colors"
                              >
                                <Users className="w-4 h-4" />
                              </Link>

                              {/* View Statistics */}
                              <Link
                                to={`/organizer/events/${ev.id}/statistics`}
                                title="Event Statistics"
                                className="p-2 text-slate-400 hover:text-purple-300 hover:bg-purple-500/10 rounded-lg transition-colors"
                              >
                                <BarChart3 className="w-4 h-4" />
                              </Link>

                              {!isCancelled && (
                                <>
                                  {/* Edit Event */}
                                  <Link
                                    to={`/organizer/events/${ev.id}/edit`}
                                    title="Edit Event"
                                    className="p-2 text-slate-400 hover:text-amber-300 hover:bg-amber-500/10 rounded-lg transition-colors"
                                  >
                                    <Edit3 className="w-4 h-4" />
                                  </Link>

                                  {/* Cancel Event */}
                                  <button
                                    onClick={() => openCancelModal(ev.id, ev.name)}
                                    title="Cancel Event"
                                    className="p-2 text-slate-400 hover:text-rose-400 hover:bg-rose-500/10 rounded-lg transition-colors"
                                  >
                                    <XCircle className="w-4 h-4" />
                                  </button>
                                </>
                              )}
                            </div>
                          </td>
                        </tr>
                      );
                    })}
                  </tbody>
                </table>
              </div>
            )}
          </div>
        </>
      )}
    </div>
  );
};
