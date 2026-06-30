package com.cloudpos.merchant.controller;

import static org.mockito.Mockito.when;
import static org.mockito.ArgumentMatchers.any;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.cloudpos.merchant.service.OrderService;
import com.cloudpos.merchant.vo.OrderExportRow;
import com.cloudpos.merchant.vo.OrderPreviewResponse;
import java.util.List;
import org.springframework.http.MediaType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

@ExtendWith(MockitoExtension.class)
class OrderControllerTest {

    @Mock
    private OrderService orderService;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(new OrderController(orderService)).build();
    }

    @Test
    void shouldExportOrders() throws Exception {
        when(orderService.export(any(), any(), any(), any(), any(), any(), any())).thenReturn(List.of(
            OrderExportRow.builder()
                .orderNo("202606030001")
                .memberId(1L)
                .payType(2)
                .status(1)
                .totalAmount("100.00")
                .discountAmount("20.00")
                .payAmount("80.00")
                .createTime("2026-06-03 22:00:00")
                .build()
        ));

        mockMvc.perform(get("/api/order/export"))
            .andExpect(status().isOk())
            .andExpect(header().string("Content-disposition",
                org.hamcrest.Matchers.containsString("cloudpos-orders.xlsx")));
    }

    @Test
    void shouldPreviewOrder() throws Exception {
        when(orderService.preview(org.mockito.ArgumentMatchers.any())).thenReturn(
            OrderPreviewResponse.builder()
                .totalAmount(new java.math.BigDecimal("100.00"))
                .bestAutoDiscountAmount(new java.math.BigDecimal("15.00"))
                .couponDiscountAmount(new java.math.BigDecimal("10.00"))
                .manualDiscountAmount(new java.math.BigDecimal("5.00"))
                .totalDiscountAmount(new java.math.BigDecimal("30.00"))
                .payableAmount(new java.math.BigDecimal("70.00"))
                .estimatedRewardPoints(70)
                .build()
        );

        mockMvc.perform(post("/api/order/preview")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {
                      "payType": 2,
                      "discountAmount": 5,
                      "items": [
                        { "productId": 11, "quantity": 1 }
                      ]
                    }
                    """))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.data.payableAmount").value(70.00));
    }
}
