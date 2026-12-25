import React, { useState, useEffect } from 'react';
import { Link } from 'react-router-dom';
import api from '../api/axios';
import { Toast } from '../components/Toast';
import { Modal } from '../components/Modal';
import { BookmarkCheck, Calendar, MapPin, XCircle, ArrowRight, Clock, AlertCircle, Hourglass } from 'lucide-react';

export const MyRegistrations = () => {
  const [registrations, setRegistrations] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [toast, setToast] = useState({ type: '', message: '' });

  // Modal State
  const [cancelModal, setCancelModal] = useState({ open: false, registrationId: null, eventName: '', status: '' });
  const [actionLoading, setActionLoading] = useState(false);

  const fetchMyRegistrations = async () => {
    setLoading(true);
    setError('');
    try {
      const response = await api.get('/registrations/my');
      setRegistrations(response.data);
    } catch (err) {
      setError('Failed to fetch your registrations.');
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    fetchMyRegistrations();
  }, []);

  const openCancelModal = (regId, eventName, status) => {
    setCancelModal({ open: true, registrationId: regId, eventName, status });
  };

  const handleConfirmCancel = async () => {
    if (!cancelModal.registrationId) return;

    setActionLoading(true);
    try {
      await api.delete(`/registrations/${cancelModal.registrationId}`);
      setToast({ type: 'success', message: cancelModal.status === 'WAITLISTED' ? 'Removed from waitlist.' : 'Registration cancelled successfully.' });
      setCancelModal({ open: false, registrationId: null, eventName: '', status: '' });
      fetchMyRegistrations();
    } catch (err) {
      const msg = err.response?.data?.message || 'Failed to cancel registration.';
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
        title={cancelModal.status === 'WAITLISTED' ? 'Leave Waitlist' : 'Cancel Registration'}
        message={`Are you sure you want to cancel your ${cancelModal.status === 'WAITLISTED' ? 'waitlist spot' : 'registration'} for "${cancelModal.eventName}"?`}
        confirmText="Yes, Cancel"
        confirmVariant="danger"
        loading={actionLoading}
        onConfirm={handleConfirmCancel}
        onClose={() => setCancelModal({ open: false, registrationId: null, eventName: '', status: '' })}
      />

      <div className="flex flex-col sm:flex-row items-start sm:items-center justify-between gap-4 glass-panel p-6 rounded-3xl border border-slate-800">
        <div>
          <div className="flex items-center gap-2 text-indigo-400 text-xs font-bold font-mono tracking-wider uppercase mb-1">
            <BookmarkCheck className="w-4 h-4" /> Participant Dashboard
          </div>
          <h1 className="text-2xl sm:text-3xl font-black text-white">My Event Registrations</h1>
        </div>

        <Link
          to="/events"
          className="px-4 py-2.5 bg-indigo-600 hover:bg-indigo-500 text-white font-semibold rounded-xl text-xs transition-all shadow-md shadow-indigo-600/20 flex items-center gap-2"
        >
          <span>Discover More Events</span>
          <ArrowRight className="w-4 h-4" />
        </Link>
      </div>

      {loading ? (
        <div className="py-20 text-center space-y-3">
          <div className="w-10 h-10 border-4 border-indigo-500 border-t-transparent rounded-full animate-spin mx-auto"></div>
          <p className="text-slate-400 text-sm">Fetching your registrations...</p>
        </div>
      ) : error ? (
        <div className="p-6 rounded-2xl bg-rose-950/50 border border-rose-500/30 text-center space-y-2">
          <AlertCircle className="w-8 h-8 text-rose-400 mx-auto" />
          <h3 className="font-bold text-rose-200">Unable to load registrations</h3>
          <p className="text-slate-400 text-sm">{error}</p>
        </div>
      ) : registrations.length === 0 ? (
        <div className="py-16 text-center glass-panel rounded-3xl border border-slate-800 space-y-4">
          <BookmarkCheck className="w-12 h-12 text-slate-600 mx-auto" />
          <h3 className="text-xl font-bold text-slate-200">No Registrations Yet</h3>
          <p className="text-slate-400 text-sm max-w-md mx-auto">
            You haven't registered or joined waitlists for any events yet. Browse available events to get started!
          </p>
          <Link
            to="/events"
            className="inline-flex items-center gap-2 px-5 py-2.5 bg-indigo-600 hover:bg-indigo-500 text-white font-semibold rounded-xl text-xs transition-colors shadow-lg"
          >
            Browse Available Events
          </Link>
        </div>
      ) : (
        <div className="grid grid-cols-1 md:grid-cols-2 gap-6">
          {registrations.map((reg) => {
            const event = reg.event;
            const isCancelledReg = reg.status === 'CANCELLED';
            const isWaitlisted = reg.status === 'WAITLISTED';
            const isEventCancelled = event.status === 'CANCELLED';

            return (
              <div
                key={reg.id}
                className={`glass-card rounded-2xl p-6 border transition-all flex flex-col justify-between space-y-4 ${
                  isCancelledReg || isEventCancelled
                    ? 'border-slate-800/60 bg-slate-950/40 opacity-75'
                    : isWaitlisted
                    ? 'border-purple-500/40 bg-purple-950/20'
                    : 'border-slate-800'
                }`}
              >
                <div className="space-y-3">
                  <div className="flex items-center justify-between">
                    <span className="px-3 py-1 rounded-full bg-indigo-500/10 text-indigo-400 border border-indigo-500/20 text-xs font-semibold">
                      {event.category}
                    </span>

                    {isEventCancelled ? (
                      <span className="px-2.5 py-0.5 rounded-full bg-rose-500/10 text-rose-400 border border-rose-500/20 text-xs font-bold">
                        EVENT CANCELLED
                      </span>
                    ) : isCancelledReg ? (
                      <span className="px-2.5 py-0.5 rounded-full bg-slate-800 text-slate-400 border border-slate-700 text-xs font-bold">
                        CANCELLED BY YOU
                      </span>
                    ) : isWaitlisted ? (
                      <span className="px-2.5 py-0.5 rounded-full bg-purple-500/20 text-purple-300 border border-purple-500/40 text-xs font-bold flex items-center gap-1">
                        <Hourglass className="w-3.5 h-3.5" /> WAITLISTED #{reg.waitlistPosition}
                      </span>
                    ) : (
                      <span className="px-2.5 py-0.5 rounded-full bg-emerald-500/10 text-emerald-400 border border-emerald-500/20 text-xs font-bold">
                        CONFIRMED
                      </span>
                    )}
                  </div>

                  <Link to={`/events/${event.id}`}>
                    <h3 className="text-xl font-bold text-white hover:text-indigo-300 transition-colors">
                      {event.name}
                    </h3>
                  </Link>
                </div>

                <div className="space-y-2 text-xs text-slate-300 pt-2 border-t border-slate-800">
                  <div className="flex items-center gap-2">
                    <Calendar className="w-4 h-4 text-indigo-400 shrink-0" />
                    <span>{event.date} ({event.startTime} - {event.endTime})</span>
                  </div>

                  <div className="flex items-center gap-2">
                    <MapPin className="w-4 h-4 text-purple-400 shrink-0" />
                    <span className="truncate">{event.location}</span>
                  </div>

                  <div className="flex items-center gap-2 text-slate-400">
                    <Clock className="w-4 h-4 text-slate-500 shrink-0" />
                    <span>Joined on {new Date(reg.registeredAt).toLocaleDateString()}</span>
                  </div>
                </div>

                <div className="pt-2 flex items-center justify-between gap-3 border-t border-slate-800/80">
                  <Link
                    to={`/events/${event.id}`}
                    className="px-3.5 py-2 bg-slate-800 hover:bg-slate-700 text-slate-300 font-semibold rounded-xl text-xs transition-colors"
                  >
                    View Details
                  </Link>

                  {!isCancelledReg && !isEventCancelled && (
                    <button
                      onClick={() => openCancelModal(reg.id, event.name, reg.status)}
                      className="px-3.5 py-2 bg-rose-950/60 hover:bg-rose-900/80 text-rose-300 border border-rose-500/30 font-semibold rounded-xl text-xs transition-colors flex items-center gap-1.5"
                    >
                      <XCircle className="w-4 h-4" /> {isWaitlisted ? 'Leave Waitlist' : 'Cancel Registration'}
                    </button>
                  )}
                </div>
              </div>
            );
          })}
        </div>
      )}
    </div>
  );
};
