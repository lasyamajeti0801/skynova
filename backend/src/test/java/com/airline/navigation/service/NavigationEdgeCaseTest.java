package com.airline.navigation.service;

import com.airline.navigation.service.impl.NavigationProcedureServiceImpl;
import com.airline.exception.ResourceNotFoundException;
import com.airline.navigation.repository.NavigationProcedureRepository;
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
class NavigationEdgeCaseTest {

    @Mock
    private NavigationProcedureRepository procedureRepository;

    @InjectMocks
    private NavigationProcedureServiceImpl navigationProcedureService;

    @Test
    @DisplayName("Should throw ResourceNotFoundException when record does not exist")
    void testMissingEntityThrowsNotFound() {
        when(procedureRepository.findById(505L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> navigationProcedureService.getProcedureById(505L));
    }
}
