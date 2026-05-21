package com.qizhi.pwt.holiday;

import com.qizhi.pwt.common.exception.GlobalExceptionHandler;
import com.qizhi.pwt.holiday.dto.HolidayRequest;
import com.qizhi.pwt.holiday.dto.HolidayResponse;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.time.LocalDate;
import java.util.List;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
class HolidayControllerTest {

    private MockMvc mockMvc;

    @Mock
    private HolidayService holidayService;

    @InjectMocks
    private HolidayController holidayController;

    private final ObjectMapper objectMapper = new ObjectMapper()
            .registerModule(new JavaTimeModule());

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders
                .standaloneSetup(holidayController)
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    @AfterEach
    void tearDown() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void createHoliday_shouldReturn201() throws Exception {
        HolidayRequest request = new HolidayRequest(LocalDate.of(2026, 10, 1), "National Day", "PUBLIC");
        HolidayResponse response = new HolidayResponse(1L, LocalDate.of(2026, 10, 1), "National Day", "PUBLIC", null, null);

        when(holidayService.createHoliday(any())).thenReturn(response);

        mockMvc.perform(post("/api/v1/holidays")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1L))
                .andExpect(jsonPath("$.name").value("National Day"));
    }

    @Test
    void getHolidays_shouldReturn200() throws Exception {
        HolidayResponse response = new HolidayResponse(1L, LocalDate.of(2026, 10, 1), "National Day", "PUBLIC", null, null);
        when(holidayService.getHolidaysByYear(2026)).thenReturn(List.of(response));

        mockMvc.perform(get("/api/v1/holidays")
                        .param("year", "2026"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].name").value("National Day"));
    }

    @Test
    void getHolidays_defaultsToCurrentYear() throws Exception {
        when(holidayService.getHolidaysByYear(LocalDate.now().getYear())).thenReturn(List.of());

        mockMvc.perform(get("/api/v1/holidays"))
                .andExpect(status().isOk());
    }

    @Test
    void getHolidayById_shouldReturn200() throws Exception {
        HolidayResponse response = new HolidayResponse(1L, LocalDate.of(2026, 10, 1), "National Day", "PUBLIC", null, null);
        when(holidayService.getHolidayById(1L)).thenReturn(response);

        mockMvc.perform(get("/api/v1/holidays/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("National Day"));
    }

    @Test
    void updateHoliday_shouldReturn200() throws Exception {
        HolidayRequest request = new HolidayRequest(LocalDate.of(2026, 10, 1), "Updated Day", "COMPANY");
        HolidayResponse response = new HolidayResponse(1L, LocalDate.of(2026, 10, 1), "Updated Day", "COMPANY", null, null);

        when(holidayService.updateHoliday(eq(1L), any())).thenReturn(response);

        mockMvc.perform(put("/api/v1/holidays/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Updated Day"))
                .andExpect(jsonPath("$.type").value("COMPANY"));
    }

    @Test
    void deleteHoliday_shouldReturn204() throws Exception {
        doNothing().when(holidayService).deleteHoliday(1L);

        mockMvc.perform(delete("/api/v1/holidays/1"))
                .andExpect(status().isNoContent());
    }

    @Test
    void createHoliday_missingName_shouldReturn400() throws Exception {
        String invalidRequest = "{\"date\": \"2026-10-01\", \"type\": \"PUBLIC\"}";

        mockMvc.perform(post("/api/v1/holidays")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalidRequest))
                .andExpect(status().isBadRequest());
    }

    @Test
    void createHoliday_invalidType_shouldReturn400() throws Exception {
        String invalidRequest = "{\"date\": \"2026-10-01\", \"name\": \"Test\", \"type\": \"INVALID\"}";

        mockMvc.perform(post("/api/v1/holidays")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalidRequest))
                .andExpect(status().isBadRequest());
    }

    @Test
    void createHoliday_missingDate_shouldReturn400() throws Exception {
        String invalidRequest = "{\"name\": \"Test\", \"type\": \"PUBLIC\"}";

        mockMvc.perform(post("/api/v1/holidays")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalidRequest))
                .andExpect(status().isBadRequest());
    }
}
