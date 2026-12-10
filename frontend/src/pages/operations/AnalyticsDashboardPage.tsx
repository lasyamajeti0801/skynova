import React from 'react';
import { useQuery } from '@tanstack/react-query';
import { analyticsApi } from '../../api/analyticsApi';
import { ExecutiveKpiSummary, RouteAnalytics } from '../../types';
import { LoadingSpinner } from '../../components/common/LoadingSpinner';
import {
  TrendingUp,
  DollarSign,
  Clock,
  Users,
  ShieldCheck,
  ThumbsUp,
  Luggage,
  Plane
} from 'lucide-react';

export const AnalyticsDashboardPage: React.FC = () => {
  const { data: kpis, isLoading: kpisLoading } = useQuery<ExecutiveKpiSummary>({
    queryKey: ['executiveKpis'],
    queryFn: () => analyticsApi.getExecutiveKpiSummary(),
    refetchInterval: 15000,
  });

  const { data: routes, isLoading: routesLoading } = useQuery<RouteAnalytics[]>({
    queryKey: ['routeAnalytics'],
    queryFn: () => analyticsApi.getRouteAnalytics(),
    refetchInterval: 30000,
  });

  if (kpisLoading || routesLoading) {
    return <LoadingSpinner text="Aggregating executive operational intelligence & route metrics..." />;
  }

  return (
    <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-8 space-y-8">
      {/* Header */}
      <div className="flex flex-col sm:flex-row justify-between items-start sm:items-center gap-4 border-b border-slate-200 pb-4">
        <div>
          <h1 className="text-2xl font-black text-slate-900 flex items-center space-x-2">
            <TrendingUp className="w-6 h-6 text-sky-600" />
            <span>Executive Operational & Commercial Analytics</span>
          </h1>
          <p className="text-xs text-slate-500 mt-1">
            Real-time IATA/ICAO airline KPIs: On-Time Departure (OTP), Load Factors, Revenue, Fleet Airworthiness & NPS
          </p>
        </div>

        <div className="flex items-center space-x-2">
          <span className="w-2.5 h-2.5 rounded-full bg-emerald-500 animate-pulse" />
          <span className="text-[11px] font-mono font-bold text-slate-600">LIVE FEED &bull; 15s Auto-Sync</span>
        </div>
      </div>

      {kpis && (
        <div className="space-y-8">
          {/* 6 Executive KPI Cards */}
          <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-3 gap-5">
            {/* 1. Net Commercial Revenue */}
            <div className="p-6 rounded-3xl bg-white border border-slate-200 shadow-sm space-y-2 hover:border-sky-200 transition">
              <div className="flex justify-between items-start">
                <span className="text-[11px] font-bold uppercase tracking-wider text-slate-400">Net Revenue</span>
                <div className="p-2 bg-emerald-50 rounded-xl text-emerald-600">
                  <DollarSign className="w-4 h-4" />
                </div>
              </div>
              <div className="font-mono text-2xl font-black text-slate-900">
                ${Number(kpis.netRevenue).toLocaleString('en-US', { minimumFractionDigits: 2 })}
              </div>
              <div className="text-[11px] text-slate-500 flex justify-between pt-1 border-t border-slate-100">
                <span>Gross: ${Number(kpis.totalRevenue).toLocaleString()}</span>
                <span className="text-rose-500">Refunds: -${Number(kpis.totalRefunds).toLocaleString()}</span>
              </div>
            </div>

            {/* 2. On-Time Departure Performance (OTP) */}
            <div className="p-6 rounded-3xl bg-white border border-slate-200 shadow-sm space-y-2 hover:border-sky-200 transition">
              <div className="flex justify-between items-start">
                <span className="text-[11px] font-bold uppercase tracking-wider text-slate-400">On-Time Performance (OTP)</span>
                <div className="p-2 bg-sky-50 rounded-xl text-sky-600">
                  <Clock className="w-4 h-4" />
                </div>
              </div>
              <div className="flex items-baseline space-x-2">
                <span className="font-mono text-2xl font-black text-slate-900">{kpis.onTimePerformancePercentage}%</span>
                <span className="text-[11px] font-bold text-emerald-600">&ge; 85% Target</span>
              </div>
              <div className="text-[11px] text-slate-500 pt-1 border-t border-slate-100">
                {kpis.completedFlights} completed &bull; {kpis.delayedFlights} delayed (&gt;15 min)
              </div>
            </div>

            {/* 3. Passenger Load Factor */}
            <div className="p-6 rounded-3xl bg-white border border-slate-200 shadow-sm space-y-2 hover:border-sky-200 transition">
              <div className="flex justify-between items-start">
                <span className="text-[11px] font-bold uppercase tracking-wider text-slate-400">Passenger Load Factor</span>
                <div className="p-2 bg-indigo-50 rounded-xl text-indigo-600">
                  <Users className="w-4 h-4" />
                </div>
              </div>
              <div className="flex items-baseline space-x-2">
                <span className="font-mono text-2xl font-black text-slate-900">{kpis.averageLoadFactorPercentage}%</span>
                <span className="text-[11px] font-bold text-slate-500">Seat Occupancy</span>
              </div>
              <div className="text-[11px] text-slate-500 pt-1 border-t border-slate-100">
                {kpis.totalPassengersCarried.toLocaleString()} passengers carried across fleet
              </div>
            </div>

            {/* 4. Fleet Availability */}
            <div className="p-6 rounded-3xl bg-white border border-slate-200 shadow-sm space-y-2 hover:border-sky-200 transition">
              <div className="flex justify-between items-start">
                <span className="text-[11px] font-bold uppercase tracking-wider text-slate-400">Fleet Airworthiness</span>
                <div className="p-2 bg-emerald-50 rounded-xl text-emerald-600">
                  <ShieldCheck className="w-4 h-4" />
                </div>
              </div>
              <div className="flex items-baseline space-x-2">
                <span className="font-mono text-2xl font-black text-slate-900">{kpis.fleetAvailabilityPercentage}%</span>
                <span className="text-[11px] font-bold text-emerald-600">Operational</span>
              </div>
              <div className="text-[11px] text-slate-500 pt-1 border-t border-slate-100">
                {kpis.airworthyAircraft} of {kpis.totalAircraft} aircraft flight-ready
              </div>
            </div>

            {/* 5. Net Promoter Score (NPS) */}
            <div className="p-6 rounded-3xl bg-white border border-slate-200 shadow-sm space-y-2 hover:border-sky-200 transition">
              <div className="flex justify-between items-start">
                <span className="text-[11px] font-bold uppercase tracking-wider text-slate-400">Net Promoter Score (NPS)</span>
                <div className="p-2 bg-amber-50 rounded-xl text-amber-600">
                  <ThumbsUp className="w-4 h-4" />
                </div>
              </div>
              <div className="flex items-baseline space-x-2">
                <span className="font-mono text-2xl font-black text-slate-900">+{kpis.netPromoterScore}</span>
                <span className="text-[11px] font-bold text-emerald-600">Excellent</span>
              </div>
              <div className="text-[11px] text-slate-500 pt-1 border-t border-slate-100">
                Scale: -100 to +100 &bull; Promoters vs Detractors
              </div>
            </div>

            {/* 6. Baggage Mishandling Rate */}
            <div className="p-6 rounded-3xl bg-white border border-slate-200 shadow-sm space-y-2 hover:border-sky-200 transition">
              <div className="flex justify-between items-start">
                <span className="text-[11px] font-bold uppercase tracking-wider text-slate-400">Baggage Mishandling (MBR)</span>
                <div className="p-2 bg-teal-50 rounded-xl text-teal-600">
                  <Luggage className="w-4 h-4" />
                </div>
              </div>
              <div className="flex items-baseline space-x-2">
                <span className="font-mono text-2xl font-black text-slate-900">{kpis.baggageMishandlingRate}</span>
                <span className="text-[11px] font-bold text-slate-500">per 1,000 bags</span>
              </div>
              <div className="text-[11px] text-slate-500 pt-1 border-t border-slate-100">
                {kpis.totalLostBaggageClaims} claims on {kpis.totalCheckedBaggage.toLocaleString()} checked bags
              </div>
            </div>
          </div>

          {/* Route Performance & Commercial Breakdown */}
          <div className="bg-white rounded-3xl p-6 sm:p-8 border border-slate-200 shadow-sm space-y-4">
            <h3 className="text-sm font-bold text-slate-900 flex items-center space-x-2">
              <Plane className="w-4 h-4 text-sky-600" />
              <span>Route Profitability & Passenger Load Factors</span>
            </h3>

            <div className="overflow-x-auto">
              <table className="w-full text-left text-xs">
                <thead>
                  <tr className="border-b border-slate-200 text-slate-400 uppercase font-bold text-[10px]">
                    <th className="py-2.5">Sector Route</th>
                    <th className="py-2.5">Origin City</th>
                    <th className="py-2.5">Destination City</th>
                    <th className="py-2.5">Flights</th>
                    <th className="py-2.5">Passengers</th>
                    <th className="py-2.5">Load Factor</th>
                    <th className="py-2.5">Total Revenue</th>
                  </tr>
                </thead>
                <tbody className="divide-y divide-slate-100">
                  {routes && routes.length > 0 ? (
                    routes.map((r) => (
                      <tr key={r.routeId} className="hover:bg-slate-50">
                        <td className="py-3 font-mono font-black text-slate-900">{r.routeCode}</td>
                        <td className="py-3 font-semibold text-slate-700">
                          {r.originCity} ({r.originIata})
                        </td>
                        <td className="py-3 font-semibold text-slate-700">
                          {r.destinationCity} ({r.destinationIata})
                        </td>
                        <td className="py-3 font-mono font-bold text-slate-800">{r.totalFlights}</td>
                        <td className="py-3 font-mono font-bold text-slate-800">{r.totalPassengers.toLocaleString()}</td>
                        <td className="py-3">
                          <span
                            className={`px-2 py-0.5 rounded-md font-mono text-[10px] font-bold ${
                              r.averageLoadFactorPercentage >= 80
                                ? 'bg-emerald-100 text-emerald-800'
                                : 'bg-amber-100 text-amber-800'
                            }`}
                          >
                            {r.averageLoadFactorPercentage}%
                          </span>
                        </td>
                        <td className="py-3 font-mono font-black text-slate-900">
                          ${Number(r.totalRevenue).toLocaleString('en-US', { minimumFractionDigits: 2 })}
                        </td>
                      </tr>
                    ))
                  ) : (
                    <tr>
                      <td colSpan={7} className="text-center py-6 text-slate-400 text-xs">
                        No commercial route data found.
                      </td>
                    </tr>
                  )}
                </tbody>
              </table>
            </div>
          </div>
        </div>
      )}
    </div>
  );
};
