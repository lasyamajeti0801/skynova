package com.airline.crew.controller;

import com.airline.common.dto.ApiResponse;
import com.airline.crew.dto.CreateCrewMemberRequest;
import com.airline.crew.dto.CrewMemberDto;
import com.airline.crew.service.CrewRosteringService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/crew")
@Tag(name = "Flight Crew Management", description = "Endpoints for managing pilots, cabin crew, and qualifications")
public class CrewController {

    private final CrewRosteringService crewService;

    public CrewController(CrewRosteringService crewService) {
        this.crewService = crewService;
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'FLIGHT_OPS_MANAGER')")
    @Operation(summary = "Enroll a new flight crew member or pilot with license and type ratings")
    public ResponseEntity<ApiResponse<CrewMemberDto>> createCrewMember(
            @Valid @RequestBody CreateCrewMemberRequest request) {
        CrewMemberDto crew = crewService.createCrewMember(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.created("Crew member enrolled successfully", crew));
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'FLIGHT_OPS_MANAGER', 'GROUND_STAFF')")
    @Operation(summary = "Get all active airline flight crew members")
    public ResponseEntity<ApiResponse<List<CrewMemberDto>>> getAllCrewMembers() {
        List<CrewMemberDto> list = crewService.getAllCrewMembers();
        return ResponseEntity.ok(ApiResponse.ok(list));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'FLIGHT_OPS_MANAGER', 'GROUND_STAFF')")
    @Operation(summary = "Get crew member profile by ID")
    public ResponseEntity<ApiResponse<CrewMemberDto>> getCrewMemberById(@PathVariable Long id) {
        CrewMemberDto crew = crewService.getCrewMemberById(id);
        return ResponseEntity.ok(ApiResponse.ok(crew));
    }
}
