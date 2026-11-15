import React, { useState } from 'react';
import { useSearchParams, useNavigate } from 'react-router-dom';
import { useQuery, useMutation } from '@tanstack/react-query';
import { flightApi } from '../../api/flightApi';
import { bookingApi } from '../../api/bookingApi';
import { Flight, CabinClass, Passenger, SeatMapItem } from '../../types';
import { LoadingSpinner } from '../../components/common/LoadingSpinner';
import {
  Plane,
  User,
  ShieldCheck,
  CheckCircle,
  X,
  CreditCard,
  AlertCircle
} from 'lucide-react';

export const BookingCheckoutPage: React.FC = () => {
  const [searchParams] = useSearchParams();
  const navigate = useNavigate();

  const flightId = Number(searchParams.get('flightId'));
  const cabinClass = (searchParams.get('cabinClass') as CabinClass) || 'ECONOMY';
  const passengerCount = Math.max(1, Number(searchParams.get('passengers')) || 1);

  const [contactEmail, setContactEmail] = useState('');
  const [contactPhone, setContactPhone] = useState('');
  const [errorMessage, setErrorMessage] = useState<string | null>(null);

  // Initialize passengers state
  const [passengers, setPassengers] = useState<Passenger[]>(() =>
    Array.from({ length: passengerCount }, () => ({
      title: 'MR',
      firstName: '',
      lastName: '',
      dateOfBirth: '1995-05-15',
      gender: 'MALE',
      passportNumber: '',
      nationality: 'US',
      passengerType: 'ADULT',
    }))
  );

  // Seat selection modal state
  const [activePassengerIndex, setActivePassengerIndex] = useState<number | null>(null);

  // Fetch flight details
  const { data: flight, isLoading: isLoadingFlight } = useQuery<Flight>({
    queryKey: ['flight', flightId],
    queryFn: () => flightApi.getById(flightId),
    enabled: !!flightId,
  });

  // Fetch seat map when seat modal is opened
  const { data: seatMap, isLoading: isLoadingSeats } = useQuery<SeatMapItem[]>({
    queryKey: ['seatMap', flightId],
    queryFn: () => bookingApi.getSeatMap(flightId),
    enabled: !!flightId && activePassengerIndex !== null,
  });

  // Lock seat mutation
  const lockSeatMutation = useMutation({
    mutationFn: ({ seatId, passengerIdx }: { seatId: number; passengerIdx: number }) =>
      bookingApi.lockSeat(flightId, seatId, passengerIdx + 1),
    onSuccess: (res, vars) => {
      const updated = [...passengers];
      updated[vars.passengerIdx] = {
        ...updated[vars.passengerIdx],
        selectedSeatId: res.seatId,
        selectedSeatNumber: res.seatNumber,
      };
      setPassengers(updated);
      setActivePassengerIndex(null);
    },
    onError: (err: any) => {
      setErrorMessage(err.response?.data?.message || 'Seat is already locked or occupied');
    },
  });

  // Create & Confirm Booking mutation
  const bookingMutation = useMutation({
    mutationFn: async () => {
      // 1. Create booking
      const created = await bookingApi.create({
        flightIds: [flightId],
        cabinClass,
        contactEmail,
        contactPhone,
        passengers,
      });
      // 2. Instant confirmation
      await bookingApi.confirm(created.pnr);
      return created;
    },
    onSuccess: (created) => {
      navigate(`/booking/confirmation/${created.pnr}`);
    },
    onError: (err: any) => {
      setErrorMessage(err.response?.data?.message || 'Failed to complete booking');
    },
  });

  const handlePassengerChange = (index: number, field: keyof Passenger, value: any) => {
    const updated = [...passengers];
    updated[index] = { ...updated[index], [field]: value };
    setPassengers(updated);
  };

  const calculateTotalFare = () => {
    if (!flight) return 0;
    const classMultiplier =
      cabinClass === 'FIRST' ? 4.0 : cabinClass === 'BUSINESS' ? 2.5 : cabinClass === 'PREMIUM_ECONOMY' ? 1.4 : 1.0;
    const baseTotal = Math.round(flight.baseFare * classMultiplier) * passengerCount;

    // Surcharges for seat selection
    let seatSurcharges = 0;
    passengers.forEach((p) => {
      if (p.selectedSeatNumber && p.selectedSeatNumber.startsWith('10')) {
        seatSurcharges += 25; // Example emergency exit surcharge
      }
    });

    return baseTotal + seatSurcharges;
  };

  const handleCheckoutSubmit = (e: React.FormEvent) => {
    e.preventDefault();
    setErrorMessage(null);
    bookingMutation.mutate();
  };

  if (isLoadingFlight || !flight) {
    return <LoadingSpinner text="Retrieving flight checkout details..." />;
  }

  return (
    <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-8 space-y-8">
      {/* Header */}
      <div className="border-b border-slate-200 pb-4">
        <h1 className="text-2xl font-black text-slate-900">Passenger Details & Seat Reservation</h1>
        <p className="text-xs text-slate-500 mt-1">
          Complete passenger manifest and select physical aircraft seats for flight {flight.flightNumber}
        </p>
      </div>

      {errorMessage && (
        <div className="p-4 bg-rose-50 border border-rose-200 rounded-2xl flex items-center space-x-3 text-rose-700 text-xs font-semibold">
          <AlertCircle className="w-5 h-5 flex-shrink-0" />
          <span>{errorMessage}</span>
        </div>
      )}

      <form onSubmit={handleCheckoutSubmit} className="grid grid-cols-1 lg:grid-cols-3 gap-8">
        {/* Left 2 Cols: Passenger Forms & Seat Assignment */}
        <div className="lg:col-span-2 space-y-6">
          {/* Passenger Cards */}
          {passengers.map((passenger, idx) => (
            <div key={idx} className="bg-white rounded-3xl p-6 border border-slate-200 shadow-sm space-y-4">
              <div className="flex justify-between items-center border-b border-slate-100 pb-3">
                <div className="flex items-center space-x-2">
                  <User className="w-4 h-4 text-sky-600" />
                  <h3 className="text-sm font-bold text-slate-800">
                    Passenger {idx + 1} ({passenger.passengerType})
                  </h3>
                </div>

                {passenger.selectedSeatNumber ? (
                  <span className="text-xs font-mono font-bold px-3 py-1 bg-emerald-50 text-emerald-700 border border-emerald-200 rounded-full flex items-center space-x-1">
                    <CheckCircle className="w-3.5 h-3.5" />
                    <span>Seat {passenger.selectedSeatNumber}</span>
                  </span>
                ) : (
                  <button
                    type="button"
                    onClick={() => setActivePassengerIndex(idx)}
                    className="text-xs font-bold px-3 py-1.5 bg-sky-50 text-sky-700 hover:bg-sky-100 rounded-xl transition"
                  >
                    Select Seat
                  </button>
                )}
              </div>

              <div className="grid grid-cols-1 sm:grid-cols-3 gap-4">
                <div>
                  <label className="block text-[11px] font-bold uppercase tracking-wider text-slate-500 mb-1">Title</label>
                  <select
                    value={passenger.title}
                    onChange={(e) => handlePassengerChange(idx, 'title', e.target.value)}
                    className="w-full px-3 py-2 bg-slate-50 border border-slate-200 rounded-xl text-xs font-semibold outline-none"
                  >
                    <option value="MR">Mr.</option>
                    <option value="MRS">Mrs.</option>
                    <option value="MS">Ms.</option>
                    <option value="DR">Dr.</option>
                  </select>
                </div>

                <div>
                  <label className="block text-[11px] font-bold uppercase tracking-wider text-slate-500 mb-1">
                    First Name
                  </label>
                  <input
                    type="text"
                    required
                    value={passenger.firstName}
                    onChange={(e) => handlePassengerChange(idx, 'firstName', e.target.value)}
                    placeholder="e.g. John"
                    className="w-full px-3 py-2 bg-slate-50 border border-slate-200 rounded-xl text-xs font-semibold outline-none"
                  />
                </div>

                <div>
                  <label className="block text-[11px] font-bold uppercase tracking-wider text-slate-500 mb-1">
                    Last Name
                  </label>
                  <input
                    type="text"
                    required
                    value={passenger.lastName}
                    onChange={(e) => handlePassengerChange(idx, 'lastName', e.target.value)}
                    placeholder="e.g. Doe"
                    className="w-full px-3 py-2 bg-slate-50 border border-slate-200 rounded-xl text-xs font-semibold outline-none"
                  />
                </div>
              </div>

              <div className="grid grid-cols-1 sm:grid-cols-3 gap-4">
                <div>
                  <label className="block text-[11px] font-bold uppercase tracking-wider text-slate-500 mb-1">
                    Date of Birth
                  </label>
                  <input
                    type="date"
                    required
                    value={passenger.dateOfBirth}
                    onChange={(e) => handlePassengerChange(idx, 'dateOfBirth', e.target.value)}
                    className="w-full px-3 py-2 bg-slate-50 border border-slate-200 rounded-xl text-xs font-semibold outline-none"
                  />
                </div>

                <div>
                  <label className="block text-[11px] font-bold uppercase tracking-wider text-slate-500 mb-1">
                    Passport / ID Number
                  </label>
                  <input
                    type="text"
                    required
                    value={passenger.passportNumber}
                    onChange={(e) => handlePassengerChange(idx, 'passportNumber', e.target.value)}
                    placeholder="e.g. P12345678"
                    className="w-full px-3 py-2 bg-slate-50 border border-slate-200 rounded-xl text-xs font-semibold outline-none font-mono"
                  />
                </div>

                <div>
                  <label className="block text-[11px] font-bold uppercase tracking-wider text-slate-500 mb-1">
                    Nationality
                  </label>
                  <input
                    type="text"
                    required
                    value={passenger.nationality}
                    onChange={(e) => handlePassengerChange(idx, 'nationality', e.target.value)}
                    placeholder="e.g. American"
                    className="w-full px-3 py-2 bg-slate-50 border border-slate-200 rounded-xl text-xs font-semibold outline-none"
                  />
                </div>
              </div>
            </div>
          ))}

          {/* Contact Information */}
          <div className="bg-white rounded-3xl p-6 border border-slate-200 shadow-sm space-y-4">
            <h3 className="text-sm font-bold text-slate-800 flex items-center space-x-2">
              <ShieldCheck className="w-4 h-4 text-sky-600" />
              <span>Booking Confirmation Contact</span>
            </h3>

            <div className="grid grid-cols-1 sm:grid-cols-2 gap-4">
              <div>
                <label className="block text-[11px] font-bold uppercase tracking-wider text-slate-500 mb-1">
                  Email Address
                </label>
                <input
                  type="email"
                  required
                  value={contactEmail}
                  onChange={(e) => setContactEmail(e.target.value)}
                  placeholder="name@example.com"
                  className="w-full px-3 py-2 bg-slate-50 border border-slate-200 rounded-xl text-xs font-semibold outline-none"
                />
              </div>

              <div>
                <label className="block text-[11px] font-bold uppercase tracking-wider text-slate-500 mb-1">
                  Phone Number
                </label>
                <input
                  type="tel"
                  required
                  value={contactPhone}
                  onChange={(e) => setContactPhone(e.target.value)}
                  placeholder="+1 555-0199"
                  className="w-full px-3 py-2 bg-slate-50 border border-slate-200 rounded-xl text-xs font-semibold outline-none"
                />
              </div>
            </div>
          </div>
        </div>

        {/* Right Col: Flight Summary & Fare Breakdown */}
        <div className="space-y-6">
          <div className="bg-slate-900 text-white rounded-3xl p-6 shadow-xl space-y-6">
            <div className="flex justify-between items-start">
              <div>
                <span className="font-mono font-black text-2xl text-sky-400">{flight.flightNumber}</span>
                <p className="text-xs text-slate-400">{flight.airlineName}</p>
              </div>
              <span className="px-2.5 py-1 rounded-full bg-slate-800 text-slate-300 text-xs font-mono font-bold">
                {cabinClass}
              </span>
            </div>

            <div className="flex justify-between items-center py-2 border-y border-slate-800">
              <div>
                <span className="font-mono text-xl font-bold">{flight.originIata}</span>
                <span className="block text-[10px] text-slate-400">{flight.originCity}</span>
              </div>
              <Plane className="w-5 h-5 text-sky-400 transform rotate-90" />
              <div className="text-right">
                <span className="font-mono text-xl font-bold">{flight.destinationIata}</span>
                <span className="block text-[10px] text-slate-400">{flight.destinationCity}</span>
              </div>
            </div>

            <div className="space-y-2 text-xs">
              <div className="flex justify-between text-slate-400">
                <span>Base Fare ({passengerCount}x {cabinClass})</span>
                <span className="font-mono text-white">
                  ${Math.round(flight.baseFare * (cabinClass === 'FIRST' ? 4 : cabinClass === 'BUSINESS' ? 2.5 : 1)) * passengerCount}
                </span>
              </div>

              <div className="flex justify-between text-slate-400">
                <span>Taxes & Airport Facility Charges</span>
                <span className="font-mono text-emerald-400">Included</span>
              </div>

              <div className="pt-3 border-t border-slate-800 flex justify-between items-baseline">
                <span className="text-sm font-bold">Total Amount Due</span>
                <span className="text-2xl font-black font-mono text-sky-400">
                  ${calculateTotalFare()} USD
                </span>
              </div>
            </div>

            <button
              type="submit"
              disabled={bookingMutation.isPending}
              className="w-full py-3 bg-sky-500 hover:bg-sky-400 disabled:bg-slate-700 text-white rounded-xl text-xs font-black shadow-lg shadow-sky-500/20 transition flex items-center justify-center space-x-2 uppercase tracking-wider"
            >
              <CreditCard className="w-4 h-4" />
              <span>{bookingMutation.isPending ? 'Reserving...' : 'Confirm & Reserve'}</span>
            </button>
          </div>
        </div>
      </form>

      {/* Seat Selection Modal */}
      {activePassengerIndex !== null && (
        <div className="fixed inset-0 bg-slate-900/70 backdrop-blur-xs flex items-center justify-center p-4 z-50">
          <div className="bg-white rounded-3xl max-w-xl w-full p-6 shadow-2xl space-y-6 max-h-[85vh] overflow-y-auto">
            <div className="flex justify-between items-center border-b border-slate-100 pb-3">
              <div>
                <h3 className="text-base font-black text-slate-900">
                  Select Seat: Passenger {activePassengerIndex + 1}
                </h3>
                <p className="text-xs text-slate-500">
                  Physical cabin layout on {flight.aircraftModel} ({flight.aircraftRegistration})
                </p>
              </div>
              <button
                type="button"
                onClick={() => setActivePassengerIndex(null)}
                className="p-1 rounded-full text-slate-400 hover:text-slate-600 hover:bg-slate-100"
              >
                <X className="w-5 h-5" />
              </button>
            </div>

            {isLoadingSeats ? (
              <LoadingSpinner text="Loading interactive seat grid..." />
            ) : !seatMap || seatMap.length === 0 ? (
              <p className="text-xs text-slate-500 text-center py-6">No seat configuration loaded for this airframe.</p>
            ) : (
              <div className="space-y-4">
                {/* Seat Legend */}
                <div className="flex justify-center space-x-4 text-[11px] font-semibold text-slate-600">
                  <div className="flex items-center space-x-1.5">
                    <span className="w-3.5 h-3.5 rounded bg-emerald-100 border border-emerald-400" />
                    <span>Available</span>
                  </div>
                  <div className="flex items-center space-x-1.5">
                    <span className="w-3.5 h-3.5 rounded bg-amber-100 border border-amber-400" />
                    <span>Locked (10m)</span>
                  </div>
                  <div className="flex items-center space-x-1.5">
                    <span className="w-3.5 h-3.5 rounded bg-slate-300 border border-slate-400" />
                    <span>Occupied</span>
                  </div>
                </div>

                {/* Seat Grid */}
                <div className="grid grid-cols-6 gap-2 p-4 bg-slate-50 rounded-2xl border border-slate-200">
                  {seatMap.map((seat) => {
                    const isAvailable = seat.status === 'AVAILABLE';
                    return (
                      <button
                        key={seat.seatId}
                        type="button"
                        disabled={!isAvailable}
                        onClick={() =>
                          lockSeatMutation.mutate({
                            seatId: seat.seatId,
                            passengerIdx: activePassengerIndex,
                          })
                        }
                        className={`p-2 rounded-xl text-xs font-mono font-bold border transition flex flex-col items-center justify-center ${
                          seat.status === 'OCCUPIED'
                            ? 'bg-slate-200 border-slate-300 text-slate-400 cursor-not-allowed'
                            : seat.status === 'LOCKED'
                            ? 'bg-amber-50 border-amber-300 text-amber-700 cursor-not-allowed'
                            : 'bg-white border-emerald-300 text-slate-800 hover:bg-emerald-500 hover:text-white shadow-xs cursor-pointer'
                        }`}
                      >
                        <span>{seat.seatNumber}</span>
                        {seat.seatPrice > 0 && <span className="text-[9px] text-sky-600 font-bold">+$25</span>}
                      </button>
                    );
                  })}
                </div>
              </div>
            )}
          </div>
        </div>
      )}
    </div>
  );
};
