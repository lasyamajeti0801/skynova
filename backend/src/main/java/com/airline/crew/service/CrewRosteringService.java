package com.airline.crew.service;

import com.airline.crew.dto.AssignCrewRequest;
import com.airline.crew.dto.CreateCrewMemberRequest;
import com.airline.crew.dto.CrewMemberDto;
import com.airline.crew.dto.FtlComplianceResultDto;
import com.airline.crew.dto.RosterAssignmentDto;

import java.util.List;

public interface CrewRosteringService {

    CrewMemberDto createCrewMember(CreateCrewMemberRequest request);

    List<CrewMemberDto> getAllCrewMembers();

    CrewMemberDto getCrewMemberById(Long id);

    FtlComplianceResultDto checkFtlCompliance(Long crewMemberId, Long flightId);

    RosterAssignmentDto assignCrewToFlight(AssignCrewRequest request);

    List<RosterAssignmentDto> getRosterByFlight(Long flightId);

    List<RosterAssignmentDto> getRosterByCrewMember(Long crewMemberId);
}
