package com.qizhi.pwt.report;

import com.qizhi.pwt.common.exception.ResourceNotFoundException;
import com.qizhi.pwt.user.UserRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.CacheControl;
import org.springframework.http.HttpHeaders;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.concurrent.TimeUnit;

@RestController
@RequestMapping("/api/v1/reports")
@Tag(name = "Reports", description = "Time data export in CSV or Excel format")
public class ReportController {

    private final ReportService reportService;
    private final UserRepository userRepository;

    public ReportController(ReportService reportService, UserRepository userRepository) {
        this.reportService = reportService;
        this.userRepository = userRepository;
    }

    @GetMapping("/export")
    @PreAuthorize("hasRole('PM') or hasRole('PMO') or hasRole('ADMIN')")
    @Operation(summary = "Export time entries",
               description = "Export filtered time entries in CSV or XLSX format. " +
                       "PMO/Admin sees all data; PM sees only managed projects.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "File generated successfully"),
        @ApiResponse(responseCode = "400", description = "Invalid parameters"),
        @ApiResponse(responseCode = "403", description = "Access denied")
    })
    public void export(
            @RequestParam String format,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateFrom,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateTo,
            @RequestParam(required = false) Long projectId,
            @RequestParam(required = false) Long userId,
            @AuthenticationPrincipal UserDetails userDetails,
            HttpServletResponse response) throws Exception {

        if (dateFrom.isAfter(dateTo)) {
            response.sendError(400, "dateFrom must not be after dateTo");
            return;
        }

        LocalDate maxRange = dateFrom.plusDays(365);
        if (dateTo.isAfter(maxRange)) {
            response.sendError(400, "Date range must not exceed 365 days");
            return;
        }

        if (!"csv".equalsIgnoreCase(format) && !"xlsx".equalsIgnoreCase(format)) {
            response.sendError(400, "Invalid format. Supported: csv, xlsx");
            return;
        }

        var user = userRepository.findByUsername(userDetails.getUsername())
                .orElseThrow(() -> new ResourceNotFoundException("User", userDetails.getUsername()));

        String filename = "time-entries-" + dateFrom.format(DateTimeFormatter.ISO_LOCAL_DATE)
                + "-to-" + dateTo.format(DateTimeFormatter.ISO_LOCAL_DATE)
                + "." + format.toLowerCase();

        response.setHeader(HttpHeaders.CACHE_CONTROL, CacheControl.noCache().mustRevalidate()
                .cachePrivate().getHeaderValue());
        response.setHeader(HttpHeaders.PRAGMA, "no-cache");
        response.setHeader(HttpHeaders.EXPIRES, "0");

        try {
            if ("csv".equalsIgnoreCase(format)) {
                response.setContentType("text/csv");
                response.setHeader(HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename*=UTF-8''" + URLEncoder.encode(filename, StandardCharsets.UTF_8));
                reportService.exportCsv(dateFrom, dateTo, projectId, userId, user, response.getOutputStream());
            } else {
                response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
                response.setHeader(HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename*=UTF-8''" + URLEncoder.encode(filename, StandardCharsets.UTF_8));
                reportService.exportXlsx(dateFrom, dateTo, projectId, userId, user, response.getOutputStream());
            }
        } catch (Exception e) {
            response.reset();
            response.sendError(500, "Export generation failed: " + e.getMessage());
        }
    }
}
