import React, { useState } from 'react';
import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query';
import { cargoApi } from '../../api/cargoApi';
import { AirWaybill, UnitLoadDevice, SpecialHandlingCode, CreateAirWaybillRequest } from '../../types';
import { LoadingSpinner } from '../../components/common/LoadingSpinner';
import {
  Package,
  Boxes,
  Truck,
  CheckCircle,
  AlertCircle,
  Plus,
  ArrowRight,
  ShieldAlert
} from 'lucide-react';

export const AirCargoLogisticsPage: React.FC = () => {
  const queryClient = useQueryClient();
  const [airportId, setAirportId] = useState<number>(1);
  const [showBookingModal, setShowBookingModal] = useState(false);

  // New AWB Form state
  const [shipperName, setShipperName] = useState('Global Freight Forwarders Ltd');
  const [consigneeName, setConsigneeName] = useState('Continental Distribution AG');
  const [originAirportId, setOriginAirportId] = useState<number>(1);
  const [destinationAirportId, setDestinationAirportId] = useState<number>(2);
  const [piecesCount, setPiecesCount] = useState<number>(8);
  const [grossWeightKg, setGrossWeightKg] = useState<number>(450);
  const [chargeableWeightKg, setChargeableWeightKg] = useState<number>(480);
  const [natureOfGoods, setNatureOfGoods] = useState('Semiconductor Wafers & Sensors');
  const [specialHandlingCode, setSpecialHandlingCode] = useState<SpecialHandlingCode>('VAL');

  const [successMessage, setSuccessMessage] = useState<string | null>(null);
  const [errorMessage, setErrorMessage] = useState<string | null>(null);

  const { data: ulds, isLoading: uldsLoading } = useQuery<UnitLoadDevice[]>({
    queryKey: ['cargoUlds', airportId],
    queryFn: () => cargoApi.getUldsByAirport(airportId),
  });

  const { data: awbs, isLoading: awbsLoading } = useQuery<AirWaybill[]>({
    queryKey: ['flightAwbs', 1],
    queryFn: () => cargoApi.getAwbsByFlight(1),
  });

  const bookAwbMutation = useMutation({
    mutationFn: (payload: CreateAirWaybillRequest) => cargoApi.bookAirWaybill(payload),
    onSuccess: (data) => {
      setSuccessMessage(`IATA AWB ${data.awbNumber} successfully booked!`);
      setErrorMessage(null);
      queryClient.invalidateQueries({ queryKey: ['flightAwbs', 1] });
      setTimeout(() => {
        setShowBookingModal(false);
        setSuccessMessage(null);
      }, 2500);
    },
    onError: (err: any) => {
      setErrorMessage(err.response?.data?.message || 'Failed to book Air Waybill.');
    },
  });

  if (uldsLoading || awbsLoading) {
    return <LoadingSpinner text="Retrieving IATA cargo manifests, ULD containers & customs holds..." />;
  }

  const handleBookAwb = (e: React.FormEvent) => {
    e.preventDefault();
    bookAwbMutation.mutate({
      originAirportId,
      destinationAirportId,
      shipperName,
      consigneeName,
      piecesCount,
      grossWeightKg,
      chargeableWeightKg,
      natureOfGoods,
      specialHandlingCode,
    });
  };

  return (
    <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-8 space-y-8">
      {/* Header */}
      <div className="flex flex-col sm:flex-row justify-between items-start sm:items-center gap-4 border-b border-slate-200 pb-4">
        <div>
          <h1 className="text-2xl font-black text-slate-900 flex items-center space-x-2">
            <Package className="w-6 h-6 text-sky-600" />
            <span>Air Cargo Freight Forwarding & ULD Manifests</span>
          </h1>
          <p className="text-xs text-slate-500 mt-1">
            IATA e-Air Waybill (e-AWB) processing, Dangerous Goods (DGR), temperature logs, and Unit Load Device container balance
          </p>
        </div>

        <div className="flex items-center space-x-3">
          <select
            value={airportId}
            onChange={(e) => setAirportId(Number(e.target.value))}
            className="px-3 py-2 bg-slate-50 border border-slate-200 rounded-xl text-xs font-bold font-mono outline-none focus:border-sky-500"
          >
            <option value={1}>JFK - New York</option>
            <option value={2}>LHR - London</option>
            <option value={3}>CDG - Paris</option>
            <option value={4}>HND - Tokyo</option>
            <option value={5}>DXB - Dubai</option>
          </select>

          <button
            onClick={() => setShowBookingModal(true)}
            className="px-4 py-2 bg-slate-900 hover:bg-slate-800 text-white rounded-xl text-xs font-black transition flex items-center space-x-1.5 shadow"
          >
            <Plus className="w-3.5 h-3.5 text-sky-400" />
            <span>Book AWB</span>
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

      {/* ULD Fleet Grid */}
      <div className="space-y-4">
        <h2 className="text-sm font-bold text-slate-900 flex items-center space-x-2">
          <Boxes className="w-4 h-4 text-sky-600" />
          <span>Unit Load Devices (ULD Containers & Aircraft Pallets)</span>
        </h2>

        <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-3 gap-6">
          {ulds && ulds.length > 0 ? (
            ulds.map((uld) => (
              <div
                key={uld.id}
                className="bg-white rounded-3xl p-6 border border-slate-200 shadow-sm space-y-4 hover:border-sky-300 transition"
              >
                <div className="flex justify-between items-start">
                  <div>
                    <span className="text-[10px] font-mono font-bold text-sky-600 uppercase">
                      {uld.ownerAirlineCode} Fleet
                    </span>
                    <h3 className="font-mono text-base font-black text-slate-900">{uld.uldCode}</h3>
                  </div>

                  <span
                    className={`px-2.5 py-1 rounded-lg text-[10px] font-mono font-bold ${
                      uld.serviceabilityStatus === 'SERVICEABLE'
                        ? 'bg-emerald-100 text-emerald-800'
                        : 'bg-rose-100 text-rose-800'
                    }`}
                  >
                    {uld.serviceabilityStatus}
                  </span>
                </div>

                <p className="text-xs text-slate-500 font-medium">{uld.uldTypeDescription}</p>

                <div className="grid grid-cols-2 gap-2 text-[11px] font-mono bg-slate-50 p-3 rounded-2xl border border-slate-100">
                  <div>
                    <span className="text-slate-400 block text-[9px] uppercase">Tare Weight</span>
                    <strong className="text-slate-800">{uld.tareWeightKg} kg</strong>
                  </div>
                  <div>
                    <span className="text-slate-400 block text-[9px] uppercase">Max Gross</span>
                    <strong className="text-slate-800">{uld.maxGrossWeightKg} kg</strong>
                  </div>
                </div>

                <div className="flex items-center space-x-2 text-[10px] text-slate-400 font-mono">
                  <Truck className="w-3.5 h-3.5 text-slate-500" />
                  <span>{uld.currentLocationRef || 'Cargo Apron Area'}</span>
                </div>
              </div>
            ))
          ) : (
            <div className="col-span-3 py-8 text-center text-slate-400 text-xs">
              No ULD containers registered at this airport facility.
            </div>
          )}
        </div>
      </div>

      {/* Air Waybill Table */}
      <div className="bg-white rounded-3xl p-6 sm:p-8 border border-slate-200 shadow-sm space-y-4">
        <div className="flex justify-between items-center">
          <h2 className="text-sm font-bold text-slate-900 flex items-center space-x-2">
            <Package className="w-4 h-4 text-sky-600" />
            <span>Air Waybills (AWB) Booked for Scheduled Flights</span>
          </h2>
          <span className="text-xs text-slate-400 font-mono">{awbs?.length ?? 0} consignments</span>
        </div>

        <div className="overflow-x-auto">
          <table className="w-full text-left text-xs">
            <thead>
              <tr className="border-b border-slate-100 text-slate-400 uppercase font-bold text-[10px]">
                <th className="py-2.5">AWB Number</th>
                <th className="py-2.5">Route</th>
                <th className="py-2.5">Commodity Description</th>
                <th className="py-2.5">Pcs / Gross Wt</th>
                <th className="py-2.5">Handling</th>
                <th className="py-2.5">Status</th>
              </tr>
            </thead>
            <tbody className="divide-y divide-slate-100 font-mono">
              {awbs && awbs.length > 0 ? (
                awbs.map((awb) => (
                  <tr key={awb.id} className="hover:bg-slate-50">
                    <td className="py-3 font-black text-slate-900">{awb.awbNumber}</td>
                    <td className="py-3 text-sky-600 font-bold flex items-center space-x-1">
                      <span>{awb.originIata}</span>
                      <ArrowRight className="w-3 h-3" />
                      <span>{awb.destinationIata}</span>
                    </td>
                    <td className="py-3 text-slate-700 font-sans max-w-xs truncate">
                      {awb.natureOfGoods}
                    </td>
                    <td className="py-3 text-slate-800">
                      {awb.piecesCount} pcs / {awb.grossWeightKg} kg
                    </td>
                    <td className="py-3">
                      <span className="px-2 py-0.5 rounded-md text-[10px] font-bold bg-amber-50 text-amber-800 border border-amber-200 flex items-center space-x-1 w-fit">
                        <ShieldAlert className="w-3 h-3" />
                        <span>{awb.specialHandlingCode}</span>
                      </span>
                    </td>
                    <td className="py-3">
                      <span className="px-2.5 py-1 rounded-lg text-[10px] font-bold bg-slate-100 text-slate-800">
                        {awb.awbStatus}
                      </span>
                    </td>
                  </tr>
                ))
              ) : (
                <tr>
                  <td colSpan={6} className="py-8 text-center text-slate-400 text-xs">
                    No air cargo shipments booked on this flight.
                  </td>
                </tr>
              )}
            </tbody>
          </table>
        </div>
      </div>

      {/* Book AWB Modal */}
      {showBookingModal && (
        <div className="fixed inset-0 bg-slate-900/60 backdrop-blur-sm z-50 flex items-center justify-center p-4">
          <div className="bg-white rounded-3xl p-6 sm:p-8 max-w-lg w-full space-y-6 shadow-2xl">
            <div className="flex justify-between items-center border-b border-slate-100 pb-3">
              <h3 className="font-bold text-slate-900 text-sm">Book IATA e-Air Waybill (AWB)</h3>
              <button onClick={() => setShowBookingModal(false)} className="text-slate-400 hover:text-slate-600 font-bold">
                &times;
              </button>
            </div>

            <form onSubmit={handleBookAwb} className="space-y-4">
              <div className="grid grid-cols-2 gap-3">
                <div>
                  <label className="block text-[10px] font-bold uppercase tracking-wider text-slate-500 mb-1">
                    Shipper Name
                  </label>
                  <input
                    type="text"
                    required
                    value={shipperName}
                    onChange={(e) => setShipperName(e.target.value)}
                    className="w-full px-3 py-2 bg-slate-50 border border-slate-200 rounded-xl text-xs font-bold outline-none focus:border-sky-500"
                  />
                </div>

                <div>
                  <label className="block text-[10px] font-bold uppercase tracking-wider text-slate-500 mb-1">
                    Consignee Name
                  </label>
                  <input
                    type="text"
                    required
                    value={consigneeName}
                    onChange={(e) => setConsigneeName(e.target.value)}
                    className="w-full px-3 py-2 bg-slate-50 border border-slate-200 rounded-xl text-xs font-bold outline-none focus:border-sky-500"
                  />
                </div>
              </div>

              <div className="grid grid-cols-2 gap-3">
                <div>
                  <label className="block text-[10px] font-bold uppercase tracking-wider text-slate-500 mb-1">
                    Origin Airport ID
                  </label>
                  <input
                    type="number"
                    min={1}
                    required
                    value={originAirportId}
                    onChange={(e) => setOriginAirportId(Number(e.target.value))}
                    className="w-full px-3 py-2 bg-slate-50 border border-slate-200 rounded-xl text-xs font-mono font-bold outline-none focus:border-sky-500"
                  />
                </div>

                <div>
                  <label className="block text-[10px] font-bold uppercase tracking-wider text-slate-500 mb-1">
                    Destination Airport ID
                  </label>
                  <input
                    type="number"
                    min={1}
                    required
                    value={destinationAirportId}
                    onChange={(e) => setDestinationAirportId(Number(e.target.value))}
                    className="w-full px-3 py-2 bg-slate-50 border border-slate-200 rounded-xl text-xs font-mono font-bold outline-none focus:border-sky-500"
                  />
                </div>
              </div>

              <div>
                <label className="block text-[10px] font-bold uppercase tracking-wider text-slate-500 mb-1">
                  Nature of Goods
                </label>
                <input
                  type="text"
                  required
                  value={natureOfGoods}
                  onChange={(e) => setNatureOfGoods(e.target.value)}
                  className="w-full px-3 py-2 bg-slate-50 border border-slate-200 rounded-xl text-xs font-bold outline-none focus:border-sky-500"
                />
              </div>

              <div className="grid grid-cols-3 gap-3">
                <div>
                  <label className="block text-[10px] font-bold uppercase tracking-wider text-slate-500 mb-1">
                    Pieces
                  </label>
                  <input
                    type="number"
                    min={1}
                    required
                    value={piecesCount}
                    onChange={(e) => setPiecesCount(Number(e.target.value))}
                    className="w-full px-3 py-2 bg-slate-50 border border-slate-200 rounded-xl text-xs font-mono font-bold outline-none focus:border-sky-500"
                  />
                </div>

                <div>
                  <label className="block text-[10px] font-bold uppercase tracking-wider text-slate-500 mb-1">
                    Gross Wt (kg)
                  </label>
                  <input
                    type="number"
                    min={1}
                    required
                    value={grossWeightKg}
                    onChange={(e) => {
                      const val = Number(e.target.value);
                      setGrossWeightKg(val);
                      setChargeableWeightKg(Math.round(val * 1.1));
                    }}
                    className="w-full px-3 py-2 bg-slate-50 border border-slate-200 rounded-xl text-xs font-mono font-bold outline-none focus:border-sky-500"
                  />
                </div>

                <div>
                  <label className="block text-[10px] font-bold uppercase tracking-wider text-slate-500 mb-1">
                    Handling Code
                  </label>
                  <select
                    value={specialHandlingCode}
                    onChange={(e) => setSpecialHandlingCode(e.target.value as SpecialHandlingCode)}
                    className="w-full px-3 py-2 bg-slate-50 border border-slate-200 rounded-xl text-xs font-bold outline-none focus:border-sky-500"
                  >
                    <option value="GEN">GEN - General</option>
                    <option value="PER">PER - Perishable</option>
                    <option value="DGR">DGR - Dangerous</option>
                    <option value="VAL">VAL - Valuable</option>
                    <option value="PIL">PIL - Pharma</option>
                  </select>
                </div>
              </div>

              <div className="flex justify-end space-x-2 pt-2">
                <button
                  type="button"
                  onClick={() => setShowBookingModal(false)}
                  className="px-4 py-2 text-xs font-bold text-slate-500 hover:text-slate-800"
                >
                  Cancel
                </button>
                <button
                  type="submit"
                  disabled={bookAwbMutation.isPending}
                  className="px-6 py-2 bg-sky-600 hover:bg-sky-500 text-white rounded-xl text-xs font-bold shadow transition"
                >
                  {bookAwbMutation.isPending ? 'Filing AWB...' : 'Generate AWB'}
                </button>
              </div>
            </form>
          </div>
        </div>
      )}
    </div>
  );
};
