package com.airline.flight.service;

import com.airline.flight.service.impl.RouteServiceImpl;
import com.airline.exception.ResourceNotFoundException;
import com.airline.flight.repository.RouteRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RouteServiceEdgeCaseTest {

    @Mock
    private RouteRepository routeRepository;

    @InjectMocks
    private RouteServiceImpl routeService;

    @Test
    @DisplayName("Should throw ResourceNotFoundException when record does not exist")
    void testMissingEntityThrowsNotFound() {
        when(routeRepository.findById(7777L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> routeService.getRouteById(7777L));
    }
}
