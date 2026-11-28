import React, { useState } from 'react';
import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query';
import { engineeringApi } from '../../api/engineeringApi';
import {
  AircraftTechLogEntry,
  AircraftRotablePart,
  CreateTechLogEntryRequest,
  MelRectificationCategory
} from '../../types';
import { LoadingSpinner } from '../../components/common/LoadingSpinner';
import {
  Wrench,
  AlertTriangle,
  CheckCircle,
  AlertCircle,
  Plus,
  Cpu,
  CheckCheck
} from 'lucide-react';

export const AircraftTechnicalLogPage: React.FC = () => {
  const queryClient = useQueryClient();
  const [aircraftId, setAircraftId] = useState<number>(1);
  const [activeTab, setActiveTab] = useState<'DEFERRALS' | 'TECHLOG' | 'ROTORS'>('DEFERRALS');
  const [showLogModal, setShowLogModal] = useState(false);

  // New defect form
  const [defectDescription, setDefectDescription] = useState('Elevator feel computer channel B fault on pre-flight BITE');
  const [melItemReference, setMelItemReference] = useState('MEL 27-31-02');
  const [melCategory, setMelCategory] = useState<MelRectificationCategory>('CAT_C');
  const [isDeferralOpen, setIsDeferralOpen] = useState(true);
  const [correctiveActionTaken, setCorrectiveActionTaken] = useState('Deactivated per MEL 27-31-02 proviso (b). Placarded.');
  const [engineerLicense, setEngineerLicense] = useState('AME-FAA-482190');

  // Rectification modal
  const [rectifyingLogNumber, setRectifyingLogNumber] = useState<string | null>(null);
  const [rectifyAction, setRectifyAction] = useState('');
  const [rectifyEngineerLicense, setRectifyEngineerLicense] = useState('AME-FAA-482190');

  const [successMessage, setSuccessMessage] = useState<string | null>(null);
  const [errorMessage, setErrorMessage] = useState<string | null>(null);

  const { data: openDeferrals, isLoading: deferralsLoading } = useQuery<AircraftTechLogEntry[]>({
    queryKey: ['openDeferrals'],
    queryFn: () => engineeringApi.getOpenDeferrals(),
  });

  const { data: techLogs, isLoading: techLogsLoading } = useQuery<AircraftTechLogEntry[]>({
    queryKey: ['techLog', aircraftId],
    queryFn: () => engineeringApi.getTechLogByAircraft(aircraftId),
  });

  const { data: parts, isLoading: partsLoading } = useQuery<AircraftRotablePart[]>({
    queryKey: ['rotableParts', aircraftId],
    queryFn: () => engineeringApi.getPartsByAircraft(aircraftId),
  });

  const logMutation = useMutation({
    mutationFn: (payload: CreateTechLogEntryRequest) => engineeringApi.createTechLogEntry(payload),
    onSuccess: (data) => {
      setSuccessMessage(`TechLog defect ${data.logNumber} recorded on tail ${data.tailNumber}!`);
      setErrorMessage(null);
      queryClient.invalidateQueries({ queryKey: ['openDeferrals'] });
      queryClient.invalidateQueries({ queryKey: ['techLog', aircraftId] });
      setTimeout(() => {
        setShowLogModal(false);
        setSuccessMessage(null);
      }, 2500);
    },
    onError: (err: any) => {
      setErrorMessage(err.response?.data?.message || 'Failed to create TechLog entry.');
    },
  });

  const closeDeferralMutation = useMutation({
    mutationFn: ({ logNum, action, lic }: { logNum: string; action: string; lic: string }) =>
      engineeringApi.closeDeferral(logNum, action, lic),
    onSuccess: (data) => {
      setSuccessMessage(`Deferral ${data.logNumber} rectified and signed off!`);
      queryClient.invalidateQueries({ queryKey: ['openDeferrals'] });
      queryClient.invalidateQueries({ queryKey: ['techLog', aircraftId] });
      setRectifyingLogNumber(null);
      setTimeout(() => setSuccessMessage(null), 3000);
    },
    onError: (err: any) => {
      setErrorMessage(err.response?.data?.message || 'Failed to rectify deferral.');
    },
  });

  if (deferralsLoading || techLogsLoading || partsLoading) {
    return <LoadingSpinner text="Retrieving aircraft technical logbook and airworthiness status..." />;
  }

  const handleCreateLog = (e: React.FormEvent) => {
    e.preventDefault();
    logMutation.mutate({
      aircraftId,
      defectDescription,
      melItemReference,
      melRectificationCategory: melCategory,
      correctiveActionTaken,
      licensedEngineerLicenseNumber: engineerLicense,
      isDeferralOpen,
    });
  };

  return (
    <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-8 space-y-8">
      {/* Header */}
      <div className="flex flex-col sm:flex-row justify-between items-start sm:items-center gap-4 border-b border-slate-200 pb-4">
        <div>
          <h1 className="text-2xl font-black text-slate-900 flex items-center space-x-2">
            <Wrench className="w-6 h-6 text-orange-600" />
            <span>Aircraft Technical Logbook (TechLog) & Rotable Parts</span>
          </h1>
          <p className="text-xs text-slate-500 mt-1">
            CAMO Airworthiness management, Minimum Equipment List (MEL) operational deferrals, and serialized LRUs
          </p>
        </div>

        <div className="flex items-center space-x-3">
          <select
            value={aircraftId}
            onChange={(e) => setAircraftId(Number(e.target.value))}
            className="px-3 py-2 bg-slate-50 border border-slate-200 rounded-xl text-xs font-bold font-mono outline-none focus:border-orange-500"
          >
            <option value={1}>Aircraft Tail #1 (Boeing 737-800)</option>
            <option value={2}>Aircraft Tail #2 (Airbus A321neo)</option>
            <option value={3}>Aircraft Tail #3 (Boeing 787-9)</option>
          </select>

          <button
            onClick={() => setShowLogModal(true)}
            className="px-4 py-2 bg-slate-900 hover:bg-slate-800 text-white rounded-xl text-xs font-black transition flex items-center space-x-1.5 shadow"
          >
            <Plus className="w-3.5 h-3.5 text-orange-400" />
            <span>Log Defect</span>
          </button>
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

      {/* Tabs */}
      <div className="flex space-x-3 border-b border-slate-100 pb-2">
        <button
          onClick={() => setActiveTab('DEFERRALS')}
          className={`px-4 py-2 rounded-xl text-xs font-mono font-bold transition flex items-center space-x-2 ${
            activeTab === 'DEFERRALS'
              ? 'bg-orange-600 text-white shadow-sm'
              : 'bg-slate-100 text-slate-600 hover:bg-slate-200'
          }`}
        >
          <AlertTriangle className="w-4 h-4" />
          <span>Fleet Open Deferrals ({openDeferrals?.length ?? 0})</span>
        </button>

        <button
          onClick={() => setActiveTab('TECHLOG')}
          className={`px-4 py-2 rounded-xl text-xs font-mono font-bold transition flex items-center space-x-2 ${
            activeTab === 'TECHLOG'
              ? 'bg-orange-600 text-white shadow-sm'
              : 'bg-slate-100 text-slate-600 hover:bg-slate-200'
          }`}
        >
          <Wrench className="w-4 h-4" />
          <span>Tail History ({techLogs?.length ?? 0})</span>
        </button>

        <button
          onClick={() => setActiveTab('ROTORS')}
          className={`px-4 py-2 rounded-xl text-xs font-mono font-bold transition flex items-center space-x-2 ${
            activeTab === 'ROTORS'
              ? 'bg-orange-600 text-white shadow-sm'
              : 'bg-slate-100 text-slate-600 hover:bg-slate-200'
          }`}
        >
          <Cpu className="w-4 h-4" />
          <span>Installed Rotables ({parts?.length ?? 0})</span>
        </button>
      </div>

      {/* Tab 1: Open Deferrals */}
      {activeTab === 'DEFERRALS' && (
        <div className="bg-white rounded-3xl p-6 sm:p-8 border border-slate-200 shadow-sm space-y-4">
          <h2 className="text-sm font-bold text-slate-900">Active Minimum Equipment List (MEL) Deferrals</h2>
          <div className="overflow-x-auto">
            <table className="w-full text-left text-xs">
              <thead>
                <tr className="border-b border-slate-100 text-slate-400 uppercase font-bold text-[10px]">
                  <th className="py-2.5">Log Number</th>
                  <th className="py-2.5">Tail</th>
                  <th className="py-2.5">Defect Description</th>
                  <th className="py-2.5">MEL Ref / Cat</th>
                  <th className="py-2.5">Release Engineer</th>
                  <th className="py-2.5 text-right">Action</th>
                </tr>
              </thead>
              <tbody className="divide-y divide-slate-100 font-mono">
                {openDeferrals && openDeferrals.length > 0 ? (
                  openDeferrals.map((d) => (
                    <tr key={d.id} className="hover:bg-slate-50">
                      <td className="py-3 font-black text-slate-900">{d.logNumber}</td>
                      <td className="py-3 text-orange-600 font-bold">{d.tailNumber}</td>
                      <td className="py-3 text-slate-700 font-sans max-w-sm truncate">{d.defectDescription}</td>
                      <td className="py-3">
                        <span className="px-2 py-0.5 rounded text-[10px] font-bold bg-amber-100 text-amber-900">
                          {d.melItemReference} ({d.melRectificationCategory})
                        </span>
                      </td>
                      <td className="py-3 text-slate-600">{d.licensedEngineerLicenseNumber}</td>
                      <td className="py-3 text-right">
                        <button
                          onClick={() => setRectifyingLogNumber(d.logNumber)}
                          className="px-3 py-1 bg-emerald-600 hover:bg-emerald-500 text-white rounded-lg text-[10px] font-bold transition"
                        >
                          Sign Off & Rectify
                        </button>
                      </td>
                    </tr>
                  ))
                ) : (
                  <tr>
                    <td colSpan={6} className="py-8 text-center text-slate-400 text-xs">
                      No open MEL deferrals active across fleet.
                    </td>
                  </tr>
                )}
              </tbody>
            </table>
          </div>
        </div>
      )}

      {/* Tab 2: Tail TechLog History */}
      {activeTab === 'TECHLOG' && (
        <div className="bg-white rounded-3xl p-6 sm:p-8 border border-slate-200 shadow-sm space-y-4">
          <h2 className="text-sm font-bold text-slate-900">Historical TechLog Records for Tail #{aircraftId}</h2>
          <div className="overflow-x-auto">
            <table className="w-full text-left text-xs">
              <thead>
                <tr className="border-b border-slate-100 text-slate-400 uppercase font-bold text-[10px]">
                  <th className="py-2.5">Log Number</th>
                  <th className="py-2.5">Defect</th>
                  <th className="py-2.5">Action Taken</th>
                  <th className="py-2.5">Status</th>
                  <th className="py-2.5 text-right">Date</th>
                </tr>
              </thead>
              <tbody className="divide-y divide-slate-100 font-mono">
                {techLogs && techLogs.length > 0 ? (
                  techLogs.map((log) => (
                    <tr key={log.id} className="hover:bg-slate-50">
                      <td className="py-3 font-black text-slate-900">{log.logNumber}</td>
                      <td className="py-3 text-slate-800 font-sans max-w-xs truncate">{log.defectDescription}</td>
                      <td className="py-3 text-slate-600 font-sans max-w-xs truncate">{log.correctiveActionTaken || '-'}</td>
                      <td className="py-3">
                        <span
                          className={`px-2 py-0.5 rounded text-[10px] font-bold ${
                            log.isDeferralOpen
                              ? 'bg-amber-100 text-amber-800'
                              : 'bg-emerald-100 text-emerald-800'
                          }`}
                        >
                          {log.isDeferralOpen ? 'OPEN DEFERRAL' : 'RECTIFIED'}
                        </span>
                      </td>
                      <td className="py-3 text-right text-slate-400 text-[10px]">
                        {new Date(log.createdAt).toLocaleDateString()}
                      </td>
                    </tr>
                  ))
                ) : (
                  <tr>
                    <td colSpan={5} className="py-8 text-center text-slate-400 text-xs">
                      No tech log entries recorded for this aircraft.
                    </td>
                  </tr>
                )}
              </tbody>
            </table>
          </div>
        </div>
      )}

      {/* Tab 3: Rotables */}
      {activeTab === 'ROTORS' && (
        <div className="bg-white rounded-3xl p-6 sm:p-8 border border-slate-200 shadow-sm space-y-4">
          <h2 className="text-sm font-bold text-slate-900">Serialized Rotables & Flight Hour Accumulation</h2>
          <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
            {parts && parts.length > 0 ? (
              parts.map((p) => (
                <div key={p.id} className="p-5 bg-slate-50 rounded-2xl border border-slate-100 space-y-2">
                  <div className="flex justify-between items-start">
                    <div>
                      <span className="text-[10px] font-mono text-slate-400 font-bold uppercase">{p.serialNumber}</span>
                      <h3 className="font-bold text-slate-900 text-xs">{p.partName}</h3>
                    </div>
                    <span className="px-2 py-0.5 rounded text-[10px] font-mono font-bold bg-emerald-100 text-emerald-800">
                      {p.serviceabilityStatus}
                    </span>
                  </div>

                  <div className="grid grid-cols-3 gap-2 pt-2 border-t border-slate-200 text-[10px] font-mono">
                    <div>
                      <span className="text-slate-400 block">Flight Hours</span>
                      <strong className="text-slate-800">{p.flightHoursAccumulated} hrs</strong>
                    </div>
                    <div>
                      <span className="text-slate-400 block">Cycles</span>
                      <strong className="text-slate-800">{p.flightCyclesAccumulated}</strong>
                    </div>
                    <div>
                      <span className="text-slate-400 block">TBO Limit</span>
                      <strong className="text-slate-800">{p.timeBeforeOverhaulHours} hrs</strong>
                    </div>
                  </div>
                </div>
              ))
            ) : (
              <div className="col-span-2 py-6 text-center text-slate-400 text-xs">
                No rotable parts logged for this aircraft.
              </div>
            )}
          </div>
        </div>
      )}

      {/* Modal: Log Defect */}
      {showLogModal && (
        <div className="fixed inset-0 bg-slate-900/60 backdrop-blur-sm z-50 flex items-center justify-center p-4">
          <div className="bg-white rounded-3xl p-6 sm:p-8 max-w-lg w-full space-y-6 shadow-2xl">
            <div className="flex justify-between items-center border-b border-slate-100 pb-3">
              <h3 className="font-bold text-slate-900 text-sm">Create TechLog Defect Entry</h3>
              <button onClick={() => setShowLogModal(false)} className="text-slate-400 hover:text-slate-600 font-bold">
                &times;
              </button>
            </div>

            <form onSubmit={handleCreateLog} className="space-y-4">
              <div>
                <label className="block text-[10px] font-bold uppercase tracking-wider text-slate-500 mb-1">
                  Defect Description
                </label>
                <textarea
                  required
                  rows={2}
                  value={defectDescription}
                  onChange={(e) => setDefectDescription(e.target.value)}
                  className="w-full px-3 py-2 bg-slate-50 border border-slate-200 rounded-xl text-xs font-mono font-bold outline-none focus:border-orange-500"
                />
              </div>

              <div className="grid grid-cols-2 gap-3">
                <div>
                  <label className="block text-[10px] font-bold uppercase tracking-wider text-slate-500 mb-1">
                    MEL Reference (Optional)
                  </label>
                  <input
                    type="text"
                    value={melItemReference}
                    onChange={(e) => setMelItemReference(e.target.value)}
                    className="w-full px-3 py-2 bg-slate-50 border border-slate-200 rounded-xl text-xs font-mono font-bold outline-none focus:border-orange-500"
                  />
                </div>

                <div>
                  <label className="block text-[10px] font-bold uppercase tracking-wider text-slate-500 mb-1">
                    MEL Category
                  </label>
                  <select
                    value={melCategory}
                    onChange={(e) => setMelCategory(e.target.value as MelRectificationCategory)}
                    className="w-full px-3 py-2 bg-slate-50 border border-slate-200 rounded-xl text-xs font-mono font-bold outline-none focus:border-orange-500"
                  >
                    <option value="CAT_A">CAT A (Specific)</option>
                    <option value="CAT_B">CAT B (3 Days)</option>
                    <option value="CAT_C">CAT C (10 Days)</option>
                    <option value="CAT_D">CAT D (120 Days)</option>
                  </select>
                </div>
              </div>

              <div>
                <label className="block text-[10px] font-bold uppercase tracking-wider text-slate-500 mb-1">
                  Corrective Action / Deferral Remarks
                </label>
                <textarea
                  rows={2}
                  value={correctiveActionTaken}
                  onChange={(e) => setCorrectiveActionTaken(e.target.value)}
                  className="w-full px-3 py-2 bg-slate-50 border border-slate-200 rounded-xl text-xs font-mono font-bold outline-none focus:border-orange-500"
                />
              </div>

              <div className="grid grid-cols-2 gap-3">
                <div>
                  <label className="block text-[10px] font-bold uppercase tracking-wider text-slate-500 mb-1">
                    Certifying Engineer License #
                  </label>
                  <input
                    type="text"
                    required
                    value={engineerLicense}
                    onChange={(e) => setEngineerLicense(e.target.value)}
                    className="w-full px-3 py-2 bg-slate-50 border border-slate-200 rounded-xl text-xs font-mono font-bold outline-none focus:border-orange-500"
                  />
                </div>

                <div className="flex items-center space-x-2 pt-5">
                  <input
                    type="checkbox"
                    id="isDeferral"
                    checked={isDeferralOpen}
                    onChange={(e) => setIsDeferralOpen(e.target.checked)}
                    className="rounded border-slate-300 text-orange-600 focus:ring-orange-500"
                  />
                  <label htmlFor="isDeferral" className="text-xs font-bold text-slate-700">
                    Hold as Open MEL Deferral
                  </label>
                </div>
              </div>

              <div className="flex justify-end space-x-2 pt-2">
                <button
                  type="button"
                  onClick={() => setShowLogModal(false)}
                  className="px-4 py-2 text-xs font-bold text-slate-500 hover:text-slate-800"
                >
                  Cancel
                </button>
                <button
                  type="submit"
                  disabled={logMutation.isPending}
                  className="px-6 py-2 bg-orange-600 hover:bg-orange-500 text-white rounded-xl text-xs font-bold shadow transition"
                >
                  {logMutation.isPending ? 'Logging...' : 'Sign Off & Save Entry'}
                </button>
              </div>
            </form>
          </div>
        </div>
      )}

      {/* Modal: Rectify Deferral */}
      {rectifyingLogNumber && (
        <div className="fixed inset-0 bg-slate-900/60 backdrop-blur-sm z-50 flex items-center justify-center p-4">
          <div className="bg-white rounded-3xl p-6 sm:p-8 max-w-md w-full space-y-6 shadow-2xl">
            <div className="flex justify-between items-center border-b border-slate-100 pb-3">
              <h3 className="font-bold text-slate-900 text-sm">Rectify MEL Deferral: {rectifyingLogNumber}</h3>
              <button onClick={() => setRectifyingLogNumber(null)} className="text-slate-400 hover:text-slate-600 font-bold">
                &times;
              </button>
            </div>

            <div className="space-y-4">
              <div>
                <label className="block text-[10px] font-bold uppercase tracking-wider text-slate-500 mb-1">
                  Corrective Action Details
                </label>
                <textarea
                  required
                  rows={2}
                  value={rectifyAction}
                  onChange={(e) => setRectifyAction(e.target.value)}
                  placeholder="e.g., Replaced elevator feel sensor. BITE test normal."
                  className="w-full px-3 py-2 bg-slate-50 border border-slate-200 rounded-xl text-xs font-mono font-bold outline-none focus:border-emerald-500"
                />
              </div>

              <div>
                <label className="block text-[10px] font-bold uppercase tracking-wider text-slate-500 mb-1">
                  Certifying AME License #
                </label>
                <input
                  type="text"
                  required
                  value={rectifyEngineerLicense}
                  onChange={(e) => setRectifyEngineerLicense(e.target.value)}
                  className="w-full px-3 py-2 bg-slate-50 border border-slate-200 rounded-xl text-xs font-mono font-bold outline-none focus:border-emerald-500"
                />
              </div>

              <div className="flex justify-end space-x-2 pt-2">
                <button
                  type="button"
                  onClick={() => setRectifyingLogNumber(null)}
                  className="px-4 py-2 text-xs font-bold text-slate-500 hover:text-slate-800"
                >
                  Cancel
                </button>
                <button
                  onClick={() =>
                    closeDeferralMutation.mutate({
                      logNum: rectifyingLogNumber,
                      action: rectifyAction,
                      lic: rectifyEngineerLicense,
                    })
                  }
                  disabled={closeDeferralMutation.isPending || !rectifyAction}
                  className="px-6 py-2 bg-emerald-600 hover:bg-emerald-500 text-white rounded-xl text-xs font-bold shadow transition flex items-center space-x-1"
                >
                  <CheckCheck className="w-4 h-4" />
                  <span>{closeDeferralMutation.isPending ? 'Closing...' : 'Certify Release'}</span>
                </button>
              </div>
            </div>
          </div>
        </div>
      )}
    </div>
  );
};
