package com.cloudpos.merchant.vo;

import com.cloudpos.merchant.entity.OrderEntity;
import com.cloudpos.merchant.entity.OrderItemEntity;
import java.util.List;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class OrderDetailResponse {

    private OrderEntity order;
    private List<OrderItemEntity> items;
}
