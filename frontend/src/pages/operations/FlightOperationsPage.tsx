import React, { useState } from 'react';
import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query';
import { flightApi } from '../../api/flightApi';
import { Flight, FlightStatus, DelayReason, FlightTurnaround } from '../../types';
import { LoadingSpinner } from '../../components/common/LoadingSpinner';
import {
  Plane,
  AlertTriangle,
  Navigation,
  ArrowRight,
  RefreshCw,
} from 'lucide-react';

export const FlightOperationsPage: React.FC = () => {
  const queryClient = useQueryClient();

  const [selectedFlight, setSelectedFlight] = useState<Flight | null>(null);
  const [showDelayModal, setShowDelayModal] = useState(false);
  const [delayMinutes, setDelayMinutes] = useState(30);
  const [delayReason, setDelayReason] = useState<DelayReason>('WEATHER');
  const [delayRemarks, setDelayRemarks] = useState('');

  // 1. Fetch live operational flights
  const { data: flightsData, isLoading: isLoadingFlights } = useQuery({
    queryKey: ['flights'],
    queryFn: () => flightApi.getAll(0, 50),
    refetchInterval: 15000, // Live radar poll every 15 seconds
  });

  const flights = flightsData?.content || [];
  const currentFlight = selectedFlight || (flights.length > 0 ? flights[0] : null);

  // 2. Fetch turnaround milestones for selected flight
  const { data: turnaround } = useQuery({
    queryKey: ['turnaround', currentFlight?.id],
    queryFn: () => (currentFlight ? flightApi.getTurnaround(currentFlight.id) : Promise.resolve(null)),
    enabled: !!currentFlight,
  });

  // 3. Status Transition Mutation
  const statusMutation = useMutation({
    mutationFn: ({ id, targetStatus, remarks }: { id: number; targetStatus: FlightStatus; remarks?: string }) =>
      flightApi.updateStatus(id, targetStatus, remarks),
    onSuccess: (updated) => {
      setSelectedFlight(updated);
      queryClient.invalidateQueries({ queryKey: ['flights'] });
      queryClient.invalidateQueries({ queryKey: ['turnaround', updated.id] });
    },
  });

  // 4. Delay Mutation
  const delayMutation = useMutation({
    mutationFn: ({ id, minutes, reason, remarks }: { id: number; minutes: number; reason: string; remarks?: string }) =>
      flightApi.recordDelay(id, minutes, reason, remarks),
    onSuccess: (updated) => {
      setSelectedFlight(updated);
      setShowDelayModal(false);
      queryClient.invalidateQueries({ queryKey: ['flights'] });
      queryClient.invalidateQueries({ queryKey: ['turnaround', updated.id] });
    },
  });

  // 5. Turnaround Milestone Mutation
  const turnaroundMutation = useMutation({
    mutationFn: ({ flightId, milestones }: { flightId: number; milestones: Partial<FlightTurnaround> }) =>
      flightApi.updateTurnaround(flightId, milestones),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['turnaround', currentFlight?.id] });
    },
  });

  const getStatusBadge = (status: FlightStatus) => {
    switch (status) {
      case 'SCHEDULED':
        return 'bg-blue-50 text-blue-700 border-blue-200';
      case 'BOARDING':
        return 'bg-amber-50 text-amber-700 border-amber-200 animate-pulse';
      case 'DEPARTED':
        return 'bg-purple-50 text-purple-700 border-purple-200';
      case 'IN_AIR':
        return 'bg-sky-50 text-sky-700 border-sky-200';
      case 'LANDED':
        return 'bg-teal-50 text-teal-700 border-teal-200';
      case 'COMPLETED':
        return 'bg-emerald-50 text-emerald-700 border-emerald-200';
      case 'DELAYED':
        return 'bg-rose-50 text-rose-700 border-rose-200 font-bold';
      case 'CANCELLED':
        return 'bg-slate-200 text-slate-800 border-slate-300 line-through';
    }
  };

  return (
    <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-8 space-y-8">
      {/* Header */}
      <div className="flex flex-col sm:flex-row justify-between items-start sm:items-center gap-4 border-b border-slate-200 pb-6">
        <div>
          <div className="flex items-center space-x-2">
            <span className="w-2.5 h-2.5 rounded-full bg-emerald-500 animate-ping" />
            <h1 className="text-2xl font-extrabold text-slate-900">Flight Operations & Dispatch Console</h1>
          </div>
          <p className="text-xs text-slate-500 mt-1">
            Real-time schedule lifecycle state machine, delay announcements, and ramp turnarounds
          </p>
        </div>

        <button
          onClick={() => queryClient.invalidateQueries({ queryKey: ['flights'] })}
          className="flex items-center space-x-2 px-3 py-2 bg-white border border-slate-200 hover:bg-slate-50 rounded-xl text-xs font-semibold text-slate-700 shadow-sm transition"
        >
          <RefreshCw className="w-3.5 h-3.5 text-slate-500" />
          <span>Refresh Radar</span>
        </button>
      </div>

      {isLoadingFlights ? (
        <LoadingSpinner text="Connecting to flight telemetry stream..." />
      ) : (
        <div className="grid grid-cols-1 lg:grid-cols-3 gap-8">
          {/* Flight Radar List */}
          <div className="space-y-3">
            <h3 className="text-xs font-bold uppercase tracking-wider text-slate-500">Live Active Schedule</h3>
            <div className="space-y-3 max-h-[750px] overflow-y-auto pr-1">
              {flights.map((flight) => (
                <div
                  key={flight.id}
                  onClick={() => setSelectedFlight(flight)}
                  className={`p-4 rounded-2xl border transition cursor-pointer ${
                    currentFlight?.id === flight.id
                      ? 'bg-sky-50 border-sky-400 shadow-md'
                      : 'bg-white border-slate-200 hover:border-slate-300'
                  }`}
                >
                  <div className="flex justify-between items-start">
                    <div>
                      <span className="font-mono font-black text-lg text-slate-900">{flight.flightNumber}</span>
                      <p className="text-xs font-semibold text-slate-500">{flight.airlineName}</p>
                    </div>
                    <span className={`px-2.5 py-0.5 rounded-full text-[11px] font-mono border ${getStatusBadge(flight.status)}`}>
                      {flight.status}
                    </span>
                  </div>

                  <div className="mt-3 flex items-center justify-between text-sm font-extrabold text-slate-800">
                    <span className="font-mono">{flight.originIata}</span>
                    <ArrowRight className="w-4 h-4 text-slate-400" />
                    <span className="font-mono">{flight.destinationIata}</span>
                  </div>

                  <div className="mt-2 pt-2 border-t border-slate-100 flex justify-between text-[11px] text-slate-500 font-mono">
                    <span>Dep: {new Date(flight.scheduledDepartureTime).toLocaleTimeString([], { hour: '2-digit', minute: '2-digit' })}</span>
                    <span>Gate: {flight.departureGateNumber || 'TBD'}</span>
                  </div>

                  {flight.delayMinutes > 0 && (
                    <div className="mt-2 px-2 py-1 rounded bg-rose-50 border border-rose-200 text-rose-700 text-[10px] font-bold flex items-center space-x-1">
                      <AlertTriangle className="w-3 h-3 flex-shrink-0" />
                      <span>+{flight.delayMinutes} min delay &bull; {flight.delayReason}</span>
                    </div>
                  )}
                </div>
              ))}
            </div>
          </div>

          {/* Detailed Dispatch Console & Turnaround Tracker */}
          {currentFlight && (
            <div className="lg:col-span-2 space-y-6">
              {/* Active Flight Card */}
              <div className="bg-slate-900 text-white rounded-3xl p-6 shadow-xl space-y-6">
                <div className="flex flex-wrap justify-between items-center gap-4">
                  <div>
                    <div className="flex items-center space-x-3">
                      <span className="text-3xl font-black font-mono text-sky-400">{currentFlight.flightNumber}</span>
                      <span className="text-xs font-semibold px-2.5 py-1 rounded-full bg-slate-800 text-slate-300 font-mono">
                        {currentFlight.aircraftRegistration} ({currentFlight.aircraftModel})
                      </span>
                    </div>
                    <p className="text-xs text-slate-400 mt-1">Operated by {currentFlight.airlineName}</p>
                  </div>

                  <div className="text-right">
                    <span className={`px-3 py-1 rounded-full text-xs font-mono font-bold border ${getStatusBadge(currentFlight.status)}`}>
                      {currentFlight.status}
                    </span>
                    {currentFlight.delayMinutes > 0 && (
                      <span className="block text-xs text-rose-400 font-bold mt-1">
                        +{currentFlight.delayMinutes} min delayed
                      </span>
                    )}
                  </div>
                </div>

                {/* Route & Times Visualizer */}
                <div className="grid grid-cols-3 items-center text-center py-4 bg-slate-800/60 rounded-2xl border border-slate-700/60">
                  <div>
                    <span className="block text-2xl font-black font-mono text-white">{currentFlight.originIata}</span>
                    <span className="text-xs text-slate-400">{currentFlight.originCity}</span>
                    <span className="block text-xs font-mono text-sky-400 mt-1">
                      {new Date(currentFlight.scheduledDepartureTime).toLocaleTimeString([], { hour: '2-digit', minute: '2-digit' })}
                    </span>
                  </div>

                  <div className="flex flex-col items-center space-y-1">
                    <Plane className="w-6 h-6 text-sky-400 transform rotate-90" />
                    <span className="text-[10px] uppercase font-bold text-slate-400">Non-Stop</span>
                  </div>

                  <div>
                    <span className="block text-2xl font-black font-mono text-white">{currentFlight.destinationIata}</span>
                    <span className="text-xs text-slate-400">{currentFlight.destinationCity}</span>
                    <span className="block text-xs font-mono text-sky-400 mt-1">
                      {new Date(currentFlight.scheduledArrivalTime).toLocaleTimeString([], { hour: '2-digit', minute: '2-digit' })}
                    </span>
                  </div>
                </div>

                {/* Gate & Runway Allocations */}
                <div className="grid grid-cols-2 sm:grid-cols-4 gap-4 text-center text-xs">
                  <div className="bg-slate-800 p-3 rounded-xl border border-slate-700">
                    <span className="text-slate-400 block text-[10px] uppercase font-bold">Dep Gate</span>
                    <span className="font-mono font-black text-sm text-white">
                      {currentFlight.departureGateNumber || 'Unassigned'}
                    </span>
                  </div>
                  <div className="bg-slate-800 p-3 rounded-xl border border-slate-700">
                    <span className="text-slate-400 block text-[10px] uppercase font-bold">Arr Gate</span>
                    <span className="font-mono font-black text-sm text-white">
                      {currentFlight.arrivalGateNumber || 'Unassigned'}
                    </span>
                  </div>
                  <div className="bg-slate-800 p-3 rounded-xl border border-slate-700">
                    <span className="text-slate-400 block text-[10px] uppercase font-bold">Dep Runway</span>
                    <span className="font-mono font-black text-sm text-white">
                      {currentFlight.departureRunwayIdentifier || 'Unassigned'}
                    </span>
                  </div>
                  <div className="bg-slate-800 p-3 rounded-xl border border-slate-700">
                    <span className="text-slate-400 block text-[10px] uppercase font-bold">Arr Runway</span>
                    <span className="font-mono font-black text-sm text-white">
                      {currentFlight.arrivalRunwayIdentifier || 'Unassigned'}
                    </span>
                  </div>
                </div>
              </div>

              {/* State Machine Transition Actions */}
              <div className="bg-white rounded-2xl p-6 border border-slate-200 shadow-sm space-y-4">
                <h3 className="text-sm font-bold text-slate-900 flex items-center space-x-2">
                  <Navigation className="w-4 h-4 text-sky-600" />
                  <span>Dispatch State Transitions</span>
                </h3>

                <div className="flex flex-wrap gap-2">
                  {currentFlight.status === 'SCHEDULED' && (
                    <button
                      onClick={() => statusMutation.mutate({ id: currentFlight.id, targetStatus: 'BOARDING' })}
                      className="px-4 py-2 rounded-xl bg-amber-500 hover:bg-amber-400 text-white text-xs font-bold shadow-sm transition"
                    >
                      Commence Boarding
                    </button>
                  )}

                  {currentFlight.status === 'BOARDING' && (
                    <button
                      onClick={() => statusMutation.mutate({ id: currentFlight.id, targetStatus: 'DEPARTED' })}
                      className="px-4 py-2 rounded-xl bg-purple-600 hover:bg-purple-500 text-white text-xs font-bold shadow-sm transition"
                    >
                      Pushback & Depart Gate
                    </button>
                  )}

                  {currentFlight.status === 'DEPARTED' && (
                    <button
                      onClick={() => statusMutation.mutate({ id: currentFlight.id, targetStatus: 'IN_AIR' })}
                      className="px-4 py-2 rounded-xl bg-sky-600 hover:bg-sky-500 text-white text-xs font-bold shadow-sm transition"
                    >
                      Airborne (In Air)
                    </button>
                  )}

                  {currentFlight.status === 'IN_AIR' && (
                    <button
                      onClick={() => statusMutation.mutate({ id: currentFlight.id, targetStatus: 'LANDED' })}
                      className="px-4 py-2 rounded-xl bg-teal-600 hover:bg-teal-500 text-white text-xs font-bold shadow-sm transition"
                    >
                      Touchdown (Landed)
                    </button>
                  )}

                  {currentFlight.status === 'LANDED' && (
                    <button
                      onClick={() => statusMutation.mutate({ id: currentFlight.id, targetStatus: 'COMPLETED' })}
                      className="px-4 py-2 rounded-xl bg-emerald-600 hover:bg-emerald-500 text-white text-xs font-bold shadow-sm transition"
                    >
                      At Gate & Complete
                    </button>
                  )}

                  {!['COMPLETED', 'CANCELLED'].includes(currentFlight.status) && (
                    <>
                      <button
                        onClick={() => setShowDelayModal(true)}
                        className="px-4 py-2 rounded-xl bg-rose-100 hover:bg-rose-200 text-rose-800 text-xs font-bold transition"
                      >
                        Announce Delay
                      </button>

                      <button
                        onClick={() => {
                          const reason = prompt('Cancellation justification:');
                          if (reason) flightApi.cancel(currentFlight.id, reason).then((f) => setSelectedFlight(f));
                        }}
                        className="px-4 py-2 rounded-xl bg-slate-100 hover:bg-rose-50 hover:text-rose-700 text-slate-600 text-xs font-bold transition"
                      >
                        Cancel Flight
                      </button>
                    </>
                  )}
                </div>
              </div>

              {/* Ramp Turnaround Logistics Card */}
              {turnaround && (
                <div className="bg-white rounded-2xl p-6 border border-slate-200 shadow-sm space-y-4">
                  <div className="flex justify-between items-center">
                    <div>
                      <h3 className="text-sm font-bold text-slate-900">Ramp Turnaround Logistics</h3>
                      <p className="text-xs text-slate-500">Gate servicing milestones for aircraft turnaround</p>
                    </div>
                    <span className="text-sm font-black font-mono text-sky-600">{turnaround.completionPercentage}% Ready</span>
                  </div>

                  {/* Progress Bar */}
                  <div className="w-full bg-slate-100 rounded-full h-2.5 overflow-hidden">
                    <div
                      className="bg-sky-600 h-2.5 rounded-full transition-all duration-500"
                      style={{ width: `${turnaround.completionPercentage}%` }}
                    />
                  </div>

                  {/* Checkbox Milestones */}
                  <div className="grid grid-cols-1 sm:grid-cols-2 md:grid-cols-3 gap-3 pt-2">
                    <label className="flex items-center space-x-3 p-3 rounded-xl border border-slate-200 bg-slate-50 cursor-pointer">
                      <input
                        type="checkbox"
                        checked={turnaround.cleaningCompleted}
                        onChange={(e) =>
                          turnaroundMutation.mutate({
                            flightId: currentFlight.id,
                            milestones: { cleaningCompleted: e.target.checked },
                          })
                        }
                        className="rounded text-sky-600 focus:ring-sky-500 h-4 w-4"
                      />
                      <span className="text-xs font-semibold text-slate-800">Cabin Cleaned</span>
                    </label>

                    <label className="flex items-center space-x-3 p-3 rounded-xl border border-slate-200 bg-slate-50 cursor-pointer">
                      <input
                        type="checkbox"
                        checked={turnaround.refuelingCompleted}
                        onChange={(e) =>
                          turnaroundMutation.mutate({
                            flightId: currentFlight.id,
                            milestones: { refuelingCompleted: e.target.checked },
                          })
                        }
                        className="rounded text-sky-600 focus:ring-sky-500 h-4 w-4"
                      />
                      <span className="text-xs font-semibold text-slate-800">Aircraft Refueled</span>
                    </label>

                    <label className="flex items-center space-x-3 p-3 rounded-xl border border-slate-200 bg-slate-50 cursor-pointer">
                      <input
                        type="checkbox"
                        checked={turnaround.cateringCompleted}
                        onChange={(e) =>
                          turnaroundMutation.mutate({
                            flightId: currentFlight.id,
                            milestones: { cateringCompleted: e.target.checked },
                          })
                        }
                        className="rounded text-sky-600 focus:ring-sky-500 h-4 w-4"
                      />
                      <span className="text-xs font-semibold text-slate-800">Galley Catered</span>
                    </label>

                    <label className="flex items-center space-x-3 p-3 rounded-xl border border-slate-200 bg-slate-50 cursor-pointer">
                      <input
                        type="checkbox"
                        checked={turnaround.baggageLoaded}
                        onChange={(e) =>
                          turnaroundMutation.mutate({
                            flightId: currentFlight.id,
                            milestones: { baggageLoaded: e.target.checked },
                          })
                        }
                        className="rounded text-sky-600 focus:ring-sky-500 h-4 w-4"
                      />
                      <span className="text-xs font-semibold text-slate-800">Baggage Loaded</span>
                    </label>

                    <label className="flex items-center space-x-3 p-3 rounded-xl border border-slate-200 bg-slate-50 cursor-pointer">
                      <input
                        type="checkbox"
                        checked={turnaround.boardingCommenced}
                        onChange={(e) =>
                          turnaroundMutation.mutate({
                            flightId: currentFlight.id,
                            milestones: { boardingCommenced: e.target.checked },
                          })
                        }
                        className="rounded text-sky-600 focus:ring-sky-500 h-4 w-4"
                      />
                      <span className="text-xs font-semibold text-slate-800">Boarding Underway</span>
                    </label>
                  </div>
                </div>
              )}
            </div>
          )}
        </div>
      )}

      {/* Delay Modal */}
      {showDelayModal && currentFlight && (
        <div className="fixed inset-0 bg-slate-900/60 backdrop-blur-xs flex items-center justify-center p-4 z-50">
          <div className="bg-white rounded-3xl max-w-md w-full p-6 shadow-2xl space-y-4">
            <h3 className="text-lg font-bold text-slate-900">Record Flight Delay: {currentFlight.flightNumber}</h3>

            <div className="space-y-3">
              <div>
                <label className="block text-xs font-bold uppercase tracking-wider text-slate-600 mb-1">
                  Delay Duration (Minutes)
                </label>
                <input
                  type="number"
                  min={5}
                  step={5}
                  value={delayMinutes}
                  onChange={(e) => setDelayMinutes(Number(e.target.value))}
                  className="w-full px-3 py-2 bg-slate-50 border border-slate-200 rounded-xl text-sm font-semibold outline-none focus:ring-2 focus:ring-sky-500"
                />
              </div>

              <div>
                <label className="block text-xs font-bold uppercase tracking-wider text-slate-600 mb-1">
                  Delay Reason Code
                </label>
                <select
                  value={delayReason}
                  onChange={(e) => setDelayReason(e.target.value as DelayReason)}
                  className="w-full px-3 py-2 bg-slate-50 border border-slate-200 rounded-xl text-xs font-semibold outline-none focus:ring-2 focus:ring-sky-500"
                >
                  <option value="WEATHER">Severe Weather / Storms</option>
                  <option value="TECHNICAL">Aircraft Technical Maintenance</option>
                  <option value="AIR_TRAFFIC_CONTROL">ATC Flow Clearance</option>
                  <option value="SECURITY">Airport Security Screening</option>
                  <option value="CREW">Flight Crew Rest Requirements</option>
                  <option value="LATE_INBOUND_AIRCRAFT">Late Inbound Aircraft</option>
                  <option value="GROUND_HANDLING">Ramp Handling / Baggage</option>
                  <option value="OTHER">Other Operational Delay</option>
                </select>
              </div>

              <div>
                <label className="block text-xs font-bold uppercase tracking-wider text-slate-600 mb-1">
                  Dispatcher Remarks
                </label>
                <textarea
                  rows={2}
                  value={delayRemarks}
                  onChange={(e) => setDelayRemarks(e.target.value)}
                  placeholder="e.g. Inbound aircraft holding due to line of severe thunderstorms"
                  className="w-full px-3 py-2 bg-slate-50 border border-slate-200 rounded-xl text-xs outline-none focus:ring-2 focus:ring-sky-500"
                />
              </div>
            </div>

            <div className="flex justify-end space-x-2 pt-2">
              <button
                type="button"
                onClick={() => setShowDelayModal(false)}
                className="px-4 py-2 rounded-xl text-xs font-bold text-slate-600 hover:bg-slate-100"
              >
                Cancel
              </button>
              <button
                type="button"
                onClick={() =>
                  delayMutation.mutate({
                    id: currentFlight.id,
                    minutes: delayMinutes,
                    reason: delayReason,
                    remarks: delayRemarks,
                  })
                }
                className="px-4 py-2 rounded-xl text-xs font-bold bg-rose-600 hover:bg-rose-500 text-white shadow-sm"
              >
                Apply Delay
              </button>
            </div>
          </div>
        </div>
      )}
    </div>
  );
};
