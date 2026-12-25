import React, { useState, useEffect } from 'react';
import { useParams, Link } from 'react-router-dom';
import api from '../api/axios';
import { CheckCircle2, Calendar, MapPin, Ticket, ArrowRight, BookmarkCheck } from 'lucide-react';

export const RegistrationConfirmation = () => {
  const { eventId } = useParams();
  const [event, setEvent] = useState(null);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    const fetchEvent = async () => {
      try {
        const response = await api.get(`/events/${eventId}`);
        setEvent(response.data);
      } catch (err) {
        console.error(err);
      } finally {
        setLoading(false);
      }
    };
    fetchEvent();
  }, [eventId]);

  return (
    <div className="max-w-xl mx-auto px-4 py-16">
      <div className="glass-panel p-8 sm:p-10 rounded-3xl border border-emerald-500/30 shadow-2xl text-center space-y-6 relative overflow-hidden">
        {/* Glow */}
        <div className="absolute -top-20 -left-20 w-40 h-40 bg-emerald-500/20 rounded-full blur-3xl pointer-events-none"></div>

        <div className="w-16 h-16 rounded-full bg-emerald-500/20 border border-emerald-500/40 text-emerald-400 flex items-center justify-center mx-auto shadow-lg shadow-emerald-500/20 animate-bounce-in">
          <CheckCircle2 className="w-10 h-10" />
        </div>

        <div className="space-y-2">
          <span className="text-xs font-bold text-emerald-400 font-mono tracking-wider uppercase">
            Registration Confirmed
          </span>
          <h1 className="text-2xl sm:text-3xl font-black text-white tracking-tight">
            You're All Set!
          </h1>
          <p className="text-slate-400 text-sm">
            Your registration has been successfully confirmed. A seat has been reserved under your account.
          </p>
        </div>

        {loading ? (
          <div className="py-6 text-slate-400 text-sm">Loading event details...</div>
        ) : event ? (
          <div className="p-5 rounded-2xl bg-slate-900/90 border border-slate-800 text-left space-y-3">
            <div className="flex items-center gap-2 text-xs font-bold text-indigo-400 uppercase tracking-wider">
              <Ticket className="w-4 h-4" /> Reserved Event Pass
            </div>
            <h3 className="text-lg font-extrabold text-white">{event.name}</h3>

            <div className="space-y-1.5 text-xs text-slate-300 pt-2 border-t border-slate-800">
              <div className="flex items-center gap-2">
                <Calendar className="w-4 h-4 text-slate-500" />
                <span>{event.date} ({event.startTime} - {event.endTime})</span>
              </div>
              <div className="flex items-center gap-2">
                <MapPin className="w-4 h-4 text-slate-500" />
                <span>{event.location}</span>
              </div>
            </div>
          </div>
        ) : null}

        <div className="flex flex-col sm:flex-row gap-3 pt-4">
          <Link
            to="/my-registrations"
            className="flex-1 py-3 px-4 bg-indigo-600 hover:bg-indigo-500 text-white font-semibold rounded-xl text-sm transition-all shadow-lg shadow-indigo-600/20 flex items-center justify-center gap-2"
          >
            <BookmarkCheck className="w-4 h-4" />
            <span>My Registrations</span>
          </Link>
          <Link
            to="/events"
            className="flex-1 py-3 px-4 bg-slate-800 hover:bg-slate-700 text-slate-300 font-semibold rounded-xl text-sm transition-colors border border-slate-700 flex items-center justify-center gap-2"
          >
            <span>Browse More</span>
            <ArrowRight className="w-4 h-4" />
          </Link>
        </div>
      </div>
    </div>
  );
};
