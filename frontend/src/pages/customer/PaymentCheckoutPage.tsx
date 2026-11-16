import React, { useState } from 'react';
import { useParams, useNavigate } from 'react-router-dom';
import { useQuery, useMutation } from '@tanstack/react-query';
import { bookingApi } from '../../api/bookingApi';
import { paymentApi } from '../../api/paymentApi';
import { BookingDetail, PaymentMethod } from '../../types';
import { LoadingSpinner } from '../../components/common/LoadingSpinner';
import {
  CreditCard,
  ShieldCheck,
  Tag,
  CheckCircle,
  AlertCircle,
  Building,
  Wallet
} from 'lucide-react';

export const PaymentCheckoutPage: React.FC = () => {
  const { bookingId } = useParams<{ bookingId: string }>();
  const navigate = useNavigate();

  const [paymentMethod, setPaymentMethod] = useState<PaymentMethod>('CREDIT_CARD');
  const [cardNumber, setCardNumber] = useState('4111 2222 3333 4444');
  const [cardExpiry, setCardExpiry] = useState('12/28');
  const [cardCvv, setCardCvv] = useState('888');
  const [cardholderName, setCardholderName] = useState('');
  const [billingAddress, setBillingAddress] = useState('100 Airport Blvd, Terminal 4');
  const [taxId, setTaxId] = useState('');

  // Coupon state
  const [couponCode, setCouponCode] = useState('');
  const [appliedCoupon, setAppliedCoupon] = useState<{
    code: string;
    discount: number;
    revisedTotal: number;
  } | null>(null);
  const [couponMessage, setCouponMessage] = useState<{ type: 'success' | 'error'; text: string } | null>(null);
  const [paymentError, setPaymentError] = useState<string | null>(null);

  // 1. Fetch booking details
  const { data: booking, isLoading: isLoadingBooking } = useQuery<BookingDetail>({
    queryKey: ['bookingPayment', bookingId],
    queryFn: async () => {
      // Look up booking by ID or PNR
      return await bookingApi.getByPnr(bookingId || '');
    },
    enabled: !!bookingId,
  });

  // 2. Validate Coupon Mutation
  const couponMutation = useMutation({
    mutationFn: () => paymentApi.validateCoupon(couponCode, booking ? booking.totalAmount : 0),
    onSuccess: (res) => {
      if (res.valid) {
        setAppliedCoupon({
          code: res.code,
          discount: res.discountAmount,
          revisedTotal: res.revisedTotalAmount,
        });
        setCouponMessage({ type: 'success', text: res.message });
      } else {
        setAppliedCoupon(null);
        setCouponMessage({ type: 'error', text: res.message });
      }
    },
  });

  // 3. Process Payment Mutation
  const paymentMutation = useMutation({
    mutationFn: async () => {
      if (!booking) throw new Error('No active booking found');

      const idempotencyKey = `IDEMP-${booking.id}-${Date.now()}`;
      return await paymentApi.processPayment({
        bookingId: booking.id,
        paymentMethod,
        idempotencyKey,
        couponCode: appliedCoupon?.code,
        billingAddress,
        taxId,
        cardNumber: cardNumber.replace(/\s+/g, ''),
        cardExpiry,
        cardCvv,
        cardholderName: cardholderName || booking.contactEmail,
      });
    },
    onSuccess: (payment) => {
      if (payment.invoiceNumber) {
        navigate(`/invoice/${payment.invoiceNumber}`);
      } else {
        navigate(`/booking/confirmation/${booking?.pnr}`);
      }
    },
    onError: (err: any) => {
      setPaymentError(err.response?.data?.message || 'Payment processing failed. Please try another card.');
    },
  });

  const handleApplyCoupon = (e: React.FormEvent) => {
    e.preventDefault();
    if (!couponCode.trim()) return;
    couponMutation.mutate();
  };

  const handlePaymentSubmit = (e: React.FormEvent) => {
    e.preventDefault();
    setPaymentError(null);
    paymentMutation.mutate();
  };

  if (isLoadingBooking || !booking) {
    return <LoadingSpinner text="Connecting to payment gateway..." />;
  }

  const currentTotal = appliedCoupon ? appliedCoupon.revisedTotal : booking.totalAmount;
  const baseEstimate = Math.round(currentTotal * 0.72);
  const taxEstimate = Math.round(currentTotal * 0.18);
  const fuelEstimate = currentTotal - baseEstimate - taxEstimate;

  return (
    <div className="max-w-6xl mx-auto px-4 sm:px-6 lg:px-8 py-8 space-y-8">
      <div className="border-b border-slate-200 pb-4">
        <h1 className="text-2xl font-black text-slate-900">Secure Payment Checkout</h1>
        <p className="text-xs text-slate-500 mt-1">
          Settlement for Booking Reference PNR <span className="font-mono font-bold text-sky-600">{booking.pnr}</span>
        </p>
      </div>

      {paymentError && (
        <div className="p-4 bg-rose-50 border border-rose-200 rounded-2xl flex items-center space-x-3 text-rose-700 text-xs font-semibold">
          <AlertCircle className="w-5 h-5 flex-shrink-0" />
          <span>{paymentError}</span>
        </div>
      )}

      <div className="grid grid-cols-1 lg:grid-cols-3 gap-8">
        {/* Payment Form (2 cols) */}
        <div className="lg:col-span-2 space-y-6">
          {/* Payment Method Selector */}
          <div className="bg-white rounded-3xl p-6 border border-slate-200 shadow-sm space-y-4">
            <h3 className="text-sm font-bold text-slate-900">Select Payment Instrument</h3>
            <div className="grid grid-cols-3 gap-3">
              <button
                type="button"
                onClick={() => setPaymentMethod('CREDIT_CARD')}
                className={`p-3 rounded-2xl border text-center transition flex flex-col items-center space-y-2 ${
                  paymentMethod === 'CREDIT_CARD'
                    ? 'border-sky-500 bg-sky-50/50 text-sky-700'
                    : 'border-slate-200 text-slate-600 hover:border-slate-300'
                }`}
              >
                <CreditCard className="w-5 h-5" />
                <span className="text-xs font-bold">Credit Card</span>
              </button>

              <button
                type="button"
                onClick={() => setPaymentMethod('NET_BANKING')}
                className={`p-3 rounded-2xl border text-center transition flex flex-col items-center space-y-2 ${
                  paymentMethod === 'NET_BANKING'
                    ? 'border-sky-500 bg-sky-50/50 text-sky-700'
                    : 'border-slate-200 text-slate-600 hover:border-slate-300'
                }`}
              >
                <Building className="w-5 h-5" />
                <span className="text-xs font-bold">Net Banking</span>
              </button>

              <button
                type="button"
                onClick={() => setPaymentMethod('DIGITAL_WALLET')}
                className={`p-3 rounded-2xl border text-center transition flex flex-col items-center space-y-2 ${
                  paymentMethod === 'DIGITAL_WALLET'
                    ? 'border-sky-500 bg-sky-50/50 text-sky-700'
                    : 'border-slate-200 text-slate-600 hover:border-slate-300'
                }`}
              >
                <Wallet className="w-5 h-5" />
                <span className="text-xs font-bold">Digital Wallet</span>
              </button>
            </div>
          </div>

          {/* Card Details Form */}
          <form onSubmit={handlePaymentSubmit} className="bg-white rounded-3xl p-6 border border-slate-200 shadow-sm space-y-4">
            <div className="flex justify-between items-center border-b border-slate-100 pb-3">
              <h3 className="text-sm font-bold text-slate-900">Card & Billing Particulars</h3>
              <span className="flex items-center space-x-1 text-[11px] font-semibold text-emerald-600">
                <ShieldCheck className="w-4 h-4" />
                <span>256-Bit SSL Encrypted</span>
              </span>
            </div>

            <div className="space-y-3">
              <div>
                <label className="block text-[11px] font-bold uppercase tracking-wider text-slate-500 mb-1">
                  Cardholder Name
                </label>
                <input
                  type="text"
                  required
                  value={cardholderName}
                  onChange={(e) => setCardholderName(e.target.value)}
                  placeholder="Name on card"
                  className="w-full px-3 py-2 bg-slate-50 border border-slate-200 rounded-xl text-xs font-semibold outline-none focus:border-sky-500"
                />
              </div>

              <div>
                <label className="block text-[11px] font-bold uppercase tracking-wider text-slate-500 mb-1">
                  Card Number
                </label>
                <input
                  type="text"
                  required
                  value={cardNumber}
                  onChange={(e) => setCardNumber(e.target.value)}
                  placeholder="4111 2222 3333 4444"
                  className="w-full px-3 py-2 bg-slate-50 border border-slate-200 rounded-xl text-xs font-mono font-bold outline-none focus:border-sky-500"
                />
              </div>

              <div className="grid grid-cols-2 gap-4">
                <div>
                  <label className="block text-[11px] font-bold uppercase tracking-wider text-slate-500 mb-1">
                    Expiry Date
                  </label>
                  <input
                    type="text"
                    required
                    maxLength={5}
                    value={cardExpiry}
                    onChange={(e) => setCardExpiry(e.target.value)}
                    placeholder="MM/YY"
                    className="w-full px-3 py-2 bg-slate-50 border border-slate-200 rounded-xl text-xs font-mono font-bold outline-none focus:border-sky-500"
                  />
                </div>

                <div>
                  <label className="block text-[11px] font-bold uppercase tracking-wider text-slate-500 mb-1">
                    CVV / CVC
                  </label>
                  <input
                    type="password"
                    required
                    maxLength={4}
                    value={cardCvv}
                    onChange={(e) => setCardCvv(e.target.value)}
                    placeholder="&bull;&bull;&bull;"
                    className="w-full px-3 py-2 bg-slate-50 border border-slate-200 rounded-xl text-xs font-mono font-bold outline-none focus:border-sky-500"
                  />
                </div>
              </div>

              <div>
                <label className="block text-[11px] font-bold uppercase tracking-wider text-slate-500 mb-1">
                  Billing Street Address
                </label>
                <input
                  type="text"
                  value={billingAddress}
                  onChange={(e) => setBillingAddress(e.target.value)}
                  placeholder="Billing address for tax invoice"
                  className="w-full px-3 py-2 bg-slate-50 border border-slate-200 rounded-xl text-xs font-semibold outline-none focus:border-sky-500"
                />
              </div>

              <div>
                <label className="block text-[11px] font-bold uppercase tracking-wider text-slate-500 mb-1">
                  VAT / GSTIN Number (Optional)
                </label>
                <input
                  type="text"
                  value={taxId}
                  onChange={(e) => setTaxId(e.target.value)}
                  placeholder="e.g. 22AAAAA0000A1Z5"
                  className="w-full px-3 py-2 bg-slate-50 border border-slate-200 rounded-xl text-xs font-mono outline-none focus:border-sky-500"
                />
              </div>
            </div>

            <button
              type="submit"
              disabled={paymentMutation.isPending}
              className="w-full mt-4 py-3 bg-sky-600 hover:bg-sky-500 disabled:bg-slate-400 text-white rounded-xl text-xs font-black shadow-lg shadow-sky-600/20 transition uppercase tracking-wider flex items-center justify-center space-x-2"
            >
              <CreditCard className="w-4 h-4" />
              <span>{paymentMutation.isPending ? 'Authorizing Payment...' : `Pay $${currentTotal} USD`}</span>
            </button>
          </form>
        </div>

        {/* Fare Summary & Coupon Box (1 col) */}
        <div className="space-y-6">
          {/* Coupon Input Box */}
          <div className="bg-white rounded-3xl p-6 border border-slate-200 shadow-sm space-y-4">
            <h3 className="text-xs font-bold uppercase tracking-wider text-slate-600 flex items-center space-x-1.5">
              <Tag className="w-3.5 h-3.5 text-sky-600" />
              <span>Promotional Discount</span>
            </h3>

            <form onSubmit={handleApplyCoupon} className="flex space-x-2">
              <input
                type="text"
                value={couponCode}
                onChange={(e) => setCouponCode(e.target.value.toUpperCase())}
                placeholder="e.g. FLY2026"
                className="w-full px-3 py-2 bg-slate-50 border border-slate-200 rounded-xl text-xs font-mono font-bold uppercase outline-none focus:border-sky-500"
              />
              <button
                type="submit"
                className="px-4 py-2 bg-slate-900 hover:bg-slate-800 text-white rounded-xl text-xs font-bold transition"
              >
                Apply
              </button>
            </form>

            {couponMessage && (
              <p
                className={`text-xs font-semibold flex items-center space-x-1 ${
                  couponMessage.type === 'success' ? 'text-emerald-600' : 'text-rose-600'
                }`}
              >
                {couponMessage.type === 'success' ? (
                  <CheckCircle className="w-3.5 h-3.5 mr-1" />
                ) : (
                  <AlertCircle className="w-3.5 h-3.5 mr-1" />
                )}
                <span>{couponMessage.text}</span>
              </p>
            )}
          </div>

          {/* Itemized Fare Card */}
          <div className="bg-slate-900 text-white rounded-3xl p-6 shadow-xl space-y-4">
            <h3 className="text-sm font-black border-b border-slate-800 pb-3">Itemized Fiscal Summary</h3>

            <div className="space-y-2 text-xs">
              <div className="flex justify-between text-slate-400">
                <span>Base Airfare</span>
                <span className="font-mono text-white">${baseEstimate}</span>
              </div>

              <div className="flex justify-between text-slate-400">
                <span>Fuel Surcharge (YQ)</span>
                <span className="font-mono text-white">${fuelEstimate}</span>
              </div>

              <div className="flex justify-between text-slate-400">
                <span>Airport & VAT (18%)</span>
                <span className="font-mono text-white">${taxEstimate}</span>
              </div>

              {appliedCoupon && (
                <div className="flex justify-between text-emerald-400 font-bold">
                  <span>Promo Discount ({appliedCoupon.code})</span>
                  <span className="font-mono">-${appliedCoupon.discount}</span>
                </div>
              )}

              <div className="pt-3 border-t border-slate-800 flex justify-between items-baseline">
                <span className="text-sm font-bold">Total Amount Payable</span>
                <span className="text-2xl font-black font-mono text-sky-400">
                  ${currentTotal} USD
                </span>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>
  );
};
