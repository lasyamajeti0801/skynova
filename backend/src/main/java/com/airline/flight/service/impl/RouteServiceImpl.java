package com.airline.flight.service.impl;

import com.airline.airline.entity.Airline;
import com.airline.airline.repository.AirlineRepository;
import com.airline.airport.entity.Airport;
import com.airline.airport.repository.AirportRepository;
import com.airline.audit.service.AuditService;
import com.airline.common.dto.PageResponse;
import com.airline.exception.BusinessRuleException;
import com.airline.exception.ConflictException;
import com.airline.exception.ResourceNotFoundException;
import com.airline.flight.dto.CreateRouteRequest;
import com.airline.flight.dto.RouteDto;
import com.airline.flight.entity.Route;
import com.airline.flight.enums.RouteStatus;
import com.airline.flight.repository.RouteRepository;
import com.airline.flight.service.RouteService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class RouteServiceImpl implements RouteService {

    private final RouteRepository routeRepository;
    private final AirlineRepository airlineRepository;
    private final AirportRepository airportRepository;
    private final AuditService auditService;

    public RouteServiceImpl(
            RouteRepository routeRepository,
            AirlineRepository airlineRepository,
            AirportRepository airportRepository,
            AuditService auditService) {
        this.routeRepository = routeRepository;
        this.airlineRepository = airlineRepository;
        this.airportRepository = airportRepository;
        this.auditService = auditService;
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<RouteDto> getAllRoutes(Pageable pageable) {
        Page<RouteDto> page = routeRepository.findAll(pageable).map(this::toRouteDto);
        return PageResponse.from(page);
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<RouteDto> searchRoutes(String query, Pageable pageable) {
        Page<RouteDto> page = routeRepository.searchRoutes(query, pageable).map(this::toRouteDto);
        return PageResponse.from(page);
    }

    @Override
    @Transactional(readOnly = true)
    public RouteDto getRouteById(Long id) {
        Route route = routeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Route", "id", id));
        return toRouteDto(route);
    }

    @Override
    @Transactional(readOnly = true)
    public List<RouteDto> getRoutesByAirline(Long airlineId) {
        return routeRepository.findByAirlineId(airlineId).stream()
                .map(this::toRouteDto)
                .toList();
    }

    @Override
    @Transactional
    public RouteDto createRoute(CreateRouteRequest request) {
        if (request.getOriginAirportId().equals(request.getDestinationAirportId())) {
            throw new BusinessRuleException("Origin airport and destination airport cannot be identical");
        }

        Airline airline = airlineRepository.findById(request.getAirlineId())
                .orElseThrow(() -> new ResourceNotFoundException("Airline", "id", request.getAirlineId()));
        Airport origin = airportRepository.findById(request.getOriginAirportId())
                .orElseThrow(() -> new ResourceNotFoundException("Airport", "id", request.getOriginAirportId()));
        Airport destination = airportRepository.findById(request.getDestinationAirportId())
                .orElseThrow(() -> new ResourceNotFoundException("Airport", "id", request.getDestinationAirportId()));

        if (routeRepository.existsByAirlineIdAndOriginAirportIdAndDestinationAirportId(
                airline.getId(), origin.getId(), destination.getId())) {
            throw new ConflictException("Route " + origin.getIataCode() + " -> " + destination.getIataCode() +
                    " already exists for " + airline.getName());
        }

        Route route = new Route(airline, origin, destination, request.getDistanceKm(), request.getEstimatedDurationMinutes());
        Route saved = routeRepository.save(route);

        auditService.logAction(
                "CREATE_ROUTE",
                "Route",
                saved.getId().toString(),
                null,
                "Created flight route " + origin.getIataCode() + " -> " + destination.getIataCode() + " (" + airline.getIataCode() + ")",
                null,
                null
        );

        return toRouteDto(saved);
    }

    @Override
    @Transactional
    public void updateRouteStatus(Long id, RouteStatus status) {
        Route route = routeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Route", "id", id));

        route.setStatus(status);
        routeRepository.save(route);
    }

    private RouteDto toRouteDto(Route route) {
        return new RouteDto(
                route.getId(),
                route.getAirline().getId(),
                route.getAirline().getName(),
                route.getAirline().getIataCode(),
                route.getOriginAirport().getId(),
                route.getOriginAirport().getIataCode(),
                route.getOriginAirport().getCity(),
                route.getDestinationAirport().getId(),
                route.getDestinationAirport().getIataCode(),
                route.getDestinationAirport().getCity(),
                route.getDistanceKm(),
                route.getEstimatedDurationMinutes(),
                route.getStatus()
        );
    }
}
