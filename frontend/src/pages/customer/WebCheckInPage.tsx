import React, { useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { useMutation } from '@tanstack/react-query';
import { bookingApi } from '../../api/bookingApi';
import { checkinApi } from '../../api/checkinApi';
import { BookingDetail } from '../../types';
import {
  CheckCircle,
  AlertCircle,
  Luggage,
  ShieldCheck,
  Search,
  Plane,
  ArrowRight
} from 'lucide-react';

export const WebCheckInPage: React.FC = () => {
  const navigate = useNavigate();

  // Search form
  const [pnr, setPnr] = useState('KL82M9');
  const [lastName, setLastName] = useState('Taylor');
  const [booking, setBooking] = useState<BookingDetail | null>(null);
  const [searchError, setSearchError] = useState<string | null>(null);

  // Check-in state
  const [selectedPassengerId, setSelectedPassengerId] = useState<number | null>(null);
  const [baggageCount, setBaggageCount] = useState(1);
  const [baggageWeight, setBaggageWeight] = useState(20);
  const [hazmatAcknowledged, setHazmatAcknowledged] = useState(false);
  const [checkInError, setCheckInError] = useState<string | null>(null);

  // 1. Search Booking Mutation
  const searchMutation = useMutation({
    mutationFn: () => bookingApi.getByPnr(pnr.trim().toUpperCase()),
    onSuccess: (data) => {
      setSearchError(null);
      setBooking(data);
      if (data.passengers && data.passengers.length > 0) {
        setSelectedPassengerId(data.passengers[0].id ?? null);
      }
    },
    onError: (err: any) => {
      setBooking(null);
      setSearchError(err.response?.data?.message || 'No reservation found for the given PNR code.');
    },
  });

  // 2. Perform Check-in Mutation
  const checkInMutation = useMutation({
    mutationFn: async () => {
      if (!booking || !selectedPassengerId) throw new Error('Missing booking context');
      const flightId = booking.flights[0]?.id;
      if (!flightId) throw new Error('No flight segment available');

      return await checkinApi.checkIn({
        pnr: booking.pnr,
        flightId,
        passengerId: selectedPassengerId,
        baggageCount,
        baggageWeightKg: baggageWeight,
      });
    },
    onSuccess: () => {
      navigate(`/boarding-pass/${booking?.pnr}`);
    },
    onError: (err: any) => {
      setCheckInError(err.response?.data?.message || 'Check-in failed. Please verify flight departure time.');
    },
  });

  const handleSearch = (e: React.FormEvent) => {
    e.preventDefault();
    if (!pnr.trim()) return;
    searchMutation.mutate();
  };

  const handleCheckInSubmit = (e: React.FormEvent) => {
    e.preventDefault();
    if (!hazmatAcknowledged) {
      setCheckInError('Please confirm the aviation safety and hazardous materials declaration.');
      return;
    }
    setCheckInError(null);
    checkInMutation.mutate();
  };

  return (
    <div className="max-w-4xl mx-auto px-4 sm:px-6 lg:px-8 py-10 space-y-8">
      <div>
        <h1 className="text-2xl font-black text-slate-900">Online Flight Check-In</h1>
        <p className="text-xs text-slate-500 mt-1">
          Available 24 hours up to 45 minutes prior to scheduled departure. Instant digital boarding pass issuance.
        </p>
      </div>

      {/* Step 1: PNR Lookup */}
      <div className="bg-white rounded-3xl p-6 sm:p-8 border border-slate-200 shadow-sm space-y-6">
        <h2 className="text-sm font-bold text-slate-900 flex items-center space-x-2">
          <Search className="w-4 h-4 text-sky-600" />
          <span>Retrieve Your Itinerary</span>
        </h2>

        <form onSubmit={handleSearch} className="grid grid-cols-1 sm:grid-cols-3 gap-4">
          <div>
            <label className="block text-[11px] font-bold uppercase tracking-wider text-slate-500 mb-1">
              Booking Reference (PNR)
            </label>
            <input
              type="text"
              required
              maxLength={6}
              value={pnr}
              onChange={(e) => setPnr(e.target.value.toUpperCase())}
              placeholder="e.g. KL82M9"
              className="w-full px-3 py-2 bg-slate-50 border border-slate-200 rounded-xl text-xs font-mono font-black uppercase outline-none focus:border-sky-500"
            />
          </div>

          <div>
            <label className="block text-[11px] font-bold uppercase tracking-wider text-slate-500 mb-1">
              Passenger Last Name
            </label>
            <input
              type="text"
              required
              value={lastName}
              onChange={(e) => setLastName(e.target.value)}
              placeholder="e.g. Taylor"
              className="w-full px-3 py-2 bg-slate-50 border border-slate-200 rounded-xl text-xs font-semibold outline-none focus:border-sky-500"
            />
          </div>

          <div className="flex items-end">
            <button
              type="submit"
              disabled={searchMutation.isPending}
              className="w-full py-2.5 bg-slate-900 hover:bg-slate-800 disabled:bg-slate-400 text-white rounded-xl text-xs font-bold transition flex items-center justify-center space-x-2"
            >
              <Search className="w-3.5 h-3.5" />
              <span>{searchMutation.isPending ? 'Locating...' : 'Find Flight'}</span>
            </button>
          </div>
        </form>

        {searchError && (
          <div className="p-3 bg-rose-50 border border-rose-200 rounded-xl text-rose-700 text-xs font-semibold flex items-center space-x-2">
            <AlertCircle className="w-4 h-4 flex-shrink-0" />
            <span>{searchError}</span>
          </div>
        )}
      </div>

      {/* Step 2: Passenger & Flight Details */}
      {booking && (
        <form onSubmit={handleCheckInSubmit} className="space-y-6">
          {checkInError && (
            <div className="p-4 bg-rose-50 border border-rose-200 rounded-2xl text-rose-700 text-xs font-semibold flex items-center space-x-2">
              <AlertCircle className="w-5 h-5 flex-shrink-0" />
              <span>{checkInError}</span>
            </div>
          )}

          {/* Flight Segment Summary */}
          <div className="bg-slate-900 text-white rounded-3xl p-6 shadow-xl space-y-4">
            <div className="flex justify-between items-center border-b border-slate-800 pb-3">
              <span className="font-mono text-xs font-bold text-sky-400">
                PNR: {booking.pnr} &bull; Status: {booking.bookingStatus}
              </span>
              <span className="px-2.5 py-0.5 rounded-full bg-sky-500/20 text-sky-300 text-[10px] font-bold">
                Ready for Web Check-In
              </span>
            </div>

            {booking.flights.map((seg, idx) => (
              <div key={idx} className="flex items-center justify-between">
                <div>
                  <span className="text-[10px] font-bold uppercase tracking-wider text-slate-400">Flight</span>
                  <p className="font-black text-lg text-white">{seg.flightNumber}</p>
                </div>
                <div className="text-center">
                  <span className="text-2xl font-black">{seg.originIata}</span>
                  <Plane className="w-4 h-4 mx-auto my-0.5 text-sky-400 inline-block rotate-90" />
                  <span className="text-2xl font-black ml-2">{seg.destinationIata}</span>
                </div>
                <div className="text-right">
                  <span className="text-[10px] font-bold uppercase tracking-wider text-slate-400">Departure</span>
                  <p className="font-mono text-xs font-bold text-slate-200">
                    {new Date(seg.scheduledDepartureTime).toLocaleTimeString([], { hour: '2-digit', minute: '2-digit' })}
                  </p>
                </div>
              </div>
            ))}
          </div>

          {/* Passenger Selection */}
          <div className="bg-white rounded-3xl p-6 border border-slate-200 shadow-sm space-y-4">
            <h3 className="text-sm font-bold text-slate-900">Select Passenger to Check-In</h3>
            <div className="space-y-2">
              {booking.passengers.map((p) => (
                <label
                  key={p.id ?? p.firstName}
                  className={`flex items-center justify-between p-3.5 rounded-2xl border cursor-pointer transition ${
                    selectedPassengerId === (p.id ?? null)
                      ? 'border-sky-500 bg-sky-50/50 text-slate-900'
                      : 'border-slate-200 text-slate-600 hover:border-slate-300'
                  }`}
                >
                  <div className="flex items-center space-x-3">
                    <input
                      type="radio"
                      name="passengerSelect"
                      checked={selectedPassengerId === (p.id ?? null)}
                      onChange={() => setSelectedPassengerId(p.id ?? null)}
                      className="text-sky-600 focus:ring-sky-500"
                    />
                    <div>
                      <p className="font-bold text-xs">{p.title} {p.firstName} {p.lastName}</p>
                      <span className="text-[10px] text-slate-500 uppercase">{p.passengerType}</span>
                    </div>
                  </div>
                  <span className="text-xs font-mono font-bold bg-slate-100 px-2.5 py-1 rounded-lg">
                    Passport: {p.passportNumber || 'ID on File'}
                  </span>
                </label>
              ))}
            </div>
          </div>

          {/* Baggage Declaration */}
          <div className="bg-white rounded-3xl p-6 border border-slate-200 shadow-sm space-y-4">
            <h3 className="text-sm font-bold text-slate-900 flex items-center space-x-2">
              <Luggage className="w-4 h-4 text-sky-600" />
              <span>Checked Baggage Declaration</span>
            </h3>

            <div className="grid grid-cols-1 sm:grid-cols-2 gap-4">
              <div>
                <label className="block text-[11px] font-bold uppercase tracking-wider text-slate-500 mb-1">
                  Checked Bags Count
                </label>
                <select
                  value={baggageCount}
                  onChange={(e) => setBaggageCount(Number(e.target.value))}
                  className="w-full px-3 py-2 bg-slate-50 border border-slate-200 rounded-xl text-xs font-bold outline-none focus:border-sky-500"
                >
                  <option value={0}>0 Bags (Cabin luggage only)</option>
                  <option value={1}>1 Checked Bag (Included)</option>
                  <option value={2}>2 Checked Bags</option>
                  <option value={3}>3 Checked Bags</option>
                </select>
              </div>

              <div>
                <label className="block text-[11px] font-bold uppercase tracking-wider text-slate-500 mb-1">
                  Estimated Total Weight (KG)
                </label>
                <input
                  type="number"
                  min={0}
                  max={90}
                  value={baggageWeight}
                  onChange={(e) => setBaggageWeight(Number(e.target.value))}
                  className="w-full px-3 py-2 bg-slate-50 border border-slate-200 rounded-xl text-xs font-bold outline-none focus:border-sky-500"
                />
              </div>
            </div>
          </div>

          {/* Hazmat Acknowledgement */}
          <div className="bg-amber-50/60 border border-amber-200 rounded-3xl p-6 space-y-3">
            <h4 className="text-xs font-bold text-amber-900 flex items-center space-x-2">
              <ShieldCheck className="w-4 h-4 text-amber-600" />
              <span>Aviation Hazardous Materials Declaration</span>
            </h4>
            <p className="text-[11px] text-amber-800 leading-relaxed">
              Federal Aviation Administration (FAA) & ICAO regulations strictly prohibit flammable liquids,
              corrosives, explosives, aerosol cans, and loose lithium batteries in checked baggage.
            </p>
            <label className="flex items-center space-x-2.5 pt-2 cursor-pointer">
              <input
                type="checkbox"
                checked={hazmatAcknowledged}
                onChange={(e) => setHazmatAcknowledged(e.target.checked)}
                className="w-4 h-4 text-sky-600 rounded border-amber-300 focus:ring-sky-500"
              />
              <span className="text-xs font-bold text-amber-950">
                I certify that I have read and comply with the dangerous goods regulations.
              </span>
            </label>
          </div>

          {/* Submit Action */}
          <button
            type="submit"
            disabled={checkInMutation.isPending}
            className="w-full py-3.5 bg-sky-600 hover:bg-sky-500 disabled:bg-slate-400 text-white rounded-2xl text-xs font-black shadow-lg shadow-sky-600/20 transition uppercase tracking-wider flex items-center justify-center space-x-2"
          >
            <CheckCircle className="w-4 h-4" />
            <span>{checkInMutation.isPending ? 'Generating Boarding Pass...' : 'Complete Check-In & Get Boarding Pass'}</span>
            <ArrowRight className="w-4 h-4" />
          </button>
        </form>
      )}
    </div>
  );
};
