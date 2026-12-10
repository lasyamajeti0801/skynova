import apiClient from './client';
import {
  ApiResponse,
  CrewMember,
  CreateCrewMemberRequest,
  RosterAssignment,
  AssignCrewRequest,
  FtlComplianceResult,
} from '../types';

export const crewApi = {
  getAllCrewMembers: async (): Promise<CrewMember[]> => {
    const response = await apiClient.get<ApiResponse<CrewMember[]>>('/crew');
    return response.data.data;
  },

  getCrewMemberById: async (id: number): Promise<CrewMember> => {
    const response = await apiClient.get<ApiResponse<CrewMember>>(`/crew/${id}`);
    return response.data.data;
  },

  createCrewMember: async (payload: CreateCrewMemberRequest): Promise<CrewMember> => {
    const response = await apiClient.post<ApiResponse<CrewMember>>('/crew', payload);
    return response.data.data;
  },

  getRosterByFlight: async (flightId: number): Promise<RosterAssignment[]> => {
    const response = await apiClient.get<ApiResponse<RosterAssignment[]>>(`/roster/flight/${flightId}`);
    return response.data.data;
  },

  assignCrewToFlight: async (payload: AssignCrewRequest): Promise<RosterAssignment> => {
    const response = await apiClient.post<ApiResponse<RosterAssignment>>('/roster/assign', payload);
    return response.data.data;
  },

  checkFtl: async (crewMemberId: number, flightId: number): Promise<FtlComplianceResult> => {
    const response = await apiClient.get<ApiResponse<FtlComplianceResult>>(
      `/roster/check-ftl?crewMemberId=${crewMemberId}&flightId=${flightId}`
    );
    return response.data.data;
  },
};
