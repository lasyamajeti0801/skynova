import React, { useState } from 'react';
import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query';
import { rampApi } from '../../api/rampApi';
import {
  AircraftTurnaroundSchedule,
  GroundSupportEquipment,
  TurnaroundMilestoneStatus,
  DeicingFluidType,
  RecordDeicingRequest
} from '../../types';
import { LoadingSpinner } from '../../components/common/LoadingSpinner';
import {
  Clock,
  BatteryCharging,
  CheckCircle,
  Truck,
  Snowflake,
  Fuel,
  Users,
  Sparkles,
  Luggage,
  ShieldCheck
} from 'lucide-react';

export const RampTurnaroundPage: React.FC = () => {
  const queryClient = useQueryClient();
  const [flightId, setFlightId] = useState<number>(1);
  const [airportId, setAirportId] = useState<number>(1);

  // Deicing modal state
  const [showDeiceModal, setShowDeiceModal] = useState(false);
  const [deiceBay, setDeiceBay] = useState('Deicing Bay Bravo 2');
  const [fluidType, setFluidType] = useState<DeicingFluidType>('TYPE_IV_ANTI_ICE');
  const [fluidMixRatio, setFluidMixRatio] = useState('75/25');
  const [holdoverTimeMinutes, setHoldoverTimeMinutes] = useState(45);
  const [technicianSignature, setTechnicianSignature] = useState('Tech. Gary Larson');

  const [successMessage, setSuccessMessage] = useState<string | null>(null);

  const { data: turnaround, isLoading: turnaroundLoading } = useQuery<AircraftTurnaroundSchedule>({
    queryKey: ['flightTurnaround', flightId],
    queryFn: () => rampApi.getTurnaround(flightId),
  });

  const { data: gseList, isLoading: gseLoading } = useQuery<GroundSupportEquipment[]>({
    queryKey: ['airportGse', airportId],
    queryFn: () => rampApi.getGse(airportId),
  });

  const milestoneMutation = useMutation({
    mutationFn: (payload: any) => rampApi.updateMilestones(payload),
    onSuccess: (data) => {
      setSuccessMessage(`Milestone updated! Turnaround progress: ${data.completionPercentage}%`);
      queryClient.invalidateQueries({ queryKey: ['flightTurnaround', flightId] });
      setTimeout(() => setSuccessMessage(null), 2500);
    },
  });

  const deicingMutation = useMutation({
    mutationFn: (payload: RecordDeicingRequest) => rampApi.recordDeicing(payload),
    onSuccess: (data) => {
      setSuccessMessage(`De-icing treatment logged! Holdover valid until: ${new Date(data.holdoverExpiresAt).toLocaleTimeString()}`);
      queryClient.invalidateQueries({ queryKey: ['flightTurnaround', flightId] });
      setTimeout(() => {
        setShowDeiceModal(false);
        setSuccessMessage(null);
      }, 3000);
    },
  });

  if (turnaroundLoading || gseLoading) {
    return <LoadingSpinner text="Connecting to ramp precision telemetry & GSE fleet telematics..." />;
  }

  const getMilestoneBadge = (status: TurnaroundMilestoneStatus) => {
    switch (status) {
      case 'COMPLETED':
        return 'bg-emerald-100 text-emerald-800 border-emerald-300';
      case 'IN_PROGRESS':
        return 'bg-sky-100 text-sky-800 border-sky-300 animate-pulse';
      case 'DELAYED':
        return 'bg-rose-100 text-rose-800 border-rose-300';
      default:
        return 'bg-slate-100 text-slate-500 border-slate-200';
    }
  };

  const handleMilestoneUpdate = (field: string, newStatus: TurnaroundMilestoneStatus) => {
    milestoneMutation.mutate({
      flightId,
      [field]: newStatus,
    });
  };

  return (
    <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-8 space-y-8">
      {/* Header */}
      <div className="flex flex-col sm:flex-row justify-between items-start sm:items-center gap-4 border-b border-slate-200 pb-4">
        <div>
          <h1 className="text-2xl font-black text-slate-900 flex items-center space-x-2">
            <Clock className="w-6 h-6 text-indigo-600" />
            <span>Aircraft Turnaround & Ramp Telematics (PTS)</span>
          </h1>
          <p className="text-xs text-slate-500 mt-1">
            Precision Time Schedule (45m Turnaround), GSE telematics dispatch, and winter holdover anti-icing coordination
          </p>
        </div>

        <div className="flex items-center space-x-3">
          <label className="text-xs font-bold text-slate-500">Flight ID:</label>
          <input
            type="number"
            min={1}
            value={flightId}
            onChange={(e) => setFlightId(Number(e.target.value))}
            className="w-20 px-3 py-1.5 bg-slate-50 border border-slate-200 rounded-xl text-xs font-mono font-bold outline-none focus:border-indigo-500"
          />

          <button
            onClick={() => setShowDeiceModal(true)}
            className="px-4 py-2 bg-indigo-600 hover:bg-indigo-500 text-white rounded-xl text-xs font-bold shadow flex items-center space-x-1.5 transition"
          >
            <Snowflake className="w-3.5 h-3.5" />
            <span>Log De-icing</span>
          </button>
        </div>
      </div>

      {successMessage && (
        <div className="p-4 bg-emerald-50 border border-emerald-200 rounded-2xl flex items-center space-x-3 text-emerald-900 text-xs font-semibold">
          <CheckCircle className="w-5 h-5 text-emerald-600 flex-shrink-0" />
          <span>{successMessage}</span>
        </div>
      )}

      {/* Turnaround Status Card */}
      {turnaround && (
        <div className="bg-white rounded-3xl p-6 sm:p-8 border border-slate-200 shadow-sm space-y-6">
          <div className="flex flex-col sm:flex-row justify-between items-start sm:items-center gap-2">
            <div>
              <span className="text-[10px] font-mono font-bold text-indigo-600 uppercase">
                Target: {turnaround.turnaroundTargetMinutes} Minutes Target
              </span>
              <h2 className="font-mono text-xl font-black text-slate-900 mt-0.5">
                Flight {turnaround.flightNumber} ({turnaround.originIata} → {turnaround.destinationIata})
              </h2>
            </div>

            <div className="flex items-center space-x-3">
              <span className="text-xs font-mono font-bold text-slate-500">
                Chocks: {turnaround.chocksOffTime ? 'OFF' : 'ON'}
              </span>
              <span className="px-3 py-1.5 rounded-xl bg-indigo-50 text-indigo-700 font-mono text-xs font-black border border-indigo-100">
                {turnaround.completionPercentage}% Completed
              </span>
            </div>
          </div>

          {/* Progress Bar */}
          <div className="w-full bg-slate-100 rounded-full h-3 overflow-hidden">
            <div
              className="bg-indigo-600 h-3 rounded-full transition-all duration-500 ease-out"
              style={{ width: `${turnaround.completionPercentage}%` }}
            />
          </div>

          {/* 6 Milestones Grid */}
          <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-4">
            {/* 1. Debarkation */}
            <div className="p-4 bg-slate-50 rounded-2xl border border-slate-100 space-y-3">
              <div className="flex justify-between items-center">
                <span className="text-xs font-bold text-slate-800 flex items-center space-x-1.5">
                  <Users className="w-4 h-4 text-sky-500" />
                  <span>Passenger Debarkation</span>
                </span>
                <span className={`px-2 py-0.5 rounded-md text-[10px] font-mono font-bold border ${getMilestoneBadge(turnaround.debarkationStatus)}`}>
                  {turnaround.debarkationStatus}
                </span>
              </div>
              <div className="flex gap-1">
                {(['PENDING', 'IN_PROGRESS', 'COMPLETED'] as TurnaroundMilestoneStatus[]).map((st) => (
                  <button
                    key={st}
                    onClick={() => handleMilestoneUpdate('debarkationStatus', st)}
                    className={`flex-1 py-1 rounded-lg text-[9px] font-mono font-bold transition ${
                      turnaround.debarkationStatus === st ? 'bg-slate-900 text-white' : 'bg-white text-slate-600 border'
                    }`}
                  >
                    {st.charAt(0)}
                  </button>
                ))}
              </div>
            </div>

            {/* 2. Refueling */}
            <div className="p-4 bg-slate-50 rounded-2xl border border-slate-100 space-y-3">
              <div className="flex justify-between items-center">
                <span className="text-xs font-bold text-slate-800 flex items-center space-x-1.5">
                  <Fuel className="w-4 h-4 text-amber-500" />
                  <span>Hydrant Refueling</span>
                </span>
                <span className={`px-2 py-0.5 rounded-md text-[10px] font-mono font-bold border ${getMilestoneBadge(turnaround.refuelingStatus)}`}>
                  {turnaround.refuelingStatus}
                </span>
              </div>
              <div className="flex gap-1">
                {(['PENDING', 'IN_PROGRESS', 'COMPLETED'] as TurnaroundMilestoneStatus[]).map((st) => (
                  <button
                    key={st}
                    onClick={() => handleMilestoneUpdate('refuelingStatus', st)}
                    className={`flex-1 py-1 rounded-lg text-[9px] font-mono font-bold transition ${
                      turnaround.refuelingStatus === st ? 'bg-slate-900 text-white' : 'bg-white text-slate-600 border'
                    }`}
                  >
                    {st.charAt(0)}
                  </button>
                ))}
              </div>
            </div>

            {/* 3. Catering */}
            <div className="p-4 bg-slate-50 rounded-2xl border border-slate-100 space-y-3">
              <div className="flex justify-between items-center">
                <span className="text-xs font-bold text-slate-800 flex items-center space-x-1.5">
                  <Truck className="w-4 h-4 text-emerald-500" />
                  <span>Catering Hi-Lift</span>
                </span>
                <span className={`px-2 py-0.5 rounded-md text-[10px] font-mono font-bold border ${getMilestoneBadge(turnaround.cateringStatus)}`}>
                  {turnaround.cateringStatus}
                </span>
              </div>
              <div className="flex gap-1">
                {(['PENDING', 'IN_PROGRESS', 'COMPLETED'] as TurnaroundMilestoneStatus[]).map((st) => (
                  <button
                    key={st}
                    onClick={() => handleMilestoneUpdate('cateringStatus', st)}
                    className={`flex-1 py-1 rounded-lg text-[9px] font-mono font-bold transition ${
                      turnaround.cateringStatus === st ? 'bg-slate-900 text-white' : 'bg-white text-slate-600 border'
                    }`}
                  >
                    {st.charAt(0)}
                  </button>
                ))}
              </div>
            </div>

            {/* 4. Cleaning */}
            <div className="p-4 bg-slate-50 rounded-2xl border border-slate-100 space-y-3">
              <div className="flex justify-between items-center">
                <span className="text-xs font-bold text-slate-800 flex items-center space-x-1.5">
                  <Sparkles className="w-4 h-4 text-purple-500" />
                  <span>Cabin Deep Clean</span>
                </span>
                <span className={`px-2 py-0.5 rounded-md text-[10px] font-mono font-bold border ${getMilestoneBadge(turnaround.cleaningStatus)}`}>
                  {turnaround.cleaningStatus}
                </span>
              </div>
              <div className="flex gap-1">
                {(['PENDING', 'IN_PROGRESS', 'COMPLETED'] as TurnaroundMilestoneStatus[]).map((st) => (
                  <button
                    key={st}
                    onClick={() => handleMilestoneUpdate('cleaningStatus', st)}
                    className={`flex-1 py-1 rounded-lg text-[9px] font-mono font-bold transition ${
                      turnaround.cleaningStatus === st ? 'bg-slate-900 text-white' : 'bg-white text-slate-600 border'
                    }`}
                  >
                    {st.charAt(0)}
                  </button>
                ))}
              </div>
            </div>

            {/* 5. Baggage & Cargo */}
            <div className="p-4 bg-slate-50 rounded-2xl border border-slate-100 space-y-3">
              <div className="flex justify-between items-center">
                <span className="text-xs font-bold text-slate-800 flex items-center space-x-1.5">
                  <Luggage className="w-4 h-4 text-indigo-500" />
                  <span>Baggage / ULD Cargo</span>
                </span>
                <span className={`px-2 py-0.5 rounded-md text-[10px] font-mono font-bold border ${getMilestoneBadge(turnaround.baggageCargoStatus)}`}>
                  {turnaround.baggageCargoStatus}
                </span>
              </div>
              <div className="flex gap-1">
                {(['PENDING', 'IN_PROGRESS', 'COMPLETED'] as TurnaroundMilestoneStatus[]).map((st) => (
                  <button
                    key={st}
                    onClick={() => handleMilestoneUpdate('baggageCargoStatus', st)}
                    className={`flex-1 py-1 rounded-lg text-[9px] font-mono font-bold transition ${
                      turnaround.baggageCargoStatus === st ? 'bg-slate-900 text-white' : 'bg-white text-slate-600 border'
                    }`}
                  >
                    {st.charAt(0)}
                  </button>
                ))}
              </div>
            </div>

            {/* 6. Boarding */}
            <div className="p-4 bg-slate-50 rounded-2xl border border-slate-100 space-y-3">
              <div className="flex justify-between items-center">
                <span className="text-xs font-bold text-slate-800 flex items-center space-x-1.5">
                  <ShieldCheck className="w-4 h-4 text-emerald-600" />
                  <span>Boarding & Gate Close</span>
                </span>
                <span className={`px-2 py-0.5 rounded-md text-[10px] font-mono font-bold border ${getMilestoneBadge(turnaround.boardingStatus)}`}>
                  {turnaround.boardingStatus}
                </span>
              </div>
              <div className="flex gap-1">
                {(['PENDING', 'IN_PROGRESS', 'COMPLETED'] as TurnaroundMilestoneStatus[]).map((st) => (
                  <button
                    key={st}
                    onClick={() => handleMilestoneUpdate('boardingStatus', st)}
                    className={`flex-1 py-1 rounded-lg text-[9px] font-mono font-bold transition ${
                      turnaround.boardingStatus === st ? 'bg-slate-900 text-white' : 'bg-white text-slate-600 border'
                    }`}
                  >
                    {st.charAt(0)}
                  </button>
                ))}
              </div>
            </div>
          </div>
        </div>
      )}

      {/* Ground Support Equipment (GSE) Grid */}
      <div className="space-y-4">
        <div className="flex justify-between items-center">
          <h2 className="text-sm font-bold text-slate-900 flex items-center space-x-2">
            <Truck className="w-4 h-4 text-indigo-600" />
            <span>Ground Support Equipment (GSE) Fleet Telematics</span>
          </h2>

          <select
            value={airportId}
            onChange={(e) => setAirportId(Number(e.target.value))}
            className="px-3 py-1 bg-slate-50 border border-slate-200 rounded-xl text-xs font-bold font-mono outline-none focus:border-indigo-500"
          >
            <option value={1}>JFK</option>
            <option value={2}>LHR</option>
            <option value={3}>CDG</option>
          </select>
        </div>

        <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-3 gap-4">
          {gseList && gseList.length > 0 ? (
            gseList.map((gse) => (
              <div key={gse.id} className="p-5 bg-white rounded-3xl border border-slate-200 shadow-sm space-y-3">
                <div className="flex justify-between items-start">
                  <div>
                    <span className="font-mono text-sm font-black text-slate-900">{gse.gseCode}</span>
                    <p className="text-xs text-slate-500 mt-0.5">{gse.equipmentTypeDescription}</p>
                  </div>

                  <span className="px-2 py-0.5 rounded-md text-[10px] font-mono font-bold bg-slate-100 text-slate-700">
                    {gse.telematicsStatus}
                  </span>
                </div>

                <div className="flex justify-between items-center pt-2 border-t border-slate-100 text-xs">
                  <span className="text-slate-400 font-mono">
                    Assigned: <strong className="text-slate-700">{gse.assignedGate || 'Staging Stand'}</strong>
                  </span>

                  <span className="flex items-center space-x-1 text-emerald-600 font-mono font-bold">
                    <BatteryCharging className="w-3.5 h-3.5" />
                    <span>{gse.fuelBatteryPercent}%</span>
                  </span>
                </div>
              </div>
            ))
          ) : (
            <div className="col-span-3 py-6 text-center text-slate-400 text-xs">
              No active GSE units registered for this airport station.
            </div>
          )}
        </div>
      </div>

      {/* De-icing Modal */}
      {showDeiceModal && (
        <div className="fixed inset-0 bg-slate-900/60 backdrop-blur-sm z-50 flex items-center justify-center p-4">
          <div className="bg-white rounded-3xl p-6 sm:p-8 max-w-md w-full space-y-6 shadow-2xl">
            <div className="flex justify-between items-center border-b border-slate-100 pb-3">
              <h3 className="font-bold text-slate-900 text-sm">Aircraft De-icing & Holdover Record</h3>
              <button onClick={() => setShowDeiceModal(false)} className="text-slate-400 hover:text-slate-600 font-bold">
                &times;
              </button>
            </div>

            <form
              onSubmit={(e) => {
                e.preventDefault();
                deicingMutation.mutate({
                  flightId,
                  deiceBay,
                  fluidType,
                  fluidMixRatio,
                  holdoverTimeMinutes,
                  technicianSignature,
                });
              }}
              className="space-y-4"
            >
              <div>
                <label className="block text-[10px] font-bold uppercase tracking-wider text-slate-500 mb-1">
                  Deice Bay
                </label>
                <input
                  type="text"
                  required
                  value={deiceBay}
                  onChange={(e) => setDeiceBay(e.target.value)}
                  className="w-full px-3 py-2 bg-slate-50 border border-slate-200 rounded-xl text-xs font-bold outline-none focus:border-indigo-500"
                />
              </div>

              <div className="grid grid-cols-2 gap-3">
                <div>
                  <label className="block text-[10px] font-bold uppercase tracking-wider text-slate-500 mb-1">
                    Fluid Type
                  </label>
                  <select
                    value={fluidType}
                    onChange={(e) => setFluidType(e.target.value as DeicingFluidType)}
                    className="w-full px-3 py-2 bg-slate-50 border border-slate-200 rounded-xl text-xs font-bold outline-none focus:border-indigo-500"
                  >
                    <option value="TYPE_I_DEICE">Type I (Orange Heated)</option>
                    <option value="TYPE_IV_ANTI_ICE">Type IV (Green Anti-Ice)</option>
                  </select>
                </div>

                <div>
                  <label className="block text-[10px] font-bold uppercase tracking-wider text-slate-500 mb-1">
                    Mix Ratio
                  </label>
                  <select
                    value={fluidMixRatio}
                    onChange={(e) => setFluidMixRatio(e.target.value)}
                    className="w-full px-3 py-2 bg-slate-50 border border-slate-200 rounded-xl text-xs font-bold outline-none focus:border-indigo-500"
                  >
                    <option value="50/50">50/50 Mix</option>
                    <option value="75/25">75/25 Mix</option>
                    <option value="100/0">100/0 Pure</option>
                  </select>
                </div>

                <div>
                  <label className="block text-[10px] font-bold uppercase tracking-wider text-slate-500 mb-1">
                    Holdover (min)
                  </label>
                  <input
                    type="number"
                    min={15}
                    max={120}
                    value={holdoverTimeMinutes}
                    onChange={(e) => setHoldoverTimeMinutes(Number(e.target.value))}
                    className="w-full px-3 py-2 bg-slate-50 border border-slate-200 rounded-xl text-xs font-mono font-bold outline-none focus:border-indigo-500"
                  />
                </div>
              </div>

              <div>
                <label className="block text-[10px] font-bold uppercase tracking-wider text-slate-500 mb-1">
                  Lead Technician Sign-off
                </label>
                <input
                  type="text"
                  required
                  value={technicianSignature}
                  onChange={(e) => setTechnicianSignature(e.target.value)}
                  className="w-full px-3 py-2 bg-slate-50 border border-slate-200 rounded-xl text-xs font-bold outline-none focus:border-indigo-500"
                />
              </div>

              <div className="flex justify-end space-x-2 pt-2">
                <button
                  type="button"
                  onClick={() => setShowDeiceModal(false)}
                  className="px-4 py-2 text-xs font-bold text-slate-500 hover:text-slate-800"
                >
                  Cancel
                </button>
                <button
                  type="submit"
                  disabled={deicingMutation.isPending}
                  className="px-6 py-2 bg-indigo-600 hover:bg-indigo-500 text-white rounded-xl text-xs font-bold shadow transition"
                >
                  {deicingMutation.isPending ? 'Logging...' : 'Confirm Treatment'}
                </button>
              </div>
            </form>
          </div>
        </div>
      )}
    </div>
  );
};
