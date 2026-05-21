package com.qizhi.pwt.holiday;

import com.qizhi.pwt.common.exception.ConflictException;
import com.qizhi.pwt.common.exception.ResourceNotFoundException;
import com.qizhi.pwt.holiday.dto.HolidayRequest;
import com.qizhi.pwt.holiday.dto.HolidayResponse;
import com.qizhi.pwt.holiday.model.Holiday;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class HolidayServiceTest {

    @Mock
    private HolidayRepository holidayRepository;

    private HolidayService holidayService;

    @BeforeEach
    void setUp() {
        holidayService = new HolidayService(holidayRepository);
    }

    @Test
    void createHoliday_shouldSaveAndReturnResponse() {
        HolidayRequest request = new HolidayRequest(LocalDate.of(2026, 10, 1), "National Day", "PUBLIC");
        when(holidayRepository.existsByDate(LocalDate.of(2026, 10, 1))).thenReturn(false);
        when(holidayRepository.save(any(Holiday.class))).thenAnswer(invocation -> {
            Holiday h = invocation.getArgument(0);
            h.setId(1L);
            return h;
        });

        HolidayResponse response = holidayService.createHoliday(request);

        assertEquals(1L, response.getId());
        assertEquals(LocalDate.of(2026, 10, 1), response.getDate());
        assertEquals("National Day", response.getName());
        assertEquals("PUBLIC", response.getType());
        verify(holidayRepository).save(any(Holiday.class));
    }

    @Test
    void createHoliday_duplicateDate_shouldThrowConflict() {
        HolidayRequest request = new HolidayRequest(LocalDate.of(2026, 10, 1), "National Day", "PUBLIC");
        when(holidayRepository.existsByDate(LocalDate.of(2026, 10, 1))).thenReturn(true);

        assertThrows(ConflictException.class, () -> holidayService.createHoliday(request));
        verify(holidayRepository, never()).save(any(Holiday.class));
    }

    @Test
    void getHolidaysByYear_shouldReturnHolidaysInRange() {
        Holiday holiday = new Holiday(LocalDate.of(2026, 10, 1), "National Day", "PUBLIC");
        holiday.setId(1L);
        when(holidayRepository.findByDateBetweenOrderByDateAsc(LocalDate.of(2026, 1, 1), LocalDate.of(2026, 12, 31)))
                .thenReturn(List.of(holiday));

        List<HolidayResponse> responses = holidayService.getHolidaysByYear(2026);

        assertEquals(1, responses.size());
        assertEquals("National Day", responses.get(0).getName());
    }

    @Test
    void getHolidaysByYear_emptyYear_shouldReturnEmptyList() {
        when(holidayRepository.findByDateBetweenOrderByDateAsc(any(), any())).thenReturn(List.of());

        List<HolidayResponse> responses = holidayService.getHolidaysByYear(2027);

        assertTrue(responses.isEmpty());
    }

    @Test
    void getHolidayById_shouldReturnResponse() {
        Holiday holiday = new Holiday(LocalDate.of(2026, 10, 1), "National Day", "PUBLIC");
        holiday.setId(1L);
        when(holidayRepository.findById(1L)).thenReturn(Optional.of(holiday));

        HolidayResponse response = holidayService.getHolidayById(1L);

        assertEquals("National Day", response.getName());
    }

    @Test
    void getHolidayById_notFound_shouldThrow() {
        when(holidayRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> holidayService.getHolidayById(99L));
    }

    @Test
    void updateHoliday_shouldModifyAndReturn() {
        Holiday holiday = new Holiday(LocalDate.of(2026, 10, 1), "National Day", "PUBLIC");
        holiday.setId(1L);
        HolidayRequest request = new HolidayRequest(LocalDate.of(2026, 10, 2), "Adjusted Day", "COMPANY");

        when(holidayRepository.findById(1L)).thenReturn(Optional.of(holiday));
        when(holidayRepository.existsByDate(LocalDate.of(2026, 10, 2))).thenReturn(false);
        when(holidayRepository.save(any(Holiday.class))).thenAnswer(invocation -> invocation.getArgument(0));

        HolidayResponse response = holidayService.updateHoliday(1L, request);

        assertEquals(LocalDate.of(2026, 10, 2), response.getDate());
        assertEquals("Adjusted Day", response.getName());
        assertEquals("COMPANY", response.getType());
    }

    @Test
    void updateHoliday_sameDate_shouldNotConflict() {
        Holiday holiday = new Holiday(LocalDate.of(2026, 10, 1), "National Day", "PUBLIC");
        holiday.setId(1L);
        HolidayRequest request = new HolidayRequest(LocalDate.of(2026, 10, 1), "Updated Name", "PUBLIC");

        when(holidayRepository.findById(1L)).thenReturn(Optional.of(holiday));
        when(holidayRepository.save(any(Holiday.class))).thenAnswer(invocation -> invocation.getArgument(0));

        HolidayResponse response = holidayService.updateHoliday(1L, request);

        assertEquals("Updated Name", response.getName());
        // existsByDate should NOT be called since date didn't change
        verify(holidayRepository, never()).existsByDate(any());
    }

    @Test
    void updateHoliday_dateConflict_shouldThrow() {
        Holiday holiday = new Holiday(LocalDate.of(2026, 10, 1), "National Day", "PUBLIC");
        holiday.setId(1L);
        HolidayRequest request = new HolidayRequest(LocalDate.of(2026, 10, 5), "Moved Day", "PUBLIC");

        when(holidayRepository.findById(1L)).thenReturn(Optional.of(holiday));
        when(holidayRepository.existsByDate(LocalDate.of(2026, 10, 5))).thenReturn(true);

        assertThrows(ConflictException.class, () -> holidayService.updateHoliday(1L, request));
        verify(holidayRepository, never()).save(any(Holiday.class));
    }

    @Test
    void updateHoliday_notFound_shouldThrow() {
        when(holidayRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class,
                () -> holidayService.updateHoliday(99L, new HolidayRequest(LocalDate.now(), "Test", "PUBLIC")));
    }

    @Test
    void deleteHoliday_shouldRemove() {
        Holiday holiday = new Holiday(LocalDate.of(2026, 10, 1), "National Day", "PUBLIC");
        holiday.setId(1L);
        when(holidayRepository.findById(1L)).thenReturn(Optional.of(holiday));

        holidayService.deleteHoliday(1L);

        verify(holidayRepository).delete(holiday);
    }

    @Test
    void deleteHoliday_notFound_shouldThrow() {
        when(holidayRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> holidayService.deleteHoliday(99L));
        verify(holidayRepository, never()).delete(any());
    }
}
