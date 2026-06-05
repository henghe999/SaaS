package com.cloudpos.platform.controller;

import com.cloudpos.common.result.Result;
import com.cloudpos.platform.service.PlatformDashboardService;
import com.cloudpos.platform.vo.PlatformOverviewResponse;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
// * Platform dashboard API.
 */
@Api(tags = "平台总览")
@RestController
@RequestMapping("/api/platform/dashboard")
@RequiredArgsConstructor
public class PlatformDashboardController {

    private final PlatformDashboardService platformDashboardService;

    /**
     * Returns the platform overview metrics required by the dashboard.
     *
     * @return aggregated platform metrics
     */
    @ApiOperation("查询平台总览")
    @GetMapping("/overview")
    @PreAuthorize("hasAuthority('platform:dashboard')")
    public Result<PlatformOverviewResponse> overview() {
        return Result.success(platformDashboardService.overview());
    }
}
