import React, { useState } from 'react';
import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query';
import { airportApi } from '../../api/airportApi';
import { Airport, Gate, Runway, GateStatus } from '../../types';
import { LoadingSpinner } from '../../components/common/LoadingSpinner';
import { Search } from 'lucide-react';

export const AirportFacilitiesPage: React.FC = () => {
  const queryClient = useQueryClient();
  const [searchQuery, setSearchQuery] = useState('');
  const [selectedAirport, setSelectedAirport] = useState<Airport | null>(null);

  const { data: airportsData, isLoading: isLoadingAirports } = useQuery({
    queryKey: ['airports', searchQuery],
    queryFn: () => (searchQuery ? airportApi.search(searchQuery) : airportApi.getAll(0, 50)),
  });

  const { data: gates, isLoading: isLoadingGates } = useQuery({
    queryKey: ['gates', selectedAirport?.id],
    queryFn: () => (selectedAirport ? airportApi.getGates(selectedAirport.id) : Promise.resolve([])),
    enabled: !!selectedAirport,
  });

  const { data: runways, isLoading: isLoadingRunways } = useQuery({
    queryKey: ['runways', selectedAirport?.id],
    queryFn: () => (selectedAirport ? airportApi.getRunways(selectedAirport.id) : Promise.resolve([])),
    enabled: !!selectedAirport,
  });

  const gateMutation = useMutation({
    mutationFn: ({ gateId, status }: { gateId: number; status: string }) =>
      airportApi.updateGateStatus(gateId, status),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['gates', selectedAirport?.id] });
    },
  });

  const airports = airportsData?.content || [];
  const currentAirport = selectedAirport || (airports.length > 0 ? airports[0] : null);

  const getGateStatusColor = (status: GateStatus) => {
    switch (status) {
      case 'AVAILABLE':
        return 'bg-emerald-50 text-emerald-700 border-emerald-200';
      case 'OCCUPIED':
        return 'bg-amber-50 text-amber-700 border-amber-200';
      case 'MAINTENANCE':
        return 'bg-rose-50 text-rose-700 border-rose-200';
      case 'CLOSED':
        return 'bg-slate-100 text-slate-700 border-slate-200';
    }
  };

  return (
    <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-8 space-y-8">
      {/* Header */}
      <div className="flex flex-col sm:flex-row justify-between items-start sm:items-center gap-4 border-b border-slate-200 pb-6">
        <div>
          <h1 className="text-2xl font-extrabold text-slate-900">Airport Facilities & Operations</h1>
          <p className="text-xs text-slate-500 mt-1">
            Real-time terminal gates, runway maintenance slots, and facility availability
          </p>
        </div>

        <div className="relative w-full sm:w-72">
          <Search className="w-4 h-4 text-slate-400 absolute left-3 top-3" />
          <input
            type="text"
            placeholder="Search JFK, London, LHR..."
            value={searchQuery}
            onChange={(e) => setSearchQuery(e.target.value)}
            className="w-full pl-9 pr-3 py-2 text-xs bg-white border border-slate-200 rounded-xl focus:ring-2 focus:ring-sky-500 outline-none shadow-sm"
          />
        </div>
      </div>

      {isLoadingAirports ? (
        <LoadingSpinner text="Loading airport network..." />
      ) : (
        <div className="grid grid-cols-1 lg:grid-cols-4 gap-8">
          {/* Airport Selector Sidebar */}
          <div className="space-y-3">
            <h3 className="text-xs font-bold uppercase tracking-wider text-slate-500">Airports Directory</h3>
            <div className="space-y-2 max-h-[700px] overflow-y-auto pr-1">
              {airports.map((airport) => (
                <div
                  key={airport.id}
                  onClick={() => setSelectedAirport(airport)}
                  className={`p-4 rounded-xl border transition cursor-pointer ${
                    currentAirport?.id === airport.id
                      ? 'bg-sky-50 border-sky-400 shadow-sm'
                      : 'bg-white border-slate-200 hover:border-slate-300'
                  }`}
                >
                  <div className="flex justify-between items-center">
                    <span className="font-mono font-bold text-base text-slate-900">{airport.iataCode}</span>
                    <span className="text-[10px] font-semibold px-2 py-0.5 rounded-full bg-slate-100 text-slate-600">
                      {airport.icaoCode}
                    </span>
                  </div>
                  <h4 className="font-semibold text-xs text-slate-800 mt-1 truncate">{airport.name}</h4>
                  <p className="text-[11px] text-slate-500">{airport.city}, {airport.country}</p>
                </div>
              ))}
            </div>
          </div>

          {/* Main Airport Facilities Display */}
          {currentAirport && (
            <div className="lg:col-span-3 space-y-8">
              {/* Airport Overview Card */}
              <div className="bg-slate-900 text-white rounded-2xl p-6 shadow-md flex flex-wrap justify-between items-center gap-4">
                <div>
                  <div className="flex items-center space-x-3">
                    <span className="text-3xl font-extrabold font-mono text-sky-400">{currentAirport.iataCode}</span>
                    <h2 className="text-lg font-bold text-white">{currentAirport.name}</h2>
                  </div>
                  <p className="text-xs text-slate-400 mt-1">
                    {currentAirport.city}, {currentAirport.country} &bull; Timezone: {currentAirport.timezone}
                  </p>
                </div>

                <div className="flex space-x-6 text-center">
                  <div>
                    <span className="block text-2xl font-black text-white">{currentAirport.terminalCount}</span>
                    <span className="text-[10px] uppercase font-bold text-slate-400">Terminals</span>
                  </div>
                  <div>
                    <span className="block text-2xl font-black text-white">{currentAirport.runwayCount}</span>
                    <span className="text-[10px] uppercase font-bold text-slate-400">Runways</span>
                  </div>
                </div>
              </div>

              {/* Gates Section */}
              <div className="bg-white rounded-2xl p-6 border border-slate-200 shadow-sm space-y-4">
                <div className="flex justify-between items-center">
                  <div>
                    <h3 className="text-base font-bold text-slate-900">Terminal Boarding Gates</h3>
                    <p className="text-xs text-slate-500">Live operational status and gate conflict controls</p>
                  </div>
                </div>

                {isLoadingGates ? (
                  <LoadingSpinner text="Querying gates..." />
                ) : (
                  <div className="grid grid-cols-2 sm:grid-cols-4 md:grid-cols-6 gap-3">
                    {(gates || []).map((gate: Gate) => (
                      <div
                        key={gate.id}
                        className={`p-3 rounded-xl border text-center space-y-2 transition ${getGateStatusColor(gate.status)}`}
                      >
                        <span className="text-xs font-semibold text-slate-500 block">{gate.terminalName}</span>
                        <span className="font-mono text-lg font-black block">{gate.gateNumber}</span>

                        <select
                          value={gate.status}
                          onChange={(e) => gateMutation.mutate({ gateId: gate.id, status: e.target.value })}
                          className="w-full text-[10px] font-bold bg-white/80 border border-slate-200 rounded px-1 py-1 outline-none"
                        >
                          <option value="AVAILABLE">Available</option>
                          <option value="OCCUPIED">Occupied</option>
                          <option value="MAINTENANCE">Maintenance</option>
                          <option value="CLOSED">Closed</option>
                        </select>
                      </div>
                    ))}
                  </div>
                )}
              </div>

              {/* Runways Section */}
              <div className="bg-white rounded-2xl p-6 border border-slate-200 shadow-sm space-y-4">
                <h3 className="text-base font-bold text-slate-900">Runway Infrastructure & Lengths</h3>
                {isLoadingRunways ? (
                  <LoadingSpinner text="Querying runways..." />
                ) : (
                  <div className="grid grid-cols-1 sm:grid-cols-2 gap-4">
                    {(runways || []).map((runway: Runway) => (
                      <div key={runway.id} className="p-4 rounded-xl border border-slate-200 bg-slate-50 flex justify-between items-center">
                        <div>
                          <span className="font-mono text-lg font-black text-slate-900">{runway.runwayIdentifier}</span>
                          <p className="text-xs text-slate-500 mt-0.5">
                            Length: {runway.lengthMeters} m &bull; Surface: {runway.surfaceType}
                          </p>
                        </div>
                        <span className="px-2.5 py-1 rounded-full text-xs font-bold bg-emerald-100 text-emerald-700">
                          {runway.status}
                        </span>
                      </div>
                    ))}
                  </div>
                )}
              </div>
            </div>
          )}
        </div>
      )}
    </div>
  );
};
