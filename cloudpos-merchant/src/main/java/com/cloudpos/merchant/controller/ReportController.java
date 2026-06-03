package com.cloudpos.merchant.controller;

import com.cloudpos.common.result.Result;
import com.cloudpos.merchant.service.ReportService;
import com.cloudpos.merchant.vo.DailyTrendResponse;
import com.cloudpos.merchant.vo.MemberAnalysisResponse;
import com.cloudpos.merchant.vo.ProductRankingResponse;
import com.cloudpos.merchant.vo.ReportOverviewResponse;
import java.time.LocalDate;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/report")
@RequiredArgsConstructor
public class ReportController {

    private final ReportService reportService;

    @GetMapping("/overview")
    @PreAuthorize("hasAuthority('report:view')")
    public Result<ReportOverviewResponse> overview(
        @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate startDate,
        @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate endDate) {
        return Result.success(reportService.overview(startDate, endDate));
    }

    @GetMapping("/product-ranking")
    @PreAuthorize("hasAuthority('report:view')")
    public Result<List<ProductRankingResponse>> productRanking(
        @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate startDate,
        @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate endDate,
        @RequestParam(required = false) Integer limit) {
        return Result.success(reportService.productRanking(startDate, endDate, limit));
    }

    @GetMapping("/daily-trend")
    @PreAuthorize("hasAuthority('report:view')")
    public Result<List<DailyTrendResponse>> dailyTrend(
        @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate startDate,
        @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate endDate) {
        return Result.success(reportService.dailyTrend(startDate, endDate));
    }

    @GetMapping("/member-analysis")
    @PreAuthorize("hasAuthority('report:view')")
    public Result<MemberAnalysisResponse> memberAnalysis() {
        return Result.success(reportService.memberAnalysis());
    }
}
