package com.cloudpos.merchant.service.impl;

import com.cloudpos.common.exception.BusinessException;
import com.cloudpos.framework.context.TenantContextHolder;
import com.cloudpos.merchant.mapper.DailyReportMapper;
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
    private final DailyReportMapper dailyReportMapper;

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
        Long tenantId = currentTenantId();
        LocalDate start = startDate == null ? LocalDate.now().minusDays(6) : startDate;
        LocalDate end = endDate == null ? LocalDate.now() : endDate;
        if (start.isAfter(end)) {
            throw new BusinessException("start date cannot be after end date");
        }
        LocalDate current = start;
        while (!current.isAfter(end)) {
            dailyReportMapper.refreshForDate(tenantId, current);
            current = current.plusDays(1);
        }
        return dailyReportMapper.queryDailyTrend(tenantId, start, end);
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
