package com.cloudpos.merchant.service.impl;

import com.cloudpos.common.exception.BusinessException;
import com.cloudpos.framework.context.TenantContextHolder;
import com.cloudpos.merchant.mapper.ReportMapper;
import com.cloudpos.merchant.service.ReportService;
import com.cloudpos.merchant.vo.DailyTrendResponse;
import com.cloudpos.merchant.vo.MemberAnalysisResponse;
import com.cloudpos.merchant.vo.ProductRankingResponse;
import com.cloudpos.merchant.vo.ReportOverviewResponse;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ReportServiceImpl implements ReportService {

    private final ReportMapper reportMapper;

    @Override
    public ReportOverviewResponse overview(LocalDate startDate, LocalDate endDate) {
        return reportMapper.queryOverview(currentTenantId(), toStart(startDate), toEnd(endDate));
    }

    @Override
    public List<ProductRankingResponse> productRanking(LocalDate startDate, LocalDate endDate, Integer limit) {
        int size = limit == null || limit <= 0 ? 10 : Math.min(limit, 100);
        return reportMapper.queryProductRanking(currentTenantId(), toStart(startDate), toEnd(endDate), size);
    }

    @Override
    public List<DailyTrendResponse> dailyTrend(LocalDate startDate, LocalDate endDate) {
        return reportMapper.queryDailyTrend(currentTenantId(), toStart(startDate), toEnd(endDate));
    }

    @Override
    public MemberAnalysisResponse memberAnalysis() {
        return reportMapper.queryMemberAnalysis(currentTenantId());
    }

    private Long currentTenantId() {
        Long tenantId = TenantContextHolder.getTenantId();
        if (tenantId == null) {
            throw new BusinessException("missing tenant context");
        }
        return tenantId;
    }

    private LocalDateTime toStart(LocalDate date) {
        return date == null ? null : date.atStartOfDay();
    }

    private LocalDateTime toEnd(LocalDate date) {
        return date == null ? null : date.atTime(LocalTime.MAX);
    }
}
