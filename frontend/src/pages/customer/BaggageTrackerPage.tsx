import React, { useState } from 'react';
import { useMutation } from '@tanstack/react-query';
import { baggageApi } from '../../api/baggageApi';
import { BaggageTracking } from '../../types';
import {
  Luggage,
  Search,
  CheckCircle,
  AlertCircle,
  Clock,
  MapPin,
  ShieldCheck,
  ArrowRight
} from 'lucide-react';
import { Link } from 'react-router-dom';

export const BaggageTrackerPage: React.FC = () => {
  const [tagNumber, setTagNumber] = useState('0001019283');
  const [trackingData, setTrackingData] = useState<BaggageTracking | null>(null);
  const [error, setError] = useState<string | null>(null);

  const trackMutation = useMutation({
    mutationFn: () => baggageApi.trackBaggage(tagNumber.trim()),
    onSuccess: (data) => {
      setError(null);
      setTrackingData(data);
    },
    onError: (err: any) => {
      setTrackingData(null);
      setError(err.response?.data?.message || 'Baggage tag not found in tracking matrix.');
    },
  });

  const handleSearch = (e: React.FormEvent) => {
    e.preventDefault();
    if (!tagNumber.trim()) return;
    trackMutation.mutate();
  };

  const STAGES = [
    { label: 'Check-In', desc: 'Accepted & Tagged' },
    { label: 'Security', desc: 'X-Ray Cleared' },
    { label: 'Sorted', desc: 'Flight Cart' },
    { label: 'Loaded', desc: 'Aircraft Hold' },
    { label: 'In Flight', desc: 'En Route' },
    { label: 'Unloaded', desc: 'Ramp Offload' },
    { label: 'Carousel', desc: 'Baggage Claim' },
  ];

  return (
    <div className="max-w-4xl mx-auto px-4 sm:px-6 lg:px-8 py-10 space-y-8">
      <div>
        <h1 className="text-2xl font-black text-slate-900 flex items-center space-x-2">
          <Luggage className="w-7 h-7 text-sky-600" />
          <span>Live Baggage Tracker & RFID Tracing</span>
        </h1>
        <p className="text-xs text-slate-500 mt-1">
          Monitor your checked luggage across every security checkpoint, ramp loader, and arrival carousel.
        </p>
      </div>

      {/* Search Input Box */}
      <div className="bg-white rounded-3xl p-6 sm:p-8 border border-slate-200 shadow-sm space-y-4">
        <form onSubmit={handleSearch} className="flex flex-col sm:flex-row gap-3">
          <div className="flex-1">
            <label className="block text-[11px] font-bold uppercase tracking-wider text-slate-500 mb-1">
              10-Digit IATA Baggage Tag Number
            </label>
            <input
              type="text"
              required
              value={tagNumber}
              onChange={(e) => setTagNumber(e.target.value)}
              placeholder="e.g. 0001019283"
              className="w-full px-4 py-2.5 bg-slate-50 border border-slate-200 rounded-xl text-xs font-mono font-black outline-none focus:border-sky-500"
            />
          </div>

          <div className="flex items-end">
            <button
              type="submit"
              disabled={trackMutation.isPending}
              className="w-full sm:w-auto px-6 py-2.5 bg-sky-600 hover:bg-sky-500 disabled:bg-slate-400 text-white rounded-xl text-xs font-bold transition flex items-center justify-center space-x-2"
            >
              <Search className="w-3.5 h-3.5" />
              <span>{trackMutation.isPending ? 'Locating Bag...' : 'Track Luggage'}</span>
            </button>
          </div>
        </form>

        {error && (
          <div className="p-3 bg-rose-50 border border-rose-200 rounded-xl text-rose-700 text-xs font-semibold flex items-center space-x-2">
            <AlertCircle className="w-4 h-4 flex-shrink-0" />
            <span>{error}</span>
          </div>
        )}
      </div>

      {/* Tracking Visualization */}
      {trackingData && (
        <div className="space-y-6">
          {/* Summary Banner */}
          <div className="bg-slate-900 text-white rounded-3xl p-6 sm:p-8 shadow-xl space-y-6">
            <div className="flex flex-col sm:flex-row justify-between items-start sm:items-center gap-3 border-b border-slate-800 pb-4">
              <div>
                <span className="text-[10px] font-bold uppercase tracking-widest text-sky-400 block">
                  Tag Reference
                </span>
                <span className="font-mono text-xl font-black text-white">{trackingData.baggage.tagNumber}</span>
              </div>

              <div className="text-left sm:text-right">
                <span className="text-[10px] font-bold uppercase tracking-widest text-slate-400 block">
                  Claim Carousel
                </span>
                <span className="px-3 py-1 rounded-full bg-emerald-500/20 text-emerald-300 font-mono font-black text-sm">
                  {trackingData.baggage.destinationCarousel}
                </span>
              </div>
            </div>

            <div className="grid grid-cols-2 sm:grid-cols-4 gap-4 text-xs">
              <div>
                <span className="text-slate-400 block text-[10px] uppercase font-bold">Passenger</span>
                <span className="font-bold text-slate-200">{trackingData.baggage.passengerName}</span>
              </div>
              <div>
                <span className="text-slate-400 block text-[10px] uppercase font-bold">Flight</span>
                <span className="font-mono font-bold text-sky-400">{trackingData.baggage.flightNumber}</span>
              </div>
              <div>
                <span className="text-slate-400 block text-[10px] uppercase font-bold">Weight</span>
                <span className="font-mono font-bold text-slate-200">{trackingData.baggage.weightKg} KG</span>
              </div>
              <div>
                <span className="text-slate-400 block text-[10px] uppercase font-bold">Stowage Hold</span>
                <span className="font-mono font-bold text-slate-200">{trackingData.baggage.cargoCompartment}</span>
              </div>
            </div>
          </div>

          {/* 7-Stage Milestone Progress Bar */}
          <div className="bg-white rounded-3xl p-6 sm:p-8 border border-slate-200 shadow-sm space-y-6">
            <h3 className="text-sm font-bold text-slate-900 flex items-center space-x-2">
              <ShieldCheck className="w-4 h-4 text-sky-600" />
              <span>Handling Pipeline Status</span>
            </h3>

            <div className="grid grid-cols-2 sm:grid-cols-7 gap-2 text-center">
              {STAGES.map((stage, idx) => {
                const isPassed = idx <= trackingData.currentStageIndex;
                const isCurrent = idx === trackingData.currentStageIndex;

                return (
                  <div
                    key={idx}
                    className={`p-3 rounded-2xl border transition ${
                      isCurrent
                        ? 'border-sky-500 bg-sky-50 text-sky-900 shadow-sm'
                        : isPassed
                        ? 'border-emerald-200 bg-emerald-50/50 text-emerald-900'
                        : 'border-slate-100 bg-slate-50 text-slate-400'
                    }`}
                  >
                    <div className="flex items-center justify-center mb-1">
                      {isPassed ? (
                        <CheckCircle className="w-4 h-4 text-emerald-600" />
                      ) : (
                        <Clock className="w-4 h-4 text-slate-300" />
                      )}
                    </div>
                    <span className="text-xs font-black block">{stage.label}</span>
                    <span className="text-[9px] font-semibold text-slate-500 block mt-0.5">{stage.desc}</span>
                  </div>
                );
              })}
            </div>
          </div>

          {/* Detailed Scan Audit Events Table */}
          <div className="bg-white rounded-3xl p-6 sm:p-8 border border-slate-200 shadow-sm space-y-4">
            <h3 className="text-sm font-bold text-slate-900 flex items-center space-x-2">
              <Clock className="w-4 h-4 text-sky-600" />
              <span>Tracking Scan Log</span>
            </h3>

            <div className="overflow-x-auto">
              <table className="w-full text-left text-xs">
                <thead>
                  <tr className="border-b border-slate-200 text-slate-400 uppercase font-bold text-[10px]">
                    <th className="py-2.5">Time</th>
                    <th className="py-2.5">Status</th>
                    <th className="py-2.5">Location</th>
                    <th className="py-2.5">Operator</th>
                    <th className="py-2.5">Notes</th>
                  </tr>
                </thead>
                <tbody className="divide-y divide-slate-100">
                  {trackingData.scanHistory.map((scan) => (
                    <tr key={scan.id} className="hover:bg-slate-50">
                      <td className="py-3 font-mono text-slate-500">
                        {new Date(scan.scannedAt).toLocaleTimeString([], { hour: '2-digit', minute: '2-digit' })}
                      </td>
                      <td className="py-3">
                        <span className="px-2 py-0.5 rounded-md bg-slate-100 font-mono text-[10px] font-bold text-slate-800">
                          {scan.status}
                        </span>
                      </td>
                      <td className="py-3 font-bold text-slate-800 flex items-center space-x-1">
                        <MapPin className="w-3.5 h-3.5 text-sky-500 flex-shrink-0" />
                        <span>{scan.scannedLocation}</span>
                      </td>
                      <td className="py-3 text-slate-500 font-mono text-[11px]">{scan.scannedBy || 'Automated'}</td>
                      <td className="py-3 text-slate-600">{scan.comments || '-'}</td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
          </div>

          {/* Missing Bag / Help Banner */}
          <div className="bg-slate-100 rounded-3xl p-6 flex flex-col sm:flex-row justify-between items-center gap-4">
            <div className="space-y-1">
              <h4 className="text-xs font-bold text-slate-900">Baggage delayed or missing on the carousel?</h4>
              <p className="text-[11px] text-slate-500">
                You can file an official Property Irregularity Report (PIR) online with baggage tracking ID.
              </p>
            </div>
            <Link
              to="/ops/lost-luggage"
              className="px-4 py-2 bg-slate-900 hover:bg-slate-800 text-white rounded-xl text-xs font-bold transition flex items-center space-x-1 flex-shrink-0"
            >
              <span>File PIR Report</span>
              <ArrowRight className="w-3.5 h-3.5" />
            </Link>
          </div>
        </div>
      )}
    </div>
  );
};
