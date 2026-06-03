package com.cloudpos.platform.service.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.when;

import com.cloudpos.platform.mapper.PlatformDashboardMapper;
import com.cloudpos.platform.vo.PlatformOverviewResponse;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class PlatformDashboardServiceImplTest {

    @Mock
    private PlatformDashboardMapper platformDashboardMapper;

    @InjectMocks
    private PlatformDashboardServiceImpl platformDashboardService;

    @Test
    void shouldReturnOverviewFromMapper() {
        PlatformOverviewResponse response = new PlatformOverviewResponse();
        response.setTenantCount(5L);
        response.setActiveTenantCount(4L);

        when(platformDashboardMapper.queryOverview()).thenReturn(response);

        PlatformOverviewResponse result = platformDashboardService.overview();

        assertEquals(5L, result.getTenantCount());
        assertEquals(4L, result.getActiveTenantCount());
    }
}
