import React from 'react';
import { useParams, Link } from 'react-router-dom';
import { useQuery } from '@tanstack/react-query';
import { bookingApi } from '../../api/bookingApi';
import { BookingDetail } from '../../types';
import { LoadingSpinner } from '../../components/common/LoadingSpinner';
import { CheckCircle2, Plane, User, ArrowRight, Printer } from 'lucide-react';

export const BookingConfirmationPage: React.FC = () => {
  const { pnr } = useParams<{ pnr: string }>();

  const { data: booking, isLoading } = useQuery<BookingDetail>({
    queryKey: ['bookingDetail', pnr],
    queryFn: () => (pnr ? bookingApi.getByPnr(pnr) : Promise.reject('No PNR provided')),
    enabled: !!pnr,
  });

  if (isLoading || !booking) {
    return <LoadingSpinner text="Retrieving confirmed booking itinerary..." />;
  }

  const flight = booking.flights && booking.flights.length > 0 ? booking.flights[0] : null;

  return (
    <div className="max-w-4xl mx-auto px-4 sm:px-6 lg:px-8 py-12 space-y-8">
      {/* Confirmation Banner */}
      <div className="bg-emerald-50 border border-emerald-200 rounded-3xl p-8 text-center space-y-3">
        <CheckCircle2 className="w-16 h-16 text-emerald-600 mx-auto" />
        <h1 className="text-2xl font-black text-slate-900">Reservation Confirmed!</h1>
        <p className="text-xs text-slate-600">
          Your reservation has been ticketed and recorded. A confirmation email was sent to{' '}
          <span className="font-semibold text-slate-900">{booking.contactEmail}</span>.
        </p>

        <div className="pt-2">
          <span className="text-[11px] font-bold uppercase tracking-wider text-slate-500 block">
            Booking Reference (PNR)
          </span>
          <span className="text-4xl font-black font-mono tracking-widest text-sky-600">
            {booking.pnr}
          </span>
        </div>
      </div>

      {/* Flight Details Card */}
      {flight && (
        <div className="bg-white rounded-3xl p-6 border border-slate-200 shadow-sm space-y-6">
          <div className="flex justify-between items-center border-b border-slate-100 pb-4">
            <div>
              <span className="font-mono text-xl font-black text-slate-900">{flight.flightNumber}</span>
              <p className="text-xs text-slate-500">{flight.airlineName}</p>
            </div>
            <span className="px-3 py-1 bg-emerald-50 text-emerald-700 text-xs font-bold rounded-full border border-emerald-200">
              {booking.bookingStatus}
            </span>
          </div>

          <div className="grid grid-cols-3 items-center text-center py-4 bg-slate-50 rounded-2xl">
            <div>
              <span className="block font-mono text-2xl font-black text-slate-900">{flight.originIata}</span>
              <span className="text-xs text-slate-500">{flight.originCity}</span>
              <span className="block text-xs font-bold text-slate-700 mt-1">
                {new Date(flight.scheduledDepartureTime).toLocaleTimeString([], { hour: '2-digit', minute: '2-digit' })}
              </span>
            </div>

            <div className="flex flex-col items-center">
              <Plane className="w-6 h-6 text-sky-600 transform rotate-90" />
              <span className="text-[10px] uppercase font-bold text-slate-400 mt-1">Confirmed</span>
            </div>

            <div>
              <span className="block font-mono text-2xl font-black text-slate-900">{flight.destinationIata}</span>
              <span className="text-xs text-slate-500">{flight.destinationCity}</span>
              <span className="block text-xs font-bold text-slate-700 mt-1">
                {new Date(flight.scheduledArrivalTime).toLocaleTimeString([], { hour: '2-digit', minute: '2-digit' })}
              </span>
            </div>
          </div>
        </div>
      )}

      {/* Passenger Manifest Card */}
      <div className="bg-white rounded-3xl p-6 border border-slate-200 shadow-sm space-y-4">
        <h3 className="text-sm font-bold text-slate-900 flex items-center space-x-2">
          <User className="w-4 h-4 text-sky-600" />
          <span>Ticketed Passengers</span>
        </h3>

        <div className="divide-y divide-slate-100">
          {booking.passengers.map((p, idx) => (
            <div key={p.id || idx} className="py-3 flex justify-between items-center">
              <div>
                <span className="font-bold text-sm text-slate-900">
                  {p.title} {p.firstName} {p.lastName}
                </span>
                <span className="block text-xs text-slate-500">
                  Passport: {p.passportNumber || 'N/A'} &bull; {p.nationality || 'Standard'}
                </span>
              </div>

              <div className="text-right">
                <span className="font-mono text-xs font-bold px-3 py-1 bg-sky-50 text-sky-700 rounded-full border border-sky-200">
                  Seat: {p.selectedSeatNumber || 'Assigned at Check-in'}
                </span>
              </div>
            </div>
          ))}
        </div>
      </div>

      {/* Action Buttons */}
      <div className="flex flex-col sm:flex-row justify-between items-center gap-4 pt-4">
        <Link
          to="/my-bookings"
          className="text-xs font-bold text-slate-600 hover:text-slate-900 flex items-center space-x-1"
        >
          <span>View in My Bookings</span>
          <ArrowRight className="w-4 h-4" />
        </Link>

        <div className="flex space-x-3">
          <button
            onClick={() => window.print()}
            className="px-4 py-2.5 bg-slate-100 hover:bg-slate-200 text-slate-700 rounded-xl text-xs font-bold flex items-center space-x-2 transition"
          >
            <Printer className="w-4 h-4" />
            <span>Print Itinerary</span>
          </button>

          <Link
            to="/checkin"
            className="px-6 py-2.5 bg-sky-600 hover:bg-sky-500 text-white rounded-xl text-xs font-bold shadow-md transition"
          >
            Web Check-in & Boarding Pass
          </Link>
        </div>
      </div>
    </div>
  );
};
