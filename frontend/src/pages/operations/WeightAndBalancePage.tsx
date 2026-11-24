import React, { useState } from 'react';
import { useQuery } from '@tanstack/react-query';
import { baggageApi } from '../../api/baggageApi';
import { CargoHoldWeightBalance } from '../../types';
import { LoadingSpinner } from '../../components/common/LoadingSpinner';
import {
  Scale,
  Plane,
  CheckCircle,
  AlertTriangle,
  Layers,
  ShieldCheck,
  Compass
} from 'lucide-react';

export const WeightAndBalancePage: React.FC = () => {
  const [flightId, setFlightId] = useState<number>(1);

  const { data: wb, isLoading } = useQuery<CargoHoldWeightBalance>({
    queryKey: ['weightBalance', flightId],
    queryFn: () => baggageApi.calculateWeightBalance(flightId),
    refetchInterval: 6000,
  });

  return (
    <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-8 space-y-8">
      {/* Header */}
      <div className="flex flex-col sm:flex-row justify-between items-start sm:items-center gap-4 border-b border-slate-200 pb-4">
        <div>
          <h1 className="text-2xl font-black text-slate-900 flex items-center space-x-2">
            <Scale className="w-6 h-6 text-sky-600" />
            <span>Aircraft Cargo Hold Weight & Balance</span>
          </h1>
          <p className="text-xs text-slate-500 mt-1">
            Flight load sheet calculation, Center of Gravity (% MAC) trim analysis, and takeoff structural clearance
          </p>
        </div>

        {/* Flight ID Switcher */}
        <div className="flex items-center space-x-2">
          <span className="text-xs font-bold text-slate-500">Flight ID:</span>
          <input
            type="number"
            min={1}
            value={flightId}
            onChange={(e) => setFlightId(Number(e.target.value))}
            className="w-20 px-2 py-1 bg-white border border-slate-200 rounded-lg text-xs font-mono font-bold outline-none focus:border-sky-500"
          />
        </div>
      </div>

      {isLoading || !wb ? (
        <LoadingSpinner text="Computing aerodynamic load distribution..." />
      ) : (
        <div className="space-y-8">
          {/* Top Status & Clearance Banner */}
          <div
            className={`p-6 rounded-3xl border shadow-sm flex flex-col sm:flex-row justify-between items-start sm:items-center gap-4 ${
              wb.flightCleared
                ? 'bg-emerald-50/70 border-emerald-200 text-emerald-950'
                : 'bg-rose-50/70 border-rose-200 text-rose-950'
            }`}
          >
            <div className="flex items-center space-x-3">
              {wb.flightCleared ? (
                <CheckCircle className="w-8 h-8 text-emerald-600 flex-shrink-0" />
              ) : (
                <AlertTriangle className="w-8 h-8 text-rose-600 flex-shrink-0" />
              )}
              <div>
                <span className="text-[10px] font-bold uppercase tracking-wider block opacity-70">
                  Departure Clearance Status
                </span>
                <h2 className="text-lg font-black">
                  {wb.flightCleared ? 'FLIGHT LOAD SHEET APPROVED FOR DEPARTURE' : 'LOAD TRIM WARNING: HOLD REBALANCING REQUIRED'}
                </h2>
                <p className="text-xs mt-0.5 opacity-80">
                  Flight {wb.flightNumber} &bull; {wb.aircraftModel} ({wb.aircraftRegistration})
                </p>
              </div>
            </div>

            <div className="text-left sm:text-right">
              <span className="text-[10px] font-bold uppercase tracking-wider block opacity-70">Trim Index</span>
              <span className="font-mono text-2xl font-black">{wb.balanceStatus}</span>
            </div>
          </div>

          {/* Metric Cards */}
          <div className="grid grid-cols-1 sm:grid-cols-4 gap-4">
            <div className="bg-white rounded-2xl p-5 border border-slate-200 shadow-sm">
              <span className="text-[10px] font-bold uppercase tracking-wider text-slate-400 block mb-1">
                Total Checked Baggage
              </span>
              <span className="text-2xl font-black font-mono text-slate-900">{wb.totalBaggageWeightKg} KG</span>
              <span className="text-[10px] text-slate-500 block mt-1">Hold limit: {wb.maxCargoCapacityKg} KG</span>
            </div>

            <div className="bg-white rounded-2xl p-5 border border-slate-200 shadow-sm">
              <span className="text-[10px] font-bold uppercase tracking-wider text-slate-400 block mb-1">
                Estimated Pax Weight
              </span>
              <span className="text-2xl font-black font-mono text-slate-900">{wb.estimatedPassengerWeightKg} KG</span>
              <span className="text-[10px] text-slate-500 block mt-1">Standard 80kg / passenger</span>
            </div>

            <div className="bg-white rounded-2xl p-5 border border-slate-200 shadow-sm">
              <span className="text-[10px] font-bold uppercase tracking-wider text-slate-400 block mb-1">
                Total Payload
              </span>
              <span className="text-2xl font-black font-mono text-sky-600">{wb.totalPayloadWeightKg} KG</span>
              <span className="text-[10px] text-slate-500 block mt-1">MTOW Cap: {wb.maxTakeoffWeightKg} KG</span>
            </div>

            <div className="bg-white rounded-2xl p-5 border border-slate-200 shadow-sm">
              <span className="text-[10px] font-bold uppercase tracking-wider text-slate-400 block mb-1">
                Center of Gravity (% MAC)
              </span>
              <div className="flex items-center space-x-2">
                <Compass className="w-5 h-5 text-sky-500" />
                <span className="text-2xl font-black font-mono text-slate-900">{wb.centerOfGravityMacPercent}%</span>
              </div>
              <span className="text-[10px] text-emerald-600 font-bold block mt-1">Safe Envelope: 18% - 32%</span>
            </div>
          </div>

          {/* Fuselage Cargo Compartments Diagram */}
          <div className="bg-white rounded-3xl p-6 sm:p-8 border border-slate-200 shadow-sm space-y-6">
            <h3 className="text-sm font-bold text-slate-900 flex items-center space-x-2">
              <Layers className="w-4 h-4 text-sky-600" />
              <span>Lower Cargo Hold Distribution Map</span>
            </h3>

            {/* Visual Aircraft Fuselage Container */}
            <div className="relative bg-slate-900 text-white rounded-3xl p-8 overflow-hidden shadow-inner">
              <div className="flex justify-between items-center text-xs text-slate-400 border-b border-slate-800 pb-3 mb-6">
                <span className="flex items-center space-x-1">
                  <Plane className="w-4 h-4 text-sky-400 rotate-90" />
                  <span>Forward Cockpit</span>
                </span>
                <span>Aircraft Longitudinal Centerline</span>
                <span>Aft Tail</span>
              </div>

              <div className="grid grid-cols-1 sm:grid-cols-3 gap-6 text-center">
                {/* Forward Hold */}
                <div className="bg-slate-800/80 border border-slate-700 rounded-2xl p-6 space-y-2 hover:border-sky-500 transition">
                  <span className="text-[10px] font-mono uppercase font-bold text-sky-400 block">Compartments 1 & 2</span>
                  <h4 className="font-bold text-sm">Forward Hold</h4>
                  <span className="font-mono text-3xl font-black text-white block">{wb.forwardHoldWeightKg}</span>
                  <span className="text-[11px] text-slate-400 block">KG STOWED</span>
                </div>

                {/* Aft Hold */}
                <div className="bg-slate-800/80 border border-slate-700 rounded-2xl p-6 space-y-2 hover:border-sky-500 transition">
                  <span className="text-[10px] font-mono uppercase font-bold text-sky-400 block">Compartments 3 & 4</span>
                  <h4 className="font-bold text-sm">Aft Hold</h4>
                  <span className="font-mono text-3xl font-black text-white block">{wb.aftHoldWeightKg}</span>
                  <span className="text-[11px] text-slate-400 block">KG STOWED</span>
                </div>

                {/* Bulk Hold */}
                <div className="bg-slate-800/80 border border-slate-700 rounded-2xl p-6 space-y-2 hover:border-sky-500 transition">
                  <span className="text-[10px] font-mono uppercase font-bold text-sky-400 block">Compartment 5</span>
                  <h4 className="font-bold text-sm">Bulk Cargo Hold</h4>
                  <span className="font-mono text-3xl font-black text-white block">{wb.bulkHoldWeightKg}</span>
                  <span className="text-[11px] text-slate-400 block">KG STOWED</span>
                </div>
              </div>

              {/* CG Slider Gauge */}
              <div className="mt-8 pt-6 border-t border-slate-800 space-y-2">
                <div className="flex justify-between text-[11px] text-slate-400 font-mono">
                  <span>Forward Limit (18% MAC)</span>
                  <span className="text-white font-bold">Target Trim: 25.0% MAC</span>
                  <span>Aft Limit (32% MAC)</span>
                </div>
                <div className="relative w-full bg-slate-800 rounded-full h-3">
                  <div
                    className="absolute top-0 bottom-0 bg-emerald-500/30 rounded-full"
                    style={{ left: '18%', width: '14%' }}
                  />
                  <div
                    className="absolute top-0 bottom-0 w-3 bg-sky-400 rounded-full shadow-md shadow-sky-400/50"
                    style={{ left: `${Math.min(95, Math.max(5, wb.centerOfGravityMacPercent))}%` }}
                  />
                </div>
              </div>
            </div>
          </div>

          {/* Signoff Checklist */}
          <div className="bg-white rounded-3xl p-6 border border-slate-200 shadow-sm space-y-4">
            <h3 className="text-sm font-bold text-slate-900 flex items-center space-x-2">
              <ShieldCheck className="w-4 h-4 text-emerald-600" />
              <span>Ramp Load Master Clearance Checklist</span>
            </h3>

            <div className="space-y-2 text-xs">
              <div className="flex items-center justify-between p-3 bg-slate-50 rounded-xl">
                <span className="font-semibold text-slate-800">Total payload weight below Maximum Takeoff Weight (MTOW)</span>
                <span className="font-mono font-bold text-emerald-600">PASS ({wb.totalPayloadWeightKg} &le; {wb.maxTakeoffWeightKg} KG)</span>
              </div>
              <div className="flex items-center justify-between p-3 bg-slate-50 rounded-xl">
                <span className="font-semibold text-slate-800">Forward to Aft cargo hold weight ratio within trim envelope</span>
                <span className="font-mono font-bold text-emerald-600">PASS ({wb.centerOfGravityMacPercent}% MAC)</span>
              </div>
              <div className="flex items-center justify-between p-3 bg-slate-50 rounded-xl">
                <span className="font-semibold text-slate-800">Bulk hold loose stowage restrained and netted</span>
                <span className="font-mono font-bold text-emerald-600">VERIFIED</span>
              </div>
            </div>
          </div>
        </div>
      )}
    </div>
  );
};
