import React, { useState } from 'react';
import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query';
import { Link } from 'react-router-dom';
import { loyaltyApi } from '../../api/loyaltyApi';
import { LoyaltyAccount, MileageTransaction } from '../../types';
import { LoadingSpinner } from '../../components/common/LoadingSpinner';
import {
  Award,
  CreditCard,
  Send,
  Gift,
  CheckCircle,
  TrendingUp,
  ShieldCheck,
  Luggage,
  Sparkles,
  AlertCircle
} from 'lucide-react';

export const LoyaltyProgramPage: React.FC = () => {
  const queryClient = useQueryClient();
  const [showTransferModal, setShowTransferModal] = useState(false);
  const [recipientNumber, setRecipientNumber] = useState('');
  const [transferAmount, setTransferAmount] = useState<number>(1000);
  const [transferSuccess, setTransferSuccess] = useState(false);
  const [errorMessage, setErrorMessage] = useState<string | null>(null);

  const { data: account, isLoading: accountLoading } = useQuery<LoyaltyAccount>({
    queryKey: ['myLoyaltyAccount'],
    queryFn: () => loyaltyApi.getMyAccount(),
  });

  const { data: transactions, isLoading: txLoading } = useQuery<MileageTransaction[]>({
    queryKey: ['loyaltyTransactions'],
    queryFn: () => loyaltyApi.getTransactions(),
  });

  const transferMutation = useMutation({
    mutationFn: () =>
      loyaltyApi.transferPoints({
        recipientAccountNumber: recipientNumber,
        points: transferAmount,
      }),
    onSuccess: () => {
      setTransferSuccess(true);
      setErrorMessage(null);
      queryClient.invalidateQueries({ queryKey: ['myLoyaltyAccount'] });
      queryClient.invalidateQueries({ queryKey: ['loyaltyTransactions'] });
      setTimeout(() => {
        setShowTransferModal(false);
        setTransferSuccess(false);
        setRecipientNumber('');
      }, 2000);
    },
    onError: (err: any) => {
      setErrorMessage(err.response?.data?.message || 'Failed to transfer points.');
    },
  });

  const handleTransferSubmit = (e: React.FormEvent) => {
    e.preventDefault();
    transferMutation.mutate();
  };

  if (accountLoading || txLoading) {
    return <LoadingSpinner text="Retrieving SkyHigh Rewards member tier & mileage ledger..." />;
  }

  const getTierColor = (tier: string) => {
    switch (tier) {
      case 'DIAMOND':
        return 'from-slate-900 via-purple-950 to-slate-900 text-purple-200 border-purple-500/30';
      case 'PLATINUM':
        return 'from-slate-800 via-slate-700 to-slate-900 text-slate-100 border-slate-400/30';
      case 'GOLD':
        return 'from-amber-700 via-amber-600 to-yellow-800 text-amber-100 border-amber-400/30';
      case 'SILVER':
        return 'from-slate-600 via-slate-500 to-slate-700 text-slate-200 border-slate-300/30';
      default:
        return 'from-amber-900 via-amber-800 to-stone-900 text-amber-200 border-amber-700/30';
    }
  };

  return (
    <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-8 space-y-8">
      {/* Header */}
      <div className="flex flex-col sm:flex-row justify-between items-start sm:items-center gap-4 border-b border-slate-200 pb-4">
        <div>
          <h1 className="text-2xl font-black text-slate-900 flex items-center space-x-2">
            <Award className="w-6 h-6 text-amber-500" />
            <span>SkyHigh Rewards Frequent Flyer Program</span>
          </h1>
          <p className="text-xs text-slate-500 mt-1">
            Track your elite tier status, mileage accruals, redemption vouchers, and exclusive lounge benefits
          </p>
        </div>

        <div className="flex items-center space-x-3">
          <button
            onClick={() => {
              setErrorMessage(null);
              setTransferSuccess(false);
              setShowTransferModal(true);
            }}
            className="px-4 py-2 bg-slate-100 hover:bg-slate-200 text-slate-700 rounded-xl text-xs font-bold transition flex items-center space-x-1.5"
          >
            <Send className="w-3.5 h-3.5" />
            <span>Transfer Points</span>
          </button>

          <Link
            to="/loyalty/redeem"
            className="px-4 py-2 bg-amber-500 hover:bg-amber-400 text-slate-950 rounded-xl text-xs font-black transition flex items-center space-x-1.5 shadow-sm"
          >
            <Gift className="w-3.5 h-3.5" />
            <span>Redeem Awards</span>
          </Link>
        </div>
      </div>

      {account && (
        <div className="grid grid-cols-1 lg:grid-cols-3 gap-8">
          {/* Digital Membership Card */}
          <div
            className={`p-6 sm:p-8 rounded-3xl bg-gradient-to-br border shadow-xl flex flex-col justify-between h-64 relative overflow-hidden ${getTierColor(
              account.tier
            )}`}
          >
            <div className="flex justify-between items-start z-10">
              <div>
                <span className="text-[10px] font-bold uppercase tracking-widest opacity-80 block">
                  SkyHigh Airways Frequent Flyer
                </span>
                <h2 className="text-xl font-black tracking-wider mt-0.5">{account.tierDisplayName}</h2>
              </div>
              <Sparkles className="w-6 h-6 text-amber-300 animate-pulse" />
            </div>

            <div className="z-10">
              <span className="text-[10px] font-mono tracking-widest uppercase opacity-70 block">
                Account Number
              </span>
              <span className="font-mono text-lg font-bold tracking-widest">{account.accountNumber}</span>
            </div>

            <div className="flex justify-between items-end z-10 pt-2 border-t border-white/10">
              <div>
                <span className="text-[9px] uppercase tracking-wider opacity-70 block">Current Balance</span>
                <span className="font-mono text-2xl font-black tracking-tight">
                  {account.pointsBalance.toLocaleString()} <span className="text-xs font-normal">pts</span>
                </span>
              </div>
              <div className="text-right">
                <span className="text-[9px] uppercase tracking-wider opacity-70 block">Multiplier</span>
                <span className="font-mono text-xs font-black">{account.tierBonusMultiplier}x Accrual</span>
              </div>
            </div>

            {/* Subtle background decoration */}
            <CreditCard className="absolute -bottom-6 -right-6 w-44 h-44 opacity-5 pointer-events-none" />
          </div>

          {/* Tier Progress & Requalification */}
          <div className="lg:col-span-2 bg-white rounded-3xl p-6 sm:p-8 border border-slate-200 shadow-sm space-y-6 flex flex-col justify-between">
            <div>
              <div className="flex justify-between items-center mb-2">
                <h3 className="font-bold text-slate-900 text-sm flex items-center space-x-2">
                  <TrendingUp className="w-4 h-4 text-sky-600" />
                  <span>Elite Tier Qualification Progress</span>
                </h3>
                <span className="text-xs text-slate-500 font-mono">
                  Expires: {account.tierExpiryDate ? new Date(account.tierExpiryDate).toLocaleDateString() : 'Active'}
                </span>
              </div>

              <div className="grid grid-cols-2 sm:grid-cols-4 gap-4 mt-4">
                <div className="p-3 bg-slate-50 rounded-2xl border border-slate-100">
                  <span className="text-[10px] font-bold text-slate-400 uppercase tracking-wider block">
                    Tier Points
                  </span>
                  <span className="font-mono text-lg font-black text-slate-900">
                    {account.tierQualifyingPoints.toLocaleString()}
                  </span>
                </div>

                <div className="p-3 bg-slate-50 rounded-2xl border border-slate-100">
                  <span className="text-[10px] font-bold text-slate-400 uppercase tracking-wider block">
                    Tier Sectors
                  </span>
                  <span className="font-mono text-lg font-black text-slate-900">
                    {account.tierQualifyingSectors}
                  </span>
                </div>

                <div className="p-3 bg-slate-50 rounded-2xl border border-slate-100">
                  <span className="text-[10px] font-bold text-slate-400 uppercase tracking-wider block">
                    Lifetime Miles
                  </span>
                  <span className="font-mono text-lg font-black text-slate-900">
                    {account.lifetimePoints.toLocaleString()}
                  </span>
                </div>

                <div className="p-3 bg-slate-50 rounded-2xl border border-slate-100">
                  <span className="text-[10px] font-bold text-slate-400 uppercase tracking-wider block">
                    Extra Luggage
                  </span>
                  <span className="font-mono text-lg font-black text-slate-900">
                    +{account.extraBaggageKg} kg
                  </span>
                </div>
              </div>
            </div>

            {/* Tier Benefits Badges */}
            <div className="pt-4 border-t border-slate-100">
              <span className="text-[10px] font-bold uppercase tracking-wider text-slate-400 block mb-2">
                Active Tier Privileges
              </span>
              <div className="flex flex-wrap gap-2">
                {account.loungeAccess && (
                  <span className="px-3 py-1 rounded-xl bg-amber-50 text-amber-900 font-bold text-xs flex items-center space-x-1 border border-amber-200">
                    <ShieldCheck className="w-3.5 h-3.5 text-amber-600" />
                    <span>Lounge Access</span>
                  </span>
                )}
                {account.priorityCheckin && (
                  <span className="px-3 py-1 rounded-xl bg-sky-50 text-sky-900 font-bold text-xs flex items-center space-x-1 border border-sky-200">
                    <CheckCircle className="w-3.5 h-3.5 text-sky-600" />
                    <span>Priority Check-In</span>
                  </span>
                )}
                {account.priorityBoarding && (
                  <span className="px-3 py-1 rounded-xl bg-purple-50 text-purple-900 font-bold text-xs flex items-center space-x-1 border border-purple-200">
                    <CheckCircle className="w-3.5 h-3.5 text-purple-600" />
                    <span>Priority Boarding</span>
                  </span>
                )}
                {account.freeSeatSelection && (
                  <span className="px-3 py-1 rounded-xl bg-emerald-50 text-emerald-900 font-bold text-xs flex items-center space-x-1 border border-emerald-200">
                    <CheckCircle className="w-3.5 h-3.5 text-emerald-600" />
                    <span>Complimentary Seat Selection</span>
                  </span>
                )}
                <span className="px-3 py-1 rounded-xl bg-slate-100 text-slate-700 font-bold text-xs flex items-center space-x-1">
                  <Luggage className="w-3.5 h-3.5 text-slate-500" />
                  <span>+{account.extraBaggageKg}kg Baggage Allowance</span>
                </span>
              </div>
            </div>
          </div>
        </div>
      )}

      {/* Transaction History */}
      <div className="bg-white rounded-3xl p-6 sm:p-8 border border-slate-200 shadow-sm space-y-4">
        <h3 className="text-sm font-bold text-slate-900 flex items-center space-x-2">
          <CreditCard className="w-4 h-4 text-sky-600" />
          <span>Mileage Accrual & Redemption Activity History</span>
        </h3>

        <div className="overflow-x-auto">
          <table className="w-full text-left text-xs">
            <thead>
              <tr className="border-b border-slate-200 text-slate-400 uppercase font-bold text-[10px]">
                <th className="py-2.5">Date</th>
                <th className="py-2.5">Activity Description</th>
                <th className="py-2.5">Type</th>
                <th className="py-2.5 text-right">Points</th>
              </tr>
            </thead>
            <tbody className="divide-y divide-slate-100">
              {transactions && transactions.length > 0 ? (
                transactions.map((tx) => (
                  <tr key={tx.id} className="hover:bg-slate-50">
                    <td className="py-3 font-mono text-[11px] text-slate-500">
                      {new Date(tx.transactionDate).toLocaleDateString()}
                    </td>
                    <td className="py-3 font-medium text-slate-900">{tx.description}</td>
                    <td className="py-3">
                      <span className="px-2 py-0.5 rounded-md bg-slate-100 font-mono text-[10px] font-bold text-slate-600">
                        {tx.transactionType}
                      </span>
                    </td>
                    <td
                      className={`py-3 font-mono font-black text-right text-xs ${
                        tx.points >= 0 ? 'text-emerald-600' : 'text-rose-600'
                      }`}
                    >
                      {tx.points >= 0 ? `+${tx.points.toLocaleString()}` : tx.points.toLocaleString()}
                    </td>
                  </tr>
                ))
              ) : (
                <tr>
                  <td colSpan={4} className="text-center py-6 text-slate-400 text-xs">
                    No transactions recorded yet. Book flights to earn SkyHigh miles.
                  </td>
                </tr>
              )}
            </tbody>
          </table>
        </div>
      </div>

      {/* Transfer Points Modal */}
      {showTransferModal && (
        <div className="fixed inset-0 bg-slate-900/60 backdrop-blur-sm z-50 flex items-center justify-center p-4">
          <div className="bg-white rounded-3xl p-6 sm:p-8 max-w-md w-full space-y-6 shadow-2xl">
            <div className="flex justify-between items-center border-b border-slate-100 pb-3">
              <h3 className="font-bold text-slate-900 text-sm">Transfer Points to Family Member</h3>
              <button
                onClick={() => setShowTransferModal(false)}
                className="text-slate-400 hover:text-slate-600 font-bold"
              >
                &times;
              </button>
            </div>

            {transferSuccess && (
              <div className="p-3 bg-emerald-50 border border-emerald-200 rounded-xl text-emerald-800 text-xs font-semibold flex items-center space-x-2">
                <CheckCircle className="w-4 h-4 text-emerald-600 flex-shrink-0" />
                <span>Points transferred successfully!</span>
              </div>
            )}

            {errorMessage && (
              <div className="p-3 bg-rose-50 border border-rose-200 rounded-xl text-rose-700 text-xs font-semibold flex items-center space-x-2">
                <AlertCircle className="w-4 h-4 flex-shrink-0" />
                <span>{errorMessage}</span>
              </div>
            )}

            <form onSubmit={handleTransferSubmit} className="space-y-4">
              <div>
                <label className="block text-[10px] font-bold uppercase tracking-wider text-slate-500 mb-1">
                  Recipient SkyHigh Account #
                </label>
                <input
                  type="text"
                  required
                  value={recipientNumber}
                  onChange={(e) => setRecipientNumber(e.target.value)}
                  placeholder="e.g. SH-88492041"
                  className="w-full px-3 py-2 bg-slate-50 border border-slate-200 rounded-xl text-xs font-mono font-bold outline-none focus:border-sky-500"
                />
              </div>

              <div>
                <label className="block text-[10px] font-bold uppercase tracking-wider text-slate-500 mb-1">
                  Points Amount (Min: 500)
                </label>
                <input
                  type="number"
                  min={500}
                  step={500}
                  required
                  value={transferAmount}
                  onChange={(e) => setTransferAmount(Number(e.target.value))}
                  className="w-full px-3 py-2 bg-slate-50 border border-slate-200 rounded-xl text-xs font-mono font-bold outline-none focus:border-sky-500"
                />
                <span className="text-[10px] text-slate-400 mt-1 block">
                  Available balance: {account?.pointsBalance.toLocaleString() ?? 0} pts
                </span>
              </div>

              <div className="flex justify-end space-x-2 pt-2">
                <button
                  type="button"
                  onClick={() => setShowTransferModal(false)}
                  className="px-4 py-2 text-xs font-bold text-slate-500 hover:text-slate-800"
                >
                  Cancel
                </button>
                <button
                  type="submit"
                  disabled={transferMutation.isPending}
                  className="px-6 py-2 bg-sky-600 hover:bg-sky-500 text-white rounded-xl text-xs font-bold shadow transition"
                >
                  {transferMutation.isPending ? 'Transferring...' : 'Send Points'}
                </button>
              </div>
            </form>
          </div>
        </div>
      )}
    </div>
  );
};
