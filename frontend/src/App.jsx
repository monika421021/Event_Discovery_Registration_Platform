import React from 'react';
import { Routes, Route, Navigate } from 'react-router-dom';
import { Navbar } from './components/Navbar';
import { Footer } from './components/Footer';
import { ProtectedRoute } from './components/ProtectedRoute';

import { Login } from './pages/Login';
import { Signup } from './pages/Signup';
import { EventListing } from './pages/EventListing';
import { EventDetails } from './pages/EventDetails';
import { RegistrationConfirmation } from './pages/RegistrationConfirmation';
import { MyRegistrations } from './pages/MyRegistrations';
import { OrganizerDashboard } from './pages/OrganizerDashboard';
import { CreateEvent } from './pages/CreateEvent';
import { EditEvent } from './pages/EditEvent';
import { EventParticipants } from './pages/EventParticipants';
import { EventStatistics } from './pages/EventStatistics';

export default function App() {
  return (
    <div className="flex flex-col min-h-screen bg-slate-950 text-slate-100">
      <Navbar />
      <main className="flex-1">
        <Routes>
          <Route path="/" element={<Navigate to="/events" replace />} />
          <Route path="/login" element={<Login />} />
          <Route path="/signup" element={<Signup />} />

          <Route path="/events" element={<EventListing />} />
          <Route path="/events/:id" element={<EventDetails />} />

          {/* Participant Protected Routes */}
          <Route
            path="/registration-confirmation/:eventId"
            element={
              <ProtectedRoute allowedRoles={['PARTICIPANT', 'ORGANIZER']}>
                <RegistrationConfirmation />
              </ProtectedRoute>
            }
          />
          <Route
            path="/my-registrations"
            element={
              <ProtectedRoute allowedRoles={['PARTICIPANT']}>
                <MyRegistrations />
              </ProtectedRoute>
            }
          />

          {/* Organizer Protected Routes */}
          <Route
            path="/organizer/dashboard"
            element={
              <ProtectedRoute allowedRoles={['ORGANIZER']}>
                <OrganizerDashboard />
              </ProtectedRoute>
            }
          />
          <Route
            path="/organizer/create-event"
            element={
              <ProtectedRoute allowedRoles={['ORGANIZER']}>
                <CreateEvent />
              </ProtectedRoute>
            }
          />
          <Route
            path="/organizer/events/:id/edit"
            element={
              <ProtectedRoute allowedRoles={['ORGANIZER']}>
                <EditEvent />
              </ProtectedRoute>
            }
          />
          <Route
            path="/organizer/events/:id/participants"
            element={
              <ProtectedRoute allowedRoles={['ORGANIZER']}>
                <EventParticipants />
              </ProtectedRoute>
            }
          />
          <Route
            path="/organizer/events/:id/statistics"
            element={
              <ProtectedRoute allowedRoles={['ORGANIZER']}>
                <EventStatistics />
              </ProtectedRoute>
            }
          />

          <Route path="*" element={<Navigate to="/events" replace />} />
        </Routes>
      </main>
      <Footer />
    </div>
  );
}
