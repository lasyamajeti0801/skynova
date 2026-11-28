import React, { useState } from 'react';
import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query';
import { brsApi } from '../../api/brsApi';
import {
  BaggageTrackingScanEvent,
  SecurityScreeningLane,
  RecordBaggageScanRequest,
  BrsCheckpointType,
} from '../../types';
import { LoadingSpinner } from '../../components/common/LoadingSpinner';
import {
  Luggage,
  ShieldCheck,
  ScanLine,
  CheckCircle,
  AlertCircle,
  Clock,
  MapPin,
  Barcode
} from 'lucide-react';

export const BaggageReconciliationSystemPage: React.FC = () => {
  const queryClient = useQueryClient();
  const [airportId, setAirportId] = useState<number>(1);
  const [baggageId, setBaggageId] = useState<number>(1);

  // Scan event form
  const [checkpoint, setCheckpoint] = useState<BrsCheckpointType>('EDS_SCREENING');
  const [scannerDeviceId, setScannerDeviceId] = useState('SCN-T4-EDS-01');
  const [locationRef, setLocationRef] = useState('JFK Terminal 4 EDS Level 2');
  const [isSecurityCleared, setIsSecurityCleared] = useState(true);

  const [successMessage, setSuccessMessage] = useState<string | null>(null);
  const [errorMessage, setErrorMessage] = useState<string | null>(null);

  const { data: lanes, isLoading: lanesLoading } = useQuery<SecurityScreeningLane[]>({
    queryKey: ['screeningLanes', airportId],
    queryFn: () => brsApi.getScreeningLanes(airportId),
  });

  const { data: history, isLoading: historyLoading } = useQuery<BaggageTrackingScanEvent[]>({
    queryKey: ['baggageHistory', baggageId],
    queryFn: () => brsApi.getHistory(baggageId),
  });

  const scanMutation = useMutation({
    mutationFn: (payload: RecordBaggageScanRequest) => brsApi.recordScan(payload),
    onSuccess: (data) => {
      setSuccessMessage(`Scan recorded: Bag #${data.tagNumber} at ${data.checkpointDescription}`);
      setErrorMessage(null);
      queryClient.invalidateQueries({ queryKey: ['baggageHistory', baggageId] });
      setTimeout(() => setSuccessMessage(null), 3000);
    },
    onError: (err: any) => {
      setErrorMessage(err.response?.data?.message || 'Failed to record baggage scan.');
    },
  });

  if (lanesLoading || historyLoading) {
    return <LoadingSpinner text="Connecting to airport BRS barcode scanner feeds..." />;
  }

  const handleRecordScan = (e: React.FormEvent) => {
    e.preventDefault();
    scanMutation.mutate({
      baggageId,
      trackingCheckpoint: checkpoint,
      scannerDeviceId,
      locationRef,
      isSecurityCleared,
    });
  };

  return (
    <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-8 space-y-8">
      {/* Header */}
      <div className="flex flex-col sm:flex-row justify-between items-start sm:items-center gap-4 border-b border-slate-200 pb-4">
        <div>
          <h1 className="text-2xl font-black text-slate-900 flex items-center space-x-2">
            <Luggage className="w-6 h-6 text-violet-600" />
            <span>IATA Resolution 753 Baggage Reconciliation (BRS)</span>
          </h1>
          <p className="text-xs text-slate-500 mt-1">
            End-to-end baggage chain of custody, Computed Tomography EDS screening, and ramp loading reconciliation
          </p>
        </div>

        <div className="flex items-center space-x-3">
          <select
            value={airportId}
            onChange={(e) => setAirportId(Number(e.target.value))}
            className="px-3 py-2 bg-slate-50 border border-slate-200 rounded-xl text-xs font-bold font-mono outline-none focus:border-violet-500"
          >
            <option value={1}>JFK - New York</option>
            <option value={2}>LHR - London</option>
            <option value={3}>CDG - Paris</option>
          </select>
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

      {/* EDS Lanes Overview */}
      <div className="space-y-3">
        <h2 className="text-sm font-bold text-slate-900 flex items-center space-x-2">
          <ShieldCheck className="w-4 h-4 text-violet-600" />
          <span>Automated Explosive Detection (EDS) Screening Lanes</span>
        </h2>

        <div className="grid grid-cols-1 md:grid-cols-3 gap-4">
          {lanes && lanes.length > 0 ? (
            lanes.map((lane) => (
              <div
                key={lane.id}
                className="bg-white rounded-3xl p-5 border border-slate-200 shadow-sm space-y-2"
              >
                <div className="flex justify-between items-start">
                  <h3 className="font-mono text-xs font-black text-slate-900">{lane.laneIdentifier}</h3>
                  <span
                    className={`px-2 py-0.5 rounded text-[10px] font-mono font-bold ${
                      lane.isOperational
                        ? 'bg-emerald-100 text-emerald-800'
                        : 'bg-rose-100 text-rose-800'
                    }`}
                  >
                    {lane.isOperational ? 'ACTIVE' : 'OFFLINE'}
                  </span>
                </div>
                <p className="text-[11px] text-slate-600">{lane.edsScannerModel}</p>
                <div className="text-[10px] font-mono text-slate-400 bg-slate-50 p-2 rounded-xl">
                  Throughput: <strong>{lane.screeningThroughputBagsPerHour} bags/hr</strong>
                </div>
              </div>
            ))
          ) : (
            <div className="col-span-3 py-6 text-center text-slate-400 text-xs">
              No EDS screening lanes registered for this airport.
            </div>
          )}
        </div>
      </div>

      {/* Scanner Simulator & Live Timeline */}
      <div className="grid grid-cols-1 lg:grid-cols-3 gap-8">
        {/* Record Scan Form */}
        <div className="bg-white rounded-3xl p-6 sm:p-8 border border-slate-200 shadow-sm space-y-6">
          <div>
            <h2 className="text-sm font-bold text-slate-900 flex items-center space-x-2">
              <ScanLine className="w-4 h-4 text-violet-600" />
              <span>Simulate Barcode / RFID Scan</span>
            </h2>
            <p className="text-xs text-slate-500 mt-1">Acquire baggage tag at reconciliation station</p>
          </div>

          <form onSubmit={handleRecordScan} className="space-y-4">
            <div>
              <label className="block text-[10px] font-bold uppercase tracking-wider text-slate-500 mb-1">
                Baggage ID
              </label>
              <input
                type="number"
                min={1}
                required
                value={baggageId}
                onChange={(e) => setBaggageId(Number(e.target.value))}
                className="w-full px-3 py-2 bg-slate-50 border border-slate-200 rounded-xl text-xs font-mono font-bold outline-none focus:border-violet-500"
              />
            </div>

            <div>
              <label className="block text-[10px] font-bold uppercase tracking-wider text-slate-500 mb-1">
                Tracking Milestone Checkpoint
              </label>
              <select
                value={checkpoint}
                onChange={(e) => setCheckpoint(e.target.value as BrsCheckpointType)}
                className="w-full px-3 py-2 bg-slate-50 border border-slate-200 rounded-xl text-xs font-mono font-bold outline-none focus:border-violet-500"
              >
                <option value="CHECK_IN">CHECK_IN (Tagging)</option>
                <option value="EDS_SCREENING">EDS_SCREENING (Security)</option>
                <option value="MAKEUP_AREA">MAKEUP_AREA (Carousel Sorting)</option>
                <option value="CONTAINER_LOADED">CONTAINER_LOADED (ULD Pallet)</option>
                <option value="RAMP_TUG">RAMP_TUG (Apron Dispatch)</option>
                <option value="AIRCRAFT_BULK_LOADED">AIRCRAFT_BULK_LOADED (Stowed)</option>
                <option value="ARRIVALS_CAROUSEL">ARRIVALS_CAROUSEL (Reclaim)</option>
              </select>
            </div>

            <div>
              <label className="block text-[10px] font-bold uppercase tracking-wider text-slate-500 mb-1">
                Scanner Device ID
              </label>
              <input
                type="text"
                required
                value={scannerDeviceId}
                onChange={(e) => setScannerDeviceId(e.target.value)}
                className="w-full px-3 py-2 bg-slate-50 border border-slate-200 rounded-xl text-xs font-mono font-bold outline-none focus:border-violet-500"
              />
            </div>

            <div>
              <label className="block text-[10px] font-bold uppercase tracking-wider text-slate-500 mb-1">
                Physical Location Ref
              </label>
              <input
                type="text"
                required
                value={locationRef}
                onChange={(e) => setLocationRef(e.target.value)}
                className="w-full px-3 py-2 bg-slate-50 border border-slate-200 rounded-xl text-xs font-mono font-bold outline-none focus:border-violet-500"
              />
            </div>

            <div className="flex items-center space-x-2 pt-1">
              <input
                type="checkbox"
                id="securityCleared"
                checked={isSecurityCleared}
                onChange={(e) => setIsSecurityCleared(e.target.checked)}
                className="rounded border-slate-300 text-violet-600 focus:ring-violet-500"
              />
              <label htmlFor="securityCleared" className="text-xs font-bold text-slate-700">
                Security Cleared (No Threat Detected)
              </label>
            </div>

            <button
              type="submit"
              disabled={scanMutation.isPending}
              className="w-full py-3 bg-violet-600 hover:bg-violet-500 text-white rounded-xl text-xs font-black transition flex items-center justify-center space-x-1.5 shadow"
            >
              <Barcode className="w-3.5 h-3.5" />
              <span>{scanMutation.isPending ? 'Transmitting Scan...' : 'Record Reconciliation Scan'}</span>
            </button>
          </form>
        </div>

        {/* Timeline Table */}
        <div className="lg:col-span-2 bg-white rounded-3xl p-6 sm:p-8 border border-slate-200 shadow-sm space-y-4">
          <div className="flex justify-between items-center border-b border-slate-100 pb-3">
            <h2 className="text-sm font-bold text-slate-900 flex items-center space-x-2">
              <Clock className="w-4 h-4 text-violet-600" />
              <span>Custody Tracking Lifecycle (Bag #{baggageId})</span>
            </h2>
            <span className="text-xs text-slate-400 font-mono">{history?.length ?? 0} scans logged</span>
          </div>

          <div className="overflow-x-auto">
            <table className="w-full text-left text-xs">
              <thead>
                <tr className="border-b border-slate-100 text-slate-400 uppercase font-bold text-[10px]">
                  <th className="py-2.5">Checkpoint</th>
                  <th className="py-2.5">Scanner</th>
                  <th className="py-2.5">Location</th>
                  <th className="py-2.5">Security Status</th>
                  <th className="py-2.5 text-right">Timestamp</th>
                </tr>
              </thead>
              <tbody className="divide-y divide-slate-100 font-mono">
                {history && history.length > 0 ? (
                  history.map((e) => (
                    <tr key={e.id} className="hover:bg-slate-50">
                      <td className="py-3">
                        <span className="px-2 py-0.5 rounded text-[10px] font-bold bg-violet-50 text-violet-800 border border-violet-200">
                          {e.checkpointDescription}
                        </span>
                      </td>
                      <td className="py-3 text-slate-700">{e.scannerDeviceId}</td>
                      <td className="py-3 text-slate-600 font-sans flex items-center space-x-1">
                        <MapPin className="w-3 h-3 text-slate-400 flex-shrink-0" />
                        <span>{e.locationRef}</span>
                      </td>
                      <td className="py-3">
                        {e.isSecurityCleared ? (
                          <span className="text-emerald-600 font-bold flex items-center space-x-1">
                            <CheckCircle className="w-3 h-3" />
                            <span>CLEARED</span>
                          </span>
                        ) : (
                          <span className="text-rose-600 font-bold">REJECTED</span>
                        )}
                      </td>
                      <td className="py-3 text-right text-slate-400 text-[10px]">
                        {new Date(e.scanTimestamp).toLocaleTimeString()}
                      </td>
                    </tr>
                  ))
                ) : (
                  <tr>
                    <td colSpan={5} className="py-8 text-center text-slate-400 text-xs">
                      No tracking scans recorded for Baggage #{baggageId}.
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
