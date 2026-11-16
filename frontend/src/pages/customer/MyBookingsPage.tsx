import React, { useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query';
import { bookingApi } from '../../api/bookingApi';
import { Booking } from '../../types';
import { LoadingSpinner } from '../../components/common/LoadingSpinner';
import { Ticket, Search, Calendar, Users, ArrowRight } from 'lucide-react';

export const MyBookingsPage: React.FC = () => {
  const navigate = useNavigate();
  const queryClient = useQueryClient();

  const [searchPnr, setSearchPnr] = useState('');

  // 1. Fetch authenticated traveler's bookings
  const { data: bookingsData, isLoading } = useQuery({
    queryKey: ['myBookings'],
    queryFn: async () => {
      try {
        return await bookingApi.getMyBookings(0, 20);
      } catch (e) {
        // If not authenticated or error, return empty page
        return { content: [] };
      }
    },
  });

  // 2. Cancel booking mutation
  const cancelMutation = useMutation({
    mutationFn: ({ pnr, reason }: { pnr: string; reason: string }) => bookingApi.cancel(pnr, reason),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['myBookings'] });
    },
  });

  const handlePnrLookup = (e: React.FormEvent) => {
    e.preventDefault();
    if (!searchPnr.trim()) return;
    navigate(`/booking/confirmation/${searchPnr.trim().toUpperCase()}`);
  };

  const handleCancelBooking = (pnr: string) => {
    const reason = prompt(`Please specify the reason for cancelling booking ${pnr}:`);
    if (reason) {
      cancelMutation.mutate({ pnr, reason });
    }
  };

  const bookings: Booking[] = bookingsData?.content || [];

  return (
    <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-8 space-y-8">
      {/* Header & PNR Lookup */}
      <div className="flex flex-col sm:flex-row justify-between items-start sm:items-center gap-4 border-b border-slate-200 pb-6">
        <div>
          <h1 className="text-2xl font-black text-slate-900">My Flight Reservations</h1>
          <p className="text-xs text-slate-500 mt-1">
            Manage your booked itineraries, download boarding passes, or cancel tickets
          </p>
        </div>

        {/* Quick PNR Search */}
        <form onSubmit={handlePnrLookup} className="flex items-center space-x-2">
          <div className="relative">
            <input
              type="text"
              maxLength={6}
              value={searchPnr}
              onChange={(e) => setSearchPnr(e.target.value.toUpperCase())}
              placeholder="Find by PNR (e.g. KL82M9)"
              className="px-3 py-2 pl-9 bg-white border border-slate-200 rounded-xl text-xs font-mono font-bold uppercase outline-none focus:border-sky-500 shadow-xs"
            />
            <Search className="absolute left-3 top-2.5 w-3.5 h-3.5 text-slate-400" />
          </div>
          <button
            type="submit"
            className="px-3 py-2 bg-sky-600 hover:bg-sky-500 text-white rounded-xl text-xs font-bold shadow-xs transition"
          >
            Lookup
          </button>
        </form>
      </div>

      {isLoading ? (
        <LoadingSpinner text="Retrieving your reservation manifests..." />
      ) : bookings.length === 0 ? (
        <div className="bg-white rounded-3xl p-12 text-center border border-slate-200 space-y-4">
          <Ticket className="w-12 h-12 text-slate-300 mx-auto" />
          <h3 className="text-base font-bold text-slate-800">No active bookings found</h3>
          <p className="text-xs text-slate-500 max-w-sm mx-auto">
            You don't have any reservations under your profile yet. Search for a flight or use the PNR lookup above to manage an existing ticket.
          </p>
        </div>
      ) : (
        <div className="space-y-4">
          {bookings.map((booking) => (
            <div
              key={booking.id}
              className="bg-white rounded-3xl p-6 border border-slate-200 shadow-sm hover:shadow-md transition flex flex-col md:flex-row justify-between items-start md:items-center gap-6"
            >
              <div className="space-y-2">
                <div className="flex items-center space-x-3">
                  <span className="font-mono text-xl font-black text-sky-600 tracking-wider">
                    {booking.pnr}
                  </span>
                  <span
                    className={`px-2.5 py-0.5 rounded-full text-[11px] font-bold ${
                      booking.bookingStatus === 'CONFIRMED'
                        ? 'bg-emerald-50 text-emerald-700 border border-emerald-200'
                        : booking.bookingStatus === 'CANCELLED'
                        ? 'bg-rose-50 text-rose-700 border border-rose-200'
                        : 'bg-blue-50 text-blue-700 border border-blue-200'
                    }`}
                  >
                    {booking.bookingStatus}
                  </span>
                </div>

                <div className="flex flex-wrap items-center gap-4 text-xs text-slate-500">
                  <span className="flex items-center space-x-1 font-semibold text-slate-700">
                    <Calendar className="w-3.5 h-3.5 text-slate-400" />
                    <span>Booked: {new Date(booking.createdAt).toLocaleDateString()}</span>
                  </span>
                  <span className="flex items-center space-x-1 font-semibold text-slate-700">
                    <Users className="w-3.5 h-3.5 text-slate-400" />
                    <span>{booking.passengerCount} Passenger(s)</span>
                  </span>
                  <span className="font-mono font-bold text-slate-800">
                    Flights: {booking.flightNumbers.join(', ')}
                  </span>
                </div>
              </div>

              <div className="flex items-center space-x-4 w-full md:w-auto justify-between md:justify-end">
                <div className="text-right">
                  <span className="text-[10px] uppercase font-bold text-slate-400 block">Total Paid</span>
                  <span className="font-mono text-lg font-black text-slate-900">
                    ${booking.totalAmount} {booking.currency}
                  </span>
                </div>

                <div className="flex items-center space-x-2">
                  <button
                    onClick={() => navigate(`/booking/confirmation/${booking.pnr}`)}
                    className="px-4 py-2 bg-sky-50 text-sky-700 hover:bg-sky-100 rounded-xl text-xs font-bold transition flex items-center space-x-1"
                  >
                    <span>View</span>
                    <ArrowRight className="w-3.5 h-3.5" />
                  </button>

                  {booking.bookingStatus === 'CONFIRMED' && (
                    <button
                      onClick={() => handleCancelBooking(booking.pnr)}
                      className="px-3 py-2 bg-rose-50 text-rose-700 hover:bg-rose-100 rounded-xl text-xs font-bold transition"
                    >
                      Cancel
                    </button>
                  )}
                </div>
              </div>
            </div>
          ))}
        </div>
      )}
    </div>
  );
};
