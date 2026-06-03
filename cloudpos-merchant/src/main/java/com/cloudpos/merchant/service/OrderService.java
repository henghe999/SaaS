package com.cloudpos.merchant.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.cloudpos.merchant.dto.OrderCreateRequest;
import com.cloudpos.merchant.dto.OrderRefundRequest;
import com.cloudpos.merchant.entity.OrderEntity;
import com.cloudpos.merchant.vo.OrderDetailResponse;
import java.util.List;

public interface OrderService extends IService<OrderEntity> {

    OrderDetailResponse create(OrderCreateRequest request);

    OrderDetailResponse detail(Long id);

    List<OrderEntity> list(String orderNo, Integer status);

    void refund(Long id, OrderRefundRequest request);
}
