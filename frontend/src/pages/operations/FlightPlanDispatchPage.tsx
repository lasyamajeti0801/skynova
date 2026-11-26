import React, { useState } from 'react';
import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query';
import { dispatchApi } from '../../api/dispatchApi';
import { OperationalFlightPlan, GenerateOfpRequest } from '../../types';
import { LoadingSpinner } from '../../components/common/LoadingSpinner';
import {
  FileText,
  Fuel,
  Compass,
  CheckCircle,
  AlertCircle,
  PenTool,
  Send,
  Navigation
} from 'lucide-react';

export const FlightPlanDispatchPage: React.FC = () => {
  const queryClient = useQueryClient();
  const [flightId, setFlightId] = useState<number>(1);
  const [plannedFlightLevel, setPlannedFlightLevel] = useState<string>('FL370');
  const [costIndex, setCostIndex] = useState<number>(45);
  const [tripFuelKg, setTripFuelKg] = useState<number>(24000);
  const [alternateAirportIata, setAlternateAirportIata] = useState<string>('BOS');
  const [etopsRuleMinutes, setEtopsRuleMinutes] = useState<number>(180);
  const [extraHoldingFuelKg, setExtraHoldingFuelKg] = useState<number>(500);

  const [captainName, setCaptainName] = useState<string>('Capt. Marcus Vance');
  const [successMessage, setSuccessMessage] = useState<string | null>(null);
  const [errorMessage, setErrorMessage] = useState<string | null>(null);

  const { data: ofp, isLoading } = useQuery<OperationalFlightPlan>({
    queryKey: ['flightOfp', flightId],
    queryFn: () => dispatchApi.getOfpByFlight(flightId),
    retry: false,
  });

  const generateMutation = useMutation({
    mutationFn: (payload: GenerateOfpRequest) => dispatchApi.generateOfp(payload),
    onSuccess: (data) => {
      setSuccessMessage(`Generated OFP ${data.ofpNumber}! Block fuel: ${data.blockFuelKg} kg`);
      setErrorMessage(null);
      queryClient.invalidateQueries({ queryKey: ['flightOfp', flightId] });
      setTimeout(() => setSuccessMessage(null), 3500);
    },
    onError: (err: any) => {
      setErrorMessage(err.response?.data?.message || 'Failed to generate flight plan.');
    },
  });

  const signMutation = useMutation({
    mutationFn: () => dispatchApi.signOfp(flightId, captainName),
    onSuccess: (data) => {
      setSuccessMessage(`OFP accepted and signed by ${data.captainSignature}`);
      setErrorMessage(null);
      queryClient.invalidateQueries({ queryKey: ['flightOfp', flightId] });
      setTimeout(() => setSuccessMessage(null), 3500);
    },
    onError: (err: any) => {
      setErrorMessage(err.response?.data?.message || 'Failed to sign OFP.');
    },
  });

  const handleGenerate = (e: React.FormEvent) => {
    e.preventDefault();
    generateMutation.mutate({
      flightId,
      plannedFlightLevel,
      costIndex,
      tripFuelKg,
      alternateAirportIata,
      etopsRuleMinutes,
      extraHoldingFuelKg,
    });
  };

  return (
    <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-8 space-y-8">
      {/* Header */}
      <div className="flex flex-col sm:flex-row justify-between items-start sm:items-center gap-4 border-b border-slate-200 pb-4">
        <div>
          <h1 className="text-2xl font-black text-slate-900 flex items-center space-x-2">
            <FileText className="w-6 h-6 text-sky-600" />
            <span>Operational Flight Plan (OFP) & Dispatch Release</span>
          </h1>
          <p className="text-xs text-slate-500 mt-1">
            ICAO Annex 6 Critical Fuel breakdown, ETOPS critical point routing, navigational waypoints, and PIC electronic signoff
          </p>
        </div>

        <div className="flex items-center space-x-3">
          <label className="text-xs font-bold text-slate-500">Flight ID:</label>
          <input
            type="number"
            min={1}
            value={flightId}
            onChange={(e) => setFlightId(Number(e.target.value))}
            className="w-24 px-3 py-1.5 bg-slate-50 border border-slate-200 rounded-xl text-xs font-mono font-black outline-none focus:border-sky-500"
          />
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

      <div className="grid grid-cols-1 lg:grid-cols-3 gap-8">
        {/* Left Column: Generate OFP Form */}
        <div className="bg-white rounded-3xl p-6 sm:p-8 border border-slate-200 shadow-sm space-y-6">
          <div>
            <h2 className="text-sm font-bold text-slate-900 flex items-center space-x-2">
              <Compass className="w-4 h-4 text-sky-600" />
              <span>Compute Flight Plan & Critical Fuel</span>
            </h2>
            <p className="text-xs text-slate-500 mt-1">Calculate reserve, alternate, and block fuel loads</p>
          </div>

          <form onSubmit={handleGenerate} className="space-y-4">
            <div className="grid grid-cols-2 gap-3">
              <div>
                <label className="block text-[10px] font-bold uppercase tracking-wider text-slate-500 mb-1">
                  Flight Level
                </label>
                <input
                  type="text"
                  required
                  value={plannedFlightLevel}
                  onChange={(e) => setPlannedFlightLevel(e.target.value)}
                  className="w-full px-3 py-2 bg-slate-50 border border-slate-200 rounded-xl text-xs font-mono font-bold outline-none focus:border-sky-500"
                />
              </div>

              <div>
                <label className="block text-[10px] font-bold uppercase tracking-wider text-slate-500 mb-1">
                  Cost Index
                </label>
                <input
                  type="number"
                  min={0}
                  max={999}
                  required
                  value={costIndex}
                  onChange={(e) => setCostIndex(Number(e.target.value))}
                  className="w-full px-3 py-2 bg-slate-50 border border-slate-200 rounded-xl text-xs font-mono font-bold outline-none focus:border-sky-500"
                />
              </div>
            </div>

            <div>
              <label className="block text-[10px] font-bold uppercase tracking-wider text-slate-500 mb-1">
                Trip Fuel (kg)
              </label>
              <input
                type="number"
                min={500}
                required
                value={tripFuelKg}
                onChange={(e) => setTripFuelKg(Number(e.target.value))}
                className="w-full px-3 py-2 bg-slate-50 border border-slate-200 rounded-xl text-xs font-mono font-bold outline-none focus:border-sky-500"
              />
            </div>

            <div className="grid grid-cols-2 gap-3">
              <div>
                <label className="block text-[10px] font-bold uppercase tracking-wider text-slate-500 mb-1">
                  Alternate IATA
                </label>
                <input
                  type="text"
                  maxLength={4}
                  required
                  value={alternateAirportIata}
                  onChange={(e) => setAlternateAirportIata(e.target.value.toUpperCase())}
                  className="w-full px-3 py-2 bg-slate-50 border border-slate-200 rounded-xl text-xs font-mono font-bold outline-none focus:border-sky-500"
                />
              </div>

              <div>
                <label className="block text-[10px] font-bold uppercase tracking-wider text-slate-500 mb-1">
                  ETOPS (min)
                </label>
                <select
                  value={etopsRuleMinutes}
                  onChange={(e) => setEtopsRuleMinutes(Number(e.target.value))}
                  className="w-full px-3 py-2 bg-slate-50 border border-slate-200 rounded-xl text-xs font-bold outline-none focus:border-sky-500"
                >
                  <option value={120}>120 Minutes</option>
                  <option value={180}>180 Minutes</option>
                  <option value={240}>240 Minutes</option>
                </select>
              </div>
            </div>

            <div>
              <label className="block text-[10px] font-bold uppercase tracking-wider text-slate-500 mb-1">
                Extra Holding Fuel (kg)
              </label>
              <input
                type="number"
                min={0}
                value={extraHoldingFuelKg}
                onChange={(e) => setExtraHoldingFuelKg(Number(e.target.value))}
                className="w-full px-3 py-2 bg-slate-50 border border-slate-200 rounded-xl text-xs font-mono font-bold outline-none focus:border-sky-500"
              />
            </div>

            <button
              type="submit"
              disabled={generateMutation.isPending}
              className="w-full py-3 bg-slate-900 hover:bg-slate-800 text-white rounded-xl text-xs font-black transition flex items-center justify-center space-x-1.5 shadow"
            >
              <Send className="w-3.5 h-3.5" />
              <span>{generateMutation.isPending ? 'Computing OFP...' : 'Generate & File OFP'}</span>
            </button>
          </form>
        </div>

        {/* Right 2 Columns: OFP Details & Sign-off */}
        <div className="lg:col-span-2 space-y-6">
          {isLoading ? (
            <LoadingSpinner text="Retrieving operational flight release..." />
          ) : ofp ? (
            <div className="bg-white rounded-3xl p-6 sm:p-8 border border-slate-200 shadow-sm space-y-6">
              <div className="flex flex-col sm:flex-row justify-between items-start sm:items-center gap-2 border-b border-slate-100 pb-4">
                <div>
                  <span className="text-[10px] font-mono font-bold text-sky-600 block">
                    {ofp.ofpNumber}
                  </span>
                  <h3 className="font-mono text-xl font-black text-slate-900">
                    Flight {ofp.flightNumber} ({ofp.originIata} → {ofp.destinationIata})
                  </h3>
                </div>

                <div className="flex items-center space-x-2">
                  <span className="px-2.5 py-1 rounded-lg text-xs font-mono font-bold bg-slate-100 text-slate-800">
                    {ofp.plannedFlightLevel} • CI {ofp.costIndex}
                  </span>
                  <span
                    className={`px-2.5 py-1 rounded-lg text-xs font-mono font-bold ${
                      ofp.dispatchStatus === 'ACCEPTED_BY_CAPTAIN'
                        ? 'bg-emerald-100 text-emerald-800'
                        : 'bg-sky-100 text-sky-800'
                    }`}
                  >
                    {ofp.dispatchStatus}
                  </span>
                </div>
              </div>

              {/* Critical Fuel Breakdown Table */}
              <div className="space-y-3">
                <h4 className="text-xs font-bold uppercase tracking-wider text-slate-400 flex items-center space-x-1.5">
                  <Fuel className="w-4 h-4 text-amber-500" />
                  <span>ICAO Annex 6 Fuel Breakdown (kg)</span>
                </h4>

                <div className="grid grid-cols-2 sm:grid-cols-3 gap-3">
                  <div className="p-3 bg-slate-50 rounded-2xl border border-slate-100">
                    <span className="text-[10px] font-bold text-slate-400 uppercase block">Trip Fuel</span>
                    <span className="font-mono text-sm font-black text-slate-900">{ofp.tripFuelKg} kg</span>
                  </div>
                  <div className="p-3 bg-slate-50 rounded-2xl border border-slate-100">
                    <span className="text-[10px] font-bold text-slate-400 uppercase block">Contingency (5%)</span>
                    <span className="font-mono text-sm font-black text-slate-900">{ofp.contingencyFuelKg} kg</span>
                  </div>
                  <div className="p-3 bg-slate-50 rounded-2xl border border-slate-100">
                    <span className="text-[10px] font-bold text-slate-400 uppercase block">Alternate ({ofp.alternateAirportIata})</span>
                    <span className="font-mono text-sm font-black text-slate-900">{ofp.alternateFuelKg} kg</span>
                  </div>
                  <div className="p-3 bg-slate-50 rounded-2xl border border-slate-100">
                    <span className="text-[10px] font-bold text-slate-400 uppercase block">Final Reserve (30m)</span>
                    <span className="font-mono text-sm font-black text-slate-900">{ofp.finalReserveFuelKg} kg</span>
                  </div>
                  <div className="p-3 bg-slate-50 rounded-2xl border border-slate-100">
                    <span className="text-[10px] font-bold text-slate-400 uppercase block">Extra Holding</span>
                    <span className="font-mono text-sm font-black text-slate-900">{ofp.extraHoldingFuelKg} kg</span>
                  </div>
                  <div className="p-3 bg-sky-50 rounded-2xl border border-sky-100">
                    <span className="text-[10px] font-bold text-sky-600 uppercase block">Total Block Fuel</span>
                    <span className="font-mono text-sm font-black text-sky-700">{ofp.blockFuelKg} kg</span>
                  </div>
                </div>
              </div>

              {/* Waypoints Table */}
              {ofp.waypoints && ofp.waypoints.length > 0 && (
                <div className="space-y-3">
                  <h4 className="text-xs font-bold uppercase tracking-wider text-slate-400 flex items-center space-x-1.5">
                    <Navigation className="w-4 h-4 text-sky-500" />
                    <span>En-Route Navigational Waypoints</span>
                  </h4>

                  <div className="overflow-x-auto">
                    <table className="w-full text-left text-xs">
                      <thead>
                        <tr className="border-b border-slate-100 text-slate-400 uppercase font-bold text-[10px]">
                          <th className="py-2">Seq</th>
                          <th className="py-2">Fix</th>
                          <th className="py-2">Airway</th>
                          <th className="py-2">Level</th>
                          <th className="py-2">Wind (kts)</th>
                          <th className="py-2">OAT (°C)</th>
                        </tr>
                      </thead>
                      <tbody className="divide-y divide-slate-100 font-mono">
                        {ofp.waypoints.map((wp) => (
                          <tr key={wp.id} className="hover:bg-slate-50">
                            <td className="py-2 text-slate-400">{wp.sequenceOrder}</td>
                            <td className="py-2 font-black text-slate-900">{wp.waypointIdent}</td>
                            <td className="py-2 text-sky-600">{wp.airway}</td>
                            <td className="py-2">{wp.flightLevel}</td>
                            <td className="py-2 text-slate-600">+{wp.windComponentKts}</td>
                            <td className="py-2 text-slate-600">{wp.temperatureCelsius}°C</td>
                          </tr>
                        ))}
                      </tbody>
                    </table>
                  </div>
                </div>
              )}

              {/* Captain Electronic Signature Release */}
              <div className="p-5 bg-slate-50 rounded-2xl border border-slate-200 flex flex-col sm:flex-row justify-between items-start sm:items-center gap-4">
                <div>
                  <span className="text-[10px] font-bold uppercase tracking-wider text-slate-500 block">
                    Captain Electronic Release Sign-Off
                  </span>
                  <span className="text-xs font-semibold text-slate-800">
                    {ofp.captainSignature ? (
                      <span className="text-emerald-700 flex items-center space-x-1 mt-0.5">
                        <CheckCircle className="w-3.5 h-3.5" />
                        <span>Accepted by: {ofp.captainSignature}</span>
                      </span>
                    ) : (
                      'Pending Pilot-in-Command Signature'
                    )}
                  </span>
                </div>

                {!ofp.captainSignature && (
                  <div className="flex items-center space-x-2 w-full sm:w-auto">
                    <input
                      type="text"
                      value={captainName}
                      onChange={(e) => setCaptainName(e.target.value)}
                      placeholder="Capt. Name"
                      className="px-3 py-1.5 bg-white border border-slate-200 rounded-xl text-xs font-bold outline-none focus:border-sky-500"
                    />
                    <button
                      onClick={() => signMutation.mutate()}
                      disabled={signMutation.isPending}
                      className="px-4 py-1.5 bg-sky-600 hover:bg-sky-500 text-white rounded-xl text-xs font-bold shadow flex items-center space-x-1 transition"
                    >
                      <PenTool className="w-3 h-3" />
                      <span>{signMutation.isPending ? 'Signing...' : 'Sign OFP'}</span>
                    </button>
                  </div>
                )}
              </div>
            </div>
          ) : (
            <div className="bg-white rounded-3xl p-12 border border-slate-200 text-center text-slate-400 text-xs shadow-sm">
              No active Operational Flight Plan filed for Flight ID #{flightId}. Use the generator form to compute fuel and release the flight.
            </div>
          )}
        </div>
      </div>
    </div>
  );
};
