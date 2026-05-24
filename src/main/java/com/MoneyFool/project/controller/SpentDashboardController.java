package com.MoneyFool.project.controller;

import com.MoneyFool.project.dto.spent_dashboard_dtos.SpentByCategoryDTO;
import com.MoneyFool.project.dto.spent_dashboard_dtos.SpentMonthlyDTO;
import com.MoneyFool.project.dto.spent_dashboard_dtos.SpentSummaryDTO;
import com.MoneyFool.project.service.SpentDashboardService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.List;

@RestController
@RequestMapping("/api/spent/dashboard")
public class SpentDashboardController {

    private final SpentDashboardService service;

    public SpentDashboardController(SpentDashboardService service) {
        this.service = service;
    }

    @GetMapping("/summary")
    public ResponseEntity<SpentSummaryDTO> getSummary(
            @RequestParam(required = false) String from,
            @RequestParam(required = false) String to) {
        return ResponseEntity.ok(service.getSummary(parseYM(from), parseYM(to)));
    }

    @GetMapping("/monthly")
    public ResponseEntity<List<SpentMonthlyDTO>> getMonthly(
            @RequestParam(defaultValue = "6") int months,
            @RequestParam(required = false) String from,
            @RequestParam(required = false) String to) {
        return ResponseEntity.ok(service.getMonthly(months, parseYM(from), parseYM(to)));
    }

    @GetMapping("/by-category")
    public ResponseEntity<List<SpentByCategoryDTO>> getByCategory(
            @RequestParam(defaultValue = "false") boolean currentMonth,
            @RequestParam(required = false) String from,
            @RequestParam(required = false) String to) {
        return ResponseEntity.ok(service.getByCategory(currentMonth, parseYM(from), parseYM(to)));
    }


    private static final DateTimeFormatter YM_FMT = DateTimeFormatter.ofPattern("yyyy-MM");

    private YearMonth parseYM(String s) {
        if (s == null || s.isBlank()) return null;
        return YearMonth.parse(s, YM_FMT);
    }
}
