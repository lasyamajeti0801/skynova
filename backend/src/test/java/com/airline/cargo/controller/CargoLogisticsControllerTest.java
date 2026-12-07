package com.airline.cargo.controller;

import com.airline.cargo.dto.AirWaybillDto;
import com.airline.cargo.dto.UnitLoadDeviceDto;
import com.airline.cargo.service.CargoLogisticsService;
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
        controllers = CargoLogisticsController.class,
        excludeAutoConfiguration = {
                SecurityAutoConfiguration.class,
                SecurityFilterAutoConfiguration.class
        }
)
@AutoConfigureMockMvc(addFilters = false)
class CargoLogisticsControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private CargoLogisticsService cargoService;

    @Test
    @DisplayName("GET /api/cargo/awb/176-12345675 - Lookup air waybill by number")
    void testGetAwbByNumber() throws Exception {
        AirWaybillDto dto = new AirWaybillDto();
        dto.setId(1L);
        dto.setAwbNumber("176-12345675");
        when(cargoService.getAwbByNumber("176-12345675")).thenReturn(dto);

        mockMvc.perform(get("/api/cargo/awb/176-12345675"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.awbNumber").value("176-12345675"));
    }

    @Test
    @DisplayName("GET /api/cargo/ulds/airport/1 - List airport ULD containers")
    void testGetUldsByAirport() throws Exception {
        UnitLoadDeviceDto uld = new UnitLoadDeviceDto();
        uld.setId(1L);
        uld.setUldCode("AKE12345SN");
        when(cargoService.getUldsByAirport(1L)).thenReturn(List.of(uld));

        mockMvc.perform(get("/api/cargo/ulds/airport/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data[0].uldCode").value("AKE12345SN"));
    }
}
