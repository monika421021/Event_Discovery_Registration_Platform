import React, { useState, useEffect } from 'react';
import { useParams, Link } from 'react-router-dom';
import api from '../api/axios';
import { Users, ArrowLeft, Mail, ShieldAlert, Hourglass } from 'lucide-react';

export const EventParticipants = () => {
  const { id } = useParams();
  const [participants, setParticipants] = useState([]);
  const [event, setEvent] = useState(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  useEffect(() => {
    const fetchData = async () => {
      setLoading(true);
      setError('');
      try {
        const [eventRes, participantsRes] = await Promise.all([
          api.get(`/events/${id}`),
          api.get(`/registrations/events/${id}/participants`)
        ]);

        setEvent(eventRes.data);
        setParticipants(participantsRes.data);
      } catch (err) {
        if (err.response?.status === 403) {
          setError('Forbidden: You can only view participants for your own events.');
        } else {
          setError(err.response?.data?.message || 'Failed to fetch event participants.');
        }
      } finally {
        setLoading(false);
      }
    };

    fetchData();
  }, [id]);

  if (loading) {
    return (
      <div className="py-20 text-center space-y-3">
        <div className="w-10 h-10 border-4 border-indigo-500 border-t-transparent rounded-full animate-spin mx-auto"></div>
        <p className="text-slate-400 text-sm">Fetching attendee roster...</p>
      </div>
    );
  }

  if (error) {
    return (
      <div className="max-w-2xl mx-auto my-12 p-8 glass-panel rounded-3xl text-center space-y-4 border border-rose-500/30">
        <ShieldAlert className="w-12 h-12 text-rose-400 mx-auto" />
        <h2 className="text-xl font-bold text-white">Access Denied</h2>
        <p className="text-slate-300 text-sm">{error}</p>
        <Link to="/organizer/dashboard" className="inline-flex items-center gap-2 text-indigo-400 font-semibold hover:underline">
          <ArrowLeft className="w-4 h-4" /> Return to Dashboard
        </Link>
      </div>
    );
  }

  const registeredList = participants.filter(p => p.status === 'REGISTERED');
  const waitlistedList = participants.filter(p => p.status === 'WAITLISTED');

  return (
    <div className="max-w-6xl mx-auto px-4 py-8 space-y-6">
      <Link to="/organizer/dashboard" className="inline-flex items-center gap-2 text-sm text-slate-400 hover:text-white transition-colors">
        <ArrowLeft className="w-4 h-4" /> Back to Dashboard
      </Link>

      {/* Header */}
      <div className="glass-panel p-6 sm:p-8 rounded-3xl border border-slate-800 space-y-2">
        <div className="flex items-center gap-2 text-indigo-400 text-xs font-bold font-mono tracking-wider uppercase">
          <Users className="w-4 h-4" /> Attendee & Waitlist Roster
        </div>
        <h1 className="text-2xl sm:text-3xl font-black text-white">{event?.name}</h1>
        <p className="text-slate-400 text-sm">
          Registered attendees (<strong className="text-white">{registeredList.length}</strong> / {event?.registrationCapacity}) & Waitlisted participants (<strong className="text-purple-400">{waitlistedList.length}</strong>)
        </p>
      </div>

      {/* Roster Table */}
      <div className="glass-panel p-6 rounded-3xl border border-slate-800 space-y-4">
        <div className="flex items-center justify-between">
          <h3 className="text-lg font-bold text-white">All Participant Records</h3>
          <div className="flex gap-2">
            <span className="text-xs font-mono font-bold text-emerald-400 px-3 py-1 bg-emerald-500/10 border border-emerald-500/20 rounded-full">
              {registeredList.length} Registered
            </span>
            <span className="text-xs font-mono font-bold text-purple-400 px-3 py-1 bg-purple-500/10 border border-purple-500/20 rounded-full">
              {waitlistedList.length} Waitlisted
            </span>
          </div>
        </div>

        {participants.length === 0 ? (
          <div className="py-12 text-center text-slate-400 text-sm">
            No participants have registered or joined the waitlist for this event yet.
          </div>
        ) : (
          <div className="overflow-x-auto">
            <table className="w-full text-left text-sm">
              <thead className="bg-slate-900/80 text-xs uppercase font-mono text-slate-400 border-b border-slate-800">
                <tr>
                  <th className="py-3.5 px-4 font-bold">#</th>
                  <th className="py-3.5 px-4 font-bold">Participant Name</th>
                  <th className="py-3.5 px-4 font-bold">Email</th>
                  <th className="py-3.5 px-4 font-bold">Status</th>
                  <th className="py-3.5 px-4 font-bold text-right">Joined At</th>
                </tr>
              </thead>
              <tbody className="divide-y divide-slate-800/60">
                {participants.map((p, index) => {
                  const isCancelled = p.status === 'CANCELLED';
                  const isWaitlisted = p.status === 'WAITLISTED';

                  return (
                    <tr key={p.registrationId} className="hover:bg-slate-900/40 transition-colors">
                      <td className="py-3.5 px-4 text-slate-500 font-mono text-xs">{index + 1}</td>
                      <td className="py-3.5 px-4 font-bold text-white">{p.name}</td>
                      <td className="py-3.5 px-4 text-slate-300 font-mono text-xs flex items-center gap-2">
                        <Mail className="w-3.5 h-3.5 text-slate-500" /> {p.email}
                      </td>
                      <td className="py-3.5 px-4">
                        {isCancelled ? (
                          <span className="px-2.5 py-0.5 rounded-full bg-slate-800 text-slate-400 border border-slate-700 text-xs font-bold">
                            CANCELLED
                          </span>
                        ) : isWaitlisted ? (
                          <span className="px-2.5 py-0.5 rounded-full bg-purple-500/20 text-purple-300 border border-purple-500/40 text-xs font-bold flex items-center gap-1 inline-flex">
                            <Hourglass className="w-3.5 h-3.5" /> WAITLISTED #{p.waitlistPosition}
                          </span>
                        ) : (
                          <span className="px-2.5 py-0.5 rounded-full bg-emerald-500/10 text-emerald-400 border border-emerald-500/20 text-xs font-bold">
                            REGISTERED
                          </span>
                        )}
                      </td>
                      <td className="py-3.5 px-4 text-right text-xs text-slate-400 font-mono">
                        {new Date(p.registeredAt).toLocaleString()}
                      </td>
                    </tr>
                  );
                })}
              </tbody>
            </table>
          </div>
        )}
      </div>
    </div>
  );
};
