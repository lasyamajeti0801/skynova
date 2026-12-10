import React, { useState } from 'react';
import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query';
import { retailApi } from '../../api/retailApi';
import { AirportLounge, LoungeAccessPass, PurchaseLoungePassRequest } from '../../types';
import { LoadingSpinner } from '../../components/common/LoadingSpinner';
import {
  Armchair,
  CheckCircle,
  AlertCircle,
  Clock,
  Sparkles,
  Ticket,
  DoorOpen
} from 'lucide-react';

export const AirportLoungePassPage: React.FC = () => {
  const queryClient = useQueryClient();
  const [airportId, setAirportId] = useState<number>(1);
  const [showPurchaseModal, setShowPurchaseModal] = useState(false);
  const [selectedLounge, setSelectedLounge] = useState<AirportLounge | null>(null);
  const [bookingId, setBookingId] = useState<number>(1);
  const [passengerName, setPassengerName] = useState<string>('Jane Doe');

  // Lounge reception check-in state
  const [checkInPassNumber, setCheckInPassNumber] = useState<string>('');
  const [checkInResult, setCheckInResult] = useState<LoungeAccessPass | null>(null);

  const [successMessage, setSuccessMessage] = useState<string | null>(null);
  const [errorMessage, setErrorMessage] = useState<string | null>(null);

  const { data: lounges, isLoading } = useQuery<AirportLounge[]>({
    queryKey: ['airportLounges', airportId],
    queryFn: () => retailApi.getLounges(airportId),
  });

  const purchaseMutation = useMutation({
    mutationFn: (payload: PurchaseLoungePassRequest) => retailApi.purchasePass(payload),
    onSuccess: (data) => {
      setSuccessMessage(`Day pass ${data.passNumber} issued for ${data.passengerName}!`);
      setErrorMessage(null);
      queryClient.invalidateQueries({ queryKey: ['airportLounges', airportId] });
      setTimeout(() => setShowPurchaseModal(false), 2000);
    },
    onError: (err: any) => {
      setErrorMessage(err.response?.data?.message || 'Failed to purchase lounge pass.');
    },
  });

  const checkInMutation = useMutation({
    mutationFn: () => retailApi.checkInLounge(checkInPassNumber.trim()),
    onSuccess: (data) => {
      setCheckInResult(data);
      setSuccessMessage(`Checked in to ${data.loungeName}! Welcome.`);
      setErrorMessage(null);
    },
    onError: (err: any) => {
      setErrorMessage(err.response?.data?.message || 'Lounge check-in failed.');
    },
  });

  if (isLoading) {
    return <LoadingSpinner text="Retrieving VIP airline lounges, quiet zones & day-pass inventory..." />;
  }

  return (
    <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-8 space-y-8">
      {/* Header */}
      <div className="flex flex-col sm:flex-row justify-between items-start sm:items-center gap-4 border-b border-slate-200 pb-4">
        <div>
          <h1 className="text-2xl font-black text-slate-900 flex items-center space-x-2">
            <Armchair className="w-6 h-6 text-amber-500" />
            <span>Airport VIP Lounges & Digital Access Passes</span>
          </h1>
          <p className="text-xs text-slate-500 mt-1">
            Complimentary artisan buffet dining, quiet workspaces, luxury shower suites, and digital day-pass entrance
          </p>
        </div>

        <div className="flex items-center space-x-3">
          <label className="text-xs font-bold text-slate-500">Airport:</label>
          <select
            value={airportId}
            onChange={(e) => setAirportId(Number(e.target.value))}
            className="px-3 py-2 bg-slate-50 border border-slate-200 rounded-xl text-xs font-bold font-mono outline-none focus:border-amber-500"
          >
            <option value={1}>JFK - New York John F. Kennedy</option>
            <option value={2}>LHR - London Heathrow</option>
            <option value={3}>CDG - Paris Charles de Gaulle</option>
            <option value={4}>HND - Tokyo Haneda</option>
            <option value={5}>DXB - Dubai International</option>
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

      {/* Lounges Directory */}
      <div className="grid grid-cols-1 md:grid-cols-2 gap-6">
        {lounges && lounges.length > 0 ? (
          lounges.map((lounge) => (
            <div
              key={lounge.id}
              className="bg-white rounded-3xl p-6 sm:p-8 border border-slate-200 shadow-sm flex flex-col justify-between hover:border-amber-300 transition space-y-6"
            >
              <div className="space-y-4">
                <div className="flex justify-between items-start">
                  <div>
                    <span className="text-[10px] font-mono font-bold uppercase tracking-wider text-amber-600 block">
                      {lounge.terminal}
                    </span>
                    <h3 className="font-bold text-lg text-slate-900 mt-0.5">{lounge.loungeName}</h3>
                  </div>

                  <span className="font-mono text-xl font-black text-slate-900">
                    ${Number(lounge.walkinDayPassPrice).toFixed(2)}
                  </span>
                </div>

                <p className="text-xs text-slate-500 leading-relaxed">
                  Access: <strong className="text-slate-700">{lounge.tierAccessLevelDescription}</strong>
                </p>

                {/* Amenities Badges */}
                <div className="flex flex-wrap gap-2 pt-1">
                  {lounge.hasShowers && (
                    <span className="px-2.5 py-1 rounded-xl bg-slate-50 text-slate-700 text-[10px] font-bold border border-slate-100 flex items-center space-x-1">
                      <Sparkles className="w-3 h-3 text-sky-500" />
                      <span>Shower Suites</span>
                    </span>
                  )}
                  {lounge.hasNapPods && (
                    <span className="px-2.5 py-1 rounded-xl bg-slate-50 text-slate-700 text-[10px] font-bold border border-slate-100 flex items-center space-x-1">
                      <Clock className="w-3 h-3 text-indigo-500" />
                      <span>Nap Pods</span>
                    </span>
                  )}
                  {lounge.hasPrivateSuites && (
                    <span className="px-2.5 py-1 rounded-xl bg-amber-50 text-amber-800 text-[10px] font-bold border border-amber-200 flex items-center space-x-1">
                      <Sparkles className="w-3 h-3 text-amber-600" />
                      <span>Private VIP Suites</span>
                    </span>
                  )}
                  {lounge.isOpen24h && (
                    <span className="px-2.5 py-1 rounded-xl bg-emerald-50 text-emerald-800 text-[10px] font-bold border border-emerald-200">
                      Open 24/7
                    </span>
                  )}
                  <span className="px-2.5 py-1 rounded-xl bg-slate-50 text-slate-500 text-[10px] font-bold">
                    Capacity: {lounge.capacity}
                  </span>
                </div>
              </div>

              <div className="pt-4 border-t border-slate-100 flex justify-end">
                <button
                  onClick={() => {
                    setSelectedLounge(lounge);
                    setSuccessMessage(null);
                    setErrorMessage(null);
                    setShowPurchaseModal(true);
                  }}
                  className="px-6 py-2.5 bg-slate-900 hover:bg-slate-800 text-white rounded-xl text-xs font-black transition flex items-center space-x-1.5 shadow"
                >
                  <Ticket className="w-4 h-4 text-amber-400" />
                  <span>Get Day Pass</span>
                </button>
              </div>
            </div>
          ))
        ) : (
          <div className="col-span-2 text-center py-12 text-slate-400 text-xs">
            No airport lounges currently configured for this airport.
          </div>
        )}
      </div>

      {/* Fast Lounge Check-In Console */}
      <div className="bg-white rounded-3xl p-6 sm:p-8 border border-slate-200 shadow-sm space-y-4">
        <h2 className="text-sm font-bold text-slate-900 flex items-center space-x-2">
          <DoorOpen className="w-4 h-4 text-amber-600" />
          <span>Lounge Reception Fast Check-In</span>
        </h2>
        <p className="text-xs text-slate-500">Scan or type digital pass code for immediate lounge entrance</p>

        <div className="flex flex-col sm:flex-row gap-3 max-w-md">
          <input
            type="text"
            placeholder="e.g. LNG-ABCD1234"
            value={checkInPassNumber}
            onChange={(e) => setCheckInPassNumber(e.target.value.toUpperCase())}
            className="flex-1 px-3 py-2 bg-slate-50 border border-slate-200 rounded-xl text-xs font-mono font-bold outline-none focus:border-amber-500"
          />
          <button
            onClick={() => checkInMutation.mutate()}
            disabled={checkInMutation.isPending || !checkInPassNumber}
            className="px-6 py-2 bg-amber-500 hover:bg-amber-400 text-slate-950 rounded-xl text-xs font-black transition shadow"
          >
            {checkInMutation.isPending ? 'Validating...' : 'Confirm Entry'}
          </button>
        </div>

        {checkInResult && (
          <div className="p-4 bg-emerald-50 border border-emerald-200 rounded-2xl text-emerald-900 text-xs font-semibold flex items-center space-x-2">
            <CheckCircle className="w-4 h-4 text-emerald-600 flex-shrink-0" />
            <span>
              Entry Verified: Pass {checkInResult.passNumber} for {checkInResult.passengerName} (Checked in at {new Date(checkInResult.checkedInAt!).toLocaleTimeString()})
            </span>
          </div>
        )}
      </div>

      {/* Purchase Day Pass Modal */}
      {showPurchaseModal && selectedLounge && (
        <div className="fixed inset-0 bg-slate-900/60 backdrop-blur-sm z-50 flex items-center justify-center p-4">
          <div className="bg-white rounded-3xl p-6 sm:p-8 max-w-md w-full space-y-6 shadow-2xl">
            <div className="flex justify-between items-center border-b border-slate-100 pb-3">
              <div>
                <h3 className="font-bold text-slate-900 text-sm">Purchase Lounge Day Pass</h3>
                <p className="text-xs text-slate-500">{selectedLounge.loungeName}</p>
              </div>
              <button
                onClick={() => setShowPurchaseModal(false)}
                className="text-slate-400 hover:text-slate-600 font-bold"
              >
                &times;
              </button>
            </div>

            <form
              onSubmit={(e) => {
                e.preventDefault();
                purchaseMutation.mutate({
                  loungeId: selectedLounge.id,
                  bookingId,
                  passengerName,
                });
              }}
              className="space-y-4"
            >
              <div>
                <label className="block text-[10px] font-bold uppercase tracking-wider text-slate-500 mb-1">
                  Passenger Name
                </label>
                <input
                  type="text"
                  required
                  value={passengerName}
                  onChange={(e) => setPassengerName(e.target.value)}
                  className="w-full px-3 py-2 bg-slate-50 border border-slate-200 rounded-xl text-xs font-bold outline-none focus:border-amber-500"
                />
              </div>

              <div>
                <label className="block text-[10px] font-bold uppercase tracking-wider text-slate-500 mb-1">
                  Booking ID (Optional)
                </label>
                <input
                  type="number"
                  min={1}
                  value={bookingId}
                  onChange={(e) => setBookingId(Number(e.target.value))}
                  className="w-full px-3 py-2 bg-slate-50 border border-slate-200 rounded-xl text-xs font-mono font-bold outline-none focus:border-amber-500"
                />
              </div>

              <div className="p-3 bg-amber-50 rounded-xl border border-amber-100 text-xs flex justify-between items-center">
                <span className="font-bold text-amber-900">Total Price:</span>
                <span className="font-mono text-base font-black text-amber-950">
                  ${Number(selectedLounge.walkinDayPassPrice).toFixed(2)}
                </span>
              </div>

              <div className="flex justify-end space-x-2 pt-2">
                <button
                  type="button"
                  onClick={() => setShowPurchaseModal(false)}
                  className="px-4 py-2 text-xs font-bold text-slate-500 hover:text-slate-800"
                >
                  Cancel
                </button>
                <button
                  type="submit"
                  disabled={purchaseMutation.isPending}
                  className="px-6 py-2 bg-amber-500 hover:bg-amber-400 text-slate-950 rounded-xl text-xs font-black shadow transition"
                >
                  {purchaseMutation.isPending ? 'Generating...' : 'Confirm & Generate Pass'}
                </button>
              </div>
            </form>
          </div>
        </div>
      )}
    </div>
  );
};
