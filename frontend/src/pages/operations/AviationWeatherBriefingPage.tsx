import React, { useState } from 'react';
import { useQuery } from '@tanstack/react-query';
import { dispatchApi } from '../../api/dispatchApi';
import { AviationWeatherReport, NotamAdvisory } from '../../types';
import { LoadingSpinner } from '../../components/common/LoadingSpinner';
import {
  CloudSun,
  Wind,
  Eye,
  Gauge,
  Thermometer,
  FileWarning
} from 'lucide-react';

export const AviationWeatherBriefingPage: React.FC = () => {
  const [airportIata, setAirportIata] = useState<string>('JFK');

  const { data: weather, isLoading: weatherLoading } = useQuery<AviationWeatherReport>({
    queryKey: ['airportWeather', airportIata],
    queryFn: () => dispatchApi.getWeather(airportIata),
  });

  const { data: notams, isLoading: notamsLoading } = useQuery<NotamAdvisory[]>({
    queryKey: ['airportNotams', airportIata],
    queryFn: () => dispatchApi.getNotams(airportIata),
  });

  if (weatherLoading || notamsLoading) {
    return <LoadingSpinner text="Decoding METAR observation & FAA/ICAO NOTAM teleprinters..." />;
  }

  const getFlightCategoryBadge = (category: string) => {
    switch (category) {
      case 'VFR':
        return 'bg-emerald-100 text-emerald-800 border-emerald-300';
      case 'MVFR':
        return 'bg-sky-100 text-sky-800 border-sky-300';
      case 'IFR':
        return 'bg-rose-100 text-rose-800 border-rose-300';
      case 'LIFR':
        return 'bg-purple-100 text-purple-800 border-purple-300';
      default:
        return 'bg-slate-100 text-slate-800 border-slate-300';
    }
  };

  const getSeverityBadge = (severity: string) => {
    switch (severity) {
      case 'CRITICAL':
        return 'bg-rose-100 text-rose-800 border-rose-300';
      case 'HIGH':
        return 'bg-orange-100 text-orange-800 border-orange-300';
      case 'MEDIUM':
        return 'bg-amber-100 text-amber-800 border-amber-300';
      default:
        return 'bg-slate-100 text-slate-700 border-slate-200';
    }
  };

  return (
    <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-8 space-y-8">
      {/* Header */}
      <div className="flex flex-col sm:flex-row justify-between items-start sm:items-center gap-4 border-b border-slate-200 pb-4">
        <div>
          <h1 className="text-2xl font-black text-slate-900 flex items-center space-x-2">
            <CloudSun className="w-6 h-6 text-amber-500" />
            <span>Aviation Weather Briefing & NOTAM Teleprinters</span>
          </h1>
          <p className="text-xs text-slate-500 mt-1">
            Real-time decoded METAR reports, flight categories, altimeter pressure settings, and critical ICAO NOTAM safety bulletins
          </p>
        </div>

        <div className="flex items-center space-x-3">
          <label className="text-xs font-bold text-slate-500">Select IATA Station:</label>
          <div className="flex bg-slate-100 p-1 rounded-2xl">
            {['JFK', 'LHR', 'CDG', 'DXB', 'HND'].map((iata) => (
              <button
                key={iata}
                onClick={() => setAirportIata(iata)}
                className={`px-3 py-1.5 rounded-xl text-xs font-mono font-black transition ${
                  airportIata === iata ? 'bg-white text-slate-900 shadow-xs' : 'text-slate-500 hover:text-slate-900'
                }`}
              >
                {iata}
              </button>
            ))}
          </div>
        </div>
      </div>

      {/* METAR Section */}
      {weather && (
        <div className="bg-white rounded-3xl p-6 sm:p-8 border border-slate-200 shadow-sm space-y-6">
          <div className="flex flex-col sm:flex-row justify-between items-start sm:items-center gap-2">
            <div>
              <span className="text-[10px] font-mono font-bold text-sky-600 block uppercase">
                {weather.reportType} Observation • Station {weather.airportIata}
              </span>
              <h2 className="text-base font-bold text-slate-900 mt-0.5">
                Decoded Surface Conditions
              </h2>
            </div>

            <div className="flex items-center space-x-2">
              <span
                className={`px-3 py-1 rounded-xl text-xs font-black border font-mono ${getFlightCategoryBadge(
                  weather.flightCategory
                )}`}
              >
                {weather.flightCategory}
              </span>
              <span className="text-[11px] font-mono text-slate-400">
                {new Date(weather.observationTime).toUTCString()}
              </span>
            </div>
          </div>

          {/* Raw METAR String */}
          <div className="p-4 bg-slate-900 rounded-2xl font-mono text-emerald-400 text-xs tracking-wider border border-slate-800 select-all">
            {weather.rawText}
          </div>

          {/* Decoded Grid */}
          <div className="grid grid-cols-2 sm:grid-cols-4 gap-4">
            <div className="p-4 bg-slate-50 rounded-2xl border border-slate-100 space-y-1">
              <span className="text-[10px] font-bold text-slate-400 uppercase tracking-wider block flex items-center space-x-1">
                <Wind className="w-3.5 h-3.5 text-sky-600" />
                <span>Surface Wind</span>
              </span>
              <span className="font-mono text-base font-black text-slate-900">
                {weather.windDirectionDegrees ?? 'VRB'}° @ {weather.windSpeedKnots ?? 0} kts
                {weather.windGustKnots && ` G${weather.windGustKnots}`}
              </span>
            </div>

            <div className="p-4 bg-slate-50 rounded-2xl border border-slate-100 space-y-1">
              <span className="text-[10px] font-bold text-slate-400 uppercase tracking-wider block flex items-center space-x-1">
                <Eye className="w-3.5 h-3.5 text-emerald-600" />
                <span>Visibility</span>
              </span>
              <span className="font-mono text-base font-black text-slate-900">
                {weather.visibilityStatuteMiles ?? 10} SM
              </span>
            </div>

            <div className="p-4 bg-slate-50 rounded-2xl border border-slate-100 space-y-1">
              <span className="text-[10px] font-bold text-slate-400 uppercase tracking-wider block flex items-center space-x-1">
                <Thermometer className="w-3.5 h-3.5 text-rose-600" />
                <span>Temp / Dewpoint</span>
              </span>
              <span className="font-mono text-base font-black text-slate-900">
                {weather.temperatureC ?? 20}°C / {weather.dewpointC ?? 12}°C
              </span>
            </div>

            <div className="p-4 bg-slate-50 rounded-2xl border border-slate-100 space-y-1">
              <span className="text-[10px] font-bold text-slate-400 uppercase tracking-wider block flex items-center space-x-1">
                <Gauge className="w-3.5 h-3.5 text-indigo-600" />
                <span>QNH Altimeter</span>
              </span>
              <span className="font-mono text-base font-black text-slate-900">
                {weather.altimeterHpa ?? 1013.2} hPa
              </span>
            </div>
          </div>
        </div>
      )}

      {/* NOTAMs Section */}
      <div className="bg-white rounded-3xl p-6 sm:p-8 border border-slate-200 shadow-sm space-y-4">
        <div className="flex justify-between items-center">
          <h2 className="text-sm font-bold text-slate-900 flex items-center space-x-2">
            <FileWarning className="w-4 h-4 text-amber-500" />
            <span>Active Notice to Air Missions (NOTAMs) for {airportIata}</span>
          </h2>
          <span className="text-xs text-slate-400 font-mono">
            {notams?.length ?? 0} active notices
          </span>
        </div>

        <div className="divide-y divide-slate-100">
          {notams && notams.length > 0 ? (
            notams.map((notam) => (
              <div key={notam.id} className="py-4 space-y-2">
                <div className="flex justify-between items-start">
                  <div className="flex items-center space-x-2">
                    <span className="font-mono text-xs font-black text-slate-900 bg-slate-100 px-2 py-0.5 rounded-lg">
                      {notam.notamKey}
                    </span>
                    {notam.qCode && (
                      <span className="font-mono text-[11px] text-sky-600 font-bold">
                        [{notam.qCode}]
                      </span>
                    )}
                    <h3 className="font-bold text-xs text-slate-800">{notam.subject}</h3>
                  </div>

                  <span
                    className={`px-2 py-0.5 rounded-md text-[10px] font-mono font-bold border ${getSeverityBadge(
                      notam.severity
                    )}`}
                  >
                    {notam.severity}
                  </span>
                </div>

                <p className="font-mono text-[11px] text-slate-600 bg-slate-50 p-3 rounded-xl border border-slate-100 leading-relaxed">
                  {notam.description}
                </p>

                <div className="flex items-center space-x-4 text-[10px] text-slate-400 font-mono">
                  <span>From: {new Date(notam.effectiveFrom).toLocaleDateString()}</span>
                  <span>To: {new Date(notam.effectiveTo).toLocaleDateString()}</span>
                </div>
              </div>
            ))
          ) : (
            <div className="py-8 text-center text-slate-400 text-xs">
              No active NOTAMs reported for this station.
            </div>
          )}
        </div>
      </div>
    </div>
  );
};
