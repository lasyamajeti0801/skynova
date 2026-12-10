import React, { useState } from 'react';
import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query';
import { charterApi } from '../../api/charterApi';
import { CharterAircraft, CharterQuote, RequestCharterQuoteRequest } from '../../types';
import { LoadingSpinner } from '../../components/common/LoadingSpinner';
import {
  Plane,
  Crown,
  Sparkles,
  Users,
  Compass,
  CheckCircle,
  AlertCircle,
  FileText
} from 'lucide-react';

export const PrivateJetCharterPage: React.FC = () => {
  const queryClient = useQueryClient();
  const [selectedAircraft, setSelectedAircraft] = useState<CharterAircraft | null>(null);
  const [showQuoteModal, setShowQuoteModal] = useState(false);

  // Quote form state
  const [clientName, setClientName] = useState('Alexander Sterling');
  const [clientEmail, setClientEmail] = useState('a.sterling@sterlingholdings.com');
  const [departureAirportId, setDepartureAirportId] = useState<number>(1);
  const [arrivalAirportId, setArrivalAirportId] = useState<number>(2);
  const [flightDate, setFlightDate] = useState('2026-09-15');
  const [flightHoursEstimated, setFlightHoursEstimated] = useState<number>(5.5);

  const [generatedQuote, setGeneratedQuote] = useState<CharterQuote | null>(null);
  const [successMessage, setSuccessMessage] = useState<string | null>(null);
  const [errorMessage, setErrorMessage] = useState<string | null>(null);

  const { data: fleet, isLoading } = useQuery<CharterAircraft[]>({
    queryKey: ['charterFleet'],
    queryFn: () => charterApi.getFleet(),
  });

  const quoteMutation = useMutation({
    mutationFn: (payload: RequestCharterQuoteRequest) => charterApi.createQuote(payload),
    onSuccess: (data) => {
      setGeneratedQuote(data);
      setSuccessMessage(`Quotation ${data.quoteNumber} calculated! Total: $${Number(data.totalCharterPrice).toLocaleString()}`);
      setErrorMessage(null);
      queryClient.invalidateQueries({ queryKey: ['charterFleet'] });
    },
    onError: (err: any) => {
      setErrorMessage(err.response?.data?.message || 'Failed to generate charter quote.');
    },
  });

  const acceptMutation = useMutation({
    mutationFn: (quoteNumber: string) => charterApi.acceptQuote(quoteNumber),
    onSuccess: (data) => {
      setGeneratedQuote(data);
      setSuccessMessage(`Charter quotation ${data.quoteNumber} accepted and flight locked!`);
      setTimeout(() => setSuccessMessage(null), 3500);
    },
  });

  if (isLoading) {
    return <LoadingSpinner text="Retrieving private business jet fleet & FBO availability..." />;
  }

  const handleRequestQuote = (e: React.FormEvent) => {
    e.preventDefault();
    if (!selectedAircraft) return;

    quoteMutation.mutate({
      clientName,
      clientEmail,
      charterAircraftId: selectedAircraft.id,
      departureAirportId,
      arrivalAirportId,
      flightDate,
      flightHoursEstimated,
    });
  };

  return (
    <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-8 space-y-8">
      {/* Header */}
      <div className="flex flex-col sm:flex-row justify-between items-start sm:items-center gap-4 border-b border-slate-200 pb-4">
        <div>
          <h1 className="text-2xl font-black text-slate-900 flex items-center space-x-2">
            <Crown className="w-6 h-6 text-amber-500" />
            <span>Private Jet Charter & Bespoke Aviation</span>
          </h1>
          <p className="text-xs text-slate-500 mt-1">
            Global ultra-long-range executive jets, expedited VIP FBO ground handling, Michelin-star dining, and instant charter quotes
          </p>
        </div>

        <div className="flex items-center space-x-2 text-xs font-bold text-amber-800 bg-amber-50 border border-amber-200 px-3 py-1.5 rounded-xl">
          <Sparkles className="w-4 h-4 text-amber-600" />
          <span>FBO Ramp Concierge Included</span>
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

      {/* Fleet Cards */}
      <div className="space-y-4">
        <h2 className="text-sm font-bold text-slate-900 flex items-center space-x-2">
          <Plane className="w-4 h-4 text-slate-700" />
          <span>Available Executive Charter Fleet</span>
        </h2>

        <div className="grid grid-cols-1 md:grid-cols-3 gap-6">
          {fleet && fleet.length > 0 ? (
            fleet.map((jet) => (
              <div
                key={jet.id}
                className="bg-white rounded-3xl p-6 border border-slate-200 shadow-sm flex flex-col justify-between hover:border-amber-300 transition space-y-4"
              >
                <div className="space-y-3">
                  <div className="flex justify-between items-start">
                    <span className="text-[10px] font-mono font-bold text-amber-600 bg-amber-50 px-2.5 py-1 rounded-lg">
                      {jet.tailNumber} • {jet.homeBaseIata}
                    </span>
                    <span className="font-mono text-base font-black text-slate-900">
                      ${Number(jet.hourlyCharterRate).toLocaleString()}/hr
                    </span>
                  </div>

                  <div>
                    <h3 className="font-bold text-base text-slate-900">{jet.aircraftModel}</h3>
                    <p className="text-xs text-slate-400 mt-0.5">Ultra Long Range Executive</p>
                  </div>

                  <div className="grid grid-cols-2 gap-2 text-[11px] font-mono bg-slate-50 p-3 rounded-2xl border border-slate-100">
                    <div>
                      <span className="text-slate-400 block text-[9px] uppercase flex items-center space-x-1">
                        <Users className="w-3 h-3 text-slate-500" />
                        <span>Max Passengers</span>
                      </span>
                      <strong className="text-slate-800">{jet.cabinSeatingCapacity} VIP Seats</strong>
                    </div>
                    <div>
                      <span className="text-slate-400 block text-[9px] uppercase flex items-center space-x-1">
                        <Compass className="w-3 h-3 text-slate-500" />
                        <span>Range</span>
                      </span>
                      <strong className="text-slate-800">{jet.rangeNauticalMiles} nm</strong>
                    </div>
                  </div>
                </div>

                <div className="pt-3 border-t border-slate-100 flex justify-end">
                  <button
                    onClick={() => {
                      setSelectedAircraft(jet);
                      setGeneratedQuote(null);
                      setShowQuoteModal(true);
                    }}
                    className="px-5 py-2 bg-slate-900 hover:bg-slate-800 text-white rounded-xl text-xs font-black transition flex items-center space-x-1.5 shadow"
                  >
                    <FileText className="w-3.5 h-3.5 text-amber-400" />
                    <span>Calculate Quote</span>
                  </button>
                </div>
              </div>
            ))
          ) : (
            <div className="col-span-3 py-8 text-center text-slate-400 text-xs">
              No private aircraft currently available for charter dispatch.
            </div>
          )}
        </div>
      </div>

      {/* Quote Calculation Breakdown (if generated) */}
      {generatedQuote && (
        <div className="bg-white rounded-3xl p-6 sm:p-8 border border-amber-200 shadow-sm space-y-6">
          <div className="flex flex-col sm:flex-row justify-between items-start sm:items-center gap-2 border-b border-slate-100 pb-4">
            <div>
              <span className="text-[10px] font-mono font-bold text-amber-600 block">
                Quote Ref: {generatedQuote.quoteNumber}
              </span>
              <h3 className="font-mono text-xl font-black text-slate-900 mt-0.5">
                {generatedQuote.aircraftModel} ({generatedQuote.departureIata} → {generatedQuote.arrivalIata})
              </h3>
            </div>

            <div className="flex items-center space-x-3">
              <span className="px-3 py-1 rounded-xl text-xs font-mono font-bold bg-amber-50 text-amber-800 border border-amber-200">
                {generatedQuote.quoteStatus}
              </span>
              <span className="font-mono text-2xl font-black text-slate-900">
                ${Number(generatedQuote.totalCharterPrice).toLocaleString()}
              </span>
            </div>
          </div>

          <div className="grid grid-cols-1 sm:grid-cols-3 gap-4 text-xs font-mono">
            <div className="p-4 bg-slate-50 rounded-2xl border border-slate-100">
              <span className="text-[10px] uppercase text-slate-400 block font-bold">Base Flight Hours</span>
              <span className="font-bold text-slate-800">{generatedQuote.flightHoursEstimated} hrs</span>
              <span className="block text-slate-500 mt-1">${Number(generatedQuote.baseCharterCost).toLocaleString()}</span>
            </div>

            <div className="p-4 bg-slate-50 rounded-2xl border border-slate-100">
              <span className="text-[10px] uppercase text-slate-400 block font-bold">FBO VIP Ramp Handling</span>
              <span className="font-bold text-slate-800">Fixed Base Operator</span>
              <span className="block text-slate-500 mt-1">${Number(generatedQuote.fboHandlingFees).toLocaleString()}</span>
            </div>

            <div className="p-4 bg-slate-50 rounded-2xl border border-slate-100">
              <span className="text-[10px] uppercase text-slate-400 block font-bold">Bespoke Catering</span>
              <span className="font-bold text-slate-800">Haute Cuisine</span>
              <span className="block text-slate-500 mt-1">${Number(generatedQuote.gourmetCateringFees).toLocaleString()}</span>
            </div>
          </div>

          {generatedQuote.quoteStatus === 'PROPOSED' && (
            <div className="flex justify-end pt-2">
              <button
                onClick={() => acceptMutation.mutate(generatedQuote.quoteNumber)}
                disabled={acceptMutation.isPending}
                className="px-6 py-2.5 bg-emerald-600 hover:bg-emerald-500 text-white rounded-xl text-xs font-black shadow transition"
              >
                {acceptMutation.isPending ? 'Confirming...' : 'Accept Quote & Reserve Jet'}
              </button>
            </div>
          )}
        </div>
      )}

      {/* Quote Modal */}
      {showQuoteModal && selectedAircraft && (
        <div className="fixed inset-0 bg-slate-900/60 backdrop-blur-sm z-50 flex items-center justify-center p-4">
          <div className="bg-white rounded-3xl p-6 sm:p-8 max-w-lg w-full space-y-6 shadow-2xl">
            <div className="flex justify-between items-center border-b border-slate-100 pb-3">
              <div>
                <h3 className="font-bold text-slate-900 text-sm">Bespoke Flight Quote</h3>
                <p className="text-xs text-slate-500">{selectedAircraft.aircraftModel} ({selectedAircraft.tailNumber})</p>
              </div>
              <button onClick={() => setShowQuoteModal(false)} className="text-slate-400 hover:text-slate-600 font-bold">
                &times;
              </button>
            </div>

            <form onSubmit={handleRequestQuote} className="space-y-4">
              <div className="grid grid-cols-2 gap-3">
                <div>
                  <label className="block text-[10px] font-bold uppercase tracking-wider text-slate-500 mb-1">
                    Client Name
                  </label>
                  <input
                    type="text"
                    required
                    value={clientName}
                    onChange={(e) => setClientName(e.target.value)}
                    className="w-full px-3 py-2 bg-slate-50 border border-slate-200 rounded-xl text-xs font-bold outline-none focus:border-amber-500"
                  />
                </div>

                <div>
                  <label className="block text-[10px] font-bold uppercase tracking-wider text-slate-500 mb-1">
                    Client Email
                  </label>
                  <input
                    type="email"
                    required
                    value={clientEmail}
                    onChange={(e) => setClientEmail(e.target.value)}
                    className="w-full px-3 py-2 bg-slate-50 border border-slate-200 rounded-xl text-xs font-bold outline-none focus:border-amber-500"
                  />
                </div>
              </div>

              <div className="grid grid-cols-2 gap-3">
                <div>
                  <label className="block text-[10px] font-bold uppercase tracking-wider text-slate-500 mb-1">
                    Departure Airport ID
                  </label>
                  <input
                    type="number"
                    min={1}
                    required
                    value={departureAirportId}
                    onChange={(e) => setDepartureAirportId(Number(e.target.value))}
                    className="w-full px-3 py-2 bg-slate-50 border border-slate-200 rounded-xl text-xs font-mono font-bold outline-none focus:border-amber-500"
                  />
                </div>

                <div>
                  <label className="block text-[10px] font-bold uppercase tracking-wider text-slate-500 mb-1">
                    Arrival Airport ID
                  </label>
                  <input
                    type="number"
                    min={1}
                    required
                    value={arrivalAirportId}
                    onChange={(e) => setArrivalAirportId(Number(e.target.value))}
                    className="w-full px-3 py-2 bg-slate-50 border border-slate-200 rounded-xl text-xs font-mono font-bold outline-none focus:border-amber-500"
                  />
                </div>
              </div>

              <div className="grid grid-cols-2 gap-3">
                <div>
                  <label className="block text-[10px] font-bold uppercase tracking-wider text-slate-500 mb-1">
                    Departure Date
                  </label>
                  <input
                    type="date"
                    required
                    value={flightDate}
                    onChange={(e) => setFlightDate(e.target.value)}
                    className="w-full px-3 py-2 bg-slate-50 border border-slate-200 rounded-xl text-xs font-mono font-bold outline-none focus:border-amber-500"
                  />
                </div>

                <div>
                  <label className="block text-[10px] font-bold uppercase tracking-wider text-slate-500 mb-1">
                    Estimated Flight Hours
                  </label>
                  <input
                    type="number"
                    step="0.5"
                    min={1}
                    max={16}
                    required
                    value={flightHoursEstimated}
                    onChange={(e) => setFlightHoursEstimated(Number(e.target.value))}
                    className="w-full px-3 py-2 bg-slate-50 border border-slate-200 rounded-xl text-xs font-mono font-bold outline-none focus:border-amber-500"
                  />
                </div>
              </div>

              <div className="flex justify-end space-x-2 pt-2">
                <button
                  type="button"
                  onClick={() => setShowQuoteModal(false)}
                  className="px-4 py-2 text-xs font-bold text-slate-500 hover:text-slate-800"
                >
                  Cancel
                </button>
                <button
                  type="submit"
                  disabled={quoteMutation.isPending}
                  className="px-6 py-2 bg-amber-500 hover:bg-amber-400 text-slate-950 rounded-xl text-xs font-black shadow transition"
                >
                  {quoteMutation.isPending ? 'Pricing...' : 'Compute Instant Quote'}
                </button>
              </div>
            </form>
          </div>
        </div>
      )}
    </div>
  );
};
