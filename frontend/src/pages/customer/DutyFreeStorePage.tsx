import React, { useState } from 'react';
import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query';
import { retailApi } from '../../api/retailApi';
import { DutyFreeProduct, PickupType } from '../../types';
import { LoadingSpinner } from '../../components/common/LoadingSpinner';
import {
  ShoppingBag,
  Sparkles,
  Tag,
  CheckCircle,
  AlertCircle,
  Truck,
  Percent
} from 'lucide-react';

export const DutyFreeStorePage: React.FC = () => {
  const queryClient = useQueryClient();
  const [selectedCategory, setSelectedCategory] = useState<string>('ALL');
  const [showOrderModal, setShowOrderModal] = useState(false);
  const [selectedProduct, setSelectedProduct] = useState<DutyFreeProduct | null>(null);
  const [bookingId, setBookingId] = useState<number>(1);
  const [quantity, setQuantity] = useState<number>(1);
  const [pickupType, setPickupType] = useState<PickupType>('GATE_DELIVERY');
  const [successMessage, setSuccessMessage] = useState<string | null>(null);
  const [errorMessage, setErrorMessage] = useState<string | null>(null);

  const { data: products, isLoading } = useQuery<DutyFreeProduct[]>({
    queryKey: ['dutyFreeCatalog'],
    queryFn: () => retailApi.getCatalog(),
  });

  const orderMutation = useMutation({
    mutationFn: () =>
      retailApi.createOrder({
        bookingId,
        productId: selectedProduct!.id,
        quantity,
        pickupType,
      }),
    onSuccess: (data) => {
      setSuccessMessage(
        `Pre-order ${data.orderReference} confirmed for ${data.productName}! Total: $${Number(
          data.totalPrice
        ).toFixed(2)}`
      );
      setErrorMessage(null);
      queryClient.invalidateQueries({ queryKey: ['dutyFreeCatalog'] });
      setTimeout(() => {
        setShowOrderModal(false);
        setSuccessMessage(null);
      }, 2500);
    },
    onError: (err: any) => {
      setErrorMessage(err.response?.data?.message || 'Failed to place duty-free pre-order.');
    },
  });

  if (isLoading) {
    return <LoadingSpinner text="Loading luxury Duty-Free catalog & tax-free collections..." />;
  }

  const categories = [
    'ALL',
    'PERFUMES_COSMETICS',
    'LIQUOR_TOBACCO',
    'WATCHES_JEWELRY',
    'CONFECTIONERY',
    'TECH_TRAVEL',
  ];

  const filteredProducts =
    selectedCategory === 'ALL'
      ? products
      : products?.filter((p) => p.category === selectedCategory);

  return (
    <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-8 space-y-8">
      {/* Header */}
      <div className="flex flex-col sm:flex-row justify-between items-start sm:items-center gap-4 border-b border-slate-200 pb-4">
        <div>
          <h1 className="text-2xl font-black text-slate-900 flex items-center space-x-2">
            <ShoppingBag className="w-6 h-6 text-sky-600" />
            <span>Airport Duty-Free Store & Gate Delivery</span>
          </h1>
          <p className="text-xs text-slate-500 mt-1">
            Pre-order tax-free luxury fragrances, rare spirits, Swiss watches, and travel tech delivered straight to your boarding gate
          </p>
        </div>

        <div className="flex items-center space-x-2 text-xs font-bold text-slate-600 bg-slate-100 px-3 py-1.5 rounded-xl">
          <Truck className="w-4 h-4 text-sky-600" />
          <span>Complimentary Boarding Gate Handover</span>
        </div>
      </div>

      {/* Category Tabs */}
      <div className="flex flex-wrap gap-2">
        {categories.map((cat) => (
          <button
            key={cat}
            onClick={() => setSelectedCategory(cat)}
            className={`px-4 py-2 rounded-xl text-xs font-bold transition flex items-center space-x-1.5 ${
              selectedCategory === cat
                ? 'bg-slate-900 text-white shadow-sm'
                : 'bg-white text-slate-600 border border-slate-200 hover:bg-slate-50'
            }`}
          >
            <Tag className="w-3 h-3" />
            <span>{cat === 'ALL' ? 'All Luxury Goods' : cat.replace('_', ' & ')}</span>
          </button>
        ))}
      </div>

      {/* Products Grid */}
      <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-3 gap-6">
        {filteredProducts && filteredProducts.length > 0 ? (
          filteredProducts.map((p) => (
            <div
              key={p.id}
              className="bg-white rounded-3xl p-6 border border-slate-200 shadow-sm flex flex-col justify-between hover:border-sky-300 transition space-y-4"
            >
              <div className="space-y-3">
                <div className="flex justify-between items-start">
                  <span className="text-[10px] font-mono font-bold uppercase tracking-wider text-sky-600 bg-sky-50 px-2.5 py-1 rounded-lg">
                    {p.brand}
                  </span>
                  {p.savingsPercent > 0 && (
                    <span className="px-2 py-0.5 rounded-md text-[10px] font-bold font-mono bg-rose-50 text-rose-600 border border-rose-200 flex items-center space-x-1">
                      <Percent className="w-3 h-3" />
                      <span>{p.savingsPercent}% OFF</span>
                    </span>
                  )}
                </div>

                <div>
                  <h3 className="font-bold text-sm text-slate-900">{p.productName}</h3>
                  <p className="text-xs text-slate-400 mt-0.5">{p.categoryDescription}</p>
                </div>

                <div className="flex items-baseline space-x-2 pt-1">
                  <span className="text-xl font-black font-mono text-slate-900">
                    ${Number(p.dutyFreePrice).toFixed(2)}
                  </span>
                  <span className="text-xs line-through text-slate-400 font-mono">
                    ${Number(p.retailPrice).toFixed(2)}
                  </span>
                </div>
              </div>

              <div className="pt-3 border-t border-slate-100 flex justify-between items-center">
                <span className="text-[10px] font-mono text-slate-400">
                  Stock: <strong className="text-slate-700">{p.stockQuantity}</strong>
                </span>

                <button
                  onClick={() => {
                    setSelectedProduct(p);
                    setSuccessMessage(null);
                    setErrorMessage(null);
                    setShowOrderModal(true);
                  }}
                  className="px-4 py-2 bg-slate-900 hover:bg-slate-800 text-white rounded-xl text-xs font-black transition flex items-center space-x-1 shadow-xs"
                >
                  <Sparkles className="w-3.5 h-3.5 text-amber-400" />
                  <span>Pre-Order</span>
                </button>
              </div>
            </div>
          ))
        ) : (
          <div className="col-span-3 text-center py-12 text-slate-400 text-xs">
            No tax-free products found in this category.
          </div>
        )}
      </div>

      {/* Order Modal */}
      {showOrderModal && selectedProduct && (
        <div className="fixed inset-0 bg-slate-900/60 backdrop-blur-sm z-50 flex items-center justify-center p-4">
          <div className="bg-white rounded-3xl p-6 sm:p-8 max-w-md w-full space-y-6 shadow-2xl">
            <div className="flex justify-between items-center border-b border-slate-100 pb-3">
              <div>
                <h3 className="font-bold text-slate-900 text-sm">Duty-Free Pre-Order</h3>
                <p className="text-xs text-slate-500">{selectedProduct.productName}</p>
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
                  Booking ID (PNR Reservation ID)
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
                  max={selectedProduct.stockQuantity}
                  required
                  value={quantity}
                  onChange={(e) => setQuantity(Number(e.target.value))}
                  className="w-full px-3 py-2 bg-slate-50 border border-slate-200 rounded-xl text-xs font-mono font-bold outline-none focus:border-sky-500"
                />
                <span className="text-[10px] text-slate-400 mt-1 block">
                  Total duty-free price: ${(Number(selectedProduct.dutyFreePrice) * quantity).toFixed(2)}
                </span>
              </div>

              <div>
                <label className="block text-[10px] font-bold uppercase tracking-wider text-slate-500 mb-1">
                  Delivery Method
                </label>
                <select
                  value={pickupType}
                  onChange={(e) => setPickupType(e.target.value as PickupType)}
                  className="w-full px-3 py-2 bg-slate-50 border border-slate-200 rounded-xl text-xs font-bold outline-none focus:border-sky-500"
                >
                  <option value="GATE_DELIVERY">Gate Delivery (Handover at Boarding Gate)</option>
                  <option value="STORE_PICKUP">Store Express Pickup (Terminal Duty-Free Counter)</option>
                  <option value="SEAT_DELIVERY">Onboard Delivery (Delivered to your seat in-flight)</option>
                </select>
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
                  {orderMutation.isPending ? 'Placing Order...' : 'Confirm Pre-Order'}
                </button>
              </div>
            </form>
          </div>
        </div>
      )}
    </div>
  );
};
