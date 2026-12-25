import React from 'react';
import { Calendar, Shield, Sparkles } from 'lucide-react';

export const Footer = () => {
  return (
    <footer className="mt-auto border-t border-slate-800/80 bg-slate-950/90 text-slate-400 py-8">
      <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 flex flex-col md:flex-row items-center justify-between gap-4">
        <div className="flex items-center gap-2">
          <div className="h-6 w-6 rounded-md bg-indigo-600 flex items-center justify-center">
            <Calendar className="h-4 w-4 text-white" />
          </div>
          <span className="font-bold text-slate-200">EventHub</span>
          <span className="text-xs text-slate-500">© 2026 EventHub Inc. All rights reserved.</span>
        </div>

        <div className="flex items-center gap-6 text-xs text-slate-400">
          <span className="flex items-center gap-1.5 text-indigo-400 font-mono">
            <Shield className="w-3.5 h-3.5" /> JWT Authenticated
          </span>
          <span className="flex items-center gap-1.5 text-purple-400 font-mono">
            <Sparkles className="w-3.5 h-3.5" /> Spring Boot + React
          </span>
        </div>
      </div>
    </footer>
  );
};
