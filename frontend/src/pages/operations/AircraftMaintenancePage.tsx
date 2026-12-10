import React, { useState } from 'react';
import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query';
import { maintenanceApi } from '../../api/maintenanceApi';
import {
  MaintenanceLog,
  AirworthinessCheckResult,
  MaintenanceLogType,
  MelCategory,
  MaintenanceStatus
} from '../../types';
import { LoadingSpinner } from '../../components/common/LoadingSpinner';
import {
  Wrench,
  CheckCircle,
  AlertTriangle,
  FileText,
  PlusCircle,
  ShieldCheck,
  Plane
} from 'lucide-react';

export const AircraftMaintenancePage: React.FC = () => {
  const queryClient = useQueryClient();
  const [aircraftId, setAircraftId] = useState<number>(1);

  // Modal states
  const [showCreateModal, setShowCreateModal] = useState(false);
  const [showCloseModal, setShowCloseModal] = useState(false);
  const [selectedLogNumber, setSelectedLogNumber] = useState('');

  // Create form state
  const [logType, setLogType] = useState<MaintenanceLogType>('PILOT_SNAG_REPORT');
  const [title, setTitle] = useState('');
  const [description, setDescription] = useState('');
  const [melCategory, setMelCategory] = useState<MelCategory>('NONE');
  const [isGrounding, setIsGrounding] = useState(false);
  const [reportedByPilot, setReportedByPilot] = useState('Capt. Marcus Vance');

  // Close form state
  const [resolutionStatus, setResolutionStatus] = useState<MaintenanceStatus>('CLOSED');
  const [certifiedByEngineer, setCertifiedByEngineer] = useState('Eng. Robert Paulson');
  const [actionTaken, setActionTaken] = useState('');

  // Queries
  const { data: airworthiness, isLoading: awLoading } = useQuery<AirworthinessCheckResult>({
    queryKey: ['airworthiness', aircraftId],
    queryFn: () => maintenanceApi.checkAirworthiness(aircraftId),
    refetchInterval: 5000,
  });

  const { data: logs, isLoading: logsLoading } = useQuery<MaintenanceLog[]>({
    queryKey: ['maintenanceLogs', aircraftId],
    queryFn: () => maintenanceApi.getLogsByAircraft(aircraftId),
  });

  // Create log mutation
  const createMutation = useMutation({
    mutationFn: () =>
      maintenanceApi.createLog({
        aircraftId,
        logType,
        title,
        description,
        melCategory,
        grounding: isGrounding,
        reportedByPilot,
      }),
    onSuccess: () => {
      setShowCreateModal(false);
      setTitle('');
      setDescription('');
      setIsGrounding(false);
      queryClient.invalidateQueries({ queryKey: ['airworthiness', aircraftId] });
      queryClient.invalidateQueries({ queryKey: ['maintenanceLogs', aircraftId] });
    },
  });

  // Close log mutation
  const closeMutation = useMutation({
    mutationFn: () =>
      maintenanceApi.closeLog(selectedLogNumber, {
        status: resolutionStatus,
        certifiedByEngineer,
        actionTaken,
      }),
    onSuccess: () => {
      setShowCloseModal(false);
      setActionTaken('');
      queryClient.invalidateQueries({ queryKey: ['airworthiness', aircraftId] });
      queryClient.invalidateQueries({ queryKey: ['maintenanceLogs', aircraftId] });
    },
  });

  const handleCreateSubmit = (e: React.FormEvent) => {
    e.preventDefault();
    createMutation.mutate();
  };

  const handleCloseSubmit = (e: React.FormEvent) => {
    e.preventDefault();
    closeMutation.mutate();
  };

  return (
    <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-8 space-y-8">
      {/* Header */}
      <div className="flex flex-col sm:flex-row justify-between items-start sm:items-center gap-4 border-b border-slate-200 pb-4">
        <div>
          <h1 className="text-2xl font-black text-slate-900 flex items-center space-x-2">
            <Wrench className="w-6 h-6 text-sky-600" />
            <span>Aircraft Technical Logbook & Airworthiness</span>
          </h1>
          <p className="text-xs text-slate-500 mt-1">
            Pilot defect snag reports (TLB), scheduled transit/A-checks, MEL item deferrals, and airworthiness release
          </p>
        </div>

        <div className="flex items-center space-x-3">
          <div className="flex items-center space-x-2">
            <span className="text-xs font-bold text-slate-500">Aircraft ID:</span>
            <input
              type="number"
              min={1}
              value={aircraftId}
              onChange={(e) => setAircraftId(Number(e.target.value))}
              className="w-16 px-2 py-1 bg-white border border-slate-200 rounded-lg text-xs font-mono font-bold outline-none focus:border-sky-500"
            />
          </div>

          <button
            onClick={() => setShowCreateModal(true)}
            className="px-4 py-2 bg-sky-600 hover:bg-sky-500 text-white rounded-xl text-xs font-bold transition flex items-center space-x-1.5 shadow-sm"
          >
            <PlusCircle className="w-4 h-4" />
            <span>File Snag / Check</span>
          </button>
        </div>
      </div>

      {awLoading || logsLoading ? (
        <LoadingSpinner text="Checking fleet airworthiness & technical logs..." />
      ) : (
        <div className="space-y-8">
          {/* Airworthiness Status Banner */}
          {airworthiness && (
            <div
              className={`p-6 rounded-3xl border shadow-sm flex flex-col sm:flex-row justify-between items-start sm:items-center gap-4 ${
                airworthiness.airworthy
                  ? 'bg-emerald-50/70 border-emerald-200 text-emerald-950'
                  : 'bg-rose-50/70 border-rose-200 text-rose-950'
              }`}
            >
              <div className="flex items-center space-x-3">
                {airworthiness.airworthy ? (
                  <CheckCircle className="w-8 h-8 text-emerald-600 flex-shrink-0" />
                ) : (
                  <AlertTriangle className="w-8 h-8 text-rose-600 flex-shrink-0" />
                )}
                <div>
                  <span className="text-[10px] font-bold uppercase tracking-wider block opacity-70">
                    Aviation Safety Airworthiness Clearance
                  </span>
                  <h2 className="text-lg font-black">
                    {airworthiness.airworthy
                      ? 'AIRCRAFT AIRWORTHY & CERTIFIED FOR FLIGHT OPERATIONS'
                      : 'AIRCRAFT GROUNDED - ACTIVE AIRWORTHINESS RESTRICTION'}
                  </h2>
                  <p className="text-xs mt-0.5 opacity-80 flex items-center space-x-2">
                    <Plane className="w-3.5 h-3.5" />
                    <span>{airworthiness.registrationNumber} &bull; {airworthiness.modelName}</span>
                  </p>
                </div>
              </div>

              <div className="flex gap-3 text-right">
                <div>
                  <span className="text-[10px] font-bold uppercase tracking-wider block opacity-70">Grounding Snags</span>
                  <span className="font-mono text-xl font-black">{airworthiness.activeGroundingLogCount}</span>
                </div>
                <div>
                  <span className="text-[10px] font-bold uppercase tracking-wider block opacity-70">Open Defects</span>
                  <span className="font-mono text-xl font-black">{airworthiness.openLogCount}</span>
                </div>
              </div>
            </div>
          )}

          {/* Maintenance Logs Table */}
          <div className="bg-white rounded-3xl p-6 sm:p-8 border border-slate-200 shadow-sm space-y-4">
            <h3 className="text-sm font-bold text-slate-900 flex items-center space-x-2">
              <FileText className="w-4 h-4 text-sky-600" />
              <span>Technical Logbook Defect & Check History</span>
            </h3>

            <div className="overflow-x-auto">
              <table className="w-full text-left text-xs">
                <thead>
                  <tr className="border-b border-slate-200 text-slate-400 uppercase font-bold text-[10px]">
                    <th className="py-2.5">Log #</th>
                    <th className="py-2.5">Type & Title</th>
                    <th className="py-2.5">MEL Category</th>
                    <th className="py-2.5">Grounding</th>
                    <th className="py-2.5">Status</th>
                    <th className="py-2.5">Reported By</th>
                    <th className="py-2.5">Signoff Action</th>
                  </tr>
                </thead>
                <tbody className="divide-y divide-slate-100">
                  {logs?.map((log) => (
                    <tr key={log.id} className="hover:bg-slate-50">
                      <td className="py-3 font-mono font-black text-slate-900">{log.logNumber}</td>
                      <td className="py-3">
                        <div className="font-bold text-slate-900">{log.title}</div>
                        <div className="text-[10px] text-slate-500 line-clamp-1">{log.description}</div>
                      </td>
                      <td className="py-3">
                        <span className="px-2 py-0.5 rounded-md bg-slate-100 font-mono text-[10px] font-bold text-slate-700">
                          {log.melCategory}
                        </span>
                      </td>
                      <td className="py-3">
                        {log.grounding ? (
                          <span className="px-2 py-0.5 rounded-md bg-rose-100 text-rose-700 font-bold text-[10px]">
                            GROUNDING
                          </span>
                        ) : (
                          <span className="text-slate-400 text-[10px] font-medium">Non-Grounding</span>
                        )}
                      </td>
                      <td className="py-3">
                        <span
                          className={`px-2 py-0.5 rounded-md font-mono text-[10px] font-bold ${
                            log.status === 'CLOSED'
                              ? 'bg-emerald-100 text-emerald-800'
                              : log.status === 'DEFERRED'
                              ? 'bg-amber-100 text-amber-800'
                              : 'bg-rose-100 text-rose-800'
                          }`}
                        >
                          {log.status}
                        </span>
                      </td>
                      <td className="py-3 text-slate-600 text-[11px]">{log.reportedByPilot || 'Inspection'}</td>
                      <td className="py-3">
                        {log.status !== 'CLOSED' ? (
                          <button
                            onClick={() => {
                              setSelectedLogNumber(log.logNumber);
                              setShowCloseModal(true);
                            }}
                            className="px-2.5 py-1 bg-slate-900 hover:bg-slate-800 text-white rounded-lg text-[10px] font-bold transition flex items-center space-x-1"
                          >
                            <ShieldCheck className="w-3 h-3" />
                            <span>Sign Off</span>
                          </button>
                        ) : (
                          <span className="text-[10px] text-emerald-600 font-bold">
                            Certified by {log.certifiedByEngineer}
                          </span>
                        )}
                      </td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
          </div>
        </div>
      )}

      {/* Modal: File Snag / Check */}
      {showCreateModal && (
        <div className="fixed inset-0 bg-slate-900/60 backdrop-blur-sm z-50 flex items-center justify-center p-4">
          <div className="bg-white rounded-3xl p-6 sm:p-8 max-w-lg w-full space-y-6 shadow-2xl">
            <div className="flex justify-between items-center border-b border-slate-100 pb-3">
              <h3 className="font-bold text-slate-900 text-sm">File Technical Snag / Maintenance Check</h3>
              <button onClick={() => setShowCreateModal(false)} className="text-slate-400 hover:text-slate-600 font-bold">
                &times;
              </button>
            </div>

            <form onSubmit={handleCreateSubmit} className="space-y-4">
              <div className="grid grid-cols-2 gap-4">
                <div>
                  <label className="block text-[10px] font-bold uppercase tracking-wider text-slate-500 mb-1">
                    Log Type
                  </label>
                  <select
                    value={logType}
                    onChange={(e) => setLogType(e.target.value as MaintenanceLogType)}
                    className="w-full px-3 py-2 bg-slate-50 border border-slate-200 rounded-xl text-xs font-bold outline-none focus:border-sky-500"
                  >
                    <option value="PILOT_SNAG_REPORT">Pilot Snag Report (TLB)</option>
                    <option value="TRANSIT_CHECK">Routine Transit Check</option>
                    <option value="A_CHECK">Scheduled A-Check (500 hrs)</option>
                    <option value="C_CHECK">Heavy C-Check</option>
                    <option value="UNSCHEDULED_REPAIR">Unscheduled Line Repair</option>
                  </select>
                </div>

                <div>
                  <label className="block text-[10px] font-bold uppercase tracking-wider text-slate-500 mb-1">
                    MEL Deferral Category
                  </label>
                  <select
                    value={melCategory}
                    onChange={(e) => setMelCategory(e.target.value as MelCategory)}
                    className="w-full px-3 py-2 bg-slate-50 border border-slate-200 rounded-xl text-xs font-bold outline-none focus:border-sky-500"
                  >
                    <option value="NONE">NONE - Rectify Before Flight</option>
                    <option value="CAT_A_URGENT">CAT A - Urgent / Flight Limit</option>
                    <option value="CAT_B_3_DAYS">CAT B - 3 Calendar Days</option>
                    <option value="CAT_C_10_DAYS">CAT C - 10 Calendar Days</option>
                    <option value="CAT_D_120_DAYS">CAT D - 120 Days</option>
                  </select>
                </div>
              </div>

              <div>
                <label className="block text-[10px] font-bold uppercase tracking-wider text-slate-500 mb-1">
                  Defect / Check Title
                </label>
                <input
                  type="text"
                  required
                  value={title}
                  onChange={(e) => setTitle(e.target.value)}
                  placeholder="e.g. Left Engine Reverser Hydraulic Indicator Warning"
                  className="w-full px-3 py-2 bg-slate-50 border border-slate-200 rounded-xl text-xs font-bold outline-none focus:border-sky-500"
                />
              </div>

              <div>
                <label className="block text-[10px] font-bold uppercase tracking-wider text-slate-500 mb-1">
                  Detailed Pilot Description & Symptoms
                </label>
                <textarea
                  required
                  rows={3}
                  value={description}
                  onChange={(e) => setDescription(e.target.value)}
                  placeholder="Describe warning annunciation, phase of flight, or inspection checklist item..."
                  className="w-full px-3 py-2 bg-slate-50 border border-slate-200 rounded-xl text-xs font-medium outline-none focus:border-sky-500"
                />
              </div>

              <div>
                <label className="block text-[10px] font-bold uppercase tracking-wider text-slate-500 mb-1">
                  Reported By (Pilot / Inspector)
                </label>
                <input
                  type="text"
                  required
                  value={reportedByPilot}
                  onChange={(e) => setReportedByPilot(e.target.value)}
                  className="w-full px-3 py-2 bg-slate-50 border border-slate-200 rounded-xl text-xs font-bold outline-none focus:border-sky-500"
                />
              </div>

              <div className="flex items-center space-x-2 pt-1">
                <input
                  type="checkbox"
                  id="groundingCheck"
                  checked={isGrounding}
                  onChange={(e) => setIsGrounding(e.target.checked)}
                  className="rounded text-rose-600 focus:ring-rose-500 w-4 h-4"
                />
                <label htmlFor="groundingCheck" className="text-xs font-bold text-rose-700">
                  Critical Defect: Ground Aircraft (Blocks Flight Schedule Dispatch)
                </label>
              </div>

              <div className="flex justify-end space-x-2 pt-2">
                <button
                  type="button"
                  onClick={() => setShowCreateModal(false)}
                  className="px-4 py-2 text-xs font-bold text-slate-500 hover:text-slate-800"
                >
                  Cancel
                </button>
                <button
                  type="submit"
                  disabled={createMutation.isPending}
                  className="px-6 py-2 bg-sky-600 hover:bg-sky-500 text-white rounded-xl text-xs font-bold shadow transition"
                >
                  {createMutation.isPending ? 'Filing Entry...' : 'File Defect Log'}
                </button>
              </div>
            </form>
          </div>
        </div>
      )}

      {/* Modal: Sign Off & Close Defect */}
      {showCloseModal && (
        <div className="fixed inset-0 bg-slate-900/60 backdrop-blur-sm z-50 flex items-center justify-center p-4">
          <div className="bg-white rounded-3xl p-6 sm:p-8 max-w-md w-full space-y-6 shadow-2xl">
            <div className="flex justify-between items-center border-b border-slate-100 pb-3">
              <h3 className="font-bold text-slate-900 text-sm">Engineer Certification & Sign-Off</h3>
              <button onClick={() => setShowCloseModal(false)} className="text-slate-400 hover:text-slate-600 font-bold">
                &times;
              </button>
            </div>

            <form onSubmit={handleCloseSubmit} className="space-y-4">
              <div>
                <span className="text-[10px] font-bold uppercase tracking-wider text-slate-400 block mb-1">
                  Log Number
                </span>
                <span className="font-mono text-sm font-black text-slate-900">{selectedLogNumber}</span>
              </div>

              <div>
                <label className="block text-[10px] font-bold uppercase tracking-wider text-slate-500 mb-1">
                  Resolution Status
                </label>
                <select
                  value={resolutionStatus}
                  onChange={(e) => setResolutionStatus(e.target.value as MaintenanceStatus)}
                  className="w-full px-3 py-2 bg-slate-50 border border-slate-200 rounded-xl text-xs font-bold outline-none focus:border-sky-500"
                >
                  <option value="CLOSED">CLOSED - Defect Rectified & Airworthy</option>
                  <option value="DEFERRED">DEFERRED - Rectification Deferred per MEL</option>
                </select>
              </div>

              <div>
                <label className="block text-[10px] font-bold uppercase tracking-wider text-slate-500 mb-1">
                  Licensed Engineer Signature & License #
                </label>
                <input
                  type="text"
                  required
                  value={certifiedByEngineer}
                  onChange={(e) => setCertifiedByEngineer(e.target.value)}
                  className="w-full px-3 py-2 bg-slate-50 border border-slate-200 rounded-xl text-xs font-bold outline-none focus:border-sky-500"
                />
              </div>

              <div>
                <label className="block text-[10px] font-bold uppercase tracking-wider text-slate-500 mb-1">
                  Action Taken & Ground Test Results
                </label>
                <textarea
                  required
                  rows={3}
                  value={actionTaken}
                  onChange={(e) => setActionTaken(e.target.value)}
                  placeholder="Detailed parts replacement, BITE test results, wiring harness check..."
                  className="w-full px-3 py-2 bg-slate-50 border border-slate-200 rounded-xl text-xs font-medium outline-none focus:border-sky-500"
                />
              </div>

              <div className="flex justify-end space-x-2 pt-2">
                <button
                  type="button"
                  onClick={() => setShowCloseModal(false)}
                  className="px-4 py-2 text-xs font-bold text-slate-500 hover:text-slate-800"
                >
                  Cancel
                </button>
                <button
                  type="submit"
                  disabled={closeMutation.isPending}
                  className="px-6 py-2 bg-emerald-600 hover:bg-emerald-500 text-white rounded-xl text-xs font-bold shadow transition"
                >
                  {closeMutation.isPending ? 'Certifying...' : 'Certify Airworthy'}
                </button>
              </div>
            </form>
          </div>
        </div>
      )}
    </div>
  );
};
