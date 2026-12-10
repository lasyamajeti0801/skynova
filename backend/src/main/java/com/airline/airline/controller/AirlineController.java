package com.airline.airline.controller;

import com.airline.airline.dto.AirlineBranchDto;
import com.airline.airline.dto.AirlineDto;
import com.airline.airline.dto.CreateAirlineRequest;
import com.airline.airline.service.AirlineService;
import com.airline.common.dto.ApiResponse;
import com.airline.common.dto.PageResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/airlines")
@Tag(name = "Airline Management", description = "Endpoints for managing airline carriers, operating branches, and fleets")
public class AirlineController {

    private final AirlineService airlineService;

    public AirlineController(AirlineService airlineService) {
        this.airlineService = airlineService;
    }

    @GetMapping
    @Operation(summary = "Get paginated list of airlines")
    public ResponseEntity<ApiResponse<PageResponse<AirlineDto>>> getAllAirlines(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "name") String sortBy) {
        PageResponse<AirlineDto> response = airlineService.getAllAirlines(PageRequest.of(page, size, Sort.by(sortBy)));
        return ResponseEntity.ok(ApiResponse.ok(response));
    }

    @GetMapping("/search")
    @Operation(summary = "Search airlines by code, name, or country")
    public ResponseEntity<ApiResponse<PageResponse<AirlineDto>>> searchAirlines(
            @RequestParam String query,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "15") int size) {
        PageResponse<AirlineDto> response = airlineService.searchAirlines(query, PageRequest.of(page, size));
        return ResponseEntity.ok(ApiResponse.ok(response));
    }

    @GetMapping("/{iataCode}")
    @Operation(summary = "Get airline profile by 2-character IATA code (e.g. SF)")
    public ResponseEntity<ApiResponse<AirlineDto>> getAirlineByIata(@PathVariable String iataCode) {
        AirlineDto airline = airlineService.getAirlineByIata(iataCode);
        return ResponseEntity.ok(ApiResponse.ok(airline));
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'AIRLINE_ADMIN')")
    @Operation(summary = "Register a new commercial carrier airline")
    public ResponseEntity<ApiResponse<AirlineDto>> createAirline(
            @Valid @RequestBody CreateAirlineRequest request) {
        AirlineDto created = airlineService.createAirline(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.created("Airline registered successfully", created));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'AIRLINE_ADMIN')")
    @Operation(summary = "Update airline details")
    public ResponseEntity<ApiResponse<AirlineDto>> updateAirline(
            @PathVariable Long id,
            @Valid @RequestBody CreateAirlineRequest request) {
        AirlineDto updated = airlineService.updateAirline(id, request);
        return ResponseEntity.ok(ApiResponse.ok("Airline updated successfully", updated));
    }

    @GetMapping("/{id}/branches")
    @Operation(summary = "List airport station hub branches for an airline")
    public ResponseEntity<ApiResponse<List<AirlineBranchDto>>> getBranches(@PathVariable Long id) {
        List<AirlineBranchDto> branches = airlineService.getBranchesByAirline(id);
        return ResponseEntity.ok(ApiResponse.ok(branches));
    }

    @PostMapping("/{id}/branches")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'AIRLINE_ADMIN')")
    @Operation(summary = "Establish an airline branch/station at an airport")
    public ResponseEntity<ApiResponse<AirlineBranchDto>> createBranch(
            @PathVariable Long id,
            @RequestParam Long airportId,
            @RequestParam(required = false) String phone,
            @RequestParam(required = false) String email,
            @RequestParam(required = false) String manager) {
        AirlineBranchDto created = airlineService.createBranch(id, airportId, phone, email, manager);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.created("Airline branch established", created));
    }
}
