import React, { useState } from 'react';
import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query';
import { aircraftApi } from '../../api/aircraftApi';
import { Aircraft, Seat, AircraftStatus, CabinClass } from '../../types';
import { LoadingSpinner } from '../../components/common/LoadingSpinner';
import { Plane, Layers } from 'lucide-react';

export const FleetManagementPage: React.FC = () => {
  const queryClient = useQueryClient();
  const [selectedAircraft, setSelectedAircraft] = useState<Aircraft | null>(null);

  const { data: aircraftData, isLoading: isLoadingAircraft } = useQuery({
    queryKey: ['aircraft'],
    queryFn: () => aircraftApi.getAll(0, 50),
  });

  const { data: seats, isLoading: isLoadingSeats } = useQuery({
    queryKey: ['seats', selectedAircraft?.id],
    queryFn: () => (selectedAircraft ? aircraftApi.getSeats(selectedAircraft.id) : Promise.resolve([])),
    enabled: !!selectedAircraft,
  });

  const statusMutation = useMutation({
    mutationFn: ({ id, status }: { id: number; status: string }) =>
      aircraftApi.updateStatus(id, status),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['aircraft'] });
    },
  });

  const aircraftList = aircraftData?.content || [];
  const activeAircraft = selectedAircraft || (aircraftList.length > 0 ? aircraftList[0] : null);

  const getStatusBadge = (status: AircraftStatus) => {
    switch (status) {
      case 'AVAILABLE':
        return 'bg-emerald-100 text-emerald-800 border-emerald-200';
      case 'ASSIGNED':
        return 'bg-sky-100 text-sky-800 border-sky-200';
      case 'IN_FLIGHT':
        return 'bg-indigo-100 text-indigo-800 border-indigo-200';
      case 'MAINTENANCE':
        return 'bg-amber-100 text-amber-800 border-amber-200';
      case 'GROUNDED':
        return 'bg-rose-100 text-rose-800 border-rose-200';
      case 'RETIRED':
        return 'bg-slate-100 text-slate-800 border-slate-200';
    }
  };

  const getSeatColor = (cabinClass: CabinClass) => {
    switch (cabinClass) {
      case 'FIRST':
        return 'bg-purple-100 border-purple-300 text-purple-800';
      case 'BUSINESS':
        return 'bg-blue-100 border-blue-300 text-blue-800';
      case 'PREMIUM_ECONOMY':
        return 'bg-amber-100 border-amber-300 text-amber-800';
      case 'ECONOMY':
        return 'bg-slate-100 border-slate-300 text-slate-800';
    }
  };

  return (
    <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-8 space-y-8">
      {/* Header */}
      <div className="border-b border-slate-200 pb-6">
        <h1 className="text-2xl font-extrabold text-slate-900">Fleet & Airframe Inventory</h1>
        <p className="text-xs text-slate-500 mt-1">
          Carrier fleet configurations, airworthiness status, and multi-tier cabin seat maps
        </p>
      </div>

      {isLoadingAircraft ? (
        <LoadingSpinner text="Retrieving aircraft fleet..." />
      ) : (
        <div className="grid grid-cols-1 lg:grid-cols-3 gap-8">
          {/* Aircraft List */}
          <div className="space-y-3">
            <h3 className="text-xs font-bold uppercase tracking-wider text-slate-500">Fleet Aircraft</h3>
            <div className="space-y-3">
              {aircraftList.map((ac) => (
                <div
                  key={ac.id}
                  onClick={() => setSelectedAircraft(ac)}
                  className={`p-4 rounded-2xl border transition cursor-pointer ${
                    activeAircraft?.id === ac.id
                      ? 'bg-sky-50 border-sky-400 shadow-md'
                      : 'bg-white border-slate-200 hover:border-slate-300'
                  }`}
                >
                  <div className="flex justify-between items-start">
                    <div>
                      <span className="font-mono font-bold text-lg text-slate-900">{ac.registrationNumber}</span>
                      <p className="text-xs font-semibold text-sky-600">{ac.airlineName}</p>
                    </div>
                    <span className={`px-2.5 py-0.5 rounded-full text-[11px] font-bold border ${getStatusBadge(ac.status)}`}>
                      {ac.status}
                    </span>
                  </div>

                  <div className="mt-3 pt-3 border-t border-slate-100 flex justify-between text-xs text-slate-500">
                    <span>{ac.modelName}</span>
                    <span>{ac.configuredSeatsCount} Seats</span>
                  </div>
                </div>
              ))}
            </div>
          </div>

          {/* Detailed Seat Map Visualizer */}
          {activeAircraft && (
            <div className="lg:col-span-2 space-y-6">
              {/* Aircraft Summary Header */}
              <div className="bg-white rounded-2xl p-6 border border-slate-200 shadow-sm flex flex-wrap justify-between items-center gap-4">
                <div>
                  <div className="flex items-center space-x-2">
                    <Plane className="w-5 h-5 text-sky-600" />
                    <h2 className="text-lg font-bold text-slate-900">{activeAircraft.modelName}</h2>
                    <span className="font-mono font-bold text-xs text-slate-500">({activeAircraft.registrationNumber})</span>
                  </div>
                  <p className="text-xs text-slate-500 mt-1">
                    Operated by {activeAircraft.airlineName} &bull; Capacity: {activeAircraft.seatingCapacity} passengers
                  </p>
                </div>

                <div className="flex items-center space-x-3">
                  <span className="text-xs font-semibold text-slate-600">Airframe Status:</span>
                  <select
                    value={activeAircraft.status}
                    onChange={(e) => statusMutation.mutate({ id: activeAircraft.id, status: e.target.value })}
                    className="text-xs font-bold bg-slate-50 border border-slate-200 rounded-lg px-2.5 py-1.5 outline-none"
                  >
                    <option value="AVAILABLE">AVAILABLE</option>
                    <option value="ASSIGNED">ASSIGNED</option>
                    <option value="IN_FLIGHT">IN_FLIGHT</option>
                    <option value="MAINTENANCE">MAINTENANCE</option>
                    <option value="GROUNDED">GROUNDED</option>
                    <option value="RETIRED">RETIRED</option>
                  </select>
                </div>
              </div>

              {/* Cabin Seat Layout Preview */}
              <div className="bg-white rounded-2xl p-6 border border-slate-200 shadow-sm space-y-6">
                <div className="flex flex-wrap justify-between items-center gap-2 border-b border-slate-100 pb-4">
                  <div className="flex items-center space-x-2">
                    <Layers className="w-4 h-4 text-slate-500" />
                    <h3 className="text-sm font-bold text-slate-900">Cabin Configuration & Seat Map</h3>
                  </div>

                  {/* Legend */}
                  <div className="flex flex-wrap gap-3 text-[11px]">
                    <span className="flex items-center space-x-1.5">
                      <span className="w-3 h-3 rounded bg-purple-100 border border-purple-300" />
                      <span>First</span>
                    </span>
                    <span className="flex items-center space-x-1.5">
                      <span className="w-3 h-3 rounded bg-blue-100 border border-blue-300" />
                      <span>Business</span>
                    </span>
                    <span className="flex items-center space-x-1.5">
                      <span className="w-3 h-3 rounded bg-amber-100 border border-amber-300" />
                      <span>Prem Econ</span>
                    </span>
                    <span className="flex items-center space-x-1.5">
                      <span className="w-3 h-3 rounded bg-slate-100 border border-slate-300" />
                      <span>Economy</span>
                    </span>
                  </div>
                </div>

                {isLoadingSeats ? (
                  <LoadingSpinner text="Rendering cabin seats..." />
                ) : (
                  <div className="bg-slate-50 p-6 rounded-2xl border border-slate-200 overflow-x-auto">
                    <div className="flex flex-wrap gap-2 justify-center max-w-xl mx-auto">
                      {(seats || []).map((seat: Seat) => (
                        <div
                          key={seat.id}
                          className={`w-10 h-10 rounded-lg border flex flex-col items-center justify-center font-mono text-[11px] font-bold shadow-xs ${getSeatColor(
                            seat.cabinClass
                          )}`}
                          title={`Seat ${seat.seatNumber} (${seat.cabinClass} - ${seat.seatType})`}
                        >
                          <span>{seat.seatNumber}</span>
                        </div>
                      ))}
                    </div>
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
