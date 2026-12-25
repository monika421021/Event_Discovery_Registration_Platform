import React, { useState, useEffect } from 'react';
import { useParams, useNavigate, Link } from 'react-router-dom';
import api from '../api/axios';
import { useAuth } from '../context/AuthContext';
import { Toast } from '../components/Toast';
import { Calendar, Clock, MapPin, Users, CheckCircle2, AlertCircle, ArrowLeft, ShieldCheck, Sparkles, XCircle, Hourglass } from 'lucide-react';

export const EventDetails = () => {
  const { id } = useParams();
  const navigate = useNavigate();
  const { user, isAuthenticated, isParticipant, isOrganizer } = useAuth();

  const [event, setEvent] = useState(null);
  const [loading, setLoading] = useState(true);
  const [actionLoading, setActionLoading] = useState(false);
  const [error, setError] = useState('');
  const [toast, setToast] = useState({ type: '', message: '' });

  const fetchEventDetails = async () => {
    setLoading(true);
    try {
      const response = await api.get(`/events/${id}`);
      setEvent(response.data);
    } catch (err) {
      setError('Event not found or server error.');
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    fetchEventDetails();
  }, [id]);

  const handleRegister = async () => {
    if (!isAuthenticated) {
      navigate('/login');
      return;
    }

    setActionLoading(true);
    try {
      const response = await api.post(`/registrations/events/${id}`);
      const data = response.data;

      if (data.status === 'WAITLISTED') {
        setToast({ type: 'info', message: `Event capacity full. You have been placed on the Waitlist (Position #${data.waitlistPosition})!` });
      } else {
        setToast({ type: 'success', message: 'Successfully registered for this event!' });
      }

      setTimeout(() => {
        if (data.status === 'WAITLISTED') {
          navigate('/my-registrations');
        } else {
          navigate(`/registration-confirmation/${id}`);
        }
      }, 1200);
    } catch (err) {
      const message = err.response?.data?.message || 'Failed to process request.';
      setToast({ type: 'error', message });
    } finally {
      setActionLoading(false);
    }
  };

  if (loading) {
    return (
      <div className="py-24 text-center">
        <div className="w-10 h-10 border-4 border-indigo-500 border-t-transparent rounded-full animate-spin mx-auto mb-3"></div>
        <p className="text-slate-400 text-sm">Loading event details...</p>
      </div>
    );
  }

  if (error || !event) {
    return (
      <div className="max-w-2xl mx-auto my-12 p-8 glass-panel rounded-3xl text-center space-y-4 border border-rose-500/30">
        <AlertCircle className="w-12 h-12 text-rose-400 mx-auto" />
        <h2 className="text-xl font-bold text-white">Event Not Found</h2>
        <p className="text-slate-400 text-sm">{error}</p>
        <Link to="/events" className="inline-flex items-center gap-2 text-indigo-400 font-semibold hover:underline">
          <ArrowLeft className="w-4 h-4" /> Back to Events
        </Link>
      </div>
    );
  }

  const isFull = event.availableSeats === 0;
  const isCancelled = event.status === 'CANCELLED';
  const filledPercent = Math.min(100, Math.round((event.registeredCount / event.registrationCapacity) * 100));

  return (
    <div className="max-w-4xl mx-auto px-4 py-8 space-y-6">
      <Toast type={toast.type} message={toast.message} onClose={() => setToast({ type: '', message: '' })} />

      <Link to="/events" className="inline-flex items-center gap-2 text-sm text-slate-400 hover:text-white transition-colors">
        <ArrowLeft className="w-4 h-4" /> Back to Event Listing
      </Link>

      <div className="glass-panel p-6 sm:p-10 rounded-3xl border border-slate-800 shadow-2xl space-y-8 relative overflow-hidden">
        {/* Header Badges */}
        <div className="flex flex-wrap items-center justify-between gap-3">
          <span className="px-3.5 py-1 rounded-full bg-indigo-500/10 text-indigo-400 border border-indigo-500/20 text-xs font-semibold">
            {event.category}
          </span>

          {isCancelled ? (
            <span className="px-3 py-1 rounded-full bg-rose-500/10 text-rose-400 border border-rose-500/20 text-xs font-bold flex items-center gap-1.5">
              <XCircle className="w-4 h-4" /> EVENT CANCELLED
            </span>
          ) : isFull ? (
            <span className="px-3 py-1 rounded-full bg-purple-500/10 text-purple-400 border border-purple-500/20 text-xs font-bold flex items-center gap-1.5">
              <Hourglass className="w-4 h-4" /> FULL — WAITLIST OPEN ({event.waitlistCount || 0} waiting)
            </span>
          ) : (
            <span className="px-3 py-1 rounded-full bg-emerald-500/10 text-emerald-400 border border-emerald-500/20 text-xs font-bold flex items-center gap-1.5">
              <CheckCircle2 className="w-4 h-4" /> REGISTRATION OPEN
            </span>
          )}
        </div>

        {/* Title */}
        <div className="space-y-3">
          <h1 className="text-3xl sm:text-4xl font-black text-white tracking-tight leading-tight">
            {event.name}
          </h1>
          <div className="flex items-center gap-2 text-xs text-slate-400">
            <span>Organized by</span>
            <span className="font-bold text-slate-200">{event.organizerName}</span>
          </div>
        </div>

        {/* Event Meta Grid */}
        <div className="grid grid-cols-1 sm:grid-cols-3 gap-4 p-5 rounded-2xl bg-slate-900/80 border border-slate-800">
          <div className="flex items-center gap-3">
            <div className="p-2.5 rounded-xl bg-indigo-600/20 text-indigo-400">
              <Calendar className="w-5 h-5" />
            </div>
            <div>
              <div className="text-xs text-slate-400">Date</div>
              <div className="text-sm font-bold text-white">{event.date}</div>
            </div>
          </div>

          <div className="flex items-center gap-3">
            <div className="p-2.5 rounded-xl bg-purple-600/20 text-purple-400">
              <Clock className="w-5 h-5" />
            </div>
            <div>
              <div className="text-xs text-slate-400">Time</div>
              <div className="text-sm font-bold text-white">{event.startTime} - {event.endTime}</div>
            </div>
          </div>

          <div className="flex items-center gap-3">
            <div className="p-2.5 rounded-xl bg-emerald-600/20 text-emerald-400">
              <MapPin className="w-5 h-5" />
            </div>
            <div className="truncate">
              <div className="text-xs text-slate-400">Location</div>
              <div className="text-sm font-bold text-white truncate">{event.location}</div>
            </div>
          </div>
        </div>

        {/* Event Description */}
        <div className="space-y-3">
          <h3 className="text-base font-bold text-white">About This Event</h3>
          <p className="text-slate-300 text-sm leading-relaxed whitespace-pre-line">
            {event.description}
          </p>
        </div>

        {/* Capacity & Waitlist Meter */}
        <div className="p-5 rounded-2xl bg-slate-900/60 border border-slate-800 space-y-3">
          <div className="flex items-center justify-between text-xs">
            <span className="font-bold text-slate-300 flex items-center gap-1.5">
              <Users className="w-4 h-4 text-indigo-400" /> Seat Availability & Waitlist
            </span>
            <span className="font-mono font-semibold text-slate-400">
              <strong className="text-indigo-400">{event.availableSeats}</strong> seats available | <strong className="text-purple-400">{event.waitlistCount || 0}</strong> on waitlist
            </span>
          </div>

          <div className="w-full h-3 bg-slate-800 rounded-full overflow-hidden">
            <div
              className={`h-full transition-all duration-500 ${
                filledPercent >= 100
                  ? 'bg-purple-500'
                  : filledPercent >= 80
                  ? 'bg-amber-500'
                  : 'bg-gradient-to-r from-indigo-500 to-purple-500'
              }`}
              style={{ width: `${filledPercent}%` }}
            ></div>
          </div>
        </div>

        {/* Action Panel */}
        <div className="pt-4 border-t border-slate-800">
          {event.isUserRegistered ? (
            <div className="p-4 rounded-2xl bg-emerald-950/60 border border-emerald-500/30 flex items-center justify-between">
              <div className="flex items-center gap-3">
                <ShieldCheck className="w-6 h-6 text-emerald-400" />
                <div>
                  <div className="text-sm font-bold text-emerald-200">You Are Registered!</div>
                  <div className="text-xs text-emerald-400">Your seat is reserved for this event.</div>
                </div>
              </div>

              <Link
                to="/my-registrations"
                className="px-4 py-2 bg-emerald-600 hover:bg-emerald-500 text-white font-semibold rounded-xl text-xs transition-colors shadow-md"
              >
                View My Registrations
              </Link>
            </div>
          ) : event.isUserWaitlisted ? (
            <div className="p-4 rounded-2xl bg-purple-950/60 border border-purple-500/30 flex items-center justify-between">
              <div className="flex items-center gap-3">
                <Hourglass className="w-6 h-6 text-purple-400 animate-pulse" />
                <div>
                  <div className="text-sm font-bold text-purple-200">You Are On The Waitlist</div>
                  <div className="text-xs text-purple-300">
                    Waitlist Position: <strong className="text-white font-mono">#{event.userWaitlistPosition}</strong>. You will be automatically promoted if a seat opens up!
                  </div>
                </div>
              </div>

              <Link
                to="/my-registrations"
                className="px-4 py-2 bg-purple-600 hover:bg-purple-500 text-white font-semibold rounded-xl text-xs transition-colors shadow-md"
              >
                My Waitlist Status
              </Link>
            </div>
          ) : isCancelled ? (
            <div className="p-4 rounded-2xl bg-rose-950/60 border border-rose-500/30 text-center text-rose-300 text-sm font-medium">
              This event has been cancelled by the organizer. Registration is unavailable.
            </div>
          ) : isOrganizer ? (
            <div className="p-4 rounded-2xl bg-slate-900 border border-slate-800 text-center text-slate-400 text-sm font-medium">
              You are logged in as an Organizer. Switch to a Participant account to register or join waitlist.
            </div>
          ) : isFull ? (
            <button
              onClick={handleRegister}
              disabled={actionLoading}
              className="w-full py-4 px-6 bg-gradient-to-r from-purple-600 via-indigo-600 to-purple-600 hover:from-purple-500 hover:to-indigo-500 text-white font-bold text-base rounded-2xl shadow-xl shadow-purple-600/30 transition-all hover:scale-[1.01] active:scale-[0.99] disabled:opacity-50 flex items-center justify-center gap-2"
            >
              <Hourglass className="w-5 h-5" />
              <span>{actionLoading ? 'Joining Waitlist...' : `Join Waitlist (Position #${(event.waitlistCount || 0) + 1})`}</span>
            </button>
          ) : (
            <button
              onClick={handleRegister}
              disabled={actionLoading}
              className="w-full py-4 px-6 bg-gradient-to-r from-indigo-600 via-purple-600 to-indigo-600 hover:from-indigo-500 hover:to-purple-500 text-white font-bold text-base rounded-2xl shadow-xl shadow-indigo-600/30 transition-all hover:scale-[1.01] active:scale-[0.99] disabled:opacity-50 flex items-center justify-center gap-2"
            >
              <Sparkles className="w-5 h-5" />
              <span>{actionLoading ? 'Processing Registration...' : 'Register For Event'}</span>
            </button>
          )}
        </div>
      </div>
    </div>
  );
};
