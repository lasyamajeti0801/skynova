import React, { useState } from 'react';
import { useQuery } from '@tanstack/react-query';
import { atcApi } from '../../api/atcApi';
import { AirportSlotAllocation } from '../../types';
import { LoadingSpinner } from '../../components/common/LoadingSpinner';
import {
  Calendar,
  Clock,
  CheckCircle
} from 'lucide-react';

export const AirportSlotManagementPage: React.FC = () => {
  const [airportId, setAirportId] = useState<number>(1);
  const [season, setSeason] = useState<string>('S26');

  const { data: slots, isLoading } = useQuery<AirportSlotAllocation[]>({
    queryKey: ['airportSlots', airportId, season],
    queryFn: () => atcApi.getSlots(airportId, season),
  });

  if (isLoading) {
    return <LoadingSpinner text="Retrieving IATA Level 3 coordinated slot allocations & 80/20 precedence logs..." />;
  }

  const arrivalCount = slots?.filter((s) => s.movementType === 'ARRIVAL').length ?? 0;
  const departureCount = slots?.filter((s) => s.movementType === 'DEPARTURE').length ?? 0;
  const grandfatherCount = slots?.filter((s) => s.historicalPrecedence).length ?? 0;

  return (
    <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-8 space-y-8">
      {/* Header */}
      <div className="flex flex-col sm:flex-row justify-between items-start sm:items-center gap-4 border-b border-slate-200 pb-4">
        <div>
          <h1 className="text-2xl font-black text-slate-900 flex items-center space-x-2">
            <Calendar className="w-6 h-6 text-sky-600" />
            <span>IATA Airport Slot Coordination & Capacity Management</span>
          </h1>
          <p className="text-xs text-slate-500 mt-1">
            IATA Worldwide Airport Slots Guidelines (WASG), Level 3 scheduling, historical precedence (80/20 rule), and runway throughput
          </p>
        </div>

        <div className="flex items-center space-x-3">
          <select
            value={airportId}
            onChange={(e) => setAirportId(Number(e.target.value))}
            className="px-3 py-2 bg-slate-50 border border-slate-200 rounded-xl text-xs font-bold font-mono outline-none focus:border-sky-500"
          >
            <option value={1}>JFK - New York John F. Kennedy</option>
            <option value={2}>LHR - London Heathrow</option>
            <option value={3}>CDG - Paris Charles de Gaulle</option>
            <option value={4}>HND - Tokyo Haneda</option>
            <option value={5}>DXB - Dubai International</option>
          </select>

          <div className="flex bg-slate-100 p-1 rounded-xl">
            {['S26', 'W26'].map((s) => (
              <button
                key={s}
                onClick={() => setSeason(s)}
                className={`px-3 py-1 rounded-lg text-xs font-bold transition ${
                  season === s ? 'bg-white text-slate-900 shadow-xs' : 'text-slate-500 hover:text-slate-900'
                }`}
              >
                {s === 'S26' ? 'Summer 2026' : 'Winter 2026'}
              </button>
            ))}
          </div>
        </div>
      </div>

      {/* Summary KPI Cards */}
      <div className="grid grid-cols-2 sm:grid-cols-4 gap-4">
        <div className="p-5 bg-white rounded-3xl border border-slate-200 shadow-sm space-y-1">
          <span className="text-[10px] font-bold text-slate-400 uppercase tracking-wider block">
            Total Allocated Slots
          </span>
          <span className="font-mono text-2xl font-black text-slate-900">
            {slots?.length ?? 0}
          </span>
        </div>

        <div className="p-5 bg-white rounded-3xl border border-slate-200 shadow-sm space-y-1">
          <span className="text-[10px] font-bold text-slate-400 uppercase tracking-wider block">
            Arrival Windows
          </span>
          <span className="font-mono text-2xl font-black text-emerald-600">
            {arrivalCount}
          </span>
        </div>

        <div className="p-5 bg-white rounded-3xl border border-slate-200 shadow-sm space-y-1">
          <span className="text-[10px] font-bold text-slate-400 uppercase tracking-wider block">
            Departure Windows
          </span>
          <span className="font-mono text-2xl font-black text-sky-600">
            {departureCount}
          </span>
        </div>

        <div className="p-5 bg-white rounded-3xl border border-slate-200 shadow-sm space-y-1">
          <span className="text-[10px] font-bold text-slate-400 uppercase tracking-wider block">
            80/20 Grandfathered
          </span>
          <span className="font-mono text-2xl font-black text-indigo-600">
            {grandfatherCount}
          </span>
        </div>
      </div>

      {/* Slots Table */}
      <div className="bg-white rounded-3xl p-6 sm:p-8 border border-slate-200 shadow-sm space-y-4">
        <div className="flex justify-between items-center">
          <h2 className="text-sm font-bold text-slate-900 flex items-center space-x-2">
            <Clock className="w-4 h-4 text-sky-600" />
            <span>Coordinated Flight Movement Slots Schedule</span>
          </h2>
          <span className="text-xs font-mono text-slate-500">IATA WASG Level 3 Compliant</span>
        </div>

        <div className="overflow-x-auto">
          <table className="w-full text-left text-xs">
            <thead>
              <tr className="border-b border-slate-200 text-slate-400 uppercase font-bold text-[10px]">
                <th className="py-2.5">Slot Time (UTC)</th>
                <th className="py-2.5">Carrier</th>
                <th className="py-2.5">Airline Name</th>
                <th className="py-2.5">Movement</th>
                <th className="py-2.5">Season</th>
                <th className="py-2.5">80/20 Precedence</th>
                <th className="py-2.5">Status</th>
              </tr>
            </thead>
            <tbody className="divide-y divide-slate-100">
              {slots && slots.length > 0 ? (
                slots.map((s) => (
                  <tr key={s.id} className="hover:bg-slate-50">
                    <td className="py-3 font-mono font-black text-slate-900">{s.slotTime}</td>
                    <td className="py-3 font-mono font-bold text-sky-600">{s.airlineCode}</td>
                    <td className="py-3 font-medium text-slate-700">{s.airlineName}</td>
                    <td className="py-3">
                      <span
                        className={`px-2 py-0.5 rounded-md font-mono text-[10px] font-bold ${
                          s.movementType === 'ARRIVAL'
                            ? 'bg-emerald-100 text-emerald-800'
                            : 'bg-sky-100 text-sky-800'
                        }`}
                      >
                        {s.movementType}
                      </span>
                    </td>
                    <td className="py-3 font-mono text-slate-500 font-bold">{s.season}</td>
                    <td className="py-3">
                      {s.historicalPrecedence ? (
                        <span className="text-emerald-600 font-semibold flex items-center space-x-1">
                          <CheckCircle className="w-3.5 h-3.5" />
                          <span>Protected (80/20)</span>
                        </span>
                      ) : (
                        <span className="text-amber-600 font-semibold flex items-center space-x-1">
                          <Clock className="w-3.5 h-3.5" />
                          <span>Conditional</span>
                        </span>
                      )}
                    </td>
                    <td className="py-3">
                      <span className="px-2 py-0.5 rounded-md font-mono text-[10px] font-bold bg-slate-100 text-slate-700">
                        {s.status}
                      </span>
                    </td>
                  </tr>
                ))
              ) : (
                <tr>
                  <td colSpan={7} className="text-center py-8 text-slate-400 text-xs">
                    No coordinated slot allocations found for this airport and season.
                  </td>
                </tr>
              )}
            </tbody>
          </table>
        </div>
      </div>
    </div>
  );
};
