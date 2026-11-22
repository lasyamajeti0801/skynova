import React, { useState } from 'react';
import { useMutation } from '@tanstack/react-query';
import { notificationApi } from '../../api/notificationApi';
import { NotificationType, NotificationChannel, NotificationPriority } from '../../types';
import {
  Radio,
  CheckCircle,
  AlertTriangle,
  Plane,
  Send,
  Users
} from 'lucide-react';

export const FlightAlertBroadcastPage: React.FC = () => {
  const [flightId, setFlightId] = useState<number>(1);
  const [type, setType] = useState<NotificationType>('GATE_CHANGE');
  const [channel, setChannel] = useState<NotificationChannel>('IN_APP');
  const [priority, setPriority] = useState<NotificationPriority>('URGENT');
  const [title, setTitle] = useState('Gate Change: Flight SF101 to London');
  const [message, setMessage] = useState(
    'Please be advised that the departure gate for flight SF101 has been changed to Concourse B, Gate B22. Priority boarding commences immediately.'
  );
  const [broadcastResult, setBroadcastResult] = useState<number | null>(null);
  const [errorMessage, setErrorMessage] = useState<string | null>(null);

  const broadcastMutation = useMutation({
    mutationFn: () =>
      notificationApi.broadcastFlightAlert({
        flightId,
        type,
        channel,
        priority,
        title,
        message,
      }),
    onSuccess: (data) => {
      setBroadcastResult(data.passengersNotified);
      setErrorMessage(null);
    },
    onError: (err: any) => {
      setBroadcastResult(null);
      setErrorMessage(err.response?.data?.message || 'Failed to dispatch flight broadcast.');
    },
  });

  const handleBroadcast = (e: React.FormEvent) => {
    e.preventDefault();
    broadcastMutation.mutate();
  };

  const handleTypeSelect = (selectedType: NotificationType) => {
    setType(selectedType);
    if (selectedType === 'GATE_CHANGE') {
      setTitle('Gate Change Announcement: Flight SF101');
      setMessage('The departure gate for your flight has been moved to Concourse B, Gate B22. Please proceed to the new gate.');
    } else if (selectedType === 'FLIGHT_DELAY') {
      setTitle('Flight Schedule Delay Notice: Flight SF101');
      setMessage('Departure has been rescheduled by 35 minutes due to air traffic control routing. Revised departure is 08:35.');
    } else if (selectedType === 'BOARDING_CALL') {
      setTitle('Final Boarding Call: Flight SF101');
      setMessage('Final boarding call for all remaining passengers on flight SF101 at Gate B22. Aircraft doors will close in 10 minutes.');
    } else if (selectedType === 'SECURITY_ALERT') {
      setTitle('Airport TSA Advisory: Concourse B');
      setMessage('Enhanced security screening in effect at Concourse B. Please allow 15 additional minutes for gate arrival.');
    }
  };

  return (
    <div className="max-w-4xl mx-auto px-4 sm:px-6 lg:px-8 py-8 space-y-8">
      {/* Header */}
      <div className="border-b border-slate-200 pb-4">
        <h1 className="text-2xl font-black text-slate-900 flex items-center space-x-2">
          <Radio className="w-6 h-6 text-sky-600" />
          <span>Flight Operations Alert Broadcast Dispatcher</span>
        </h1>
        <p className="text-xs text-slate-500 mt-1">
          Instantly transmit critical gate changes, weather delays, and boarding calls to all booked passengers.
        </p>
      </div>

      {broadcastResult !== null && (
        <div className="p-4 bg-emerald-50 border border-emerald-200 rounded-2xl flex items-center space-x-3 text-emerald-900 text-xs font-semibold">
          <CheckCircle className="w-5 h-5 text-emerald-600 flex-shrink-0" />
          <div>
            <span className="font-bold block">Broadcast Dispatched Successfully</span>
            <span>Alert transmitted to {broadcastResult} passengers booked on Flight ID {flightId}.</span>
          </div>
        </div>
      )}

      {errorMessage && (
        <div className="p-4 bg-rose-50 border border-rose-200 rounded-xl text-rose-700 text-xs font-semibold flex items-center space-x-2">
          <AlertTriangle className="w-4 h-4 flex-shrink-0" />
          <span>{errorMessage}</span>
        </div>
      )}

      {/* Broadcast Form */}
      <form onSubmit={handleBroadcast} className="bg-white rounded-3xl p-6 sm:p-8 border border-slate-200 shadow-sm space-y-6">
        <div className="grid grid-cols-1 sm:grid-cols-3 gap-4">
          <div>
            <label className="block text-[10px] font-bold uppercase tracking-wider text-slate-500 mb-1">
              Target Flight ID
            </label>
            <input
              type="number"
              min={1}
              required
              value={flightId}
              onChange={(e) => setFlightId(Number(e.target.value))}
              className="w-full px-3 py-2 bg-slate-50 border border-slate-200 rounded-xl text-xs font-mono font-bold outline-none focus:border-sky-500"
            />
          </div>

          <div>
            <label className="block text-[10px] font-bold uppercase tracking-wider text-slate-500 mb-1">
              Delivery Channel
            </label>
            <select
              value={channel}
              onChange={(e) => setChannel(e.target.value as NotificationChannel)}
              className="w-full px-3 py-2 bg-slate-50 border border-slate-200 rounded-xl text-xs font-bold outline-none focus:border-sky-500"
            >
              <option value="IN_APP">In-App Notification Feed</option>
              <option value="SMS">Emergency SMS Broadcast</option>
              <option value="EMAIL">Itinerary Update Email</option>
              <option value="PUSH">Mobile Push Notification</option>
            </select>
          </div>

          <div>
            <label className="block text-[10px] font-bold uppercase tracking-wider text-slate-500 mb-1">
              Priority Level
            </label>
            <select
              value={priority}
              onChange={(e) => setPriority(e.target.value as NotificationPriority)}
              className="w-full px-3 py-2 bg-slate-50 border border-slate-200 rounded-xl text-xs font-bold outline-none focus:border-sky-500"
            >
              <option value="URGENT">URGENT - High Priority Alarm</option>
              <option value="HIGH">HIGH - Boarding Call</option>
              <option value="NORMAL">NORMAL - Informational Notice</option>
            </select>
          </div>
        </div>

        {/* Preset Notification Type Templates */}
        <div className="space-y-2">
          <label className="block text-[10px] font-bold uppercase tracking-wider text-slate-500">
            Select Announcement Template
          </label>
          <div className="grid grid-cols-2 sm:grid-cols-4 gap-2">
            {[
              { type: 'GATE_CHANGE', label: 'Gate Change' },
              { type: 'FLIGHT_DELAY', label: 'Flight Delay' },
              { type: 'BOARDING_CALL', label: 'Boarding Call' },
              { type: 'SECURITY_ALERT', label: 'Security Advisory' },
            ].map((tmpl) => (
              <button
                type="button"
                key={tmpl.type}
                onClick={() => handleTypeSelect(tmpl.type as NotificationType)}
                className={`py-2 px-3 rounded-xl border text-xs font-bold transition flex items-center justify-center space-x-1.5 ${
                  type === tmpl.type
                    ? 'border-sky-500 bg-sky-50 text-sky-900 shadow-xs'
                    : 'border-slate-200 bg-white text-slate-600 hover:bg-slate-50'
                }`}
              >
                <Plane className="w-3.5 h-3.5 text-sky-500" />
                <span>{tmpl.label}</span>
              </button>
            ))}
          </div>
        </div>

        <div>
          <label className="block text-[10px] font-bold uppercase tracking-wider text-slate-500 mb-1">
            Broadcast Headline
          </label>
          <input
            type="text"
            required
            value={title}
            onChange={(e) => setTitle(e.target.value)}
            className="w-full px-3 py-2 bg-slate-50 border border-slate-200 rounded-xl text-xs font-bold outline-none focus:border-sky-500"
          />
        </div>

        <div>
          <label className="block text-[10px] font-bold uppercase tracking-wider text-slate-500 mb-1">
            Announcement Body Text
          </label>
          <textarea
            required
            rows={3}
            value={message}
            onChange={(e) => setMessage(e.target.value)}
            className="w-full px-3 py-2 bg-slate-50 border border-slate-200 rounded-xl text-xs font-medium outline-none focus:border-sky-500"
          />
        </div>

        <div className="flex justify-between items-center pt-2 border-t border-slate-100">
          <span className="text-[11px] text-slate-500 flex items-center space-x-1">
            <Users className="w-3.5 h-3.5 text-slate-400" />
            <span>Targeting all travelers booked on Flight {flightId}</span>
          </span>

          <button
            type="submit"
            disabled={broadcastMutation.isPending}
            className="px-6 py-2.5 bg-rose-600 hover:bg-rose-500 text-white rounded-xl text-xs font-bold transition flex items-center space-x-2 shadow-sm"
          >
            <Send className="w-3.5 h-3.5" />
            <span>{broadcastMutation.isPending ? 'Transmitting Alert...' : 'Transmit Broadcast'}</span>
          </button>
        </div>
      </form>
    </div>
  );
};
