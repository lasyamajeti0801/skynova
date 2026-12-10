import React, { useState } from 'react';
import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query';
import { ancillaryApi } from '../../api/ancillaryApi';
import { AncillaryItem, AncillaryCategory } from '../../types';
import { LoadingSpinner } from '../../components/common/LoadingSpinner';
import {
  Sparkles,
  Wifi,
  Utensils,
  Armchair,
  Shield,
  Leaf,
  CheckCircle,
  AlertCircle,
  PlusCircle,
  Tag
} from 'lucide-react';

export const AncillaryServicesPage: React.FC = () => {
  const queryClient = useQueryClient();
  const [selectedCategory, setSelectedCategory] = useState<string>('ALL');
  const [showOrderModal, setShowOrderModal] = useState(false);
  const [selectedItem, setSelectedItem] = useState<AncillaryItem | null>(null);
  const [bookingId, setBookingId] = useState<number>(1);
  const [quantity, setQuantity] = useState<number>(1);
  const [specialInstructions, setSpecialInstructions] = useState<string>('');
  const [successMessage, setSuccessMessage] = useState<string | null>(null);
  const [errorMessage, setErrorMessage] = useState<string | null>(null);

  const { data: items, isLoading } = useQuery<AncillaryItem[]>({
    queryKey: ['ancillaryCatalog'],
    queryFn: () => ancillaryApi.getCatalog(),
  });

  const orderMutation = useMutation({
    mutationFn: () =>
      ancillaryApi.addOrder({
        bookingId,
        ancillaryItemId: selectedItem!.id,
        quantity,
        specialInstructions,
      }),
    onSuccess: (data) => {
      setSuccessMessage(`Added ${data.title} to Booking #${data.bookingId}! Total: $${Number(data.totalPrice).toFixed(2)}`);
      setErrorMessage(null);
      queryClient.invalidateQueries({ queryKey: ['ancillaryOrders', bookingId] });
      setTimeout(() => {
        setShowOrderModal(false);
        setSuccessMessage(null);
      }, 2000);
    },
    onError: (err: any) => {
      setErrorMessage(err.response?.data?.message || 'Failed to add ancillary service.');
    },
  });

  if (isLoading) {
    return <LoadingSpinner text="Loading ancillary services catalog & in-flight add-ons..." />;
  }

  const filteredItems =
    selectedCategory === 'ALL'
      ? items
      : items?.filter((i) => i.category === selectedCategory);

  const getCategoryIcon = (category: AncillaryCategory) => {
    switch (category) {
      case 'SATELLITE_WIFI':
        return <Wifi className="w-5 h-5 text-sky-600" />;
      case 'DINING_PREORDER':
        return <Utensils className="w-5 h-5 text-amber-600" />;
      case 'SEAT_ADDON':
        return <Armchair className="w-5 h-5 text-purple-600" />;
      case 'AIRPORT_VIP':
        return <Shield className="w-5 h-5 text-emerald-600" />;
      case 'CARBON_OFFSET':
        return <Leaf className="w-5 h-5 text-teal-600" />;
    }
  };

  return (
    <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-8 space-y-8">
      {/* Header */}
      <div className="flex flex-col sm:flex-row justify-between items-start sm:items-center gap-4 border-b border-slate-200 pb-4">
        <div>
          <h1 className="text-2xl font-black text-slate-900 flex items-center space-x-2">
            <Sparkles className="w-6 h-6 text-sky-600" />
            <span>In-Flight Ancillaries & Premium Experience Store</span>
          </h1>
          <p className="text-xs text-slate-500 mt-1">
            Enhance your journey with high-speed satellite Wi-Fi, chef-curated dining, VIP airport fast-track, and carbon offset contributions
          </p>
        </div>
      </div>

      {/* Category Filter Tabs */}
      <div className="flex flex-wrap gap-2">
        {['ALL', 'SATELLITE_WIFI', 'DINING_PREORDER', 'SEAT_ADDON', 'AIRPORT_VIP', 'CARBON_OFFSET'].map(
          (cat) => (
            <button
              key={cat}
              onClick={() => setSelectedCategory(cat)}
              className={`px-4 py-2 rounded-xl text-xs font-bold transition flex items-center space-x-1.5 ${
                selectedCategory === cat
                  ? 'bg-slate-900 text-white shadow-sm'
                  : 'bg-white text-slate-600 border border-slate-200 hover:bg-slate-50'
              }`}
            >
              <Tag className="w-3.5 h-3.5" />
              <span>{cat === 'ALL' ? 'All Services' : cat.replace('_', ' ')}</span>
            </button>
          )
        )}
      </div>

      {/* Product Grid */}
      <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-6">
        {filteredItems && filteredItems.length > 0 ? (
          filteredItems.map((item) => (
            <div
              key={item.id}
              className="p-6 rounded-3xl bg-white border border-slate-200 shadow-sm flex flex-col justify-between hover:border-sky-300 transition space-y-4"
            >
              <div className="space-y-3">
                <div className="flex justify-between items-start">
                  <div className="p-3 bg-slate-50 rounded-2xl border border-slate-100">
                    {getCategoryIcon(item.category)}
                  </div>
                  <span className="font-mono text-base font-black text-slate-900">
                    ${Number(item.price).toFixed(2)}
                  </span>
                </div>

                <div>
                  <span className="text-[10px] font-bold uppercase tracking-wider text-sky-600 block">
                    {item.category.replace('_', ' ')}
                  </span>
                  <h3 className="font-bold text-sm text-slate-900 mt-0.5">{item.title}</h3>
                  <p className="text-xs text-slate-500 mt-1 leading-relaxed">{item.description}</p>
                </div>
              </div>

              <div className="pt-3 border-t border-slate-100 flex justify-between items-center">
                <span className="text-[10px] font-mono font-bold text-slate-400">
                  {item.serviceCode}
                </span>

                <button
                  onClick={() => {
                    setSelectedItem(item);
                    setSuccessMessage(null);
                    setErrorMessage(null);
                    setShowOrderModal(true);
                  }}
                  className="px-4 py-2 bg-slate-900 hover:bg-slate-800 text-white rounded-xl text-xs font-black transition flex items-center space-x-1.5 shadow-xs"
                >
                  <PlusCircle className="w-3.5 h-3.5" />
                  <span>Add to Booking</span>
                </button>
              </div>
            </div>
          ))
        ) : (
          <div className="col-span-3 text-center py-12 text-slate-400 text-xs">
            No ancillary products found in this category.
          </div>
        )}
      </div>

      {/* Order Modal */}
      {showOrderModal && selectedItem && (
        <div className="fixed inset-0 bg-slate-900/60 backdrop-blur-sm z-50 flex items-center justify-center p-4">
          <div className="bg-white rounded-3xl p-6 sm:p-8 max-w-md w-full space-y-6 shadow-2xl">
            <div className="flex justify-between items-center border-b border-slate-100 pb-3">
              <div>
                <h3 className="font-bold text-slate-900 text-sm">Attach to Booking</h3>
                <p className="text-xs text-slate-500">{selectedItem.title}</p>
              </div>
              <button
                onClick={() => setShowOrderModal(false)}
                className="text-slate-400 hover:text-slate-600 font-bold"
              >
                &times;
              </button>
            </div>

            {successMessage && (
              <div className="p-3 bg-emerald-50 border border-emerald-200 rounded-xl text-emerald-800 text-xs font-semibold flex items-center space-x-2">
                <CheckCircle className="w-4 h-4 text-emerald-600 flex-shrink-0" />
                <span>{successMessage}</span>
              </div>
            )}

            {errorMessage && (
              <div className="p-3 bg-rose-50 border border-rose-200 rounded-xl text-rose-700 text-xs font-semibold flex items-center space-x-2">
                <AlertCircle className="w-4 h-4 flex-shrink-0" />
                <span>{errorMessage}</span>
              </div>
            )}

            <form
              onSubmit={(e) => {
                e.preventDefault();
                orderMutation.mutate();
              }}
              className="space-y-4"
            >
              <div>
                <label className="block text-[10px] font-bold uppercase tracking-wider text-slate-500 mb-1">
                  Booking ID (or PNR Reservation ID)
                </label>
                <input
                  type="number"
                  min={1}
                  required
                  value={bookingId}
                  onChange={(e) => setBookingId(Number(e.target.value))}
                  className="w-full px-3 py-2 bg-slate-50 border border-slate-200 rounded-xl text-xs font-mono font-bold outline-none focus:border-sky-500"
                />
              </div>

              <div>
                <label className="block text-[10px] font-bold uppercase tracking-wider text-slate-500 mb-1">
                  Quantity
                </label>
                <input
                  type="number"
                  min={1}
                  max={9}
                  required
                  value={quantity}
                  onChange={(e) => setQuantity(Number(e.target.value))}
                  className="w-full px-3 py-2 bg-slate-50 border border-slate-200 rounded-xl text-xs font-mono font-bold outline-none focus:border-sky-500"
                />
                <span className="text-[10px] text-slate-400 mt-1 block">
                  Total price: ${(Number(selectedItem.price) * quantity).toFixed(2)}
                </span>
              </div>

              <div>
                <label className="block text-[10px] font-bold uppercase tracking-wider text-slate-500 mb-1">
                  Special Dietary / Delivery Instructions
                </label>
                <input
                  type="text"
                  value={specialInstructions}
                  onChange={(e) => setSpecialInstructions(e.target.value)}
                  placeholder="e.g. Gluten-free prep, deliver at row 14"
                  className="w-full px-3 py-2 bg-slate-50 border border-slate-200 rounded-xl text-xs outline-none focus:border-sky-500"
                />
              </div>

              <div className="flex justify-end space-x-2 pt-2">
                <button
                  type="button"
                  onClick={() => setShowOrderModal(false)}
                  className="px-4 py-2 text-xs font-bold text-slate-500 hover:text-slate-800"
                >
                  Cancel
                </button>
                <button
                  type="submit"
                  disabled={orderMutation.isPending}
                  className="px-6 py-2 bg-sky-600 hover:bg-sky-500 text-white rounded-xl text-xs font-bold shadow transition"
                >
                  {orderMutation.isPending ? 'Adding...' : 'Confirm Order'}
                </button>
              </div>
            </form>
          </div>
        </div>
      )}
    </div>
  );
};
