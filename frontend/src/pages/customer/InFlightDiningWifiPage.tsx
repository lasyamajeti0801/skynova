import React, { useState } from 'react';
import { useQuery, useMutation } from '@tanstack/react-query';
import { ancillaryApi } from '../../api/ancillaryApi';
import { InflightMealOption, WifiAccessPass, CarbonOffsetContribution } from '../../types';
import { LoadingSpinner } from '../../components/common/LoadingSpinner';
import {
  Utensils,
  Wifi,
  Leaf,
  CheckCircle,
  ShieldCheck,
  AlertCircle,
  Flame,
  Globe
} from 'lucide-react';

export const InFlightDiningWifiPage: React.FC = () => {
  const [activeTab, setActiveTab] = useState<'MEALS' | 'WIFI' | 'CARBON'>('MEALS');

  // Wi-Fi pass form state
  const [wifiBookingId, setWifiBookingId] = useState<number>(1);
  const [wifiFlightId, setWifiFlightId] = useState<number>(1);
  const [wifiPlan, setWifiPlan] = useState<string>('Full Flight Ka-Band Broadband');
  const [issuedPass, setIssuedPass] = useState<WifiAccessPass | null>(null);

  // Carbon offset form state
  const [co2BookingId, setCo2BookingId] = useState<number>(1);
  const [co2FlightId, setCo2FlightId] = useState<number>(1);
  const [co2Kg, setCo2Kg] = useState<number>(500);
  const [issuedCarbonCert, setIssuedCarbonCert] = useState<CarbonOffsetContribution | null>(null);

  const [errorMessage, setErrorMessage] = useState<string | null>(null);

  const { data: meals, isLoading: mealsLoading } = useQuery<InflightMealOption[]>({
    queryKey: ['inflightMeals'],
    queryFn: () => ancillaryApi.getMeals(),
  });

  const wifiMutation = useMutation({
    mutationFn: () => ancillaryApi.issueWifiPass(wifiBookingId, wifiFlightId, wifiPlan),
    onSuccess: (data) => {
      setIssuedPass(data);
      setErrorMessage(null);
    },
    onError: (err: any) => {
      setErrorMessage(err.response?.data?.message || 'Failed to issue Wi-Fi pass.');
    },
  });

  const carbonMutation = useMutation({
    mutationFn: () => ancillaryApi.contributeCarbonOffset(co2BookingId, co2FlightId, co2Kg),
    onSuccess: (data) => {
      setIssuedCarbonCert(data);
      setErrorMessage(null);
    },
    onError: (err: any) => {
      setErrorMessage(err.response?.data?.message || 'Failed to generate carbon certificate.');
    },
  });

  if (mealsLoading) {
    return <LoadingSpinner text="Retrieving culinary menu, satellite networks & SAF carbon metrics..." />;
  }

  return (
    <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-8 space-y-8">
      {/* Header */}
      <div className="flex flex-col sm:flex-row justify-between items-start sm:items-center gap-4 border-b border-slate-200 pb-4">
        <div>
          <h1 className="text-2xl font-black text-slate-900 flex items-center space-x-2">
            <Utensils className="w-6 h-6 text-amber-500" />
            <span>In-Flight Dining, Satellite Wi-Fi & Sustainability</span>
          </h1>
          <p className="text-xs text-slate-500 mt-1">
            Gourmet dietary menus, high-speed broadband satellite connectivity vouchers, and audited carbon offset certificates
          </p>
        </div>

        {/* Navigation Tabs */}
        <div className="flex bg-slate-100 p-1 rounded-2xl">
          <button
            onClick={() => setActiveTab('MEALS')}
            className={`px-4 py-2 rounded-xl text-xs font-bold transition flex items-center space-x-1.5 ${
              activeTab === 'MEALS' ? 'bg-white text-slate-900 shadow-sm' : 'text-slate-600 hover:text-slate-900'
            }`}
          >
            <Utensils className="w-3.5 h-3.5 text-amber-600" />
            <span>Dining Menu</span>
          </button>
          <button
            onClick={() => setActiveTab('WIFI')}
            className={`px-4 py-2 rounded-xl text-xs font-bold transition flex items-center space-x-1.5 ${
              activeTab === 'WIFI' ? 'bg-white text-slate-900 shadow-sm' : 'text-slate-600 hover:text-slate-900'
            }`}
          >
            <Wifi className="w-3.5 h-3.5 text-sky-600" />
            <span>Satellite Wi-Fi</span>
          </button>
          <button
            onClick={() => setActiveTab('CARBON')}
            className={`px-4 py-2 rounded-xl text-xs font-bold transition flex items-center space-x-1.5 ${
              activeTab === 'CARBON' ? 'bg-white text-slate-900 shadow-sm' : 'text-slate-600 hover:text-slate-900'
            }`}
          >
            <Leaf className="w-3.5 h-3.5 text-emerald-600" />
            <span>SAF Carbon Offset</span>
          </button>
        </div>
      </div>

      {errorMessage && (
        <div className="p-4 bg-rose-50 border border-rose-200 rounded-2xl flex items-center space-x-3 text-rose-900 text-xs font-semibold">
          <AlertCircle className="w-5 h-5 text-rose-600 flex-shrink-0" />
          <span>{errorMessage}</span>
        </div>
      )}

      {/* Tab 1: Dining Menu */}
      {activeTab === 'MEALS' && (
        <div className="space-y-6">
          <div className="flex justify-between items-center">
            <h2 className="text-sm font-bold text-slate-900 flex items-center space-x-2">
              <Utensils className="w-4 h-4 text-amber-500" />
              <span>Chef-Curated In-Flight Special Diets</span>
            </h2>
            <span className="text-xs text-slate-500">Certified by International Aviation Catering Standards</span>
          </div>

          <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-6">
            {meals && meals.length > 0 ? (
              meals.map((meal) => (
                <div
                  key={meal.id}
                  className="p-6 rounded-3xl bg-white border border-slate-200 shadow-sm flex flex-col justify-between hover:border-amber-300 transition space-y-4"
                >
                  <div className="space-y-3">
                    <div className="flex justify-between items-start">
                      <span className="font-mono text-xs font-black text-amber-700 bg-amber-50 px-2.5 py-1 rounded-xl">
                        IATA: {meal.mealCode}
                      </span>
                      <div className="flex items-center space-x-1 text-slate-400 text-xs">
                        <Flame className="w-3.5 h-3.5 text-rose-500" />
                        <span className="font-mono">{meal.calories ?? 550} kcal</span>
                      </div>
                    </div>

                    <div>
                      <h3 className="font-bold text-sm text-slate-900">{meal.name}</h3>
                      <p className="text-xs text-slate-500 mt-1">
                        Dietary Profile: <span className="font-semibold text-slate-700">{meal.dietaryType}</span>
                      </p>
                      {meal.allergens && (
                        <p className="text-[11px] text-slate-400 mt-0.5">
                          Allergens: {meal.allergens}
                        </p>
                      )}
                    </div>
                  </div>

                  <div className="pt-3 border-t border-slate-100 flex flex-wrap gap-1.5">
                    {meal.isHalalCertified && (
                      <span className="px-2 py-0.5 rounded-lg bg-emerald-50 text-emerald-800 text-[10px] font-bold border border-emerald-200 flex items-center space-x-1">
                        <ShieldCheck className="w-3 h-3 text-emerald-600" />
                        <span>Halal Certified</span>
                      </span>
                    )}
                    {meal.isKosherCertified && (
                      <span className="px-2 py-0.5 rounded-lg bg-sky-50 text-sky-800 text-[10px] font-bold border border-sky-200 flex items-center space-x-1">
                        <ShieldCheck className="w-3 h-3 text-sky-600" />
                        <span>Glatt Kosher</span>
                      </span>
                    )}
                    <span className="px-2 py-0.5 rounded-lg bg-slate-100 text-slate-700 text-[10px] font-bold">
                      Pre-order 24h prior
                    </span>
                  </div>
                </div>
              ))
            ) : (
              <div className="col-span-3 text-center py-12 text-slate-400 text-xs">
                No meal options found.
              </div>
            )}
          </div>
        </div>
      )}

      {/* Tab 2: Satellite Wi-Fi */}
      {activeTab === 'WIFI' && (
        <div className="grid grid-cols-1 lg:grid-cols-2 gap-8">
          {/* Issue Voucher Card */}
          <div className="bg-white rounded-3xl p-6 sm:p-8 border border-slate-200 shadow-sm space-y-6">
            <div>
              <h2 className="text-base font-bold text-slate-900 flex items-center space-x-2">
                <Wifi className="w-5 h-5 text-sky-600" />
                <span>Issue High-Speed In-Flight Satellite Wi-Fi Pass</span>
              </h2>
              <p className="text-xs text-slate-500 mt-1">
                Generate satellite access codes for multi-device streaming at 35,000 feet
              </p>
            </div>

            <form
              onSubmit={(e) => {
                e.preventDefault();
                wifiMutation.mutate();
              }}
              className="space-y-4"
            >
              <div>
                <label className="block text-[10px] font-bold uppercase tracking-wider text-slate-500 mb-1">
                  Booking ID
                </label>
                <input
                  type="number"
                  min={1}
                  required
                  value={wifiBookingId}
                  onChange={(e) => setWifiBookingId(Number(e.target.value))}
                  className="w-full px-3 py-2 bg-slate-50 border border-slate-200 rounded-xl text-xs font-mono font-bold outline-none focus:border-sky-500"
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
                  value={wifiFlightId}
                  onChange={(e) => setWifiFlightId(Number(e.target.value))}
                  className="w-full px-3 py-2 bg-slate-50 border border-slate-200 rounded-xl text-xs font-mono font-bold outline-none focus:border-sky-500"
                />
              </div>

              <div>
                <label className="block text-[10px] font-bold uppercase tracking-wider text-slate-500 mb-1">
                  Bandwidth Plan
                </label>
                <select
                  value={wifiPlan}
                  onChange={(e) => setWifiPlan(e.target.value)}
                  className="w-full px-3 py-2 bg-slate-50 border border-slate-200 rounded-xl text-xs font-bold outline-none focus:border-sky-500"
                >
                  <option value="Full Flight Ka-Band Broadband">Full Flight Ka-Band Broadband (25 Mbps)</option>
                  <option value="1-Hour Messaging & Social Pass">1-Hour Messaging & Social Pass (5 Mbps)</option>
                  <option value="Business Voyage Unlimited Streaming">Business Voyage Unlimited Streaming (50 Mbps)</option>
                </select>
              </div>

              <button
                type="submit"
                disabled={wifiMutation.isPending}
                className="w-full py-3 bg-sky-600 hover:bg-sky-500 text-white rounded-xl text-xs font-black transition flex items-center justify-center space-x-1.5 shadow"
              >
                <Wifi className="w-4 h-4" />
                <span>{wifiMutation.isPending ? 'Generating Code...' : 'Issue Wi-Fi Voucher'}</span>
              </button>
            </form>
          </div>

          {/* Voucher Preview Card */}
          <div className="bg-gradient-to-br from-slate-900 via-sky-950 to-slate-900 rounded-3xl p-6 sm:p-8 text-white border border-sky-500/20 shadow-xl flex flex-col justify-between">
            <div>
              <div className="flex justify-between items-start">
                <div>
                  <span className="text-[10px] font-bold uppercase tracking-widest text-sky-400 block">
                    SkyHigh In-Flight Connectivity
                  </span>
                  <h3 className="text-xl font-black mt-1">Satellite Wi-Fi Voucher</h3>
                </div>
                <Globe className="w-8 h-8 text-sky-400 animate-spin-slow" />
              </div>

              <div className="mt-8 space-y-4">
                <div className="p-4 bg-white/10 rounded-2xl border border-white/10">
                  <span className="text-[9px] uppercase tracking-wider text-sky-300 block">Access Voucher Code</span>
                  <span className="font-mono text-2xl font-black tracking-widest text-white">
                    {issuedPass ? issuedPass.accessVoucherCode : 'WIFI-SAMPLE1'}
                  </span>
                </div>

                <div className="grid grid-cols-2 gap-4 text-xs">
                  <div>
                    <span className="text-[10px] text-slate-400 uppercase block">Plan</span>
                    <span className="font-semibold text-slate-200">
                      {issuedPass ? issuedPass.planName : wifiPlan}
                    </span>
                  </div>
                  <div>
                    <span className="text-[10px] text-slate-400 uppercase block">Max Speed</span>
                    <span className="font-mono font-bold text-emerald-400">
                      {issuedPass ? issuedPass.bandwidthMbps : 25} Mbps
                    </span>
                  </div>
                </div>
              </div>
            </div>

            <div className="pt-6 border-t border-white/10 text-[11px] text-slate-400">
              Connect to SSID <span className="text-white font-mono font-bold">SkyHigh_InFlight_WiFi</span> in your device settings and enter code.
            </div>
          </div>
        </div>
      )}

      {/* Tab 3: Carbon Offset */}
      {activeTab === 'CARBON' && (
        <div className="grid grid-cols-1 lg:grid-cols-2 gap-8">
          {/* Carbon Calculator */}
          <div className="bg-white rounded-3xl p-6 sm:p-8 border border-slate-200 shadow-sm space-y-6">
            <div>
              <h2 className="text-base font-bold text-slate-900 flex items-center space-x-2">
                <Leaf className="w-5 h-5 text-emerald-600" />
                <span>Sustainable Aviation Fuel (SAF) Carbon Offset</span>
              </h2>
              <p className="text-xs text-slate-500 mt-1">
                80% of your contribution directly funds Sustainable Aviation Fuel (SAF) procurement
              </p>
            </div>

            <form
              onSubmit={(e) => {
                e.preventDefault();
                carbonMutation.mutate();
              }}
              className="space-y-4"
            >
              <div>
                <label className="block text-[10px] font-bold uppercase tracking-wider text-slate-500 mb-1">
                  Booking ID
                </label>
                <input
                  type="number"
                  min={1}
                  required
                  value={co2BookingId}
                  onChange={(e) => setCo2BookingId(Number(e.target.value))}
                  className="w-full px-3 py-2 bg-slate-50 border border-slate-200 rounded-xl text-xs font-mono font-bold outline-none focus:border-sky-500"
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
                  value={co2FlightId}
                  onChange={(e) => setCo2FlightId(Number(e.target.value))}
                  className="w-full px-3 py-2 bg-slate-50 border border-slate-200 rounded-xl text-xs font-mono font-bold outline-none focus:border-sky-500"
                />
              </div>

              <div>
                <label className="block text-[10px] font-bold uppercase tracking-wider text-slate-500 mb-1">
                  CO2 Emissions to Offset (kg)
                </label>
                <input
                  type="number"
                  min={50}
                  step={50}
                  required
                  value={co2Kg}
                  onChange={(e) => setCo2Kg(Number(e.target.value))}
                  className="w-full px-3 py-2 bg-slate-50 border border-slate-200 rounded-xl text-xs font-mono font-bold outline-none focus:border-sky-500"
                />
                <span className="text-[10px] text-slate-400 mt-1 block">
                  Contribution amount: ${(co2Kg * 0.024).toFixed(2)} USD
                </span>
              </div>

              <button
                type="submit"
                disabled={carbonMutation.isPending}
                className="w-full py-3 bg-emerald-600 hover:bg-emerald-500 text-white rounded-xl text-xs font-black transition flex items-center justify-center space-x-1.5 shadow"
              >
                <Leaf className="w-4 h-4" />
                <span>{carbonMutation.isPending ? 'Calculating...' : 'Contribute Carbon Offset'}</span>
              </button>
            </form>
          </div>

          {/* Certificate Preview */}
          <div className="bg-gradient-to-br from-emerald-950 via-teal-950 to-slate-950 rounded-3xl p-6 sm:p-8 text-white border border-emerald-500/20 shadow-xl flex flex-col justify-between">
            <div>
              <div className="flex justify-between items-start">
                <div>
                  <span className="text-[10px] font-bold uppercase tracking-widest text-emerald-400 block">
                    IATA Net-Zero Aviation 2050
                  </span>
                  <h3 className="text-xl font-black mt-1">Carbon Offset Certificate</h3>
                </div>
                <Leaf className="w-8 h-8 text-emerald-400" />
              </div>

              <div className="mt-8 space-y-4">
                <div className="p-4 bg-white/10 rounded-2xl border border-white/10">
                  <span className="text-[9px] uppercase tracking-wider text-emerald-300 block">Certificate #</span>
                  <span className="font-mono text-2xl font-black tracking-widest text-white">
                    {issuedCarbonCert ? issuedCarbonCert.certificateNumber : 'SAF-CERT001'}
                  </span>
                </div>

                <div className="grid grid-cols-2 gap-4 text-xs">
                  <div>
                    <span className="text-[10px] text-slate-400 uppercase block">Neutralized CO2</span>
                    <span className="font-mono font-bold text-emerald-400 text-base">
                      {issuedCarbonCert ? issuedCarbonCert.co2KgOffset : co2Kg} kg
                    </span>
                  </div>
                  <div>
                    <span className="text-[10px] text-slate-400 uppercase block">SAF Allocation</span>
                    <span className="font-mono font-bold text-teal-300 text-base">80% SAF Fund</span>
                  </div>
                </div>
              </div>
            </div>

            <div className="pt-6 border-t border-white/10 text-[11px] text-slate-400 flex items-center space-x-2">
              <CheckCircle className="w-4 h-4 text-emerald-400 flex-shrink-0" />
              <span>Audited under Gold Standard & Verra Carbon Standards</span>
            </div>
          </div>
        </div>
      )}
    </div>
  );
};
