import React, { useState } from 'react';
import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query';
import { notificationApi } from '../../api/notificationApi';
import { NotificationItem } from '../../types';
import { LoadingSpinner } from '../../components/common/LoadingSpinner';
import {
  Bell,
  CheckCircle,
  Plane,
  Luggage,
  Clock,
  CheckCheck,
  ShieldAlert
} from 'lucide-react';

export const NotificationsPage: React.FC = () => {
  const queryClient = useQueryClient();
  const [unreadOnly, setUnreadOnly] = useState(false);

  const { data: notifications, isLoading } = useQuery<NotificationItem[]>({
    queryKey: ['myNotifications', unreadOnly],
    queryFn: () => notificationApi.getMyNotifications(unreadOnly),
  });

  const markReadMutation = useMutation({
    mutationFn: (id: number) => notificationApi.markAsRead(id),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['myNotifications'] });
      queryClient.invalidateQueries({ queryKey: ['unreadNotificationCount'] });
    },
  });

  const markAllMutation = useMutation({
    mutationFn: () => notificationApi.markAllAsRead(),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['myNotifications'] });
      queryClient.invalidateQueries({ queryKey: ['unreadNotificationCount'] });
    },
  });

  const getIcon = (type: string) => {
    switch (type) {
      case 'GATE_CHANGE':
      case 'BOARDING_CALL':
        return <Plane className="w-4 h-4 text-sky-500" />;
      case 'FLIGHT_DELAY':
        return <Clock className="w-4 h-4 text-amber-500" />;
      case 'BAGGAGE_UPDATE':
        return <Luggage className="w-4 h-4 text-emerald-500" />;
      case 'SECURITY_ALERT':
        return <ShieldAlert className="w-4 h-4 text-rose-500" />;
      default:
        return <Bell className="w-4 h-4 text-slate-400" />;
    }
  };

  return (
    <div className="max-w-4xl mx-auto px-4 sm:px-6 lg:px-8 py-10 space-y-6">
      {/* Header */}
      <div className="flex flex-col sm:flex-row justify-between items-start sm:items-center gap-4 border-b border-slate-200 pb-4">
        <div>
          <h1 className="text-2xl font-black text-slate-900 flex items-center space-x-2">
            <Bell className="w-6 h-6 text-sky-600" />
            <span>Traveler Notification Center</span>
          </h1>
          <p className="text-xs text-slate-500 mt-1">
            Real-time flight gate alerts, boarding calls, delay updates, and baggage delivery milestones
          </p>
        </div>

        <div className="flex items-center space-x-2">
          <div className="flex bg-slate-100 rounded-xl p-1 text-xs font-bold">
            <button
              onClick={() => setUnreadOnly(false)}
              className={`px-3 py-1.5 rounded-lg transition ${
                !unreadOnly ? 'bg-white text-slate-900 shadow-sm' : 'text-slate-500 hover:text-slate-900'
              }`}
            >
              All
            </button>
            <button
              onClick={() => setUnreadOnly(true)}
              className={`px-3 py-1.5 rounded-lg transition ${
                unreadOnly ? 'bg-white text-slate-900 shadow-sm' : 'text-slate-500 hover:text-slate-900'
              }`}
            >
              Unread
            </button>
          </div>

          <button
            onClick={() => markAllMutation.mutate()}
            disabled={markAllMutation.isPending}
            className="px-3 py-1.5 bg-slate-900 hover:bg-slate-800 text-white rounded-xl text-xs font-bold transition flex items-center space-x-1"
          >
            <CheckCheck className="w-3.5 h-3.5" />
            <span>Mark All Read</span>
          </button>
        </div>
      </div>

      {isLoading ? (
        <LoadingSpinner text="Retrieving flight alerts..." />
      ) : (
        <div className="space-y-3">
          {notifications && notifications.length > 0 ? (
            notifications.map((notif) => (
              <div
                key={notif.id}
                className={`p-5 rounded-2xl border transition flex items-start justify-between gap-4 ${
                  notif.read
                    ? 'bg-white border-slate-200 opacity-80'
                    : 'bg-sky-50/50 border-sky-200 shadow-sm'
                }`}
              >
                <div className="flex items-start space-x-3.5">
                  <div className="p-2.5 bg-white border border-slate-200 rounded-xl shadow-xs">
                    {getIcon(notif.type)}
                  </div>

                  <div className="space-y-1">
                    <div className="flex items-center space-x-2">
                      <span
                        className={`px-2 py-0.5 rounded-md font-mono text-[9px] font-black uppercase ${
                          notif.priority === 'URGENT'
                            ? 'bg-rose-100 text-rose-700'
                            : notif.priority === 'HIGH'
                            ? 'bg-amber-100 text-amber-700'
                            : 'bg-slate-100 text-slate-700'
                        }`}
                      >
                        {notif.priority}
                      </span>
                      {notif.flightNumber && (
                        <span className="font-mono text-xs font-bold text-sky-600">
                          {notif.flightNumber}
                        </span>
                      )}
                      <span className="text-[10px] text-slate-400 font-mono">
                        {new Date(notif.sentAt).toLocaleTimeString([], { hour: '2-digit', minute: '2-digit' })}
                      </span>
                    </div>

                    <h3 className="font-bold text-sm text-slate-900">{notif.title}</h3>
                    <p className="text-xs text-slate-600 leading-relaxed max-w-xl">{notif.message}</p>
                  </div>
                </div>

                <div>
                  {!notif.read && (
                    <button
                      onClick={() => markReadMutation.mutate(notif.id)}
                      className="text-xs font-bold text-sky-600 hover:text-sky-700 whitespace-nowrap"
                    >
                      Mark read
                    </button>
                  )}
                </div>
              </div>
            ))
          ) : (
            <div className="bg-white rounded-3xl p-12 text-center border border-slate-200 space-y-2">
              <CheckCircle className="w-10 h-10 text-emerald-500 mx-auto" />
              <h3 className="font-bold text-sm text-slate-900">All caught up!</h3>
              <p className="text-xs text-slate-500">You have no unread notifications or flight alerts right now.</p>
            </div>
          )}
        </div>
      )}
    </div>
  );
};
