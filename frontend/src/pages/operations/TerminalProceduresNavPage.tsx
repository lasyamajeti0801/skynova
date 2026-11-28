import React, { useState } from 'react';
import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query';
import { navigationApi } from '../../api/navigationApi';
import {
  NavigationProcedure,
  NavigationProcedureType,
  CreateNavigationProcedureRequest
} from '../../types';
import { LoadingSpinner } from '../../components/common/LoadingSpinner';
import {
  Compass,
  ArrowUpRight,
  ArrowDownLeft,
  CheckCircle,
  AlertCircle,
  Plus,
  Gauge,
  Milestone
} from 'lucide-react';

export const TerminalProceduresNavPage: React.FC = () => {
  const queryClient = useQueryClient();
  const [airportId, setAirportId] = useState<number>(1);
  const [selectedType, setSelectedType] = useState<NavigationProcedureType | 'ALL'>('ALL');
  const [showCreateModal, setShowCreateModal] = useState(false);

  // New procedure form
  const [procedureName, setProcedureName] = useState('KENNEDY9');
  const [procedureType, setProcedureType] = useState<NavigationProcedureType>('SID');
  const [runwayIdentifier, setRunwayIdentifier] = useState('04L');
  const [transitionAltitudeFeet, setTransitionAltitudeFeet] = useState(18000);
  const [initialAssignedAltitude, setInitialAssignedAltitude] = useState(5000);

  const [successMessage, setSuccessMessage] = useState<string | null>(null);
  const [errorMessage, setErrorMessage] = useState<string | null>(null);

  const { data: procedures, isLoading } = useQuery<NavigationProcedure[]>({
    queryKey: ['navProcedures', airportId],
    queryFn: () => navigationApi.getProceduresByAirport(airportId),
  });

  const createMutation = useMutation({
    mutationFn: (payload: CreateNavigationProcedureRequest) => navigationApi.createProcedure(payload),
    onSuccess: (data) => {
      setSuccessMessage(`Procedure ${data.procedureName} (${data.procedureType}) published!`);
      setErrorMessage(null);
      queryClient.invalidateQueries({ queryKey: ['navProcedures', airportId] });
      setTimeout(() => {
        setShowCreateModal(false);
        setSuccessMessage(null);
      }, 2500);
    },
    onError: (err: any) => {
      setErrorMessage(err.response?.data?.message || 'Failed to chart procedure.');
    },
  });

  if (isLoading) {
    return <LoadingSpinner text="Loading aeronautical terminal charts, SIDs & STARs..." />;
  }

  const filteredProcedures = procedures?.filter((p) =>
    selectedType === 'ALL' ? true : p.procedureType === selectedType
  );

  const handleCreateProcedure = (e: React.FormEvent) => {
    e.preventDefault();
    createMutation.mutate({
      airportId,
      procedureName,
      procedureType,
      runwayIdentifier,
      transitionAltitudeFeet,
      initialAssignedAltitude,
    });
  };

  return (
    <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-8 space-y-8">
      {/* Header */}
      <div className="flex flex-col sm:flex-row justify-between items-start sm:items-center gap-4 border-b border-slate-200 pb-4">
        <div>
          <h1 className="text-2xl font-black text-slate-900 flex items-center space-x-2">
            <Compass className="w-6 h-6 text-sky-600" />
            <span>Terminal Airspace Navigation Procedures (SID / STAR)</span>
          </h1>
          <p className="text-xs text-slate-500 mt-1">
            ICAO standard instrument departures, standard terminal arrivals, and RNP RNAV waypoint altitude/speed profiles
          </p>
        </div>

        <div className="flex items-center space-x-3">
          <select
            value={airportId}
            onChange={(e) => setAirportId(Number(e.target.value))}
            className="px-3 py-2 bg-slate-50 border border-slate-200 rounded-xl text-xs font-bold font-mono outline-none focus:border-sky-500"
          >
            <option value={1}>JFK - New York</option>
            <option value={2}>LHR - London</option>
            <option value={3}>CDG - Paris</option>
          </select>

          <button
            onClick={() => setShowCreateModal(true)}
            className="px-4 py-2 bg-slate-900 hover:bg-slate-800 text-white rounded-xl text-xs font-black transition flex items-center space-x-1.5 shadow"
          >
            <Plus className="w-3.5 h-3.5 text-sky-400" />
            <span>Chart Procedure</span>
          </button>
        </div>
      </div>

      {successMessage && (
        <div className="p-4 bg-emerald-50 border border-emerald-200 rounded-2xl flex items-center space-x-3 text-emerald-900 text-xs font-semibold">
          <CheckCircle className="w-5 h-5 text-emerald-600 flex-shrink-0" />
          <span>{successMessage}</span>
        </div>
      )}

      {errorMessage && (
        <div className="p-4 bg-rose-50 border border-rose-200 rounded-2xl flex items-center space-x-3 text-rose-900 text-xs font-semibold">
          <AlertCircle className="w-5 h-5 text-rose-600 flex-shrink-0" />
          <span>{errorMessage}</span>
        </div>
      )}

      {/* Filter Tabs */}
      <div className="flex space-x-2 border-b border-slate-100 pb-2">
        {(['ALL', 'SID', 'STAR', 'RNAV_TRANSITION'] as const).map((type) => (
          <button
            key={type}
            onClick={() => setSelectedType(type)}
            className={`px-3 py-1.5 rounded-xl text-xs font-mono font-bold transition ${
              selectedType === type
                ? 'bg-sky-600 text-white shadow-sm'
                : 'bg-slate-100 text-slate-600 hover:bg-slate-200'
            }`}
          >
            {type}
          </button>
        ))}
      </div>

      {/* Procedures List */}
      <div className="grid grid-cols-1 md:grid-cols-2 gap-6">
        {filteredProcedures && filteredProcedures.length > 0 ? (
          filteredProcedures.map((proc) => (
            <div
              key={proc.id}
              className="bg-white rounded-3xl p-6 border border-slate-200 shadow-sm space-y-4 hover:border-sky-300 transition"
            >
              <div className="flex justify-between items-start">
                <div className="flex items-center space-x-2">
                  <div className="p-2 rounded-xl bg-sky-50 text-sky-600 border border-sky-100">
                    {proc.procedureType === 'SID' ? (
                      <ArrowUpRight className="w-5 h-5" />
                    ) : (
                      <ArrowDownLeft className="w-5 h-5" />
                    )}
                  </div>
                  <div>
                    <h3 className="font-mono text-base font-black text-slate-900">{proc.procedureName}</h3>
                    <p className="text-xs text-slate-400 font-mono">RWY {proc.runwayIdentifier}</p>
                  </div>
                </div>

                <span
                  className={`px-2.5 py-1 rounded-xl text-[10px] font-mono font-bold ${
                    proc.procedureType === 'SID'
                      ? 'bg-amber-100 text-amber-800'
                      : 'bg-indigo-100 text-indigo-800'
                  }`}
                >
                  {proc.procedureType}
                </span>
              </div>

              <div className="grid grid-cols-2 gap-2 text-[11px] font-mono bg-slate-50 p-3 rounded-2xl border border-slate-100">
                <div>
                  <span className="text-slate-400 block text-[9px] uppercase">Transition Altitude</span>
                  <strong className="text-slate-800">{proc.transitionAltitudeFeet} ft</strong>
                </div>
                <div>
                  <span className="text-slate-400 block text-[9px] uppercase">Initial Altitude</span>
                  <strong className="text-slate-800">{proc.initialAssignedAltitude} ft</strong>
                </div>
              </div>

              {/* Waypoints sequence */}
              <div className="space-y-2 pt-2 border-t border-slate-100">
                <h4 className="text-[10px] uppercase font-mono font-bold text-slate-400 flex items-center space-x-1">
                  <Milestone className="w-3 h-3 text-sky-500" />
                  <span>Waypoint Profile</span>
                </h4>

                <div className="space-y-1.5 font-mono text-xs">
                  {proc.waypoints && proc.waypoints.length > 0 ? (
                    proc.waypoints.map((wp) => (
                      <div
                        key={wp.id}
                        className="flex justify-between items-center py-1.5 px-3 bg-slate-50 rounded-xl"
                      >
                        <div className="flex items-center space-x-2">
                          <span className="text-slate-400 text-[10px]">#{wp.sequenceNumber}</span>
                          <strong className="text-slate-800 font-black">{wp.fixIdentifier}</strong>
                          {wp.isFlyoverFix && (
                            <span className="text-[9px] bg-sky-100 text-sky-800 px-1.5 py-0.5 rounded">
                              FLYOVER
                            </span>
                          )}
                        </div>

                        <div className="flex items-center space-x-3 text-[10px] text-slate-500">
                          {wp.altitudeConstraintFeet && (
                            <span>{wp.altitudeConstraintFeet} ft</span>
                          )}
                          {wp.speedLimitKnots && (
                            <span className="flex items-center space-x-0.5 text-amber-700">
                              <Gauge className="w-3 h-3" />
                              <span>{wp.speedLimitKnots} kts</span>
                            </span>
                          )}
                        </div>
                      </div>
                    ))
                  ) : (
                    <span className="text-xs text-slate-400">Standard radar vectors to first fix.</span>
                  )}
                </div>
              </div>
            </div>
          ))
        ) : (
          <div className="col-span-2 py-8 text-center text-slate-400 text-xs">
            No instrument procedures found for this aerodrome.
          </div>
        )}
      </div>

      {/* Chart Modal */}
      {showCreateModal && (
        <div className="fixed inset-0 bg-slate-900/60 backdrop-blur-sm z-50 flex items-center justify-center p-4">
          <div className="bg-white rounded-3xl p-6 sm:p-8 max-w-md w-full space-y-6 shadow-2xl">
            <div className="flex justify-between items-center border-b border-slate-100 pb-3">
              <h3 className="font-bold text-slate-900 text-sm">Chart Instrument Procedure</h3>
              <button onClick={() => setShowCreateModal(false)} className="text-slate-400 hover:text-slate-600 font-bold">
                &times;
              </button>
            </div>

            <form onSubmit={handleCreateProcedure} className="space-y-4">
              <div className="grid grid-cols-2 gap-3">
                <div>
                  <label className="block text-[10px] font-bold uppercase tracking-wider text-slate-500 mb-1">
                    Procedure Name
                  </label>
                  <input
                    type="text"
                    required
                    value={procedureName}
                    onChange={(e) => setProcedureName(e.target.value)}
                    className="w-full px-3 py-2 bg-slate-50 border border-slate-200 rounded-xl text-xs font-mono font-bold outline-none focus:border-sky-500"
                  />
                </div>

                <div>
                  <label className="block text-[10px] font-bold uppercase tracking-wider text-slate-500 mb-1">
                    Type
                  </label>
                  <select
                    value={procedureType}
                    onChange={(e) => setProcedureType(e.target.value as NavigationProcedureType)}
                    className="w-full px-3 py-2 bg-slate-50 border border-slate-200 rounded-xl text-xs font-mono font-bold outline-none focus:border-sky-500"
                  >
                    <option value="SID">SID (Departure)</option>
                    <option value="STAR">STAR (Arrival)</option>
                    <option value="RNAV_TRANSITION">RNAV Transition</option>
                  </select>
                </div>
              </div>

              <div>
                <label className="block text-[10px] font-bold uppercase tracking-wider text-slate-500 mb-1">
                  Runway Identifier
                </label>
                <input
                  type="text"
                  required
                  value={runwayIdentifier}
                  onChange={(e) => setRunwayIdentifier(e.target.value)}
                  className="w-full px-3 py-2 bg-slate-50 border border-slate-200 rounded-xl text-xs font-mono font-bold outline-none focus:border-sky-500"
                />
              </div>

              <div className="grid grid-cols-2 gap-3">
                <div>
                  <label className="block text-[10px] font-bold uppercase tracking-wider text-slate-500 mb-1">
                    Transition Alt (ft)
                  </label>
                  <input
                    type="number"
                    min={1000}
                    value={transitionAltitudeFeet}
                    onChange={(e) => setTransitionAltitudeFeet(Number(e.target.value))}
                    className="w-full px-3 py-2 bg-slate-50 border border-slate-200 rounded-xl text-xs font-mono font-bold outline-none focus:border-sky-500"
                  />
                </div>

                <div>
                  <label className="block text-[10px] font-bold uppercase tracking-wider text-slate-500 mb-1">
                    Initial Alt (ft)
                  </label>
                  <input
                    type="number"
                    min={1000}
                    value={initialAssignedAltitude}
                    onChange={(e) => setInitialAssignedAltitude(Number(e.target.value))}
                    className="w-full px-3 py-2 bg-slate-50 border border-slate-200 rounded-xl text-xs font-mono font-bold outline-none focus:border-sky-500"
                  />
                </div>
              </div>

              <div className="flex justify-end space-x-2 pt-2">
                <button
                  type="button"
                  onClick={() => setShowCreateModal(false)}
                  className="px-4 py-2 text-xs font-bold text-slate-500 hover:text-slate-800"
                >
                  Cancel
                </button>
                <button
                  type="submit"
                  disabled={createMutation.isPending}
                  className="px-6 py-2 bg-sky-600 hover:bg-sky-500 text-white rounded-xl text-xs font-bold shadow transition"
                >
                  {createMutation.isPending ? 'Publishing...' : 'Publish Chart'}
                </button>
              </div>
            </form>
          </div>
        </div>
      )}
    </div>
  );
};
