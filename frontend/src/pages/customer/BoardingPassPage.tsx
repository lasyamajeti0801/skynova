import React from 'react';
import { useParams, Link } from 'react-router-dom';
import { useQuery } from '@tanstack/react-query';
import { checkinApi } from '../../api/checkinApi';
import { BoardingPass } from '../../types';
import { LoadingSpinner } from '../../components/common/LoadingSpinner';
import {
  Printer,
  Plane,
  QrCode,
  Luggage,
  Clock,
  DoorClosed,
  User,
  ArrowLeft
} from 'lucide-react';

export const BoardingPassPage: React.FC = () => {
  const { pnr } = useParams<{ pnr: string }>();

  const { data: passes, isLoading } = useQuery<BoardingPass[]>({
    queryKey: ['boardingPasses', pnr],
    queryFn: () => (pnr ? checkinApi.getBoardingPasses(pnr) : Promise.reject('No PNR')),
    enabled: !!pnr,
  });

  if (isLoading) {
    return <LoadingSpinner text="Rendering official digital boarding pass..." />;
  }

  if (!passes || passes.length === 0) {
    return (
      <div className="max-w-md mx-auto my-16 text-center space-y-4 p-8 bg-white rounded-3xl border border-slate-200 shadow-sm">
        <Plane className="w-12 h-12 text-slate-400 mx-auto" />
        <h2 className="text-lg font-bold text-slate-900">No Boarding Pass Available</h2>
        <p className="text-xs text-slate-500">
          You need to complete online check-in first before your boarding pass can be generated.
        </p>
        <Link
          to="/checkin"
          className="inline-block px-4 py-2.5 bg-sky-600 text-white rounded-xl text-xs font-bold shadow transition hover:bg-sky-500"
        >
          Go to Web Check-In
        </Link>
      </div>
    );
  }

  return (
    <div className="max-w-4xl mx-auto px-4 sm:px-6 lg:px-8 py-10 space-y-8">
      {/* Top Bar */}
      <div className="flex justify-between items-center print:hidden">
        <Link
          to="/my-bookings"
          className="text-xs font-bold text-slate-600 hover:text-slate-900 flex items-center space-x-1"
        >
          <ArrowLeft className="w-4 h-4" />
          <span>My Reservations</span>
        </Link>

        <button
          onClick={() => window.print()}
          className="px-4 py-2 bg-slate-900 hover:bg-slate-800 text-white rounded-xl text-xs font-bold flex items-center space-x-2 shadow-sm transition"
        >
          <Printer className="w-4 h-4" />
          <span>Print Pass</span>
        </button>
      </div>

      {/* Render all passenger boarding passes */}
      <div className="space-y-8">
        {passes.map((pass) => (
          <div
            key={pass.id}
            className="bg-white rounded-3xl overflow-hidden border border-slate-200 shadow-xl print:shadow-none print:border-slate-800"
          >
            {/* Top Brand Banner */}
            <div className="bg-sky-600 text-white px-8 py-4 flex justify-between items-center">
              <div className="flex items-center space-x-3">
                <Plane className="w-6 h-6" />
                <span className="font-black tracking-wider text-sm">{pass.airlineName}</span>
                <span className="px-2 py-0.5 rounded bg-white/20 text-[10px] font-mono font-bold">
                  {pass.airlineIata}
                </span>
              </div>
              <div className="text-right">
                <span className="text-[10px] uppercase font-bold tracking-widest text-sky-100 block">
                  Digital Boarding Document
                </span>
                <span className="font-mono text-xs font-black">{pass.boardingPassNumber}</span>
              </div>
            </div>

            {/* Main Pass Layout: Left Detail & Right Stub */}
            <div className="grid grid-cols-1 md:grid-cols-3 divide-y md:divide-y-0 md:divide-x divide-slate-200">
              {/* Main Flight Info (2 cols) */}
              <div className="p-8 md:col-span-2 space-y-6">
                {/* Passenger & Class */}
                <div className="flex justify-between items-start border-b border-slate-100 pb-4">
                  <div>
                    <span className="text-[10px] font-bold uppercase tracking-wider text-slate-400 block mb-1">
                      Passenger Name
                    </span>
                    <h2 className="text-lg font-black text-slate-900 flex items-center space-x-2">
                      <User className="w-4 h-4 text-sky-600 inline" />
                      <span>{pass.passengerName}</span>
                    </h2>
                  </div>

                  <div className="text-right">
                    <span className="text-[10px] font-bold uppercase tracking-wider text-slate-400 block mb-1">
                      Cabin Tier
                    </span>
                    <span className="px-3 py-1 bg-sky-50 text-sky-700 rounded-full font-bold text-xs uppercase">
                      {pass.cabinClass}
                    </span>
                  </div>
                </div>

                {/* Cities & Route */}
                <div className="flex items-center justify-between">
                  <div>
                    <span className="font-mono text-4xl font-black text-slate-900 block">{pass.originIata}</span>
                    <span className="text-xs font-bold text-slate-500">{pass.originCity}</span>
                  </div>

                  <div className="flex flex-col items-center px-4">
                    <span className="font-mono text-xs font-bold text-slate-400 mb-1">{pass.flightNumber}</span>
                    <Plane className="w-6 h-6 text-sky-500 rotate-90" />
                    <span className="text-[10px] font-semibold text-slate-400 mt-1">Non-Stop</span>
                  </div>

                  <div className="text-right">
                    <span className="font-mono text-4xl font-black text-slate-900 block">{pass.destinationIata}</span>
                    <span className="text-xs font-bold text-slate-500">{pass.destinationCity}</span>
                  </div>
                </div>

                {/* Operational Details Grid */}
                <div className="grid grid-cols-4 gap-4 bg-slate-50 rounded-2xl p-4 text-center">
                  <div>
                    <span className="text-[10px] font-bold uppercase text-slate-400 block mb-1">Boarding</span>
                    <span className="font-mono font-black text-slate-900 text-sm flex items-center justify-center space-x-1">
                      <Clock className="w-3.5 h-3.5 text-sky-600" />
                      <span>{new Date(pass.boardingTime).toLocaleTimeString([], { hour: '2-digit', minute: '2-digit' })}</span>
                    </span>
                  </div>

                  <div>
                    <span className="text-[10px] font-bold uppercase text-slate-400 block mb-1">Gate Closes</span>
                    <span className="font-mono font-black text-rose-600 text-sm flex items-center justify-center space-x-1">
                      <DoorClosed className="w-3.5 h-3.5" />
                      <span>{new Date(pass.gateClosingTime).toLocaleTimeString([], { hour: '2-digit', minute: '2-digit' })}</span>
                    </span>
                  </div>

                  <div>
                    <span className="text-[10px] font-bold uppercase text-slate-400 block mb-1">Gate</span>
                    <span className="font-mono font-black text-slate-900 text-lg">{pass.gateNumber}</span>
                  </div>

                  <div>
                    <span className="text-[10px] font-bold uppercase text-slate-400 block mb-1">Seat</span>
                    <span className="font-mono font-black text-sky-600 text-lg">{pass.seatNumber}</span>
                  </div>
                </div>

                {/* Barcode Strip (Simulated PDF417 / Aztec) */}
                <div className="bg-slate-950 rounded-2xl p-4 flex flex-col items-center justify-center space-y-2">
                  <div className="h-10 w-full flex items-center justify-between overflow-hidden opacity-80 px-2">
                    {/* Visual 1D/2D Barcode lines */}
                    {Array.from({ length: 64 }).map((_, i) => (
                      <div
                        key={i}
                        className="bg-white h-8"
                        style={{
                          width: `${(i % 3) + 1}px`,
                          marginRight: `${(i % 2) + 1}px`,
                        }}
                      />
                    ))}
                  </div>
                  <span className="font-mono text-[9px] text-slate-400 tracking-wider">
                    {pass.barcodeData}
                  </span>
                </div>
              </div>

              {/* Right Stub (1 col) */}
              <div className="p-8 bg-slate-50/50 flex flex-col justify-between space-y-6">
                <div className="space-y-4">
                  <div className="flex justify-between items-center">
                    <span className="text-[10px] font-bold uppercase tracking-wider text-slate-400">Boarding Group</span>
                    <span className="px-2.5 py-0.5 rounded-full bg-slate-900 text-white font-mono text-xs font-bold">
                      {pass.boardingGroup}
                    </span>
                  </div>

                  <div className="flex justify-between items-center text-xs">
                    <span className="text-slate-500 font-semibold">Sequence</span>
                    <span className="font-mono font-bold text-slate-900">SEQ {String(pass.sequenceNumber).padStart(3, '0')}</span>
                  </div>

                  <div className="flex justify-between items-center text-xs">
                    <span className="text-slate-500 font-semibold">PNR Reference</span>
                    <span className="font-mono font-bold text-sky-600">{pass.pnr}</span>
                  </div>

                  <div className="flex justify-between items-center text-xs">
                    <span className="text-slate-500 font-semibold flex items-center space-x-1">
                      <Luggage className="w-3.5 h-3.5" />
                      <span>Checked Bags</span>
                    </span>
                    <span className="font-mono font-bold text-slate-900">{pass.baggageCount} PCS</span>
                  </div>
                </div>

                {/* Aztec QR Code Box */}
                <div className="border border-slate-200 bg-white rounded-2xl p-4 text-center space-y-2 shadow-inner">
                  <QrCode className="w-24 h-24 mx-auto text-slate-900" />
                  <span className="text-[9px] font-mono text-slate-400 block">
                    Scan for Gate Entry
                  </span>
                </div>

                <div className="text-center text-[10px] text-slate-400">
                  Electronic Ticket: <span className="font-mono">{pass.electronicTicketNumber}</span>
                </div>
              </div>
            </div>
          </div>
        ))}
      </div>
    </div>
  );
};
