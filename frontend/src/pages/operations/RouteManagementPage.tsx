import React, { useState } from 'react';
import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query';
import { flightApi } from '../../api/flightApi';
import { Route } from '../../types';
import { LoadingSpinner } from '../../components/common/LoadingSpinner';
import { ArrowRight, Plus } from 'lucide-react';

export const RouteManagementPage: React.FC = () => {
  const queryClient = useQueryClient();
  const [showCreateModal, setShowCreateModal] = useState(false);

  const [airlineId, setAirlineId] = useState(1);
  const [originAirportId, setOriginAirportId] = useState(1);
  const [destinationAirportId, setDestinationAirportId] = useState(2);
  const [distanceKm, setDistanceKm] = useState(5500);
  const [estimatedDurationMinutes, setEstimatedDurationMinutes] = useState(420);

  const { data: routesData, isLoading } = useQuery({
    queryKey: ['routes'],
    queryFn: () => flightApi.getAllRoutes(0, 100),
  });

  const createMutation = useMutation({
    mutationFn: (data: Partial<Route>) => flightApi.createRoute(data),
    onSuccess: () => {
      setShowCreateModal(false);
      queryClient.invalidateQueries({ queryKey: ['routes'] });
    },
  });

  const routes = routesData?.content || [];

  const handleCreateRoute = (e: React.FormEvent) => {
    e.preventDefault();
    createMutation.mutate({
      airlineId,
      originAirportId,
      destinationAirportId,
      distanceKm,
      estimatedDurationMinutes,
    });
  };

  return (
    <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-8 space-y-8">
      {/* Header */}
      <div className="flex flex-col sm:flex-row justify-between items-start sm:items-center gap-4 border-b border-slate-200 pb-6">
        <div>
          <h1 className="text-2xl font-extrabold text-slate-900">Commercial Flight Routes</h1>
          <p className="text-xs text-slate-500 mt-1">
            Airport pair network routes, flight distances, and block time benchmarks
          </p>
        </div>

        <button
          onClick={() => setShowCreateModal(true)}
          className="flex items-center space-x-2 px-4 py-2 bg-sky-600 hover:bg-sky-500 text-white rounded-xl text-xs font-bold shadow-md transition"
        >
          <Plus className="w-4 h-4" />
          <span>New Route</span>
        </button>
      </div>

      {isLoading ? (
        <LoadingSpinner text="Retrieving route networks..." />
      ) : (
        <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-6">
          {routes.map((route) => (
            <div
              key={route.id}
              className="bg-white rounded-2xl p-6 border border-slate-200 shadow-sm hover:shadow-md transition space-y-4"
            >
              <div className="flex justify-between items-center">
                <span className="text-xs font-bold px-2.5 py-1 rounded-full bg-slate-100 text-slate-700">
                  {route.airlineName} ({route.airlineIata})
                </span>
                <span className="text-xs font-bold text-emerald-600 bg-emerald-50 px-2 py-0.5 rounded-md">
                  {route.status}
                </span>
              </div>

              <div className="flex items-center justify-between py-2">
                <div className="text-left">
                  <span className="block font-mono text-2xl font-black text-slate-900">{route.originIata}</span>
                  <span className="text-xs text-slate-500">{route.originCity}</span>
                </div>

                <div className="flex flex-col items-center">
                  <ArrowRight className="w-5 h-5 text-sky-600" />
                  <span className="text-[10px] text-slate-400 mt-0.5">{route.distanceKm} km</span>
                </div>

                <div className="text-right">
                  <span className="block font-mono text-2xl font-black text-slate-900">{route.destinationIata}</span>
                  <span className="text-xs text-slate-500">{route.destinationCity}</span>
                </div>
              </div>

              <div className="pt-3 border-t border-slate-100 flex justify-between text-xs text-slate-500">
                <span>Estimated Duration</span>
                <span className="font-semibold text-slate-800">
                  {Math.floor(route.estimatedDurationMinutes / 60)}h {route.estimatedDurationMinutes % 60}m
                </span>
              </div>
            </div>
          ))}
        </div>
      )}

      {/* Create Route Modal */}
      {showCreateModal && (
        <div className="fixed inset-0 bg-slate-900/60 backdrop-blur-xs flex items-center justify-center p-4 z-50">
          <div className="bg-white rounded-3xl max-w-md w-full p-6 shadow-2xl space-y-4">
            <h3 className="text-lg font-bold text-slate-900">Define New Flight Route</h3>

            <form onSubmit={handleCreateRoute} className="space-y-4">
              <div>
                <label className="block text-xs font-bold uppercase tracking-wider text-slate-600 mb-1">
                  Operating Airline ID
                </label>
                <input
                  type="number"
                  required
                  value={airlineId}
                  onChange={(e) => setAirlineId(Number(e.target.value))}
                  className="w-full px-3 py-2 bg-slate-50 border border-slate-200 rounded-xl text-xs font-semibold outline-none"
                />
              </div>

              <div className="grid grid-cols-2 gap-4">
                <div>
                  <label className="block text-xs font-bold uppercase tracking-wider text-slate-600 mb-1">
                    Origin Airport ID
                  </label>
                  <input
                    type="number"
                    required
                    value={originAirportId}
                    onChange={(e) => setOriginAirportId(Number(e.target.value))}
                    className="w-full px-3 py-2 bg-slate-50 border border-slate-200 rounded-xl text-xs font-semibold outline-none"
                  />
                </div>

                <div>
                  <label className="block text-xs font-bold uppercase tracking-wider text-slate-600 mb-1">
                    Destination Airport ID
                  </label>
                  <input
                    type="number"
                    required
                    value={destinationAirportId}
                    onChange={(e) => setDestinationAirportId(Number(e.target.value))}
                    className="w-full px-3 py-2 bg-slate-50 border border-slate-200 rounded-xl text-xs font-semibold outline-none"
                  />
                </div>
              </div>

              <div className="grid grid-cols-2 gap-4">
                <div>
                  <label className="block text-xs font-bold uppercase tracking-wider text-slate-600 mb-1">
                    Distance (KM)
                  </label>
                  <input
                    type="number"
                    required
                    min={50}
                    value={distanceKm}
                    onChange={(e) => setDistanceKm(Number(e.target.value))}
                    className="w-full px-3 py-2 bg-slate-50 border border-slate-200 rounded-xl text-xs font-semibold outline-none"
                  />
                </div>

                <div>
                  <label className="block text-xs font-bold uppercase tracking-wider text-slate-600 mb-1">
                    Duration (Minutes)
                  </label>
                  <input
                    type="number"
                    required
                    min={15}
                    value={estimatedDurationMinutes}
                    onChange={(e) => setEstimatedDurationMinutes(Number(e.target.value))}
                    className="w-full px-3 py-2 bg-slate-50 border border-slate-200 rounded-xl text-xs font-semibold outline-none"
                  />
                </div>
              </div>

              <div className="flex justify-end space-x-2 pt-2">
                <button
                  type="button"
                  onClick={() => setShowCreateModal(false)}
                  className="px-4 py-2 rounded-xl text-xs font-bold text-slate-600 hover:bg-slate-100"
                >
                  Cancel
                </button>
                <button
                  type="submit"
                  className="px-4 py-2 rounded-xl text-xs font-bold bg-sky-600 hover:bg-sky-500 text-white shadow-sm"
                >
                  Create Route
                </button>
              </div>
            </form>
          </div>
        </div>
      )}
    </div>
  );
};
