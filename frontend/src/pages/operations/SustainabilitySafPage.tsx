import React, { useState } from 'react';
import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query';
import { sustainabilityApi } from '../../api/sustainabilityApi';
import {
  SafFuelDepot,
  FlightEmissionsCorsiaRecord,
  CarbonOffsetProject,
  RecordFlightEmissionsRequest
} from '../../types';
import { LoadingSpinner } from '../../components/common/LoadingSpinner';
import {
  Leaf,
  Fuel,
  Globe,
  Trees,
  CheckCircle,
  AlertCircle,
  ArrowDownRight,
  ShieldCheck
} from 'lucide-react';

export const SustainabilitySafPage: React.FC = () => {
  const queryClient = useQueryClient();
  const [airportId, setAirportId] = useState<number>(1);
  const [flightId, setFlightId] = useState<number>(1);

  // Emissions calculation form
  const [fuelBurnedKg, setFuelBurnedKg] = useState<number>(18500);
  const [safFuelUsedKg, setSafFuelUsedKg] = useState<number>(5550); // 30% SAF blend

  const [successMessage, setSuccessMessage] = useState<string | null>(null);
  const [errorMessage, setErrorMessage] = useState<string | null>(null);

  const { data: depots, isLoading: depotsLoading } = useQuery<SafFuelDepot[]>({
    queryKey: ['safDepots', airportId],
    queryFn: () => sustainabilityApi.getSafDepots(airportId),
  });

  const { data: emissions, isLoading: emissionsLoading } = useQuery<FlightEmissionsCorsiaRecord>({
    queryKey: ['flightEmissions', flightId],
    queryFn: () => sustainabilityApi.getEmissionsByFlight(flightId),
    retry: false,
  });

  const { data: offsetProjects, isLoading: offsetsLoading } = useQuery<CarbonOffsetProject[]>({
    queryKey: ['offsetProjects'],
    queryFn: () => sustainabilityApi.getOffsetProjects(),
  });

  const recordEmissionsMutation = useMutation({
    mutationFn: (payload: RecordFlightEmissionsRequest) => sustainabilityApi.recordEmissions(payload),
    onSuccess: (data) => {
      setSuccessMessage(
        `Emissions logged for Flight ${data.flightNumber}! Net CO2: ${data.netCo2MetricTons} T (Saved: ${data.co2SavedMetricTons} T CO2 via ${data.safPercentage}% SAF)`
      );
      setErrorMessage(null);
      queryClient.invalidateQueries({ queryKey: ['flightEmissions', flightId] });
      setTimeout(() => setSuccessMessage(null), 3500);
    },
    onError: (err: any) => {
      setErrorMessage(err.response?.data?.message || 'Failed to record flight emissions.');
    },
  });

  if (depotsLoading || emissionsLoading || offsetsLoading) {
    return <LoadingSpinner text="Querying ICAO CORSIA emissions ledger & SAF hydrant storage..." />;
  }

  const handleRecordEmissions = (e: React.FormEvent) => {
    e.preventDefault();
    recordEmissionsMutation.mutate({
      flightId,
      fuelBurnedKg,
      safFuelUsedKg,
    });
  };

  return (
    <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-8 space-y-8">
      {/* Header */}
      <div className="flex flex-col sm:flex-row justify-between items-start sm:items-center gap-4 border-b border-slate-200 pb-4">
        <div>
          <h1 className="text-2xl font-black text-slate-900 flex items-center space-x-2">
            <Leaf className="w-6 h-6 text-emerald-600" />
            <span>Green Aviation, SAF Logistics & ICAO CORSIA</span>
          </h1>
          <p className="text-xs text-slate-500 mt-1">
            Sustainable Aviation Fuel (SAF HEFA/PtL) hydrant tanks, net CO2 lifecycle reduction accounting, and verified carbon offset credits
          </p>
        </div>

        <div className="flex items-center space-x-2 text-xs font-bold text-emerald-800 bg-emerald-50 border border-emerald-200 px-3 py-1.5 rounded-xl">
          <ShieldCheck className="w-4 h-4 text-emerald-600" />
          <span>ICAO Annex 16 CORSIA Certified</span>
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

      {/* SAF Storage Hydrant Depots */}
      <div className="space-y-4">
        <div className="flex justify-between items-center">
          <h2 className="text-sm font-bold text-slate-900 flex items-center space-x-2">
            <Fuel className="w-4 h-4 text-emerald-600" />
            <span>Airport SAF Hydrant Storage & Bio-Blending Depots</span>
          </h2>

          <select
            value={airportId}
            onChange={(e) => setAirportId(Number(e.target.value))}
            className="px-3 py-1.5 bg-slate-50 border border-slate-200 rounded-xl text-xs font-bold font-mono outline-none focus:border-emerald-500"
          >
            <option value={1}>JFK - New York</option>
            <option value={2}>LHR - London</option>
            <option value={3}>CDG - Paris</option>
          </select>
        </div>

        <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-3 gap-6">
          {depots && depots.length > 0 ? (
            depots.map((depot) => (
              <div
                key={depot.id}
                className="bg-white rounded-3xl p-6 border border-slate-200 shadow-sm space-y-4 hover:border-emerald-300 transition"
              >
                <div className="flex justify-between items-start">
                  <div>
                    <span className="text-[10px] font-mono font-bold text-emerald-600 uppercase">
                      {depot.airportIata} Fuel Farm
                    </span>
                    <h3 className="font-bold text-sm text-slate-900 mt-0.5">{depot.depotName}</h3>
                  </div>

                  <span className="px-2.5 py-1 rounded-xl text-xs font-mono font-black bg-emerald-100 text-emerald-800 border border-emerald-200">
                    {depot.safBlendRatioPercent}% SAF Blend
                  </span>
                </div>

                <div className="space-y-1.5">
                  <div className="flex justify-between text-xs font-mono">
                    <span className="text-slate-400">Tank Volume</span>
                    <strong className="text-slate-800">
                      {Number(depot.currentVolumeLiters).toLocaleString()} / {Number(depot.capacityLiters).toLocaleString()} L
                    </strong>
                  </div>

                  <div className="w-full bg-slate-100 rounded-full h-2 overflow-hidden">
                    <div
                      className="bg-emerald-600 h-2 rounded-full"
                      style={{ width: `${depot.fillPercentage}%` }}
                    />
                  </div>
                </div>

                <div className="flex justify-between items-center pt-2 border-t border-slate-100 text-[11px] font-mono">
                  <span className="text-slate-400">Green Premium</span>
                  <span className="font-bold text-slate-700">+${depot.pricePremiumPerLiter}/L</span>
                </div>
              </div>
            ))
          ) : (
            <div className="col-span-3 py-6 text-center text-slate-400 text-xs">
              No SAF storage facilities configured for this airport.
            </div>
          )}
        </div>
      </div>

      {/* Flight Emissions & CORSIA Calculator */}
      <div className="grid grid-cols-1 lg:grid-cols-3 gap-8">
        {/* Form */}
        <div className="bg-white rounded-3xl p-6 sm:p-8 border border-slate-200 shadow-sm space-y-6">
          <div>
            <h2 className="text-sm font-bold text-slate-900 flex items-center space-x-2">
              <Globe className="w-4 h-4 text-emerald-600" />
              <span>Record Flight Emissions</span>
            </h2>
            <p className="text-xs text-slate-500 mt-1">Compute gross vs net CO2 with SAF abatement</p>
          </div>

          <form onSubmit={handleRecordEmissions} className="space-y-4">
            <div>
              <label className="block text-[10px] font-bold uppercase tracking-wider text-slate-500 mb-1">
                Flight ID
              </label>
              <input
                type="number"
                min={1}
                required
                value={flightId}
                onChange={(e) => setFlightId(Number(e.target.value))}
                className="w-full px-3 py-2 bg-slate-50 border border-slate-200 rounded-xl text-xs font-mono font-bold outline-none focus:border-emerald-500"
              />
            </div>

            <div>
              <label className="block text-[10px] font-bold uppercase tracking-wider text-slate-500 mb-1">
                Total Fuel Burned (kg)
              </label>
              <input
                type="number"
                min={100}
                required
                value={fuelBurnedKg}
                onChange={(e) => setFuelBurnedKg(Number(e.target.value))}
                className="w-full px-3 py-2 bg-slate-50 border border-slate-200 rounded-xl text-xs font-mono font-bold outline-none focus:border-emerald-500"
              />
            </div>

            <div>
              <label className="block text-[10px] font-bold uppercase tracking-wider text-slate-500 mb-1">
                SAF Bio-Fuel Portion (kg)
              </label>
              <input
                type="number"
                min={0}
                max={fuelBurnedKg}
                required
                value={safFuelUsedKg}
                onChange={(e) => setSafFuelUsedKg(Number(e.target.value))}
                className="w-full px-3 py-2 bg-slate-50 border border-slate-200 rounded-xl text-xs font-mono font-bold outline-none focus:border-emerald-500"
              />
              <span className="text-[10px] text-slate-400 mt-1 block">
                SAF Blend Ratio: {((safFuelUsedKg / (fuelBurnedKg || 1)) * 100).toFixed(1)}%
              </span>
            </div>

            <button
              type="submit"
              disabled={recordEmissionsMutation.isPending}
              className="w-full py-3 bg-slate-900 hover:bg-slate-800 text-white rounded-xl text-xs font-black transition flex items-center justify-center space-x-1.5 shadow"
            >
              <Leaf className="w-3.5 h-3.5 text-emerald-400" />
              <span>{recordEmissionsMutation.isPending ? 'Calculating...' : 'Verify CORSIA Emissions'}</span>
            </button>
          </form>
        </div>

        {/* Emissions Output Card */}
        <div className="lg:col-span-2 space-y-6">
          {emissions ? (
            <div className="bg-white rounded-3xl p-6 sm:p-8 border border-slate-200 shadow-sm space-y-6">
              <div className="flex flex-col sm:flex-row justify-between items-start sm:items-center gap-2 border-b border-slate-100 pb-4">
                <div>
                  <span className="text-[10px] font-mono font-bold text-emerald-600 block">
                    Verified CORSIA Ledger
                  </span>
                  <h3 className="font-mono text-xl font-black text-slate-900">
                    Flight {emissions.flightNumber} ({emissions.originIata} → {emissions.destinationIata})
                  </h3>
                </div>

                <div className="flex items-center space-x-2">
                  <span className="px-2.5 py-1 rounded-xl text-xs font-mono font-bold bg-emerald-100 text-emerald-800 border border-emerald-200">
                    {emissions.corsiaComplianceStatus}
                  </span>
                </div>
              </div>

              <div className="grid grid-cols-2 sm:grid-cols-3 gap-4 font-mono">
                <div className="p-4 bg-slate-50 rounded-2xl border border-slate-100">
                  <span className="text-[10px] font-bold text-slate-400 uppercase block">Gross CO2 (Fossil)</span>
                  <span className="text-base font-black text-slate-900">{emissions.grossCo2MetricTons} T</span>
                </div>

                <div className="p-4 bg-emerald-50 rounded-2xl border border-emerald-100">
                  <span className="text-[10px] font-bold text-emerald-600 uppercase block">Net CO2 (With SAF)</span>
                  <span className="text-base font-black text-emerald-800">{emissions.netCo2MetricTons} T</span>
                </div>

                <div className="p-4 bg-sky-50 rounded-2xl border border-sky-100">
                  <span className="text-[10px] font-bold text-sky-600 uppercase block flex items-center space-x-1">
                    <ArrowDownRight className="w-3.5 h-3.5 text-sky-600" />
                    <span>Emissions Abated</span>
                  </span>
                  <span className="text-base font-black text-sky-700">{emissions.co2SavedMetricTons} T</span>
                </div>
              </div>
            </div>
          ) : (
            <div className="bg-white rounded-3xl p-12 border border-slate-200 text-center text-slate-400 text-xs shadow-sm">
              No emissions ledger record found for Flight ID #{flightId}. Use the form to verify CORSIA compliance.
            </div>
          )}

          {/* Carbon Offset Projects */}
          <div className="bg-white rounded-3xl p-6 sm:p-8 border border-slate-200 shadow-sm space-y-4">
            <h3 className="text-xs font-bold uppercase tracking-wider text-slate-400 flex items-center space-x-1.5">
              <Trees className="w-4 h-4 text-emerald-600" />
              <span>Certified Carbon Offset Portfolios</span>
            </h3>

            <div className="divide-y divide-slate-100">
              {offsetProjects && offsetProjects.length > 0 ? (
                offsetProjects.map((p) => (
                  <div key={p.id} className="py-3 flex justify-between items-center">
                    <div>
                      <h4 className="text-xs font-bold text-slate-900">{p.projectName}</h4>
                      <span className="text-[10px] text-slate-400 font-mono">
                        {p.certificationStandard} • {p.projectTypeDescription}
                      </span>
                    </div>

                    <span className="font-mono text-xs font-bold text-emerald-700 bg-emerald-50 px-3 py-1 rounded-xl border border-emerald-100">
                      ${Number(p.costPerMetricTon).toFixed(2)}/T
                    </span>
                  </div>
                ))
              ) : null}
            </div>
          </div>
        </div>
      </div>
    </div>
  );
};
