import React, { useState } from 'react';
import { useNavigate } from 'react-router-dom';
import {
  Plane,
  Users,
  Search,
  ArrowRightLeft,
  ShieldCheck,
  Clock,
  Award,
  Sparkles,
  MapPin
} from 'lucide-react';

export const HomePage: React.FC = () => {
  const navigate = useNavigate();

  const [tripType, setTripType] = useState<'ONE_WAY' | 'ROUND_TRIP'>('ROUND_TRIP');
  const [origin, setOrigin] = useState('JFK');
  const [destination, setDestination] = useState('LHR');
  const [departureDate, setDepartureDate] = useState('2026-09-15');
  const [returnDate, setReturnDate] = useState('2026-09-25');
  const [cabinClass, setCabinClass] = useState('ECONOMY');
  const [passengers, setPassengers] = useState(1);

  const handleSwapAirports = () => {
    const temp = origin;
    setOrigin(destination);
    setDestination(temp);
  };

  const handleSearch = (e: React.FormEvent) => {
    e.preventDefault();
    const query = new URLSearchParams({
      origin,
      destination,
      departureDate,
      tripType,
      cabinClass,
      passengers: passengers.toString(),
      ...(tripType === 'ROUND_TRIP' && { returnDate }),
    }).toString();

    navigate(`/search?${query}`);
  };

  const popularDestinations = [
    {
      city: 'London',
      airport: 'LHR',
      country: 'United Kingdom',
      price: '$480',
      image: 'https://images.unsplash.com/photo-1513635269975-59663e0ac1ad?auto=format&fit=crop&w=600&q=80',
    },
    {
      city: 'Tokyo',
      airport: 'HND',
      country: 'Japan',
      price: '$790',
      image: 'https://images.unsplash.com/photo-1503899036084-c55cdd92da26?auto=format&fit=crop&w=600&q=80',
    },
    {
      city: 'Paris',
      airport: 'CDG',
      country: 'France',
      price: '$520',
      image: 'https://images.unsplash.com/photo-1502602898657-3e91760cbb34?auto=format&fit=crop&w=600&q=80',
    },
    {
      city: 'Dubai',
      airport: 'DXB',
      country: 'United Arab Emirates',
      price: '$610',
      image: 'https://images.unsplash.com/photo-1512453979798-5ea266f8880c?auto=format&fit=crop&w=600&q=80',
    },
  ];

  return (
    <div className="space-y-16 pb-20">
      {/* Hero Section with Flight Search Engine */}
      <div className="relative bg-gradient-to-b from-slate-900 via-sky-950 to-slate-900 text-white pt-12 pb-24 px-4 sm:px-6 lg:px-8 overflow-hidden">
        <div className="absolute inset-0 opacity-10 bg-[radial-gradient(#38bdf8_1px,transparent_1px)] [background-size:16px_16px] pointer-events-none" />

        <div className="max-w-6xl mx-auto text-center space-y-4 relative z-10">
          <div className="inline-flex items-center space-x-2 px-3 py-1 rounded-full bg-sky-500/20 text-sky-300 border border-sky-500/30 text-xs font-semibold uppercase tracking-wider">
            <Sparkles className="w-3.5 h-3.5" />
            <span>Next-Generation Flight Operations & Travel</span>
          </div>

          <h1 className="text-4xl sm:text-5xl lg:text-6xl font-black tracking-tight text-white">
            Fly Seamlessly Across the Globe
          </h1>
          <p className="text-base sm:text-lg text-slate-300 max-w-2xl mx-auto font-light">
            Real-time schedule dispatch, transaction-safe seat selection, dynamic fares, and digital boarding passes.
          </p>
        </div>

        {/* Search Widget Card */}
        <div className="max-w-5xl mx-auto mt-10 relative z-20">
          <div className="bg-white rounded-3xl shadow-2xl p-6 sm:p-8 text-slate-900 border border-slate-100">
            {/* Trip Type Tabs */}
            <div className="flex flex-wrap items-center justify-between gap-4 pb-6 border-b border-slate-100">
              <div className="flex space-x-2 bg-slate-100 p-1 rounded-xl">
                <button
                  type="button"
                  onClick={() => setTripType('ROUND_TRIP')}
                  className={`px-4 py-2 rounded-lg text-xs font-bold uppercase tracking-wider transition ${
                    tripType === 'ROUND_TRIP'
                      ? 'bg-white text-sky-600 shadow-sm'
                      : 'text-slate-600 hover:text-slate-900'
                  }`}
                >
                  Round Trip
                </button>
                <button
                  type="button"
                  onClick={() => setTripType('ONE_WAY')}
                  className={`px-4 py-2 rounded-lg text-xs font-bold uppercase tracking-wider transition ${
                    tripType === 'ONE_WAY'
                      ? 'bg-white text-sky-600 shadow-sm'
                      : 'text-slate-600 hover:text-slate-900'
                  }`}
                >
                  One Way
                </button>
              </div>

              <div className="flex items-center space-x-4">
                <select
                  value={cabinClass}
                  onChange={(e) => setCabinClass(e.target.value)}
                  className="bg-slate-50 border border-slate-200 text-slate-700 text-xs font-semibold rounded-lg px-3 py-2 outline-none"
                >
                  <option value="ECONOMY">Economy</option>
                  <option value="PREMIUM_ECONOMY">Premium Economy</option>
                  <option value="BUSINESS">Business Class</option>
                  <option value="FIRST">First Class</option>
                </select>

                <div className="flex items-center space-x-2 bg-slate-50 border border-slate-200 rounded-lg px-3 py-1.5 text-xs text-slate-700">
                  <Users className="w-4 h-4 text-slate-400" />
                  <select
                    value={passengers}
                    onChange={(e) => setPassengers(Number(e.target.value))}
                    className="bg-transparent outline-none font-semibold cursor-pointer"
                  >
                    {[1, 2, 3, 4, 5, 6].map((num) => (
                      <option key={num} value={num}>
                        {num} Traveler{num > 1 ? 's' : ''}
                      </option>
                    ))}
                  </select>
                </div>
              </div>
            </div>

            {/* Main Form Fields */}
            <form onSubmit={handleSearch} className="mt-6 grid grid-cols-1 md:grid-cols-12 gap-4 items-center">
              {/* Origin */}
              <div className="md:col-span-3">
                <label className="block text-[11px] font-bold uppercase tracking-wider text-slate-500 mb-1">
                  Origin Airport
                </label>
                <div className="relative">
                  <div className="absolute inset-y-0 left-0 pl-3 flex items-center pointer-events-none">
                    <Plane className="h-4 w-4 text-sky-500" />
                  </div>
                  <input
                    type="text"
                    required
                    value={origin}
                    onChange={(e) => setOrigin(e.target.value.toUpperCase())}
                    maxLength={3}
                    placeholder="JFK"
                    className="w-full pl-9 pr-3 py-3 font-mono font-bold text-lg bg-slate-50 border border-slate-200 rounded-xl focus:ring-2 focus:ring-sky-500 outline-none"
                  />
                </div>
                <span className="text-[10px] text-slate-400 mt-1 block">e.g. JFK (New York)</span>
              </div>

              {/* Swap Button */}
              <div className="md:col-span-1 flex justify-center -my-2 md:my-0">
                <button
                  type="button"
                  onClick={handleSwapAirports}
                  className="p-2.5 rounded-full bg-slate-100 hover:bg-sky-50 hover:text-sky-600 text-slate-500 border border-slate-200 transition"
                  title="Swap Origin & Destination"
                >
                  <ArrowRightLeft className="w-4 h-4" />
                </button>
              </div>

              {/* Destination */}
              <div className="md:col-span-3">
                <label className="block text-[11px] font-bold uppercase tracking-wider text-slate-500 mb-1">
                  Destination Airport
                </label>
                <div className="relative">
                  <div className="absolute inset-y-0 left-0 pl-3 flex items-center pointer-events-none">
                    <MapPin className="h-4 w-4 text-rose-500" />
                  </div>
                  <input
                    type="text"
                    required
                    value={destination}
                    onChange={(e) => setDestination(e.target.value.toUpperCase())}
                    maxLength={3}
                    placeholder="LHR"
                    className="w-full pl-9 pr-3 py-3 font-mono font-bold text-lg bg-slate-50 border border-slate-200 rounded-xl focus:ring-2 focus:ring-sky-500 outline-none"
                  />
                </div>
                <span className="text-[10px] text-slate-400 mt-1 block">e.g. LHR (London)</span>
              </div>

              {/* Dates */}
              <div className={`md:col-span-${tripType === 'ROUND_TRIP' ? '3' : '3'} grid grid-cols-${tripType === 'ROUND_TRIP' ? '2' : '1'} gap-2`}>
                <div>
                  <label className="block text-[11px] font-bold uppercase tracking-wider text-slate-500 mb-1">
                    Departure
                  </label>
                  <div className="relative">
                    <input
                      type="date"
                      required
                      value={departureDate}
                      onChange={(e) => setDepartureDate(e.target.value)}
                      className="w-full px-3 py-3 text-xs font-semibold bg-slate-50 border border-slate-200 rounded-xl focus:ring-2 focus:ring-sky-500 outline-none"
                    />
                  </div>
                </div>

                {tripType === 'ROUND_TRIP' && (
                  <div>
                    <label className="block text-[11px] font-bold uppercase tracking-wider text-slate-500 mb-1">
                      Return
                    </label>
                    <div className="relative">
                      <input
                        type="date"
                        required
                        value={returnDate}
                        onChange={(e) => setReturnDate(e.target.value)}
                        className="w-full px-3 py-3 text-xs font-semibold bg-slate-50 border border-slate-200 rounded-xl focus:ring-2 focus:ring-sky-500 outline-none"
                      />
                    </div>
                  </div>
                )}
              </div>

              {/* Submit CTA */}
              <div className="md:col-span-2 pt-2 md:pt-4">
                <button
                  type="submit"
                  className="w-full py-4 bg-sky-600 hover:bg-sky-500 text-white rounded-xl font-bold shadow-lg shadow-sky-600/30 flex items-center justify-center space-x-2 transition"
                >
                  <Search className="w-5 h-5" />
                  <span>Search Flights</span>
                </button>
              </div>
            </form>
          </div>
        </div>
      </div>

      {/* Feature Highlights */}
      <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8">
        <div className="grid grid-cols-1 md:grid-cols-3 gap-8">
          <div className="bg-white p-6 rounded-2xl border border-slate-200 shadow-sm flex items-start space-x-4">
            <div className="p-3 bg-sky-50 text-sky-600 rounded-xl">
              <ShieldCheck className="w-6 h-6" />
            </div>
            <div>
              <h3 className="text-base font-bold text-slate-900">Guaranteed Seat Lock</h3>
              <p className="text-xs text-slate-600 mt-1">
                Pessimistic concurrency engine ensures zero double-booking while you finalize payment.
              </p>
            </div>
          </div>

          <div className="bg-white p-6 rounded-2xl border border-slate-200 shadow-sm flex items-start space-x-4">
            <div className="p-3 bg-emerald-50 text-emerald-600 rounded-xl">
              <Clock className="w-6 h-6" />
            </div>
            <div>
              <h3 className="text-base font-bold text-slate-900">Instant Digital Check-in</h3>
              <p className="text-xs text-slate-600 mt-1">
                Generate 2D-barcoded digital boarding passes right from your mobile or browser 24 hours prior.
              </p>
            </div>
          </div>

          <div className="bg-white p-6 rounded-2xl border border-slate-200 shadow-sm flex items-start space-x-4">
            <div className="p-3 bg-indigo-50 text-indigo-600 rounded-xl">
              <Award className="w-6 h-6" />
            </div>
            <div>
              <h3 className="text-base font-bold text-slate-900">Dynamic Multi-Fare Tiers</h3>
              <p className="text-xs text-slate-600 mt-1">
                Saver, Standard, and Flexible fare classes equipped with instant baggage and meal add-ons.
              </p>
            </div>
          </div>
        </div>
      </div>

      {/* Popular Flight Destinations */}
      <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8">
        <div className="flex justify-between items-end mb-8">
          <div>
            <h2 className="text-2xl font-extrabold text-slate-900">Popular Flight Destinations</h2>
            <p className="text-sm text-slate-600 mt-1">Discover non-stop routes served by premier partner carriers</p>
          </div>
        </div>

        <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-4 gap-6">
          {popularDestinations.map((dest) => (
            <div
              key={dest.city}
              className="group bg-white rounded-2xl overflow-hidden border border-slate-200 shadow-sm hover:shadow-lg transition cursor-pointer"
              onClick={() => {
                setDestination(dest.airport);
                window.scrollTo({ top: 0, behavior: 'smooth' });
              }}
            >
              <div className="h-44 overflow-hidden relative">
                <img
                  src={dest.image}
                  alt={dest.city}
                  className="w-full h-full object-cover group-hover:scale-105 transition duration-300"
                />
                <div className="absolute top-3 right-3 bg-slate-900/80 backdrop-blur-sm text-white px-2.5 py-1 rounded-full text-xs font-bold font-mono">
                  {dest.airport}
                </div>
              </div>
              <div className="p-4 flex justify-between items-center">
                <div>
                  <h4 className="font-bold text-slate-900">{dest.city}</h4>
                  <p className="text-xs text-slate-500">{dest.country}</p>
                </div>
                <div className="text-right">
                  <span className="text-[10px] text-slate-400 block uppercase font-semibold">From</span>
                  <span className="text-base font-extrabold text-sky-600">{dest.price}</span>
                </div>
              </div>
            </div>
          ))}
        </div>
      </div>
    </div>
  );
};
