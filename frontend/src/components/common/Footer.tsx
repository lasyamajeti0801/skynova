import React from 'react';
import { Plane, ShieldCheck, Headphones, Globe } from 'lucide-react';

export const Footer: React.FC = () => {
  return (
    <footer className="bg-slate-900 text-slate-400 border-t border-slate-800 mt-auto">
      <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-12">
        <div className="grid grid-cols-1 md:grid-cols-4 gap-8">
          {/* Brand & Description */}
          <div className="space-y-4">
            <div className="flex items-center space-x-2 text-white">
              <div className="bg-sky-500 p-1.5 rounded-lg">
                <Plane className="h-5 w-5 text-white transform -rotate-45" />
              </div>
              <span className="text-lg font-bold tracking-tight">ARAMS</span>
            </div>
            <p className="text-xs leading-relaxed text-slate-400">
              Enterprise Airline Reservation & Airport Management System delivering mission-critical
              turnaround dispatch, dynamic fare management, and frictionless passenger booking.
            </p>
          </div>

          {/* Quick Links */}
          <div>
            <h4 className="text-xs font-semibold text-white uppercase tracking-wider mb-4">
              Passenger Services
            </h4>
            <ul className="space-y-2 text-xs">
              <li>
                <a href="/" className="hover:text-sky-400 transition-colors">
                  Flight Schedule Search
                </a>
              </li>
              <li>
                <a href="/checkin" className="hover:text-sky-400 transition-colors">
                  Digital Web Check-in
                </a>
              </li>
              <li>
                <a href="/flight-status" className="hover:text-sky-400 transition-colors">
                  Real-time Flight Radar
                </a>
              </li>
              <li>
                <a href="/baggage-tracker" className="hover:text-sky-400 transition-colors">
                  Luggage & Baggage Claim
                </a>
              </li>
            </ul>
          </div>

          {/* Operational Links */}
          <div>
            <h4 className="text-xs font-semibold text-white uppercase tracking-wider mb-4">
              Airport & Fleet
            </h4>
            <ul className="space-y-2 text-xs">
              <li>
                <a href="/admin/dashboard" className="hover:text-sky-400 transition-colors">
                  Air Traffic Operations
                </a>
              </li>
              <li>
                <a href="/admin/dashboard" className="hover:text-sky-400 transition-colors">
                  Gate & Runway Scheduling
                </a>
              </li>
              <li>
                <a href="/admin/dashboard" className="hover:text-sky-400 transition-colors">
                  Aircraft Maintenance Logs
                </a>
              </li>
              <li>
                <a href="/admin/dashboard" className="hover:text-sky-400 transition-colors">
                  Crew Rostering Portal
                </a>
              </li>
            </ul>
          </div>

          {/* Standards & Compliance */}
          <div className="space-y-3">
            <h4 className="text-xs font-semibold text-white uppercase tracking-wider mb-2">
              Security & Reliability
            </h4>
            <div className="flex items-center space-x-2 text-xs text-slate-300">
              <ShieldCheck className="h-4 w-4 text-emerald-400 flex-shrink-0" />
              <span>TLS 1.3 & JWT Encrypted</span>
            </div>
            <div className="flex items-center space-x-2 text-xs text-slate-300">
              <Globe className="h-4 w-4 text-sky-400 flex-shrink-0" />
              <span>IATA / ICAO Standard Compliant</span>
            </div>
            <div className="flex items-center space-x-2 text-xs text-slate-300">
              <Headphones className="h-4 w-4 text-amber-400 flex-shrink-0" />
              <span>24/7 Operations Desk Support</span>
            </div>
          </div>
        </div>

        <div className="mt-8 pt-8 border-t border-slate-800 text-center text-xs text-slate-500">
          <p>&copy; {new Date().getFullYear()} Airline Reservation & Airport Management System (ARAMS). All rights reserved.</p>
        </div>
      </div>
    </footer>
  );
};
