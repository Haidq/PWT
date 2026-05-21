package com.qizhi.pwt.holiday;

import com.qizhi.pwt.holiday.model.Holiday;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface HolidayRepository extends JpaRepository<Holiday, Long> {

    Optional<Holiday> findByDate(LocalDate date);

    List<Holiday> findByDateBetweenOrderByDateAsc(LocalDate start, LocalDate end);

    boolean existsByDate(LocalDate date);
}
