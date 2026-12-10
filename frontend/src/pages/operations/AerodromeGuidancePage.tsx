import React, { useState } from 'react';
import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query';
import { guidanceApi } from '../../api/guidanceApi';
import {
  AerodromeSurfaceNode,
  AerodromeTaxiClearance,
  IssueTaxiClearanceRequest,
  TaxiClearanceStatus
} from '../../types';
import { LoadingSpinner } from '../../components/common/LoadingSpinner';
import {
  Radar,
  Radio,
  MapPin,
  CheckCircle,
  AlertCircle,
  Shield,
  Send,
  Navigation,
  Activity
} from 'lucide-react';

export const AerodromeGuidancePage: React.FC = () => {
  const queryClient = useQueryClient();
  const [airportId, setAirportId] = useState<number>(1);
  const [flightId, setFlightId] = useState<number>(1);

  // Clearance form state
  const [originNode, setOriginNode] = useState('JFK-STAND-T4-B22');
  const [destinationNode, setDestinationNode] = useState('JFK-HOLD-RWY-04L-K');
  const [routingPath, setRoutingPath] = useState('STAND B22 -> TWY AL -> TWY B -> HOLD 04L');
  const [assignedTransponderModeS, setAssignedTransponderModeS] = useState('4721');
  const [assignedPushbackHeading, setAssignedPushbackHeading] = useState<number>(220);
  const [controllerCallsign, setControllerCallsign] = useState('JFK GROUND (121.9)');

  const [successMessage, setSuccessMessage] = useState<string | null>(null);
  const [errorMessage, setErrorMessage] = useState<string | null>(null);

  const { data: nodes, isLoading: nodesLoading } = useQuery<AerodromeSurfaceNode[]>({
    queryKey: ['surfaceNodes', airportId],
    queryFn: () => guidanceApi.getSurfaceNodes(airportId),
  });

  const { data: clearances, isLoading: clearancesLoading } = useQuery<AerodromeTaxiClearance[]>({
    queryKey: ['taxiClearances', flightId],
    queryFn: () => guidanceApi.getClearancesByFlight(flightId),
  });

  const toggleStopBarMutation = useMutation({
    mutationFn: ({ nodeId, illuminate }: { nodeId: number; illuminate: boolean }) =>
      guidanceApi.toggleStopBar(nodeId, illuminate),
    onSuccess: (data) => {
      setSuccessMessage(
        `CAT III Stopbar at ${data.nodeIdentifier} is now ${data.isStopbarIlluminated ? 'RED (STOP)' : 'CLEAR (CROSS)'}`
      );
      queryClient.invalidateQueries({ queryKey: ['surfaceNodes', airportId] });
      setTimeout(() => setSuccessMessage(null), 3000);
    },
    onError: (err: any) => {
      setErrorMessage(err.response?.data?.message || 'Failed to toggle stop bar.');
    },
  });

  const clearanceMutation = useMutation({
    mutationFn: (payload: IssueTaxiClearanceRequest) => guidanceApi.issueClearance(payload),
    onSuccess: (data) => {
      setSuccessMessage(`Taxi clearance ${data.clearanceCode} issued to Flight ${data.flightNumber}!`);
      setErrorMessage(null);
      queryClient.invalidateQueries({ queryKey: ['taxiClearances', flightId] });
      setTimeout(() => setSuccessMessage(null), 3500);
    },
    onError: (err: any) => {
      setErrorMessage(err.response?.data?.message || 'Failed to issue taxi clearance.');
    },
  });

  const updateStatusMutation = useMutation({
    mutationFn: ({ code, status }: { code: string; status: TaxiClearanceStatus }) =>
      guidanceApi.updateClearanceStatus(code, status),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['taxiClearances', flightId] });
    },
  });

  if (nodesLoading || clearancesLoading) {
    return <LoadingSpinner text="Acquiring aerodrome A-SMGCS surface radar & transponder feeds..." />;
  }

  const handleIssueClearance = (e: React.FormEvent) => {
    e.preventDefault();
    clearanceMutation.mutate({
      flightId,
      originNode,
      destinationNode,
      routingPath,
      assignedTransponderModeS,
      assignedPushbackHeading,
      controllerCallsign,
    });
  };

  return (
    <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-8 space-y-8">
      {/* Header */}
      <div className="flex flex-col sm:flex-row justify-between items-start sm:items-center gap-4 border-b border-slate-200 pb-4">
        <div>
          <h1 className="text-2xl font-black text-slate-900 flex items-center space-x-2">
            <Radar className="w-6 h-6 text-teal-600" />
            <span>Aerodrome Surface Movement Guidance (A-SMGCS)</span>
          </h1>
          <p className="text-xs text-slate-500 mt-1">
            ICAO Level 4 Surface Movement Guidance, CAT III illuminated runway stop bars, and automated taxi clearances
          </p>
        </div>

        <div className="flex items-center space-x-3">
          <select
            value={airportId}
            onChange={(e) => setAirportId(Number(e.target.value))}
            className="px-3 py-1.5 bg-slate-50 border border-slate-200 rounded-xl text-xs font-bold font-mono outline-none focus:border-teal-500"
          >
            <option value={1}>JFK - New York</option>
            <option value={2}>LHR - London</option>
            <option value={3}>CDG - Paris</option>
          </select>

          <div className="flex items-center space-x-1.5 px-3 py-1.5 bg-teal-50 text-teal-800 border border-teal-200 rounded-xl text-xs font-mono font-bold">
            <Radio className="w-3.5 h-3.5 animate-pulse text-teal-600" />
            <span>Mode S Radar Active</span>
          </div>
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

      {/* Surface Nodes Grid */}
      <div className="space-y-4">
        <h2 className="text-sm font-bold text-slate-900 flex items-center space-x-2">
          <MapPin className="w-4 h-4 text-teal-600" />
          <span>Aerodrome Taxiway Nodes & Runway Stop Bars</span>
        </h2>

        <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-4 gap-4">
          {nodes && nodes.length > 0 ? (
            nodes.map((node) => (
              <div
                key={node.id}
                className="bg-white rounded-3xl p-5 border border-slate-200 shadow-sm space-y-3 hover:border-teal-300 transition"
              >
                <div className="flex justify-between items-start">
                  <div>
                    <span className="text-[9px] font-mono font-bold text-slate-400 uppercase">
                      {node.airportIata} Node
                    </span>
                    <h3 className="font-mono text-xs font-black text-slate-900 truncate max-w-[140px]">
                      {node.nodeIdentifier}
                    </h3>
                  </div>

                  {node.isCat3StopbarEquipped ? (
                    <span
                      className={`px-2 py-0.5 rounded text-[9px] font-mono font-black ${
                        node.isStopbarIlluminated
                          ? 'bg-rose-100 text-rose-800 border border-rose-300 animate-pulse'
                          : 'bg-emerald-100 text-emerald-800 border border-emerald-300'
                      }`}
                    >
                      {node.isStopbarIlluminated ? 'RED (STOP)' : 'CLEAR'}
                    </span>
                  ) : (
                    <span className="px-2 py-0.5 rounded text-[9px] font-mono font-bold bg-slate-100 text-slate-600">
                      STANDARD
                    </span>
                  )}
                </div>

                <p className="text-[11px] text-slate-500 font-medium">{node.nodeTypeDescription}</p>

                <div className="text-[10px] font-mono text-slate-400 bg-slate-50 p-2 rounded-xl">
                  {node.latitude.toFixed(5)}, {node.longitude.toFixed(5)}
                </div>

                {node.isCat3StopbarEquipped && (
                  <button
                    onClick={() =>
                      toggleStopBarMutation.mutate({
                        nodeId: node.id,
                        illuminate: !node.isStopbarIlluminated,
                      })
                    }
                    disabled={toggleStopBarMutation.isPending}
                    className={`w-full py-1.5 rounded-xl text-[10px] font-black transition flex items-center justify-center space-x-1 ${
                      node.isStopbarIlluminated
                        ? 'bg-emerald-600 hover:bg-emerald-500 text-white'
                        : 'bg-rose-600 hover:bg-rose-500 text-white'
                    }`}
                  >
                    <Shield className="w-3 h-3" />
                    <span>{node.isStopbarIlluminated ? 'Lower Stopbar (Cross)' : 'Arm Red Stopbar'}</span>
                  </button>
                )}
              </div>
            ))
          ) : (
            <div className="col-span-4 py-8 text-center text-slate-400 text-xs">
              No surface movement nodes mapped for this aerodrome.
            </div>
          )}
        </div>
      </div>

      {/* Taxi Clearance Dispatcher & Active Clearances */}
      <div className="grid grid-cols-1 lg:grid-cols-3 gap-8">
        {/* Issue Clearance Form */}
        <div className="bg-white rounded-3xl p-6 sm:p-8 border border-slate-200 shadow-sm space-y-6">
          <div>
            <h2 className="text-sm font-bold text-slate-900 flex items-center space-x-2">
              <Navigation className="w-4 h-4 text-teal-600" />
              <span>Issue Taxi Clearance</span>
            </h2>
            <p className="text-xs text-slate-500 mt-1">Ground routing, pushback heading & squawk</p>
          </div>

          <form onSubmit={handleIssueClearance} className="space-y-4">
            <div>
              <label className="block text-[10px] font-bold uppercase tracking-wider text-slate-500 mb-1">
                Flight ID
              </label>
              <input
                type="number"
                min={1}
                required
                value={flightId}
                onChange={(e) => setFlightId(Number(e.target.value))}
                className="w-full px-3 py-2 bg-slate-50 border border-slate-200 rounded-xl text-xs font-mono font-bold outline-none focus:border-teal-500"
              />
            </div>

            <div className="grid grid-cols-2 gap-3">
              <div>
                <label className="block text-[10px] font-bold uppercase tracking-wider text-slate-500 mb-1">
                  Origin Node
                </label>
                <input
                  type="text"
                  required
                  value={originNode}
                  onChange={(e) => setOriginNode(e.target.value)}
                  className="w-full px-3 py-2 bg-slate-50 border border-slate-200 rounded-xl text-xs font-mono font-bold outline-none focus:border-teal-500"
                />
              </div>

              <div>
                <label className="block text-[10px] font-bold uppercase tracking-wider text-slate-500 mb-1">
                  Destination Node
                </label>
                <input
                  type="text"
                  required
                  value={destinationNode}
                  onChange={(e) => setDestinationNode(e.target.value)}
                  className="w-full px-3 py-2 bg-slate-50 border border-slate-200 rounded-xl text-xs font-mono font-bold outline-none focus:border-teal-500"
                />
              </div>
            </div>

            <div className="grid grid-cols-2 gap-3">
              <div>
                <label className="block text-[10px] font-bold uppercase tracking-wider text-slate-500 mb-1">
                  Taxi Routing Path
                </label>
                <input
                  type="text"
                  required
                  value={routingPath}
                  onChange={(e) => setRoutingPath(e.target.value)}
                  className="w-full px-3 py-2 bg-slate-50 border border-slate-200 rounded-xl text-xs font-mono font-bold outline-none focus:border-teal-500"
                />
              </div>

              <div>
                <label className="block text-[10px] font-bold uppercase tracking-wider text-slate-500 mb-1">
                  ATC Controller Call
                </label>
                <input
                  type="text"
                  required
                  value={controllerCallsign}
                  onChange={(e) => setControllerCallsign(e.target.value)}
                  className="w-full px-3 py-2 bg-slate-50 border border-slate-200 rounded-xl text-xs font-mono font-bold outline-none focus:border-teal-500"
                />
              </div>
            </div>

            <div className="grid grid-cols-2 gap-3">
              <div>
                <label className="block text-[10px] font-bold uppercase tracking-wider text-slate-500 mb-1">
                  Mode S Squawk
                </label>
                <input
                  type="text"
                  required
                  value={assignedTransponderModeS}
                  onChange={(e) => setAssignedTransponderModeS(e.target.value)}
                  className="w-full px-3 py-2 bg-slate-50 border border-slate-200 rounded-xl text-xs font-mono font-bold outline-none focus:border-teal-500"
                />
              </div>

              <div>
                <label className="block text-[10px] font-bold uppercase tracking-wider text-slate-500 mb-1">
                  Pushback Hdg (°)
                </label>
                <input
                  type="number"
                  min={0}
                  max={360}
                  value={assignedPushbackHeading}
                  onChange={(e) => setAssignedPushbackHeading(Number(e.target.value))}
                  className="w-full px-3 py-2 bg-slate-50 border border-slate-200 rounded-xl text-xs font-mono font-bold outline-none focus:border-teal-500"
                />
              </div>
            </div>

            <button
              type="submit"
              disabled={clearanceMutation.isPending}
              className="w-full py-3 bg-slate-900 hover:bg-slate-800 text-white rounded-xl text-xs font-black transition flex items-center justify-center space-x-1.5 shadow"
            >
              <Send className="w-3.5 h-3.5 text-teal-400" />
              <span>{clearanceMutation.isPending ? 'Transmitting...' : 'Dispatch Taxi Clearance'}</span>
            </button>
          </form>
        </div>

        {/* Clearances Table */}
        <div className="lg:col-span-2 bg-white rounded-3xl p-6 sm:p-8 border border-slate-200 shadow-sm space-y-4">
          <div className="flex justify-between items-center border-b border-slate-100 pb-3">
            <h2 className="text-sm font-bold text-slate-900 flex items-center space-x-2">
              <Activity className="w-4 h-4 text-teal-600" />
              <span>Active Surface Movement Clearances</span>
            </h2>
            <span className="text-xs text-slate-400 font-mono">{clearances?.length ?? 0} active</span>
          </div>

          <div className="overflow-x-auto">
            <table className="w-full text-left text-xs">
              <thead>
                <tr className="border-b border-slate-100 text-slate-400 uppercase font-bold text-[10px]">
                  <th className="py-2.5">Clearance Code</th>
                  <th className="py-2.5">Flight</th>
                  <th className="py-2.5">Taxi Routing</th>
                  <th className="py-2.5">Squawk / Hdg</th>
                  <th className="py-2.5">Status</th>
                  <th className="py-2.5 text-right">Action</th>
                </tr>
              </thead>
              <tbody className="divide-y divide-slate-100 font-mono">
                {clearances && clearances.length > 0 ? (
                  clearances.map((c) => (
                    <tr key={c.id} className="hover:bg-slate-50">
                      <td className="py-3 font-black text-slate-900">{c.clearanceCode}</td>
                      <td className="py-3 text-teal-600 font-bold">{c.flightNumber}</td>
                      <td className="py-3 text-slate-700 font-sans max-w-xs truncate">{c.routingPath}</td>
                      <td className="py-3 text-slate-600">{c.assignedTransponderModeS} / {c.assignedPushbackHeading}°</td>
                      <td className="py-3">
                        <span className="px-2 py-0.5 rounded text-[10px] font-bold bg-teal-50 text-teal-800 border border-teal-200">
                          {c.clearanceStatus}
                        </span>
                      </td>
                      <td className="py-3 text-right">
                        {c.clearanceStatus === 'ISSUED' && (
                          <button
                            onClick={() =>
                              updateStatusMutation.mutate({ code: c.clearanceCode, status: 'COMPLETED' })
                            }
                            className="px-3 py-1 bg-slate-100 hover:bg-slate-200 text-slate-800 rounded-lg text-[10px] font-bold transition"
                          >
                            Mark Completed
                          </button>
                        )}
                      </td>
                    </tr>
                  ))
                ) : (
                  <tr>
                    <td colSpan={6} className="py-8 text-center text-slate-400 text-xs">
                      No taxi clearances found for Flight #{flightId}.
                    </td>
                  </tr>
                )}
              </tbody>
            </table>
          </div>
        </div>
      </div>
    </div>
  );
};
