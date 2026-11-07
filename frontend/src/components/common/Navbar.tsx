import React, { useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { Plane, User, LogOut, Menu, X, Bell } from 'lucide-react';
import { useAuth } from '../../context/AuthContext';

export const Navbar: React.FC = () => {
  const { user, isAuthenticated, isAdmin, isOps, logout } = useAuth();
  const navigate = useNavigate();
  const [mobileMenuOpen, setMobileMenuOpen] = useState(false);

  const handleLogout = async () => {
    await logout();
    navigate('/login');
  };

  return (
    <nav className="bg-slate-900 text-white sticky top-0 z-50 shadow-md border-b border-slate-800">
      <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8">
        <div className="flex justify-between h-16 items-center">
          {/* Brand Logo */}
          <Link to="/" className="flex items-center space-x-3 group">
            <div className="bg-sky-500 p-2 rounded-lg group-hover:bg-sky-400 transition-colors">
              <Plane className="h-6 w-6 text-white transform -rotate-45" />
            </div>
            <div>
              <span className="text-xl font-extrabold tracking-tight bg-gradient-to-r from-sky-400 to-indigo-300 bg-clip-text text-transparent">
                ARAMS
              </span>
              <span className="hidden sm:inline-block ml-2 text-xs font-semibold text-slate-400 uppercase tracking-wider">
                Aero System
              </span>
            </div>
          </Link>

          {/* Desktop Nav Links */}
          <div className="hidden md:flex items-center space-x-6">
            <Link
              to="/"
              className="text-sm font-medium text-slate-300 hover:text-white transition-colors"
            >
              Search Flights
            </Link>
            <Link
              to="/checkin"
              className="text-sm font-medium text-slate-300 hover:text-white transition-colors"
            >
              Web Check-in
            </Link>
            <Link
              to="/baggage-tracker"
              className="text-sm font-medium text-slate-300 hover:text-white transition-colors"
            >
              Track Baggage
            </Link>
            <Link
              to="/feedback"
              className="text-sm font-medium text-slate-300 hover:text-white transition-colors"
            >
              Feedback
            </Link>
            <Link
              to="/loyalty"
              className="text-sm font-medium text-amber-400 hover:text-amber-300 transition-colors"
            >
              Rewards
            </Link>
            <Link
              to="/services/ancillaries"
              className="text-sm font-medium text-sky-400 hover:text-sky-300 transition-colors"
            >
              In-Flight
            </Link>
            <Link
              to="/retail/duty-free"
              className="text-sm font-medium text-purple-300 hover:text-purple-200 transition-colors"
            >
              Duty Free
            </Link>
            <Link
              to="/retail/lounges"
              className="text-sm font-medium text-amber-300 hover:text-amber-200 transition-colors"
            >
              Lounges
            </Link>

            {isAuthenticated && (
              <Link
                to="/my-bookings"
                className="text-sm font-medium text-slate-300 hover:text-white transition-colors"
              >
                My Bookings
              </Link>
            )}

            {(isAdmin || isOps) && (
              <div className="flex items-center space-x-2">
                <Link
                  to="/ops/flights"
                  className="px-2.5 py-1 rounded-md text-xs font-semibold text-sky-300 hover:text-white hover:bg-slate-800 transition"
                >
                  Flight Ops
                </Link>
                <Link
                  to="/ops/routes"
                  className="px-2.5 py-1 rounded-md text-xs font-semibold text-sky-300 hover:text-white hover:bg-slate-800 transition"
                >
                  Routes
                </Link>
                <Link
                  to="/admin/airports"
                  className="px-2.5 py-1 rounded-md text-xs font-semibold text-sky-300 hover:text-white hover:bg-slate-800 transition"
                >
                  Airports
                </Link>
                <Link
                  to="/admin/fleet"
                  className="px-2.5 py-1 rounded-md text-xs font-semibold text-sky-300 hover:text-white hover:bg-slate-800 transition"
                >
                  Fleet
                </Link>
                <Link
                  to="/ops/gate-scan"
                  className="px-2.5 py-1 rounded-md text-xs font-semibold text-emerald-300 hover:text-white hover:bg-slate-800 transition"
                >
                  Gate Scan
                </Link>
                <Link
                  to="/ops/weight-balance"
                  className="px-2.5 py-1 rounded-md text-xs font-semibold text-amber-300 hover:text-white hover:bg-slate-800 transition"
                >
                  Load Trim
                </Link>
                <Link
                  to="/ops/lost-luggage"
                  className="px-2.5 py-1 rounded-md text-xs font-semibold text-rose-300 hover:text-white hover:bg-slate-800 transition"
                >
                  PIR Claims
                </Link>
                <Link
                  to="/ops/crew-roster"
                  className="px-2.5 py-1 rounded-md text-xs font-semibold text-sky-300 hover:text-white hover:bg-slate-800 transition"
                >
                  Crew
                </Link>
                <Link
                  to="/ops/maintenance"
                  className="px-2.5 py-1 rounded-md text-xs font-semibold text-orange-300 hover:text-white hover:bg-slate-800 transition"
                >
                  Tech Log
                </Link>
                <Link
                  to="/ops/alerts"
                  className="px-2.5 py-1 rounded-md text-xs font-semibold text-rose-300 hover:text-white hover:bg-slate-800 transition"
                >
                  Alerts
                </Link>
                <Link
                  to="/ops/analytics"
                  className="px-2.5 py-1 rounded-md text-xs font-semibold text-emerald-300 hover:text-white hover:bg-slate-800 transition"
                >
                  KPIs
                </Link>
                <Link
                  to="/ops/atc-radar"
                  className="px-2.5 py-1 rounded-md text-xs font-semibold text-teal-300 hover:text-white hover:bg-slate-800 transition"
                >
                  ATC
                </Link>
                <Link
                  to="/ops/dispatch"
                  className="px-2.5 py-1 rounded-md text-xs font-semibold text-sky-300 hover:text-white hover:bg-slate-800 transition"
                >
                  Dispatch
                </Link>
                <Link
                  to="/ops/cargo"
                  className="px-2.5 py-1 rounded-md text-xs font-semibold text-amber-300 hover:text-white hover:bg-slate-800 transition"
                >
                  Cargo
                </Link>
                <Link
                  to="/ops/ramp"
                  className="px-2.5 py-1 rounded-md text-xs font-semibold text-indigo-300 hover:text-white hover:bg-slate-800 transition"
                >
                  Ramp
                </Link>
                <Link
                  to="/ops/sustainability"
                  className="px-2.5 py-1 rounded-md text-xs font-semibold text-emerald-400 hover:text-white hover:bg-slate-800 transition"
                >
                  SAF Green
                </Link>
                <Link
                  to="/charter"
                  className="px-2.5 py-1 rounded-md text-xs font-semibold text-amber-400 hover:text-white hover:bg-slate-800 transition"
                >
                  VIP Charter
                </Link>
                <Link
                  to="/ops/aerodrome-guidance"
                  className="px-2.5 py-1 rounded-md text-xs font-semibold text-teal-300 hover:text-white hover:bg-slate-800 transition"
                >
                  A-SMGCS
                </Link>
                <Link
                  to="/ops/procedures"
                  className="px-2.5 py-1 rounded-md text-xs font-semibold text-sky-300 hover:text-white hover:bg-slate-800 transition"
                >
                  SID/STAR
                </Link>
                <Link
                  to="/ops/brs"
                  className="px-2.5 py-1 rounded-md text-xs font-semibold text-violet-300 hover:text-white hover:bg-slate-800 transition"
                >
                  BRS Bags
                </Link>
                <Link
                  to="/ops/tech-log"
                  className="px-2.5 py-1 rounded-md text-xs font-semibold text-orange-300 hover:text-white hover:bg-slate-800 transition"
                >
                  TechLog
                </Link>
              </div>
            )}
          </div>

          {/* User Profile / Auth Action */}
          <div className="hidden md:flex items-center space-x-4">
            {isAuthenticated && user ? (
              <div className="flex items-center space-x-3">
                <Link
                  to="/notifications"
                  className="p-1.5 text-slate-300 hover:text-white transition-colors rounded-lg hover:bg-slate-800 relative"
                  title="Notifications"
                >
                  <Bell className="h-5 w-5" />
                </Link>
                <Link
                  to="/profile"
                  className="flex items-center space-x-2 text-sm text-slate-300 hover:text-white bg-slate-800 hover:bg-slate-700 px-3 py-1.5 rounded-full transition-colors border border-slate-700"
                >
                  <User className="h-4 w-4 text-sky-400" />
                  <span className="font-medium">{user.firstName}</span>
                </Link>
                <button
                  onClick={handleLogout}
                  className="p-1.5 text-slate-400 hover:text-rose-400 transition-colors rounded-lg hover:bg-slate-800"
                  title="Logout"
                >
                  <LogOut className="h-5 w-5" />
                </button>
              </div>
            ) : (
              <div className="flex items-center space-x-3">
                <Link
                  to="/login"
                  className="text-sm font-semibold text-slate-300 hover:text-white px-3 py-2 transition-colors"
                >
                  Sign In
                </Link>
                <Link
                  to="/register"
                  className="text-sm font-semibold bg-sky-500 hover:bg-sky-400 text-white px-4 py-2 rounded-lg shadow-sm transition-all"
                >
                  Register
                </Link>
              </div>
            )}
          </div>

          {/* Mobile Menu Button */}
          <div className="flex md:hidden">
            <button
              onClick={() => setMobileMenuOpen(!mobileMenuOpen)}
              className="p-2 text-slate-400 hover:text-white"
            >
              {mobileMenuOpen ? <X className="h-6 w-6" /> : <Menu className="h-6 w-6" />}
            </button>
          </div>
        </div>
      </div>

      {/* Mobile Menu Dropdown */}
      {mobileMenuOpen && (
        <div className="md:hidden bg-slate-900 border-t border-slate-800 px-4 pt-3 pb-6 space-y-3">
          <Link
            to="/"
            onClick={() => setMobileMenuOpen(false)}
            className="block text-base font-medium text-slate-300 hover:text-white py-1"
          >
            Search Flights
          </Link>
          <Link
            to="/checkin"
            onClick={() => setMobileMenuOpen(false)}
            className="block text-base font-medium text-slate-300 hover:text-white py-1"
          >
            Web Check-in
          </Link>
          <Link
            to="/flight-status"
            onClick={() => setMobileMenuOpen(false)}
            className="block text-base font-medium text-slate-300 hover:text-white py-1"
          >
            Flight Status
          </Link>
          {isAuthenticated && (
            <Link
              to="/my-bookings"
              onClick={() => setMobileMenuOpen(false)}
              className="block text-base font-medium text-slate-300 hover:text-white py-1"
            >
              My Bookings
            </Link>
          )}
          {(isAdmin || isOps) && (
            <Link
              to="/admin/dashboard"
              onClick={() => setMobileMenuOpen(false)}
              className="block text-base font-semibold text-sky-400 py-1"
            >
              Operations Portal
            </Link>
          )}

          <div className="pt-3 border-t border-slate-800">
            {isAuthenticated ? (
              <div className="flex justify-between items-center">
                <Link
                  to="/profile"
                  onClick={() => setMobileMenuOpen(false)}
                  className="text-sm font-medium text-slate-300"
                >
                  Profile ({user?.firstName})
                </Link>
                <button
                  onClick={() => {
                    setMobileMenuOpen(false);
                    handleLogout();
                  }}
                  className="text-sm font-semibold text-rose-400"
                >
                  Sign Out
                </button>
              </div>
            ) : (
              <div className="flex space-x-3 pt-2">
                <Link
                  to="/login"
                  onClick={() => setMobileMenuOpen(false)}
                  className="flex-1 text-center py-2 bg-slate-800 text-white rounded-lg text-sm font-semibold"
                >
                  Sign In
                </Link>
                <Link
                  to="/register"
                  onClick={() => setMobileMenuOpen(false)}
                  className="flex-1 text-center py-2 bg-sky-500 text-white rounded-lg text-sm font-semibold"
                >
                  Register
                </Link>
              </div>
            )}
          </div>
        </div>
      )}
    </nav>
  );
};
