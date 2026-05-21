package com.qizhi.pwt.holiday;

import com.qizhi.pwt.holiday.dto.HolidayRequest;
import com.qizhi.pwt.holiday.dto.HolidayResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping(value = "/api/v1/holidays", produces = MediaType.APPLICATION_JSON_VALUE)
@PreAuthorize("hasRole('ADMIN')")
public class HolidayController {

    private final HolidayService holidayService;

    public HolidayController(HolidayService holidayService) {
        this.holidayService = holidayService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public HolidayResponse createHoliday(@Valid @RequestBody HolidayRequest request) {
        return holidayService.createHoliday(request);
    }

    @GetMapping
    public List<HolidayResponse> getHolidays(
            @RequestParam(required = false) Integer year) {
        if (year == null) {
            year = LocalDate.now().getYear();
        }
        return holidayService.getHolidaysByYear(year);
    }

    @GetMapping("/{id}")
    public HolidayResponse getHoliday(@PathVariable Long id) {
        return holidayService.getHolidayById(id);
    }

    @PutMapping("/{id}")
    public HolidayResponse updateHoliday(@PathVariable Long id,
                                          @Valid @RequestBody HolidayRequest request) {
        return holidayService.updateHoliday(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteHoliday(@PathVariable Long id) {
        holidayService.deleteHoliday(id);
    }
}
