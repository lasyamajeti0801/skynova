package com.airline.crew.service;

import com.airline.crew.service.impl.CrewRosteringServiceImpl;
import com.airline.exception.ResourceNotFoundException;
import com.airline.crew.repository.CrewMemberRepository;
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
class CrewRosteringEdgeCaseTest {

    @Mock
    private CrewMemberRepository crewRepository;

    @InjectMocks
    private CrewRosteringServiceImpl crewRosteringService;

    @Test
    @DisplayName("Should throw ResourceNotFoundException when record does not exist")
    void testMissingEntityThrowsNotFound() {
        when(crewRepository.findById(999L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> crewRosteringService.getCrewMemberById(999L));
    }
}
