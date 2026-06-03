package com.cloudpos.merchant.service;

import com.cloudpos.merchant.vo.DailyTrendResponse;
import com.cloudpos.merchant.vo.MemberAnalysisResponse;
import com.cloudpos.merchant.vo.ProductRankingResponse;
import com.cloudpos.merchant.vo.ReportOverviewResponse;
import java.time.LocalDate;
import java.util.List;

public interface ReportService {

    ReportOverviewResponse overview(LocalDate startDate, LocalDate endDate);

    List<ProductRankingResponse> productRanking(LocalDate startDate, LocalDate endDate, Integer limit);

    List<DailyTrendResponse> dailyTrend(LocalDate startDate, LocalDate endDate);

    MemberAnalysisResponse memberAnalysis();
}
