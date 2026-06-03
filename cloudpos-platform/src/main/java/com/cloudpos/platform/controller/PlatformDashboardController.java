package com.cloudpos.platform.controller;

import com.cloudpos.common.result.Result;
import com.cloudpos.platform.service.PlatformDashboardService;
import com.cloudpos.platform.vo.PlatformOverviewResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/platform/dashboard")
@RequiredArgsConstructor
public class PlatformDashboardController {

    private final PlatformDashboardService platformDashboardService;

    @GetMapping("/overview")
    @PreAuthorize("hasAuthority('platform:dashboard')")
    public Result<PlatformOverviewResponse> overview() {
        return Result.success(platformDashboardService.overview());
    }
}
