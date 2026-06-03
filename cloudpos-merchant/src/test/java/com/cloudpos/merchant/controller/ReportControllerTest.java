package com.cloudpos.merchant.controller;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.cloudpos.merchant.service.ReportService;
import com.cloudpos.merchant.vo.ReportOverviewResponse;
import java.math.BigDecimal;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

@ExtendWith(MockitoExtension.class)
class ReportControllerTest {

    @Mock
    private ReportService reportService;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(new ReportController(reportService)).build();
    }

    @Test
    void shouldReturnOverviewPayload() throws Exception {
        ReportOverviewResponse response = new ReportOverviewResponse();
        response.setOrderCount(12L);
        response.setSalesAmount(new BigDecimal("188.50"));
        response.setDiscountAmount(new BigDecimal("20.00"));
        response.setAverageOrderAmount(new BigDecimal("15.71"));

        when(reportService.overview(null, null)).thenReturn(response);

        mockMvc.perform(get("/api/report/overview"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.code").value(200))
            .andExpect(jsonPath("$.data.orderCount").value(12))
            .andExpect(jsonPath("$.data.salesAmount").value(188.50));
    }
}
