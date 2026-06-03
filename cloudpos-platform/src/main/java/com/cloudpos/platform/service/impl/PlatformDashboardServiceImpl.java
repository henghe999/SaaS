package com.cloudpos.platform.service.impl;

import com.cloudpos.platform.mapper.PlatformDashboardMapper;
import com.cloudpos.platform.service.PlatformDashboardService;
import com.cloudpos.platform.vo.PlatformOverviewResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class PlatformDashboardServiceImpl implements PlatformDashboardService {

    private final PlatformDashboardMapper platformDashboardMapper;

    @Override
    public PlatformOverviewResponse overview() {
        return platformDashboardMapper.queryOverview();
    }
}
