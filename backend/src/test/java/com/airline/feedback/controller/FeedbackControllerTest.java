package com.airline.feedback.controller;

import com.airline.feedback.dto.AviationNpsSummaryDto;
import com.airline.feedback.dto.CustomerReviewDto;
import com.airline.feedback.service.FeedbackService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.security.servlet.SecurityAutoConfiguration;
import org.springframework.boot.autoconfigure.security.servlet.SecurityFilterAutoConfiguration;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(
        controllers = FeedbackController.class,
        excludeAutoConfiguration = {
                SecurityAutoConfiguration.class,
                SecurityFilterAutoConfiguration.class
        }
)
@AutoConfigureMockMvc(addFilters = false)
class FeedbackControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private FeedbackService feedbackService;

    @Test
    @DisplayName("GET /api/feedback/flight/1 - Retrieve passenger reviews by flight")
    void testGetReviewsByFlight() throws Exception {
        CustomerReviewDto review = new CustomerReviewDto();
        review.setId(1L);
        review.setOverallRating(5);
        when(feedbackService.getReviewsByFlight(1L)).thenReturn(List.of(review));

        mockMvc.perform(get("/api/feedback/flight/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data[0].overallRating").value(5));
    }

    @Test
    @DisplayName("GET /api/feedback/nps - Retrieve airline NPS summary")
    void testGetAirlineNpsSummary() throws Exception {
        AviationNpsSummaryDto summary = new AviationNpsSummaryDto();
        when(feedbackService.getAirlineNpsSummary()).thenReturn(summary);

        mockMvc.perform(get("/api/feedback/nps"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true));
    }
}
