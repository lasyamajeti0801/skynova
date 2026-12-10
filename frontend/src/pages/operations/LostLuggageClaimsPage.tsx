import React, { useState } from 'react';
import { useMutation } from '@tanstack/react-query';
import { baggageApi } from '../../api/baggageApi';
import { LostLuggageClaim, PirClaimStatus } from '../../types';
import {
  FileQuestion,
  Search,
  CheckCircle,
  AlertCircle,
  PlusCircle,
  Phone,
  MapPin,
  DollarSign
} from 'lucide-react';

export const LostLuggageClaimsPage: React.FC = () => {
  const [pirSearch, setPirSearch] = useState('');
  const [currentClaim, setCurrentClaim] = useState<LostLuggageClaim | null>(null);
  const [searchError, setSearchError] = useState<string | null>(null);

  // New Claim Form state
  const [showFileModal, setShowFileModal] = useState(false);
  const [pnr, setPnr] = useState('');
  const [passengerId, setPassengerId] = useState<number>(1);
  const [flightId, setFlightId] = useState<number>(1);
  const [tagNumber, setTagNumber] = useState('');
  const [bagDescription, setBagDescription] = useState('');
  const [deliveryAddress, setDeliveryAddress] = useState('');
  const [contactPhone, setContactPhone] = useState('');
  const [claimMessage, setClaimMessage] = useState<string | null>(null);

  // Update status state
  const [newStatus, setNewStatus] = useState<PirClaimStatus>('LOCATED');
  const [compensationAmount, setCompensationAmount] = useState<number>(0);

  // 1. Search Claim Mutation
  const searchMutation = useMutation({
    mutationFn: () => baggageApi.getPirClaim(pirSearch.trim().toUpperCase()),
    onSuccess: (data) => {
      setSearchError(null);
      setCurrentClaim(data);
      setNewStatus(data.claimStatus);
      setCompensationAmount(data.compensationAmount);
    },
    onError: (err: any) => {
      setCurrentClaim(null);
      setSearchError(err.response?.data?.message || 'PIR claim reference not found.');
    },
  });

  // 2. File Claim Mutation
  const fileMutation = useMutation({
    mutationFn: () =>
      baggageApi.filePirClaim({
        pnr: pnr.trim().toUpperCase(),
        passengerId,
        flightId,
        tagNumber: tagNumber.trim() || undefined,
        bagDescription,
        deliveryAddress,
        contactPhone,
      }),
    onSuccess: (data) => {
      setClaimMessage(`PIR Claim filed successfully! Reference: ${data.pirReference}`);
      setCurrentClaim(data);
      setShowFileModal(false);
    },
    onError: (err: any) => {
      setClaimMessage(err.response?.data?.message || 'Failed to file PIR claim.');
    },
  });

  // 3. Update Status Mutation
  const updateMutation = useMutation({
    mutationFn: () => {
      if (!currentClaim) throw new Error('No claim selected');
      return baggageApi.updatePirClaim(currentClaim.pirReference, {
        status: newStatus,
        compensationAmount,
      });
    },
    onSuccess: (data) => {
      setCurrentClaim(data);
    },
  });

  const handleSearchSubmit = (e: React.FormEvent) => {
    e.preventDefault();
    if (!pirSearch.trim()) return;
    searchMutation.mutate();
  };

  const handleFileSubmit = (e: React.FormEvent) => {
    e.preventDefault();
    fileMutation.mutate();
  };

  const handleUpdateSubmit = (e: React.FormEvent) => {
    e.preventDefault();
    updateMutation.mutate();
  };

  return (
    <div className="max-w-6xl mx-auto px-4 sm:px-6 lg:px-8 py-8 space-y-8">
      {/* Header */}
      <div className="flex flex-col sm:flex-row justify-between items-start sm:items-center gap-4 border-b border-slate-200 pb-4">
        <div>
          <h1 className="text-2xl font-black text-slate-900 flex items-center space-x-2">
            <FileQuestion className="w-6 h-6 text-sky-600" />
            <span>Lost Luggage & Property Irregularity Reports (PIR)</span>
          </h1>
          <p className="text-xs text-slate-500 mt-1">
            Airport baggage service desk console for managing passenger mishandled luggage claims and settlements
          </p>
        </div>

        <button
          onClick={() => setShowFileModal(true)}
          className="px-4 py-2 bg-sky-600 hover:bg-sky-500 text-white rounded-xl text-xs font-bold transition flex items-center space-x-1.5 shadow-sm"
        >
          <PlusCircle className="w-4 h-4" />
          <span>File New PIR Claim</span>
        </button>
      </div>

      {claimMessage && (
        <div className="p-4 bg-emerald-50 border border-emerald-200 rounded-2xl flex items-center space-x-2 text-emerald-800 text-xs font-semibold">
          <CheckCircle className="w-4 h-4 text-emerald-600 flex-shrink-0" />
          <span>{claimMessage}</span>
        </div>
      )}

      {/* Search PIR Claim */}
      <div className="bg-white rounded-3xl p-6 border border-slate-200 shadow-sm space-y-4">
        <form onSubmit={handleSearchSubmit} className="flex gap-3">
          <div className="flex-1">
            <label className="block text-[11px] font-bold uppercase tracking-wider text-slate-500 mb-1">
              Lookup PIR Reference Code
            </label>
            <input
              type="text"
              required
              value={pirSearch}
              onChange={(e) => setPirSearch(e.target.value.toUpperCase())}
              placeholder="e.g. LHR-SF-10029"
              className="w-full px-3 py-2 bg-slate-50 border border-slate-200 rounded-xl text-xs font-mono font-bold uppercase outline-none focus:border-sky-500"
            />
          </div>

          <div className="flex items-end">
            <button
              type="submit"
              disabled={searchMutation.isPending}
              className="px-6 py-2 bg-slate-900 hover:bg-slate-800 text-white rounded-xl text-xs font-bold transition flex items-center space-x-2"
            >
              <Search className="w-3.5 h-3.5" />
              <span>{searchMutation.isPending ? 'Searching...' : 'Find Report'}</span>
            </button>
          </div>
        </form>

        {searchError && (
          <div className="p-3 bg-rose-50 border border-rose-200 rounded-xl text-rose-700 text-xs font-semibold flex items-center space-x-2">
            <AlertCircle className="w-4 h-4 flex-shrink-0" />
            <span>{searchError}</span>
          </div>
        )}
      </div>

      {/* Current Claim Details & Status Management */}
      {currentClaim && (
        <div className="grid grid-cols-1 lg:grid-cols-3 gap-8">
          {/* Claim Summary Card (2 cols) */}
          <div className="lg:col-span-2 bg-white rounded-3xl p-6 border border-slate-200 shadow-sm space-y-6">
            <div className="flex justify-between items-start border-b border-slate-100 pb-4">
              <div>
                <span className="text-[10px] font-bold uppercase tracking-wider text-slate-400 block mb-1">
                  PIR Official Identifier
                </span>
                <h2 className="font-mono text-xl font-black text-slate-900">{currentClaim.pirReference}</h2>
                <span className="text-xs text-slate-500">
                  Filed on {new Date(currentClaim.filedAt).toLocaleDateString()}
                </span>
              </div>

              <span className="px-3 py-1 rounded-full bg-sky-50 text-sky-700 font-mono text-xs font-bold">
                {currentClaim.claimStatus}
              </span>
            </div>

            <div className="grid grid-cols-2 gap-4 text-xs">
              <div>
                <span className="text-[10px] uppercase font-bold text-slate-400 block mb-0.5">Passenger</span>
                <span className="font-bold text-slate-900">{currentClaim.passengerName}</span>
              </div>
              <div>
                <span className="text-[10px] uppercase font-bold text-slate-400 block mb-0.5">Flight & PNR</span>
                <span className="font-mono font-bold text-sky-600">
                  {currentClaim.flightNumber} &bull; {currentClaim.pnr}
                </span>
              </div>
              <div>
                <span className="text-[10px] uppercase font-bold text-slate-400 block mb-0.5">Baggage Tag</span>
                <span className="font-mono font-bold text-slate-900">{currentClaim.tagNumber}</span>
              </div>
              <div>
                <span className="text-[10px] uppercase font-bold text-slate-400 block mb-0.5">Phone Contact</span>
                <span className="font-semibold text-slate-700 flex items-center space-x-1">
                  <Phone className="w-3 h-3 text-slate-400" />
                  <span>{currentClaim.contactPhone || 'N/A'}</span>
                </span>
              </div>
            </div>

            <div className="space-y-2 pt-2 border-t border-slate-100 text-xs">
              <span className="text-[10px] uppercase font-bold text-slate-400 block">Luggage Description</span>
              <p className="p-3 bg-slate-50 rounded-xl text-slate-700 font-medium leading-relaxed">
                {currentClaim.bagDescription}
              </p>
            </div>

            <div className="space-y-2 text-xs">
              <span className="text-[10px] uppercase font-bold text-slate-400 block">Delivery Address</span>
              <p className="p-3 bg-slate-50 rounded-xl text-slate-700 font-medium flex items-center space-x-2">
                <MapPin className="w-4 h-4 text-slate-400 flex-shrink-0" />
                <span>{currentClaim.deliveryAddress || 'Airport Baggage Service Office Hold'}</span>
              </p>
            </div>
          </div>

          {/* Status Update Console (1 col) */}
          <div className="bg-slate-900 text-white rounded-3xl p-6 shadow-xl space-y-6">
            <h3 className="text-sm font-bold border-b border-slate-800 pb-3">Service Desk Settlement</h3>

            <form onSubmit={handleUpdateSubmit} className="space-y-4">
              <div>
                <label className="block text-[10px] font-bold uppercase tracking-wider text-slate-400 mb-1">
                  Update Claim Status
                </label>
                <select
                  value={newStatus}
                  onChange={(e) => setNewStatus(e.target.value as PirClaimStatus)}
                  className="w-full px-3 py-2 bg-slate-950 border border-slate-700 rounded-xl text-xs font-bold text-white outline-none focus:border-sky-500"
                >
                  <option value="FILED">FILED - Under Initial Investigation</option>
                  <option value="LOCATED">LOCATED - Identified at Airport Node</option>
                  <option value="DISPATCHED">DISPATCHED - Sent with Courier</option>
                  <option value="RESOLVED">RESOLVED - Delivered to Traveler</option>
                  <option value="COMPENSATED">COMPENSATED - Montreal Convention Settlement</option>
                </select>
              </div>

              <div>
                <label className="block text-[10px] font-bold uppercase tracking-wider text-slate-400 mb-1">
                  Compensation Settlement (USD)
                </label>
                <div className="relative">
                  <DollarSign className="w-3.5 h-3.5 text-slate-400 absolute left-3 top-3" />
                  <input
                    type="number"
                    min={0}
                    step="0.01"
                    value={compensationAmount}
                    onChange={(e) => setCompensationAmount(Number(e.target.value))}
                    className="w-full pl-8 pr-3 py-2 bg-slate-950 border border-slate-700 rounded-xl text-xs font-mono font-bold text-white outline-none focus:border-sky-500"
                  />
                </div>
              </div>

              <button
                type="submit"
                disabled={updateMutation.isPending}
                className="w-full py-2.5 bg-sky-500 hover:bg-sky-400 disabled:bg-slate-600 text-white rounded-xl text-xs font-bold shadow transition uppercase tracking-wider"
              >
                {updateMutation.isPending ? 'Updating Claim...' : 'Update PIR Status'}
              </button>
            </form>
          </div>
        </div>
      )}

      {/* Modal: File New Claim */}
      {showFileModal && (
        <div className="fixed inset-0 bg-slate-900/60 backdrop-blur-sm z-50 flex items-center justify-center p-4">
          <div className="bg-white rounded-3xl p-6 sm:p-8 max-w-lg w-full space-y-6 shadow-2xl">
            <div className="flex justify-between items-center border-b border-slate-100 pb-3">
              <h3 className="font-bold text-slate-900 text-sm">File Property Irregularity Report (PIR)</h3>
              <button onClick={() => setShowFileModal(false)} className="text-slate-400 hover:text-slate-600 font-bold">
                &times;
              </button>
            </div>

            <form onSubmit={handleFileSubmit} className="space-y-4">
              <div className="grid grid-cols-2 gap-4">
                <div>
                  <label className="block text-[10px] font-bold uppercase tracking-wider text-slate-500 mb-1">PNR</label>
                  <input
                    type="text"
                    required
                    value={pnr}
                    onChange={(e) => setPnr(e.target.value.toUpperCase())}
                    placeholder="KL82M9"
                    className="w-full px-3 py-2 bg-slate-50 border border-slate-200 rounded-xl text-xs font-mono font-bold outline-none focus:border-sky-500"
                  />
                </div>

                <div>
                  <label className="block text-[10px] font-bold uppercase tracking-wider text-slate-500 mb-1">
                    Baggage Tag (Optional)
                  </label>
                  <input
                    type="text"
                    value={tagNumber}
                    onChange={(e) => setTagNumber(e.target.value)}
                    placeholder="0001019283"
                    className="w-full px-3 py-2 bg-slate-50 border border-slate-200 rounded-xl text-xs font-mono font-bold outline-none focus:border-sky-500"
                  />
                </div>
              </div>

              <div className="grid grid-cols-2 gap-4">
                <div>
                  <label className="block text-[10px] font-bold uppercase tracking-wider text-slate-500 mb-1">
                    Passenger ID
                  </label>
                  <input
                    type="number"
                    min={1}
                    required
                    value={passengerId}
                    onChange={(e) => setPassengerId(Number(e.target.value))}
                    className="w-full px-3 py-2 bg-slate-50 border border-slate-200 rounded-xl text-xs font-bold outline-none focus:border-sky-500"
                  />
                </div>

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
                    className="w-full px-3 py-2 bg-slate-50 border border-slate-200 rounded-xl text-xs font-bold outline-none focus:border-sky-500"
                  />
                </div>
              </div>

              <div>
                <label className="block text-[10px] font-bold uppercase tracking-wider text-slate-500 mb-1">
                  Luggage Brand, Color & Distinctive Marks
                </label>
                <textarea
                  required
                  rows={2}
                  value={bagDescription}
                  onChange={(e) => setBagDescription(e.target.value)}
                  placeholder="e.g. Navy Blue Samsonite 28-inch hardside with yellow ribbon tag"
                  className="w-full px-3 py-2 bg-slate-50 border border-slate-200 rounded-xl text-xs font-medium outline-none focus:border-sky-500"
                />
              </div>

              <div>
                <label className="block text-[10px] font-bold uppercase tracking-wider text-slate-500 mb-1">
                  Delivery Address
                </label>
                <input
                  type="text"
                  value={deliveryAddress}
                  onChange={(e) => setDeliveryAddress(e.target.value)}
                  placeholder="Hotel or residential address for return"
                  className="w-full px-3 py-2 bg-slate-50 border border-slate-200 rounded-xl text-xs font-medium outline-none focus:border-sky-500"
                />
              </div>

              <div>
                <label className="block text-[10px] font-bold uppercase tracking-wider text-slate-500 mb-1">
                  Contact Phone Number
                </label>
                <input
                  type="text"
                  value={contactPhone}
                  onChange={(e) => setContactPhone(e.target.value)}
                  placeholder="+1 (555) 019-2834"
                  className="w-full px-3 py-2 bg-slate-50 border border-slate-200 rounded-xl text-xs font-medium outline-none focus:border-sky-500"
                />
              </div>

              <div className="flex justify-end space-x-2 pt-2">
                <button
                  type="button"
                  onClick={() => setShowFileModal(false)}
                  className="px-4 py-2 text-xs font-bold text-slate-500 hover:text-slate-800"
                >
                  Cancel
                </button>
                <button
                  type="submit"
                  disabled={fileMutation.isPending}
                  className="px-6 py-2 bg-sky-600 hover:bg-sky-500 text-white rounded-xl text-xs font-bold shadow transition"
                >
                  {fileMutation.isPending ? 'Filing Report...' : 'File PIR Claim'}
                </button>
              </div>
            </form>
          </div>
        </div>
      )}
    </div>
  );
};
