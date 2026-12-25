import React, { useState, useEffect } from 'react';
import { useParams, Link } from 'react-router-dom';
import api from '../api/axios';
import { BarChart3, ArrowLeft, Users, ShieldAlert, PieChart, Hourglass } from 'lucide-react';

export const EventStatistics = () => {
  const { id } = useParams();
  const [stats, setStats] = useState(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  useEffect(() => {
    const fetchStats = async () => {
      setLoading(true);
      setError('');
      try {
        const response = await api.get(`/organizer/events/${id}/statistics`);
        setStats(response.data);
      } catch (err) {
        if (err.response?.status === 403) {
          setError('Forbidden: You can only view statistics for your own events.');
        } else {
          setError(err.response?.data?.message || 'Failed to load event statistics.');
        }
      } finally {
        setLoading(false);
      }
    };

    fetchStats();
  }, [id]);

  if (loading) {
    return (
      <div className="py-20 text-center space-y-3">
        <div className="w-10 h-10 border-4 border-purple-500 border-t-transparent rounded-full animate-spin mx-auto"></div>
        <p className="text-slate-400 text-sm">Computing analytics metrics...</p>
      </div>
    );
  }

  if (error || !stats) {
    return (
      <div className="max-w-2xl mx-auto my-12 p-8 glass-panel rounded-3xl text-center space-y-4 border border-rose-500/30">
        <ShieldAlert className="w-12 h-12 text-rose-400 mx-auto" />
        <h2 className="text-xl font-bold text-white">Access Restricted</h2>
        <p className="text-slate-300 text-sm">{error}</p>
        <Link to="/organizer/dashboard" className="inline-flex items-center gap-2 text-indigo-400 font-semibold hover:underline">
          <ArrowLeft className="w-4 h-4" /> Return to Dashboard
        </Link>
      </div>
    );
  }

  return (
    <div className="max-w-5xl mx-auto px-4 py-8 space-y-8">
      <Link to="/organizer/dashboard" className="inline-flex items-center gap-2 text-sm text-slate-400 hover:text-white transition-colors">
        <ArrowLeft className="w-4 h-4" /> Back to Dashboard
      </Link>

      {/* Header */}
      <div className="glass-panel p-6 sm:p-8 rounded-3xl border border-slate-800 space-y-2">
        <div className="flex items-center gap-2 text-purple-400 text-xs font-bold font-mono tracking-wider uppercase">
          <BarChart3 className="w-4 h-4" /> Event Analytics & Occupancy
        </div>
        <h1 className="text-2xl sm:text-3xl font-black text-white">{stats.eventName}</h1>
      </div>

      {/* Metric Cards Grid */}
      <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-5 gap-4">
        <div className="glass-panel p-5 rounded-2xl border border-slate-800 space-y-2">
          <div className="text-xs font-semibold text-slate-400">Total Capacity</div>
          <div className="text-3xl font-black text-white">{stats.registrationCapacity}</div>
        </div>

        <div className="glass-panel p-5 rounded-2xl border border-slate-800 space-y-2">
          <div className="text-xs font-semibold text-slate-400">Active Registrations</div>
          <div className="text-3xl font-black text-emerald-400">{stats.activeRegistrations}</div>
        </div>

        <div className="glass-panel p-5 rounded-2xl border border-purple-500/30 bg-purple-950/20 space-y-2">
          <div className="text-xs font-semibold text-purple-300 flex items-center gap-1">
            <Hourglass className="w-3.5 h-3.5" /> Waitlist Count
          </div>
          <div className="text-3xl font-black text-purple-400">{stats.waitlistCount || 0}</div>
        </div>

        <div className="glass-panel p-5 rounded-2xl border border-slate-800 space-y-2">
          <div className="text-xs font-semibold text-slate-400">Cancelled Registrations</div>
          <div className="text-3xl font-black text-rose-400">{stats.cancelledRegistrations}</div>
        </div>

        <div className="glass-panel p-5 rounded-2xl border border-slate-800 space-y-2">
          <div className="text-xs font-semibold text-slate-400">Available Seats</div>
          <div className="text-3xl font-black text-indigo-400">{stats.availableSeats}</div>
        </div>
      </div>

      {/* Capacity Filled Gauge */}
      <div className="glass-panel p-8 rounded-3xl border border-slate-800 space-y-6">
        <div className="flex items-center justify-between">
          <h3 className="text-lg font-bold text-white flex items-center gap-2">
            <PieChart className="w-5 h-5 text-indigo-400" /> Capacity Occupancy Breakdown
          </h3>
          <span className="text-2xl font-black text-indigo-400 font-mono">
            {stats.capacityFilledPercentage}%
          </span>
        </div>

        <div className="space-y-2">
          <div className="w-full h-4 bg-slate-900 rounded-full overflow-hidden border border-slate-800 p-0.5">
            <div
              className="h-full bg-gradient-to-r from-indigo-500 via-purple-500 to-emerald-400 rounded-full transition-all duration-700"
              style={{ width: `${stats.capacityFilledPercentage}%` }}
            ></div>
          </div>
          <div className="flex justify-between text-xs text-slate-400 font-mono">
            <span>0% (Empty)</span>
            <span>50% (Half Capacity)</span>
            <span>100% (Full)</span>
          </div>
        </div>
      </div>
    </div>
  );
};
