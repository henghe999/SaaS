package com.cloudpos.merchant.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.cloudpos.merchant.dto.OrderCreateRequest;
import com.cloudpos.merchant.dto.OrderRefundRequest;
import com.cloudpos.merchant.entity.OrderEntity;
import com.cloudpos.merchant.vo.OrderDetailResponse;
import com.cloudpos.merchant.vo.OrderExportRow;
import com.cloudpos.merchant.vo.OrderPreviewResponse;
import java.time.LocalDate;
import java.util.List;

public interface OrderService extends IService<OrderEntity> {

    OrderDetailResponse create(OrderCreateRequest request);

    OrderPreviewResponse preview(OrderCreateRequest request);

    OrderDetailResponse detail(Long id);

    List<OrderEntity> list(String orderNo, Integer status, Integer payType, LocalDate startDate, LocalDate endDate,
                           String memberKeyword, String cashierKeyword);

    List<OrderExportRow> export(String orderNo, Integer status, Integer payType, LocalDate startDate, LocalDate endDate,
                                String memberKeyword, String cashierKeyword);

    void refund(Long id, OrderRefundRequest request);
}
