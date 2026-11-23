import React, { useState } from 'react';
import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query';
import { crewApi } from '../../api/crewApi';
import { CrewMember, RosterAssignment, CrewRole } from '../../types';
import { LoadingSpinner } from '../../components/common/LoadingSpinner';
import {
  Users,
  UserCheck,
  ShieldAlert,
  Calendar,
  Award,
  PlusCircle,
  Clock,
  Plane
} from 'lucide-react';

export const CrewRosterPage: React.FC = () => {
  const queryClient = useQueryClient();
  const [flightId, setFlightId] = useState<number>(1);
  const [showAssignModal, setShowAssignModal] = useState(false);

  // Assignment form state
  const [selectedCrewId, setSelectedCrewId] = useState<number>(1);
  const [roleOnFlight, setRoleOnFlight] = useState<CrewRole>('CAPTAIN');
  const [errorMessage, setErrorMessage] = useState<string | null>(null);

  // Queries
  const { data: roster, isLoading: rosterLoading } = useQuery<RosterAssignment[]>({
    queryKey: ['crewRoster', flightId],
    queryFn: () => crewApi.getRosterByFlight(flightId),
  });

  const { data: allCrew, isLoading: crewLoading } = useQuery<CrewMember[]>({
    queryKey: ['allCrew'],
    queryFn: () => crewApi.getAllCrewMembers(),
  });

  // Assign mutation
  const assignMutation = useMutation({
    mutationFn: () =>
      crewApi.assignCrewToFlight({
        crewMemberId: selectedCrewId,
        flightId,
        roleOnFlight,
      }),
    onSuccess: () => {
      setErrorMessage(null);
      setShowAssignModal(false);
      queryClient.invalidateQueries({ queryKey: ['crewRoster', flightId] });
    },
    onError: (err: any) => {
      setErrorMessage(err.response?.data?.message || 'Failed to assign crew member due to FTL or qualification policy.');
    },
  });

  const handleAssign = (e: React.FormEvent) => {
    e.preventDefault();
    assignMutation.mutate();
  };

  return (
    <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-8 space-y-8">
      {/* Header */}
      <div className="flex flex-col sm:flex-row justify-between items-start sm:items-center gap-4 border-b border-slate-200 pb-4">
        <div>
          <h1 className="text-2xl font-black text-slate-900 flex items-center space-x-2">
            <Users className="w-6 h-6 text-sky-600" />
            <span>Flight Crew Rostering & FAA/EASA FTL Dispatch</span>
          </h1>
          <p className="text-xs text-slate-500 mt-1">
            Flight duty periods (FDP), rest period enforcement, aircraft type rating checks, and crew manifests
          </p>
        </div>

        <div className="flex items-center space-x-3">
          <div className="flex items-center space-x-2">
            <span className="text-xs font-bold text-slate-500">Flight ID:</span>
            <input
              type="number"
              min={1}
              value={flightId}
              onChange={(e) => setFlightId(Number(e.target.value))}
              className="w-16 px-2 py-1 bg-white border border-slate-200 rounded-lg text-xs font-mono font-bold outline-none focus:border-sky-500"
            />
          </div>

          <button
            onClick={() => {
              setErrorMessage(null);
              setShowAssignModal(true);
            }}
            className="px-4 py-2 bg-sky-600 hover:bg-sky-500 text-white rounded-xl text-xs font-bold transition flex items-center space-x-1.5 shadow-sm"
          >
            <PlusCircle className="w-4 h-4" />
            <span>Assign Crew</span>
          </button>
        </div>
      </div>

      {rosterLoading || crewLoading ? (
        <LoadingSpinner text="Retrieving crew roster & duty schedule..." />
      ) : (
        <div className="space-y-8">
          {/* Active Flight Crew Lineup */}
          <div className="bg-white rounded-3xl p-6 sm:p-8 border border-slate-200 shadow-sm space-y-6">
            <div className="flex justify-between items-center border-b border-slate-100 pb-4">
              <div>
                <h3 className="text-sm font-bold text-slate-900 flex items-center space-x-2">
                  <Plane className="w-4 h-4 text-sky-600" />
                  <span>Flight {flightId} Operating Crew Manifest</span>
                </h3>
                <span className="text-xs text-slate-500">
                  {roster?.length || 0} crew members dispatched to this sector
                </span>
              </div>
            </div>

            {roster && roster.length > 0 ? (
              <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-4 gap-4">
                {roster.map((assignment) => (
                  <div
                    key={assignment.id}
                    className="p-5 rounded-2xl border border-slate-100 bg-slate-50/70 hover:border-sky-200 transition space-y-3"
                  >
                    <div className="flex justify-between items-start">
                      <span className="px-2.5 py-0.5 rounded-full bg-sky-100 text-sky-800 font-mono text-[10px] font-bold">
                        {assignment.roleOnFlight}
                      </span>
                      <span className="font-mono text-[10px] text-slate-400 font-bold">{assignment.employeeId}</span>
                    </div>

                    <div>
                      <h4 className="font-bold text-sm text-slate-900">{assignment.crewName}</h4>
                      <span className="text-[11px] text-slate-500 flex items-center space-x-1 mt-0.5">
                        <Clock className="w-3 h-3 text-slate-400" />
                        <span>Duty: {assignment.dutyDurationMinutes} mins</span>
                      </span>
                    </div>

                    <div className="pt-2 border-t border-slate-200 text-[10px] text-slate-500 space-y-0.5 font-mono">
                      <div>Report: {new Date(assignment.reportTime).toLocaleTimeString([], { hour: '2-digit', minute: '2-digit' })}</div>
                      <div>Release: {new Date(assignment.releaseTime).toLocaleTimeString([], { hour: '2-digit', minute: '2-digit' })}</div>
                    </div>
                  </div>
                ))}
              </div>
            ) : (
              <div className="text-center py-8 text-slate-400 text-xs font-semibold">
                No crew currently rostered to Flight {flightId}. Click "Assign Crew" to dispatch pilots and cabin attendants.
              </div>
            )}
          </div>

          {/* All Airline Flight Crew Directory */}
          <div className="bg-white rounded-3xl p-6 sm:p-8 border border-slate-200 shadow-sm space-y-4">
            <h3 className="text-sm font-bold text-slate-900 flex items-center space-x-2">
              <UserCheck className="w-4 h-4 text-sky-600" />
              <span>Airline Flight Crew Roster Pool & Qualifications</span>
            </h3>

            <div className="overflow-x-auto">
              <table className="w-full text-left text-xs">
                <thead>
                  <tr className="border-b border-slate-200 text-slate-400 uppercase font-bold text-[10px]">
                    <th className="py-2.5">Crew Member</th>
                    <th className="py-2.5">Role</th>
                    <th className="py-2.5">Type Rating</th>
                    <th className="py-2.5">License & Medical</th>
                    <th className="py-2.5">Total Hours</th>
                    <th className="py-2.5">Status</th>
                  </tr>
                </thead>
                <tbody className="divide-y divide-slate-100">
                  {allCrew?.map((member) => (
                    <tr key={member.id} className="hover:bg-slate-50">
                      <td className="py-3">
                        <div className="font-bold text-slate-900">{member.fullName}</div>
                        <div className="font-mono text-[10px] text-slate-400">{member.employeeId}</div>
                      </td>
                      <td className="py-3">
                        <span className="font-mono font-bold text-[11px] text-slate-700">{member.role}</span>
                      </td>
                      <td className="py-3 font-medium text-slate-600 flex items-center space-x-1">
                        <Award className="w-3.5 h-3.5 text-sky-500 flex-shrink-0" />
                        <span>{member.aircraftTypeRating}</span>
                      </td>
                      <td className="py-3">
                        <div className="font-mono text-[10px] text-slate-700">Lic: {member.licenseExpiry}</div>
                        <div className="font-mono text-[10px] text-slate-500">Med: {member.medicalExpiry}</div>
                      </td>
                      <td className="py-3 font-mono font-bold text-slate-900">{member.totalFlightHours} hrs</td>
                      <td className="py-3">
                        <span className="px-2 py-0.5 rounded-full bg-emerald-50 text-emerald-700 font-mono text-[10px] font-bold">
                          ACTIVE
                        </span>
                      </td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
          </div>
        </div>
      )}

      {/* Modal: Assign Crew Member */}
      {showAssignModal && (
        <div className="fixed inset-0 bg-slate-900/60 backdrop-blur-sm z-50 flex items-center justify-center p-4">
          <div className="bg-white rounded-3xl p-6 sm:p-8 max-w-md w-full space-y-6 shadow-2xl">
            <div className="flex justify-between items-center border-b border-slate-100 pb-3">
              <h3 className="font-bold text-slate-900 text-sm">Assign Crew Member to Flight {flightId}</h3>
              <button onClick={() => setShowAssignModal(false)} className="text-slate-400 hover:text-slate-600 font-bold">
                &times;
              </button>
            </div>

            {errorMessage && (
              <div className="p-3 bg-rose-50 border border-rose-200 rounded-xl text-rose-700 text-xs font-semibold flex items-center space-x-2">
                <ShieldAlert className="w-4 h-4 flex-shrink-0" />
                <span>{errorMessage}</span>
              </div>
            )}

            <form onSubmit={handleAssign} className="space-y-4">
              <div>
                <label className="block text-[10px] font-bold uppercase tracking-wider text-slate-500 mb-1">
                  Select Crew Member
                </label>
                <select
                  value={selectedCrewId}
                  onChange={(e) => setSelectedCrewId(Number(e.target.value))}
                  className="w-full px-3 py-2 bg-slate-50 border border-slate-200 rounded-xl text-xs font-bold outline-none focus:border-sky-500"
                >
                  {allCrew?.map((c) => (
                    <option key={c.id} value={c.id}>
                      {c.fullName} ({c.employeeId}) &bull; {c.role} &bull; {c.aircraftTypeRating}
                    </option>
                  ))}
                </select>
              </div>

              <div>
                <label className="block text-[10px] font-bold uppercase tracking-wider text-slate-500 mb-1">
                  Assigned Flight Role
                </label>
                <select
                  value={roleOnFlight}
                  onChange={(e) => setRoleOnFlight(e.target.value as CrewRole)}
                  className="w-full px-3 py-2 bg-slate-50 border border-slate-200 rounded-xl text-xs font-bold outline-none focus:border-sky-500"
                >
                  <option value="CAPTAIN">CAPTAIN - Pilot in Command</option>
                  <option value="FIRST_OFFICER">FIRST_OFFICER - Second in Command</option>
                  <option value="FLIGHT_PURSER">FLIGHT_PURSER - In-Flight Lead</option>
                  <option value="FLIGHT_ATTENDANT">FLIGHT_ATTENDANT - Cabin Crew</option>
                </select>
              </div>

              <div className="p-3 bg-sky-50/70 border border-sky-100 rounded-xl text-[11px] text-sky-900 space-y-1">
                <div className="font-bold flex items-center space-x-1">
                  <Calendar className="w-3.5 h-3.5 text-sky-600" />
                  <span>FAA / EASA FTL Compliance Enforcement:</span>
                </div>
                <p className="text-[10px] text-slate-600">
                  System validates 10-hour rest rule, 14-hour max FDP, valid type rating, and medical clearance before roster entry.
                </p>
              </div>

              <div className="flex justify-end space-x-2 pt-2">
                <button
                  type="button"
                  onClick={() => setShowAssignModal(false)}
                  className="px-4 py-2 text-xs font-bold text-slate-500 hover:text-slate-800"
                >
                  Cancel
                </button>
                <button
                  type="submit"
                  disabled={assignMutation.isPending}
                  className="px-6 py-2 bg-sky-600 hover:bg-sky-500 text-white rounded-xl text-xs font-bold shadow transition"
                >
                  {assignMutation.isPending ? 'Verifying FTL...' : 'Dispatch Crew'}
                </button>
              </div>
            </form>
          </div>
        </div>
      )}
    </div>
  );
};
