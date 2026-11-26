import React, { useState } from 'react';
import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query';
import { atcApi } from '../../api/atcApi';
import { GroundMovementRadar, ClearanceType, IssueClearanceRequest } from '../../types';
import { LoadingSpinner } from '../../components/common/LoadingSpinner';
import {
  Radar,
  Radio,
  Send,
  PlaneTakeoff,
  PlaneLanding,
  CheckCircle,
  AlertCircle,
  Clock,
  ShieldAlert
} from 'lucide-react';

export const AtcGroundRadarPage: React.FC = () => {
  const queryClient = useQueryClient();
  const [airportId, setAirportId] = useState<number>(1);
  const [flightId, setFlightId] = useState<number>(1);
  const [clearanceType, setClearanceType] = useState<ClearanceType>('PUSHBACK_STARTUP');
  const [assignedRoute, setAssignedRoute] = useState<string>('Gate B12 -> Pushback tail West onto Alpha');
  const [assignedFrequency, setAssignedFrequency] = useState<string>('121.900 MHz');
  const [transponderSquawk, setTransponderSquawk] = useState<string>('4721');
  const [successMessage, setSuccessMessage] = useState<string | null>(null);
  const [errorMessage, setErrorMessage] = useState<string | null>(null);

  const { data: radar, isLoading } = useQuery<GroundMovementRadar>({
    queryKey: ['groundRadar', airportId],
    queryFn: () => atcApi.getGroundRadar(airportId),
    refetchInterval: 10000,
  });

  const clearanceMutation = useMutation({
    mutationFn: (payload: IssueClearanceRequest) => atcApi.issueClearance(payload),
    onSuccess: (data) => {
      setSuccessMessage(`Issued ${data.clearanceType} to ${data.flightNumber} via ${data.assignedRoute}`);
      setErrorMessage(null);
      queryClient.invalidateQueries({ queryKey: ['groundRadar', airportId] });
      setTimeout(() => setSuccessMessage(null), 3500);
    },
    onError: (err: any) => {
      setErrorMessage(err.response?.data?.message || 'Failed to issue ATC clearance.');
    },
  });

  const handleIssueClearance = (e: React.FormEvent) => {
    e.preventDefault();
    clearanceMutation.mutate({
      flightId,
      clearanceType,
      assignedRoute,
      assignedFrequency,
      transponderSquawk,
    });
  };

  if (isLoading) {
    return <LoadingSpinner text="Acquiring primary apron surface radar & VHF clearance transponders..." />;
  }

  return (
    <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-8 space-y-8">
      {/* Header */}
      <div className="flex flex-col sm:flex-row justify-between items-start sm:items-center gap-4 border-b border-slate-200 pb-4">
        <div>
          <h1 className="text-2xl font-black text-slate-900 flex items-center space-x-2">
            <Radar className="w-6 h-6 text-emerald-600 animate-spin-slow" />
            <span>ATC Apron Ground Movement & Taxiway Radar</span>
          </h1>
          <p className="text-xs text-slate-500 mt-1">
            Airport Surface Detection Equipment (ASDE-X), pushback clearances, taxiway separation, and A-CDM departure sequencing
          </p>
        </div>

        <div className="flex items-center space-x-4">
          <select
            value={airportId}
            onChange={(e) => setAirportId(Number(e.target.value))}
            className="px-3 py-2 bg-slate-50 border border-slate-200 rounded-xl text-xs font-bold font-mono outline-none focus:border-emerald-500"
          >
            <option value={1}>JFK - New York John F. Kennedy</option>
            <option value={2}>LHR - London Heathrow</option>
            <option value={3}>CDG - Paris Charles de Gaulle</option>
            <option value={4}>HND - Tokyo Haneda</option>
            <option value={5}>DXB - Dubai International</option>
          </select>

          <div className="flex items-center space-x-1.5 px-3 py-1.5 rounded-xl bg-emerald-50 border border-emerald-200">
            <Radio className="w-4 h-4 text-emerald-600 animate-pulse" />
            <span className="font-mono text-xs font-black text-emerald-800">121.900 MHz</span>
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

      {radar && (
        <div className="space-y-8">
          {/* Surface Stats Overview */}
          <div className="grid grid-cols-2 sm:grid-cols-4 gap-4">
            <div className="p-5 bg-white rounded-3xl border border-slate-200 shadow-sm space-y-1">
              <span className="text-[10px] font-bold text-slate-400 uppercase tracking-wider block">
                Aircraft on Surface
              </span>
              <span className="font-mono text-2xl font-black text-slate-900">
                {radar.aircraftOnGroundCount}
              </span>
            </div>

            <div className="p-5 bg-white rounded-3xl border border-slate-200 shadow-sm space-y-1">
              <span className="text-[10px] font-bold text-slate-400 uppercase tracking-wider block flex items-center space-x-1">
                <PlaneTakeoff className="w-3.5 h-3.5 text-sky-600" />
                <span>Taxiing Outbound</span>
              </span>
              <span className="font-mono text-2xl font-black text-sky-600">
                {radar.taxiingOutCount}
              </span>
            </div>

            <div className="p-5 bg-white rounded-3xl border border-slate-200 shadow-sm space-y-1">
              <span className="text-[10px] font-bold text-slate-400 uppercase tracking-wider block flex items-center space-x-1">
                <PlaneLanding className="w-3.5 h-3.5 text-indigo-600" />
                <span>Taxiing Inbound</span>
              </span>
              <span className="font-mono text-2xl font-black text-indigo-600">
                {radar.taxiingInCount}
              </span>
            </div>

            <div className="p-5 bg-white rounded-3xl border border-slate-200 shadow-sm space-y-1">
              <span className="text-[10px] font-bold text-slate-400 uppercase tracking-wider block flex items-center space-x-1">
                <ShieldAlert className="w-3.5 h-3.5 text-amber-600" />
                <span>Holding Short</span>
              </span>
              <span className="font-mono text-2xl font-black text-amber-600">
                {radar.holdingShortCount}
              </span>
            </div>
          </div>

          {/* Issue Clearance & Taxiway Nodes Grid */}
          <div className="grid grid-cols-1 lg:grid-cols-3 gap-8">
            {/* ATC Clearance Transmitter Form */}
            <div className="bg-white rounded-3xl p-6 sm:p-8 border border-slate-200 shadow-sm space-y-6">
              <div>
                <h2 className="text-sm font-bold text-slate-900 flex items-center space-x-2">
                  <Radio className="w-4 h-4 text-emerald-600" />
                  <span>Transmit Apron Movement Clearance</span>
                </h2>
                <p className="text-xs text-slate-500 mt-1">Issue ground instructions to operating flight crew</p>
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
                    className="w-full px-3 py-2 bg-slate-50 border border-slate-200 rounded-xl text-xs font-mono font-bold outline-none focus:border-emerald-500"
                  />
                </div>

                <div>
                  <label className="block text-[10px] font-bold uppercase tracking-wider text-slate-500 mb-1">
                    Clearance Type
                  </label>
                  <select
                    value={clearanceType}
                    onChange={(e) => setClearanceType(e.target.value as ClearanceType)}
                    className="w-full px-3 py-2 bg-slate-50 border border-slate-200 rounded-xl text-xs font-bold outline-none focus:border-emerald-500"
                  >
                    <option value="PUSHBACK_STARTUP">Pushback & Engine Startup</option>
                    <option value="TAXI_OUTBOUND">Taxi Outbound via Designated Taxiways</option>
                    <option value="HOLD_SHORT">Hold Short of Runway Intersection</option>
                    <option value="LINE_UP_WAIT">Line Up & Wait</option>
                    <option value="TAKEOFF_ROLL">Cleared for Takeoff</option>
                    <option value="LANDING_ROLLOUT">Cleared to Land & Vacate</option>
                    <option value="TAXI_INBOUND">Taxi Inbound to Gate Stand</option>
                  </select>
                </div>

                <div>
                  <label className="block text-[10px] font-bold uppercase tracking-wider text-slate-500 mb-1">
                    Assigned Route / Instructions
                  </label>
                  <input
                    type="text"
                    required
                    value={assignedRoute}
                    onChange={(e) => setAssignedRoute(e.target.value)}
                    className="w-full px-3 py-2 bg-slate-50 border border-slate-200 rounded-xl text-xs font-mono font-medium outline-none focus:border-emerald-500"
                  />
                </div>

                <div className="grid grid-cols-2 gap-3">
                  <div>
                    <label className="block text-[10px] font-bold uppercase tracking-wider text-slate-500 mb-1">
                      VHF Freq
                    </label>
                    <input
                      type="text"
                      value={assignedFrequency}
                      onChange={(e) => setAssignedFrequency(e.target.value)}
                      className="w-full px-3 py-2 bg-slate-50 border border-slate-200 rounded-xl text-xs font-mono font-bold outline-none focus:border-emerald-500"
                    />
                  </div>
                  <div>
                    <label className="block text-[10px] font-bold uppercase tracking-wider text-slate-500 mb-1">
                      Squawk
                    </label>
                    <input
                      type="text"
                      maxLength={4}
                      value={transponderSquawk}
                      onChange={(e) => setTransponderSquawk(e.target.value)}
                      className="w-full px-3 py-2 bg-slate-50 border border-slate-200 rounded-xl text-xs font-mono font-bold outline-none focus:border-emerald-500"
                    />
                  </div>
                </div>

                <button
                  type="submit"
                  disabled={clearanceMutation.isPending}
                  className="w-full py-3 bg-slate-900 hover:bg-slate-800 text-white rounded-xl text-xs font-black transition flex items-center justify-center space-x-1.5 shadow"
                >
                  <Send className="w-3.5 h-3.5" />
                  <span>{clearanceMutation.isPending ? 'Transmitting...' : 'Transmit Clearance'}</span>
                </button>
              </form>
            </div>

            {/* Ground Radar Clearances Feed */}
            <div className="lg:col-span-2 bg-white rounded-3xl p-6 sm:p-8 border border-slate-200 shadow-sm space-y-4">
              <h2 className="text-sm font-bold text-slate-900 flex items-center space-x-2">
                <Clock className="w-4 h-4 text-emerald-600" />
                <span>Active Apron Surface Movements & Transponder Tracking</span>
              </h2>

              <div className="overflow-x-auto">
                <table className="w-full text-left text-xs">
                  <thead>
                    <tr className="border-b border-slate-200 text-slate-400 uppercase font-bold text-[10px]">
                      <th className="py-2.5">Flight</th>
                      <th className="py-2.5">Clearance</th>
                      <th className="py-2.5">Assigned Route</th>
                      <th className="py-2.5">Squawk</th>
                      <th className="py-2.5">Status</th>
                      <th className="py-2.5">Time</th>
                    </tr>
                  </thead>
                  <tbody className="divide-y divide-slate-100">
                    {radar.activeClearances && radar.activeClearances.length > 0 ? (
                      radar.activeClearances.map((c) => (
                        <tr key={c.id} className="hover:bg-slate-50">
                          <td className="py-3 font-mono font-black text-slate-900">{c.flightNumber}</td>
                          <td className="py-3 font-semibold text-slate-800">{c.clearanceType}</td>
                          <td className="py-3 font-mono text-slate-600 text-[11px]">{c.assignedRoute}</td>
                          <td className="py-3 font-mono font-bold text-sky-600">{c.transponderSquawk}</td>
                          <td className="py-3">
                            <span className="px-2 py-0.5 rounded-md font-mono text-[10px] font-bold bg-emerald-100 text-emerald-800">
                              {c.status}
                            </span>
                          </td>
                          <td className="py-3 font-mono text-[11px] text-slate-400">
                            {new Date(c.issuedAt).toLocaleTimeString()}
                          </td>
                        </tr>
                      ))
                    ) : (
                      <tr>
                        <td colSpan={6} className="text-center py-8 text-slate-400 text-xs">
                          No active apron ground movements currently dispatched.
                        </td>
                      </tr>
                    )}
                  </tbody>
                </table>
              </div>
            </div>
          </div>
        </div>
      )}
    </div>
  );
};
