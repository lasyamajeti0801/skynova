import React from 'react';
import { useParams, Link } from 'react-router-dom';
import { useQuery } from '@tanstack/react-query';
import { paymentApi } from '../../api/paymentApi';
import { Invoice } from '../../types';
import { LoadingSpinner } from '../../components/common/LoadingSpinner';
import { FileText, Printer, ArrowRight } from 'lucide-react';

export const InvoiceViewPage: React.FC = () => {
  const { invoiceNumber } = useParams<{ invoiceNumber: string }>();

  const { data: invoice, isLoading } = useQuery<Invoice>({
    queryKey: ['invoice', invoiceNumber],
    queryFn: () => (invoiceNumber ? paymentApi.getInvoiceByNumber(invoiceNumber) : Promise.reject('No invoice number')),
    enabled: !!invoiceNumber,
  });

  if (isLoading || !invoice) {
    return <LoadingSpinner text="Retrieving fiscal tax invoice..." />;
  }

  return (
    <div className="max-w-4xl mx-auto px-4 sm:px-6 lg:px-8 py-10 space-y-8">
      {/* Top Action Bar */}
      <div className="flex justify-between items-center print:hidden">
        <Link
          to={`/booking/confirmation/${invoice.pnr}`}
          className="text-xs font-bold text-slate-600 hover:text-slate-900 flex items-center space-x-1"
        >
          <span>&larr; Back to Booking {invoice.pnr}</span>
        </Link>

        <button
          onClick={() => window.print()}
          className="px-4 py-2 bg-slate-900 hover:bg-slate-800 text-white rounded-xl text-xs font-bold flex items-center space-x-2 shadow-sm transition"
        >
          <Printer className="w-4 h-4" />
          <span>Print Tax Invoice</span>
        </button>
      </div>

      {/* Tax Invoice Document Box */}
      <div className="bg-white rounded-3xl p-8 sm:p-12 border border-slate-200 shadow-xl space-y-8">
        {/* Document Header */}
        <div className="flex flex-col sm:flex-row justify-between items-start sm:items-center gap-4 border-b border-slate-200 pb-6">
          <div className="flex items-center space-x-3">
            <div className="bg-sky-500 p-2.5 rounded-2xl text-white">
              <FileText className="w-7 h-7" />
            </div>
            <div>
              <h1 className="text-2xl font-black text-slate-900 tracking-tight">TAX INVOICE</h1>
              <span className="font-mono text-xs font-bold text-slate-500">Official Aviation Fiscal Document</span>
            </div>
          </div>

          <div className="text-left sm:text-right">
            <span className="font-mono text-lg font-black text-slate-900 block">{invoice.invoiceNumber}</span>
            <span className="text-xs text-slate-500">Date: {new Date(invoice.issuedAt).toLocaleDateString()}</span>
            <span className="inline-block mt-1 px-2.5 py-0.5 rounded-full bg-emerald-50 text-emerald-700 border border-emerald-200 text-[10px] font-bold">
              {invoice.invoiceStatus}
            </span>
          </div>
        </div>

        {/* Parties Grid */}
        <div className="grid grid-cols-1 sm:grid-cols-2 gap-8 text-xs border-b border-slate-100 pb-6">
          <div>
            <span className="text-[10px] font-bold uppercase tracking-wider text-slate-400 block mb-1">
              Issued By
            </span>
            <h3 className="font-bold text-slate-900 text-sm">Airline Reservation & Airport Management System</h3>
            <p className="text-slate-600 mt-1">Aviation Commerce Division</p>
            <p className="text-slate-500">Terminal 4, Global Flight Hub</p>
            <p className="text-slate-500">VAT ID: US-994182410-A</p>
          </div>

          <div>
            <span className="text-[10px] font-bold uppercase tracking-wider text-slate-400 block mb-1">
              Billed To (Passenger / Customer)
            </span>
            <h3 className="font-bold text-slate-900 text-sm">{invoice.customerName}</h3>
            <p className="text-slate-600 mt-1">{invoice.customerEmail}</p>
            <p className="text-slate-500">{invoice.billingAddress || 'Standard Traveler Residence'}</p>
            {invoice.taxId && <p className="text-slate-500 font-mono">Tax ID: {invoice.taxId}</p>}
            <p className="font-mono font-bold text-sky-600 mt-1">PNR: {invoice.pnr}</p>
          </div>
        </div>

        {/* Itemized Table */}
        <div className="overflow-x-auto">
          <table className="w-full text-left text-xs">
            <thead>
              <tr className="border-b border-slate-200 text-slate-500 uppercase font-bold text-[10px]">
                <th className="py-3">Description</th>
                <th className="py-3 text-right">Tax Rate</th>
                <th className="py-3 text-right">Amount (USD)</th>
              </tr>
            </thead>
            <tbody className="divide-y divide-slate-100">
              <tr>
                <td className="py-3 font-semibold text-slate-800">
                  Scheduled Air Transport Fare (PNR: {invoice.pnr})
                </td>
                <td className="py-3 text-right text-slate-500 font-mono">Base</td>
                <td className="py-3 text-right font-mono font-bold text-slate-900">${invoice.baseAmount}</td>
              </tr>
              <tr>
                <td className="py-3 font-semibold text-slate-800">Aviation Fuel Surcharge (YQ/YR)</td>
                <td className="py-3 text-right text-slate-500 font-mono">12.5%</td>
                <td className="py-3 text-right font-mono font-bold text-slate-900">${invoice.fuelSurcharge}</td>
              </tr>
              <tr>
                <td className="py-3 font-semibold text-slate-800">Airport Passenger Facility Charge (PFC)</td>
                <td className="py-3 text-right text-slate-500 font-mono">Fixed</td>
                <td className="py-3 text-right font-mono font-bold text-slate-900">${invoice.airportTax}</td>
              </tr>
              <tr>
                <td className="py-3 font-semibold text-slate-800">Value Added Tax (VAT / Sales Tax)</td>
                <td className="py-3 text-right text-slate-500 font-mono">18.0%</td>
                <td className="py-3 text-right font-mono font-bold text-slate-900">${invoice.vatAmount}</td>
              </tr>
              {invoice.discountAmount > 0 && (
                <tr className="text-emerald-600 font-semibold">
                  <td className="py-3">Promotional Discount Applied</td>
                  <td className="py-3 text-right font-mono">-</td>
                  <td className="py-3 text-right font-mono">-${invoice.discountAmount}</td>
                </tr>
              )}
            </tbody>
          </table>
        </div>

        {/* Invoice Grand Total */}
        <div className="flex justify-end pt-4 border-t border-slate-200">
          <div className="w-full sm:w-1/2 space-y-2 text-xs">
            <div className="flex justify-between font-bold text-sm text-slate-900 pt-2 border-t border-slate-200">
              <span>Total Amount Paid</span>
              <span className="font-mono text-xl font-black text-sky-600">${invoice.totalAmount} USD</span>
            </div>
            <p className="text-[10px] text-slate-400 text-right">Electronic invoice verified and settled in full</p>
          </div>
        </div>

        {/* Footer info */}
        <div className="pt-6 border-t border-slate-100 flex flex-col sm:flex-row justify-between items-center text-[11px] text-slate-400 gap-2">
          <span>Thank you for flying with us. This is a computer generated invoice.</span>
          <Link
            to="/checkin"
            className="text-sky-600 hover:text-sky-700 font-bold flex items-center space-x-1 print:hidden"
          >
            <span>Proceed to Web Check-in</span>
            <ArrowRight className="w-3.5 h-3.5" />
          </Link>
        </div>
      </div>
    </div>
  );
};
