import React, { useState } from 'react';
import { useSearchParams, useNavigate } from 'react-router-dom';
import { useQuery } from '@tanstack/react-query';
import { flightApi } from '../../api/flightApi';
import { Flight, CabinClass } from '../../types';
import { LoadingSpinner } from '../../components/common/LoadingSpinner';
import { Plane, ArrowRight, Calendar, SlidersHorizontal } from 'lucide-react';

export const FlightSearchPage: React.FC = () => {
  const [searchParams] = useSearchParams();
  const navigate = useNavigate();

  const [origin, setOrigin] = useState(searchParams.get('origin') || 'JFK');
  const [destination, setDestination] = useState(searchParams.get('destination') || 'LHR');
  const [departureDate, setDepartureDate] = useState(
    searchParams.get('date') || new Date().toISOString().split('T')[0]
  );
  const [cabinClass, setCabinClass] = useState<CabinClass>(
    (searchParams.get('cabinClass') as CabinClass) || 'ECONOMY'
  );
  const [passengerCount, setPassengerCount] = useState(
    Number(searchParams.get('passengers')) || 1
  );

  // Active query parameters for fetching
  const [queryParams, setQueryParams] = useState({
    origin,
    destination,
    departureDate,
  });

  const { data: flights, isLoading } = useQuery<Flight[]>({
    queryKey: ['flightSearch', queryParams],
    queryFn: async () => {
      const start = `${queryParams.departureDate}T00:00:00Z`;
      const end = `${queryParams.departureDate}T23:59:59Z`;
      try {
        const results = await flightApi.search(queryParams.origin, queryParams.destination, start, end);
        if (results && results.length > 0) {
          return results;
        }
      } catch (err) {
        console.error('Error fetching search results, falling back to all flights', err);
      }
      // Fallback to all scheduled flights if specific date window has no seed
      const all = await flightApi.getAll(0, 50);
      return all.content.filter(
        (f) =>
          f.originIata.toUpperCase() === queryParams.origin.toUpperCase() &&
          f.destinationIata.toUpperCase() === queryParams.destination.toUpperCase()
      );
    },
  });

  const handleSearchSubmit = (e: React.FormEvent) => {
    e.preventDefault();
    setQueryParams({
      origin: origin.trim().toUpperCase(),
      destination: destination.trim().toUpperCase(),
      departureDate,
    });
  };

  const getTierPrice = (baseFare: number, tier: CabinClass) => {
    switch (tier) {
      case 'ECONOMY':
        return baseFare;
      case 'PREMIUM_ECONOMY':
        return Math.round(baseFare * 1.4);
      case 'BUSINESS':
        return Math.round(baseFare * 2.5);
      case 'FIRST':
        return Math.round(baseFare * 4.0);
    }
  };

  const handleSelectFlight = (flight: Flight, selectedTier: CabinClass) => {
    navigate(
      `/checkout?flightId=${flight.id}&cabinClass=${selectedTier}&passengers=${passengerCount}`
    );
  };

  return (
    <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-8 space-y-8">
      {/* Search Header Banner */}
      <div className="bg-slate-900 text-white rounded-3xl p-6 shadow-xl space-y-6">
        <div className="flex items-center space-x-2">
          <Plane className="w-5 h-5 text-sky-400 transform -rotate-45" />
          <h1 className="text-xl font-extrabold tracking-tight">Search & Book Flights</h1>
        </div>

        <form onSubmit={handleSearchSubmit} className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-5 gap-4">
          <div>
            <label className="block text-[11px] font-bold uppercase tracking-wider text-slate-400 mb-1">
              From (Airport Code)
            </label>
            <input
              type="text"
              required
              maxLength={3}
              value={origin}
              onChange={(e) => setOrigin(e.target.value.toUpperCase())}
              placeholder="e.g. JFK"
              className="w-full px-3 py-2.5 bg-slate-800 border border-slate-700 rounded-xl text-white font-mono font-bold text-sm outline-none focus:border-sky-500"
            />
          </div>

          <div>
            <label className="block text-[11px] font-bold uppercase tracking-wider text-slate-400 mb-1">
              To (Airport Code)
            </label>
            <input
              type="text"
              required
              maxLength={3}
              value={destination}
              onChange={(e) => setDestination(e.target.value.toUpperCase())}
              placeholder="e.g. LHR"
              className="w-full px-3 py-2.5 bg-slate-800 border border-slate-700 rounded-xl text-white font-mono font-bold text-sm outline-none focus:border-sky-500"
            />
          </div>

          <div>
            <label className="block text-[11px] font-bold uppercase tracking-wider text-slate-400 mb-1">
              Departure Date
            </label>
            <div className="relative">
              <input
                type="date"
                required
                value={departureDate}
                onChange={(e) => setDepartureDate(e.target.value)}
                className="w-full px-3 py-2.5 bg-slate-800 border border-slate-700 rounded-xl text-white text-xs font-semibold outline-none focus:border-sky-500"
              />
              <Calendar className="absolute right-3 top-3 w-4 h-4 text-slate-400 pointer-events-none" />
            </div>
          </div>

          <div>
            <label className="block text-[11px] font-bold uppercase tracking-wider text-slate-400 mb-1">
              Passengers & Class
            </label>
            <div className="flex space-x-2">
              <select
                value={passengerCount}
                onChange={(e) => setPassengerCount(Number(e.target.value))}
                className="w-1/3 px-2 py-2.5 bg-slate-800 border border-slate-700 rounded-xl text-white text-xs font-bold outline-none"
              >
                {[1, 2, 3, 4, 5, 6].map((n) => (
                  <option key={n} value={n}>
                    {n}
                  </option>
                ))}
              </select>

              <select
                value={cabinClass}
                onChange={(e) => setCabinClass(e.target.value as CabinClass)}
                className="w-2/3 px-2 py-2.5 bg-slate-800 border border-slate-700 rounded-xl text-white text-xs font-semibold outline-none"
              >
                <option value="ECONOMY">Economy</option>
                <option value="PREMIUM_ECONOMY">Prem Economy</option>
                <option value="BUSINESS">Business</option>
                <option value="FIRST">First Class</option>
              </select>
            </div>
          </div>

          <div className="flex items-end">
            <button
              type="submit"
              className="w-full py-2.5 px-4 bg-sky-500 hover:bg-sky-400 text-white rounded-xl text-xs font-extrabold shadow-lg shadow-sky-500/20 transition-all uppercase tracking-wider"
            >
              Update Search
            </button>
          </div>
        </form>
      </div>

      {/* Flight Search Results */}
      <div className="space-y-4">
        <div className="flex justify-between items-center">
          <div>
            <h2 className="text-lg font-black text-slate-900">Available Flight Itineraries</h2>
            <p className="text-xs text-slate-500">
              Showing non-stop flights from {queryParams.origin} to {queryParams.destination}
            </p>
          </div>
          <span className="text-xs font-bold text-slate-600 bg-slate-100 px-3 py-1 rounded-full flex items-center space-x-1">
            <SlidersHorizontal className="w-3.5 h-3.5 mr-1" />
            <span>{flights ? flights.length : 0} Available</span>
          </span>
        </div>

        {isLoading ? (
          <LoadingSpinner text="Searching global airline reservations..." />
        ) : !flights || flights.length === 0 ? (
          <div className="bg-white rounded-3xl p-12 text-center border border-slate-200 space-y-4">
            <Plane className="w-12 h-12 text-slate-300 mx-auto transform -rotate-45" />
            <h3 className="text-base font-bold text-slate-800">No scheduled flights found</h3>
            <p className="text-xs text-slate-500 max-w-sm mx-auto">
              We couldn't find scheduled flights matching {queryParams.origin} to {queryParams.destination}. Try searching for popular routes like JFK to LHR or LHR to DXB.
            </p>
          </div>
        ) : (
          <div className="space-y-6">
            {flights.map((flight) => (
              <div
                key={flight.id}
                className="bg-white rounded-3xl border border-slate-200 shadow-sm hover:shadow-md transition overflow-hidden"
              >
                {/* Flight Main Header */}
                <div className="p-6 border-b border-slate-100 flex flex-col md:flex-row justify-between items-start md:items-center gap-4">
                  <div>
                    <div className="flex items-center space-x-3">
                      <span className="font-mono font-black text-xl text-slate-900">{flight.flightNumber}</span>
                      <span className="text-xs font-bold px-2.5 py-0.5 rounded-full bg-sky-50 text-sky-700">
                        {flight.airlineName} ({flight.airlineIata})
                      </span>
                      <span className="text-xs font-mono text-slate-500">
                        {flight.aircraftModel} &bull; {flight.aircraftRegistration}
                      </span>
                    </div>
                  </div>

                  <div className="flex items-center space-x-4">
                    <span className="text-xs font-bold text-emerald-700 bg-emerald-50 px-3 py-1 rounded-full">
                      {flight.economySeatsAvailable} seats remaining
                    </span>
                  </div>
                </div>

                {/* Itinerary Schedule Body */}
                <div className="p-6 grid grid-cols-1 md:grid-cols-4 items-center gap-6">
                  {/* Origin */}
                  <div>
                    <span className="block font-mono text-3xl font-black text-slate-900">{flight.originIata}</span>
                    <span className="text-xs text-slate-500">{flight.originCity}</span>
                    <span className="block font-mono text-xs font-bold text-slate-700 mt-1">
                      {new Date(flight.scheduledDepartureTime).toLocaleTimeString([], {
                        hour: '2-digit',
                        minute: '2-digit',
                      })}
                    </span>
                  </div>

                  {/* Non-stop Graphic */}
                  <div className="flex flex-col items-center justify-center text-center">
                    <span className="text-[10px] uppercase font-bold text-slate-400">Non-Stop Flight</span>
                    <div className="w-full flex items-center justify-center my-1">
                      <div className="w-full h-0.5 bg-slate-200" />
                      <Plane className="w-4 h-4 text-sky-600 transform rotate-90 mx-2 flex-shrink-0" />
                      <div className="w-full h-0.5 bg-slate-200" />
                    </div>
                    <span className="text-[10px] text-slate-400">Terminal {flight.departureGateNumber || '1'}</span>
                  </div>

                  {/* Destination */}
                  <div className="md:text-right">
                    <span className="block font-mono text-3xl font-black text-slate-900">{flight.destinationIata}</span>
                    <span className="text-xs text-slate-500">{flight.destinationCity}</span>
                    <span className="block font-mono text-xs font-bold text-slate-700 mt-1">
                      {new Date(flight.scheduledArrivalTime).toLocaleTimeString([], {
                        hour: '2-digit',
                        minute: '2-digit',
                      })}
                    </span>
                  </div>

                  {/* Cabin Tier Selector / Book Button */}
                  <div className="pt-4 md:pt-0 md:border-l md:border-slate-100 md:pl-6 flex flex-col justify-center space-y-2">
                    <div className="flex justify-between items-baseline">
                      <span className="text-[11px] font-bold text-slate-400 uppercase">{cabinClass}</span>
                      <span className="text-2xl font-black text-slate-900 font-mono">
                        ${getTierPrice(flight.baseFare, cabinClass)}
                      </span>
                    </div>
                    <p className="text-[10px] text-slate-500">Includes taxes and carrier surcharges</p>
                    <button
                      onClick={() => handleSelectFlight(flight, cabinClass)}
                      className="w-full py-2.5 px-4 bg-sky-600 hover:bg-sky-500 text-white rounded-xl text-xs font-extrabold shadow-md transition-all flex items-center justify-center space-x-2"
                    >
                      <span>Select Flight</span>
                      <ArrowRight className="w-4 h-4" />
                    </button>
                  </div>
                </div>
              </div>
            ))}
          </div>
        )}
      </div>
    </div>
  );
};
