import React, { useState } from 'react';
import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query';
import { Link } from 'react-router-dom';
import { loyaltyApi } from '../../api/loyaltyApi';
import { LoyaltyAccount, AwardRedemption, RewardType } from '../../types';
import { LoadingSpinner } from '../../components/common/LoadingSpinner';
import {
  Gift,
  ArrowLeft,
  CheckCircle,
  AlertCircle,
  Sparkles,
  Plane,
  ShieldCheck,
  Luggage,
  Ticket
} from 'lucide-react';

export const AwardRedemptionPage: React.FC = () => {
  const queryClient = useQueryClient();
  const [successMessage, setSuccessMessage] = useState<string | null>(null);
  const [errorMessage, setErrorMessage] = useState<string | null>(null);

  const { data: account, isLoading: accountLoading } = useQuery<LoyaltyAccount>({
    queryKey: ['myLoyaltyAccount'],
    queryFn: () => loyaltyApi.getMyAccount(),
  });

  const { data: redemptions, isLoading: redemptionsLoading } = useQuery<AwardRedemption[]>({
    queryKey: ['loyaltyRedemptions'],
    queryFn: () => loyaltyApi.getRedemptions(),
  });

  const redeemMutation = useMutation({
    mutationFn: (rewardType: RewardType) => loyaltyApi.redeemAward({ rewardType }),
    onSuccess: (data) => {
      setSuccessMessage(`Successfully redeemed ${data.rewardDisplayName}! Your voucher code is ${data.redemptionCode}`);
      setErrorMessage(null);
      queryClient.invalidateQueries({ queryKey: ['myLoyaltyAccount'] });
      queryClient.invalidateQueries({ queryKey: ['loyaltyRedemptions'] });
    },
    onError: (err: any) => {
      setErrorMessage(err.response?.data?.message || 'Redemption failed. Check your points balance.');
    },
  });

  if (accountLoading || redemptionsLoading) {
    return <LoadingSpinner text="Loading SkyHigh Rewards award redemption catalog..." />;
  }

  const catalog: Array<{
    type: RewardType;
    title: string;
    description: string;
    points: number;
    icon: React.ReactNode;
  }> = [
    {
      type: 'AWARD_FLIGHT_DISCOUNT',
      title: 'Award Flight Discount ($100 Off)',
      description: 'Apply $100 fare credit toward any scheduled domestic or international flight itinerary.',
      points: 10000,
      icon: <Ticket className="w-5 h-5 text-sky-600" />,
    },
    {
      type: 'CABIN_UPGRADE_BUSINESS',
      title: 'Business Class Lie-Flat Upgrade',
      description: 'Upgrade your confirmed Economy sector to Business Class lie-flat suites with gourmet dining.',
      points: 25000,
      icon: <Plane className="w-5 h-5 text-purple-600" />,
    },
    {
      type: 'CABIN_UPGRADE_FIRST',
      title: 'First Class Private Suite Upgrade',
      description: 'Experience the ultimate luxury with private enclosed suites and personal butler service.',
      points: 45000,
      icon: <Sparkles className="w-5 h-5 text-amber-500" />,
    },
    {
      type: 'LOUNGE_ACCESS_PASS',
      title: 'Luxury Airport Lounge Pass',
      description: 'Access any SkyHigh VIP departures lounge with complimentary dining, showers, and bar.',
      points: 5000,
      icon: <ShieldCheck className="w-5 h-5 text-emerald-600" />,
    },
    {
      type: 'EXCESS_BAGGAGE_20KG',
      title: 'Additional 20kg Baggage Voucher',
      description: 'Waive excess luggage fees for an additional 20kg checked baggage allowance.',
      points: 8000,
      icon: <Luggage className="w-5 h-5 text-teal-600" />,
    },
  ];

  return (
    <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-8 space-y-8">
      {/* Header */}
      <div className="flex flex-col sm:flex-row justify-between items-start sm:items-center gap-4 border-b border-slate-200 pb-4">
        <div>
          <Link
            to="/loyalty"
            className="text-xs font-bold text-sky-600 hover:text-sky-700 flex items-center space-x-1 mb-1"
          >
            <ArrowLeft className="w-3.5 h-3.5" />
            <span>Back to Loyalty Profile</span>
          </Link>
          <h1 className="text-2xl font-black text-slate-900 flex items-center space-x-2">
            <Gift className="w-6 h-6 text-amber-500" />
            <span>Redeem Rewards & Upgrades</span>
          </h1>
          <p className="text-xs text-slate-500 mt-1">
            Exchange your SkyHigh points for flight discounts, cabin upgrades, lounge access, and excess baggage
          </p>
        </div>

        {account && (
          <div className="p-3 bg-amber-50 border border-amber-200 rounded-2xl flex items-center space-x-3">
            <div>
              <span className="text-[10px] font-bold uppercase tracking-wider text-amber-800 block">
                Available Balance
              </span>
              <span className="font-mono text-lg font-black text-amber-950">
                {account.pointsBalance.toLocaleString()} pts
              </span>
            </div>
          </div>
        )}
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

      {/* Catalog Grid */}
      <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-6">
        {catalog.map((item) => {
          const canAfford = (account?.pointsBalance ?? 0) >= item.points;

          return (
            <div
              key={item.type}
              className="p-6 rounded-3xl bg-white border border-slate-200 shadow-sm flex flex-col justify-between hover:border-amber-300 transition space-y-4"
            >
              <div className="space-y-3">
                <div className="flex justify-between items-start">
                  <div className="p-3 bg-slate-50 rounded-2xl border border-slate-100">{item.icon}</div>
                  <span className="font-mono text-sm font-black text-amber-600 bg-amber-50 px-2.5 py-1 rounded-xl">
                    {item.points.toLocaleString()} pts
                  </span>
                </div>

                <div>
                  <h3 className="font-bold text-sm text-slate-900">{item.title}</h3>
                  <p className="text-xs text-slate-500 mt-1 leading-relaxed">{item.description}</p>
                </div>
              </div>

              <div className="pt-3 border-t border-slate-100">
                <button
                  onClick={() => redeemMutation.mutate(item.type)}
                  disabled={!canAfford || redeemMutation.isPending}
                  className={`w-full py-2.5 rounded-xl text-xs font-black transition flex items-center justify-center space-x-1.5 shadow-xs ${
                    canAfford
                      ? 'bg-slate-900 hover:bg-slate-800 text-white'
                      : 'bg-slate-100 text-slate-400 cursor-not-allowed'
                  }`}
                >
                  <Gift className="w-3.5 h-3.5" />
                  <span>{canAfford ? 'Redeem Voucher' : 'Insufficient Points'}</span>
                </button>
              </div>
            </div>
          );
        })}
      </div>

      {/* Issued Vouchers History */}
      <div className="bg-white rounded-3xl p-6 sm:p-8 border border-slate-200 shadow-sm space-y-4">
        <h3 className="text-sm font-bold text-slate-900 flex items-center space-x-2">
          <Ticket className="w-4 h-4 text-sky-600" />
          <span>My Issued Award Vouchers</span>
        </h3>

        <div className="overflow-x-auto">
          <table className="w-full text-left text-xs">
            <thead>
              <tr className="border-b border-slate-200 text-slate-400 uppercase font-bold text-[10px]">
                <th className="py-2.5">Voucher Code</th>
                <th className="py-2.5">Reward Type</th>
                <th className="py-2.5">Points Spent</th>
                <th className="py-2.5">Status</th>
                <th className="py-2.5">Valid Until</th>
              </tr>
            </thead>
            <tbody className="divide-y divide-slate-100">
              {redemptions && redemptions.length > 0 ? (
                redemptions.map((r) => (
                  <tr key={r.id} className="hover:bg-slate-50">
                    <td className="py-3 font-mono font-black text-slate-900">{r.redemptionCode}</td>
                    <td className="py-3 font-semibold text-slate-700">{r.rewardDisplayName}</td>
                    <td className="py-3 font-mono text-slate-600">-{r.pointsSpent.toLocaleString()} pts</td>
                    <td className="py-3">
                      <span
                        className={`px-2 py-0.5 rounded-md font-mono text-[10px] font-bold ${
                          r.status === 'ISSUED'
                            ? 'bg-emerald-100 text-emerald-800'
                            : r.status === 'REDEEMED'
                            ? 'bg-slate-100 text-slate-600'
                            : 'bg-rose-100 text-rose-800'
                        }`}
                      >
                        {r.status}
                      </span>
                    </td>
                    <td className="py-3 font-mono text-slate-500">
                      {new Date(r.expiryDate).toLocaleDateString()}
                    </td>
                  </tr>
                ))
              ) : (
                <tr>
                  <td colSpan={5} className="text-center py-6 text-slate-400 text-xs">
                    No reward vouchers redeemed yet. Select a reward above to redeem points.
                  </td>
                </tr>
              )}
            </tbody>
          </table>
        </div>
      </div>
    </div>
  );
};
