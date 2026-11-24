import React, { useState } from 'react';
import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query';
import { checkinApi } from '../../api/checkinApi';
import { BoardingManifest, GateScanResponse } from '../../types';
import { LoadingSpinner } from '../../components/common/LoadingSpinner';
import {
  Scan,
  CheckCircle,
  AlertTriangle,
  XCircle,
  Users
} from 'lucide-react';

export const GateScanBoardingPage: React.FC = () => {
  const queryClient = useQueryClient();
  const [flightId, setFlightId] = useState<number>(1);
  const [barcodeInput, setBarcodeInput] = useState('M1TAYLOR/ALEX        EKL82M9 JFKLHRSF 0101 248Y020A0001 147');
  const [lastScanResult, setLastScanResult] = useState<GateScanResponse | null>(null);

  // 1. Fetch Boarding Manifest for Flight
  const { data: manifest, isLoading } = useQuery<BoardingManifest>({
    queryKey: ['boardingManifest', flightId],
    queryFn: () => checkinApi.getManifest(flightId),
    refetchInterval: 5000,
  });

  // 2. Gate Scan Mutation
  const scanMutation = useMutation({
    mutationFn: () => checkinApi.scanGate({ barcodePayload: barcodeInput.trim() }),
    onSuccess: (res) => {
      setLastScanResult(res);
      queryClient.invalidateQueries({ queryKey: ['boardingManifest', flightId] });
      setBarcodeInput('');
    },
    onError: (err: any) => {
      setLastScanResult({
        success: false,
        passengerName: 'Scan Error',
        flightNumber: 'N/A',
        seatNumber: 'N/A',
        sequenceNumber: 0,
        boardingGroup: 'N/A',
        status: 'REJECTED',
        scanTime: new Date().toISOString(),
        message: err.response?.data?.message || 'Barcode validation rejected',
      });
    },
  });

  const handleScanSubmit = (e: React.FormEvent) => {
    e.preventDefault();
    if (!barcodeInput.trim()) return;
    scanMutation.mutate();
  };

  return (
    <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-8 space-y-8">
      {/* Top Console Bar */}
      <div className="flex flex-col sm:flex-row justify-between items-start sm:items-center gap-4 border-b border-slate-200 pb-4">
        <div>
          <h1 className="text-2xl font-black text-slate-900 flex items-center space-x-2">
            <Scan className="w-6 h-6 text-sky-600" />
            <span>Gate Boarding & Reconciliation Scanner</span>
          </h1>
          <p className="text-xs text-slate-500 mt-1">
            Real-time passenger barcode scanning, duplicate prevention, and manifest reconciliation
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

      {isLoading ? (
        <LoadingSpinner text="Connecting to Gate Flight Manifest..." />
      ) : (
        <div className="space-y-8">
          {/* Manifest Metric Counters */}
          {manifest && (
            <div className="grid grid-cols-1 sm:grid-cols-4 gap-4">
              <div className="bg-white rounded-2xl p-5 border border-slate-200 shadow-sm">
                <span className="text-[10px] font-bold uppercase tracking-wider text-slate-400 block mb-1">
                  Total Checked-In
                </span>
                <span className="text-2xl font-black font-mono text-slate-900">{manifest.totalCheckedIn}</span>
              </div>

              <div className="bg-white rounded-2xl p-5 border border-slate-200 shadow-sm">
                <span className="text-[10px] font-bold uppercase tracking-wider text-emerald-600 block mb-1">
                  Boarded Passengers
                </span>
                <span className="text-2xl font-black font-mono text-emerald-600">{manifest.totalBoarded}</span>
              </div>

              <div className="bg-white rounded-2xl p-5 border border-slate-200 shadow-sm">
                <span className="text-[10px] font-bold uppercase tracking-wider text-amber-600 block mb-1">
                  Remaining at Gate
                </span>
                <span className="text-2xl font-black font-mono text-amber-600">{manifest.remainingToBoard}</span>
              </div>

              <div className="bg-white rounded-2xl p-5 border border-slate-200 shadow-sm">
                <span className="text-[10px] font-bold uppercase tracking-wider text-sky-600 block mb-1">
                  Boarding Progress
                </span>
                <div className="flex items-center justify-between">
                  <span className="text-2xl font-black font-mono text-sky-600">
                    {manifest.boardingCompletionRate}%
                  </span>
                </div>
                <div className="w-full bg-slate-100 rounded-full h-2 mt-2">
                  <div
                    className="bg-sky-500 h-2 rounded-full transition-all duration-500"
                    style={{ width: `${Math.min(100, manifest.boardingCompletionRate)}%` }}
                  />
                </div>
              </div>
            </div>
          )}

          {/* Scanner Input & Status Grid */}
          <div className="grid grid-cols-1 lg:grid-cols-2 gap-8">
            {/* Barcode Scanner Box */}
            <div className="bg-slate-900 text-white rounded-3xl p-6 shadow-xl space-y-6">
              <div className="flex justify-between items-center border-b border-slate-800 pb-3">
                <h3 className="text-sm font-bold flex items-center space-x-2">
                  <Scan className="w-4 h-4 text-sky-400" />
                  <span>Optical Barcode Wedge Reader</span>
                </h3>
                <span className="px-2.5 py-0.5 rounded-full bg-emerald-500/20 text-emerald-400 text-[10px] font-bold">
                  Gate Reader Active
                </span>
              </div>

              <form onSubmit={handleScanSubmit} className="space-y-4">
                <div>
                  <label className="block text-[10px] font-bold uppercase tracking-wider text-slate-400 mb-1">
                    Scan or Paste Boarding Pass Barcode Payload
                  </label>
                  <textarea
                    rows={3}
                    value={barcodeInput}
                    onChange={(e) => setBarcodeInput(e.target.value)}
                    placeholder="Scan 2D Aztec/PDF417 payload..."
                    className="w-full px-3 py-2 bg-slate-950 border border-slate-700 rounded-xl text-xs font-mono font-bold text-white outline-none focus:border-sky-500"
                  />
                </div>

                <button
                  type="submit"
                  disabled={scanMutation.isPending}
                  className="w-full py-3 bg-sky-500 hover:bg-sky-400 disabled:bg-slate-600 text-white rounded-xl text-xs font-black shadow transition uppercase tracking-wider flex items-center justify-center space-x-2"
                >
                  <Scan className="w-4 h-4" />
                  <span>{scanMutation.isPending ? 'Verifying Ticket...' : 'Process Gate Scan'}</span>
                </button>
              </form>
            </div>

            {/* Scan Outcome Banner */}
            <div className="bg-white rounded-3xl p-6 border border-slate-200 shadow-sm flex flex-col justify-center">
              {lastScanResult ? (
                <div
                  className={`p-6 rounded-2xl border space-y-3 ${
                    lastScanResult.status === 'BOARDED'
                      ? 'bg-emerald-50/70 border-emerald-200 text-emerald-900'
                      : lastScanResult.status === 'DUPLICATE_SCAN'
                      ? 'bg-amber-50/70 border-amber-200 text-amber-900'
                      : 'bg-rose-50/70 border-rose-200 text-rose-900'
                  }`}
                >
                  <div className="flex items-center space-x-2">
                    {lastScanResult.status === 'BOARDED' && <CheckCircle className="w-6 h-6 text-emerald-600" />}
                    {lastScanResult.status === 'DUPLICATE_SCAN' && <AlertTriangle className="w-6 h-6 text-amber-600" />}
                    {lastScanResult.status === 'REJECTED' && <XCircle className="w-6 h-6 text-rose-600" />}
                    <span className="font-black text-sm uppercase">{lastScanResult.status}</span>
                  </div>

                  <p className="text-xs font-semibold">{lastScanResult.message}</p>

                  <div className="grid grid-cols-2 gap-3 pt-2 text-xs border-t border-slate-200/50">
                    <div>
                      <span className="text-[10px] uppercase text-slate-500 block">Passenger</span>
                      <span className="font-bold">{lastScanResult.passengerName}</span>
                    </div>
                    <div>
                      <span className="text-[10px] uppercase text-slate-500 block">Flight / Seat</span>
                      <span className="font-bold">
                        {lastScanResult.flightNumber} &bull; {lastScanResult.seatNumber}
                      </span>
                    </div>
                  </div>
                </div>
              ) : (
                <div className="text-center py-8 space-y-2 text-slate-400">
                  <Scan className="w-10 h-10 mx-auto opacity-50" />
                  <p className="text-xs font-semibold">Awaiting scan from boarding gate entrance</p>
                </div>
              )}
            </div>
          </div>

          {/* Passenger Reconciliation Manifest Table */}
          {manifest && (
            <div className="bg-white rounded-3xl p-6 border border-slate-200 shadow-sm space-y-4">
              <h3 className="text-sm font-bold text-slate-900 flex items-center space-x-2">
                <Users className="w-4 h-4 text-sky-600" />
                <span>Flight {manifest.flightNumber} Passenger Boarding Manifest</span>
              </h3>

              <div className="overflow-x-auto">
                <table className="w-full text-left text-xs">
                  <thead>
                    <tr className="border-b border-slate-200 text-slate-500 uppercase font-bold text-[10px]">
                      <th className="py-2.5">Seq</th>
                      <th className="py-2.5">Passenger Name</th>
                      <th className="py-2.5">Seat</th>
                      <th className="py-2.5">Group</th>
                      <th className="py-2.5 text-right">Gate Status</th>
                    </tr>
                  </thead>
                  <tbody className="divide-y divide-slate-100">
                    {manifest.passengers.map((p) => (
                      <tr key={p.checkInId} className="hover:bg-slate-50">
                        <td className="py-3 font-mono font-bold text-slate-400">
                          #{String(p.sequenceNumber).padStart(3, '0')}
                        </td>
                        <td className="py-3 font-bold text-slate-900">{p.passengerName}</td>
                        <td className="py-3 font-mono font-bold text-sky-600">{p.seatNumber}</td>
                        <td className="py-3 text-slate-600">{p.boardingGroup}</td>
                        <td className="py-3 text-right">
                          <span
                            className={`px-2.5 py-0.5 rounded-full text-[10px] font-bold ${
                              p.checkInStatus === 'BOARDED'
                                ? 'bg-emerald-50 text-emerald-700 border border-emerald-200'
                                : 'bg-amber-50 text-amber-700 border border-amber-200'
                            }`}
                          >
                            {p.checkInStatus}
                          </span>
                        </td>
                      </tr>
                    ))}
                  </tbody>
                </table>
              </div>
            </div>
          )}
        </div>
      )}
    </div>
  );
};
