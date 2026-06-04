package com.cloudpos.merchant.controller;

import com.cloudpos.common.result.Result;
import com.cloudpos.framework.annotation.RequirePackageFeature;
import com.cloudpos.framework.tenant.PackageFeatureCodes;
import com.cloudpos.merchant.service.ReportService;
import com.cloudpos.merchant.vo.DailyTrendResponse;
import com.cloudpos.merchant.vo.MemberAnalysisResponse;
import com.cloudpos.merchant.vo.ProductRankingResponse;
import com.cloudpos.merchant.vo.ReportOverviewResponse;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import java.time.LocalDate;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * Business reporting API used by the merchant administration console.
 */
@Api(tags = "经营报表")
@RestController
@RequestMapping("/api/report")
@RequiredArgsConstructor
public class ReportController {

    private final ReportService reportService;

    /**
     * Returns the overview metrics used by the merchant dashboard and report landing page.
     *
     * @param startDate optional inclusive start date
     * @param endDate optional inclusive end date
     * @return overview metrics
     */
    @ApiOperation("查询经营总览")
    @GetMapping("/overview")
    @PreAuthorize("hasAuthority('report:view')")
    @RequirePackageFeature(anyOf = {
        PackageFeatureCodes.MERCHANT_DASHBOARD,
        PackageFeatureCodes.REPORT_VIEW
    })
    public Result<ReportOverviewResponse> overview(
        @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate startDate,
        @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate endDate) {
        return Result.success(reportService.overview(startDate, endDate));
    }

    /**
     * Returns product sales rankings within the requested date range.
     *
     * @param startDate optional inclusive start date
     * @param endDate optional inclusive end date
     * @param limit optional number of rows to return
     * @return ranked product list
     */
    @ApiOperation("查询商品销售排行")
    @GetMapping("/product-ranking")
    @PreAuthorize("hasAuthority('report:view')")
    @RequirePackageFeature(allOf = PackageFeatureCodes.REPORT_VIEW)
    public Result<List<ProductRankingResponse>> productRanking(
        @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate startDate,
        @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate endDate,
        @RequestParam(required = false) Integer limit) {
        return Result.success(reportService.productRanking(startDate, endDate, limit));
    }

    /**
     * Returns daily revenue and order trend data within the requested date range.
     *
     * @param startDate optional inclusive start date
     * @param endDate optional inclusive end date
     * @return daily trend series
     */
    @ApiOperation("查询日营业趋势")
    @GetMapping("/daily-trend")
    @PreAuthorize("hasAuthority('report:view')")
    @RequirePackageFeature(allOf = PackageFeatureCodes.REPORT_VIEW)
    public Result<List<DailyTrendResponse>> dailyTrend(
        @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate startDate,
        @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate endDate) {
        return Result.success(reportService.dailyTrend(startDate, endDate));
    }

    /**
     * Returns member-related report metrics such as growth, recharge, and activity.
     *
     * @return member analysis metrics
     */
    @ApiOperation("查询会员分析")
    @GetMapping("/member-analysis")
    @PreAuthorize("hasAuthority('report:view')")
    @RequirePackageFeature(anyOf = {
        PackageFeatureCodes.MERCHANT_DASHBOARD,
        PackageFeatureCodes.REPORT_VIEW
    })
    public Result<MemberAnalysisResponse> memberAnalysis() {
        return Result.success(reportService.memberAnalysis());
    }
}
