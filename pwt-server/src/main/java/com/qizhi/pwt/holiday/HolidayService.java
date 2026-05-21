package com.qizhi.pwt.holiday;

import com.qizhi.pwt.common.exception.ConflictException;
import com.qizhi.pwt.common.exception.ResourceNotFoundException;
import com.qizhi.pwt.holiday.dto.HolidayRequest;
import com.qizhi.pwt.holiday.dto.HolidayResponse;
import com.qizhi.pwt.holiday.model.Holiday;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
@Transactional
public class HolidayService {

    private final HolidayRepository holidayRepository;

    public HolidayService(HolidayRepository holidayRepository) {
        this.holidayRepository = holidayRepository;
    }

    public HolidayResponse createHoliday(HolidayRequest request) {
        if (holidayRepository.existsByDate(request.getDate())) {
            throw new ConflictException("Holiday already exists for this date");
        }
        try {
            Holiday holiday = new Holiday(request.getDate(), request.getName(), request.getType());
            return toResponse(holidayRepository.save(holiday));
        } catch (DataIntegrityViolationException e) {
            throw new ConflictException("Holiday already exists for this date");
        }
    }

    @Transactional(readOnly = true)
    public List<HolidayResponse> getHolidaysByYear(int year) {
        LocalDate start = LocalDate.of(year, 1, 1);
        LocalDate end = LocalDate.of(year, 12, 31);
        return holidayRepository.findByDateBetweenOrderByDateAsc(start, end).stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public HolidayResponse getHolidayById(Long id) {
        return holidayRepository.findById(id)
                .map(this::toResponse)
                .orElseThrow(() -> new ResourceNotFoundException("Holiday", id));
    }

    public HolidayResponse updateHoliday(Long id, HolidayRequest request) {
        Holiday holiday = holidayRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Holiday", id));
        // If date is changed to a different date that already exists, conflict
        if (!holiday.getDate().equals(request.getDate())
                && holidayRepository.existsByDate(request.getDate())) {
            throw new ConflictException("Holiday already exists for this date");
        }
        holiday.setDate(request.getDate());
        holiday.setName(request.getName());
        holiday.setType(request.getType());
        try {
            return toResponse(holidayRepository.save(holiday));
        } catch (DataIntegrityViolationException e) {
            throw new ConflictException("Holiday already exists for this date");
        }
    }

    public void deleteHoliday(Long id) {
        Holiday holiday = holidayRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Holiday", id));
        holidayRepository.delete(holiday);
    }

    private HolidayResponse toResponse(Holiday holiday) {
        return new HolidayResponse(
                holiday.getId(),
                holiday.getDate(),
                holiday.getName(),
                holiday.getType(),
                holiday.getCreatedAt(),
                holiday.getUpdatedAt()
        );
    }
}
