package com.cloudpos.merchant.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.RandomUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.cloudpos.common.exception.BusinessException;
import com.cloudpos.framework.security.LoginUser;
import com.cloudpos.framework.security.SecurityUtils;
import com.cloudpos.merchant.dto.OrderCreateItemRequest;
import com.cloudpos.merchant.dto.OrderCreateRequest;
import com.cloudpos.merchant.dto.OrderRefundRequest;
import com.cloudpos.merchant.entity.OrderEntity;
import com.cloudpos.merchant.entity.OrderItemEntity;
import com.cloudpos.merchant.entity.PaymentEntity;
import com.cloudpos.merchant.entity.ProductEntity;
import com.cloudpos.merchant.entity.RefundEntity;
import com.cloudpos.merchant.mapper.OrderItemMapper;
import com.cloudpos.merchant.mapper.OrderMapper;
import com.cloudpos.merchant.mapper.PaymentMapper;
import com.cloudpos.merchant.mapper.ProductMapper;
import com.cloudpos.merchant.mapper.RefundMapper;
import com.cloudpos.merchant.vo.OrderDetailResponse;
import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class OrderServiceImpl extends ServiceImpl<OrderMapper, OrderEntity> implements com.cloudpos.merchant.service.OrderService {

    private static final int ORDER_STATUS_PAID = 1;
    private static final int ORDER_STATUS_REFUNDED = 2;
    private static final int PAYMENT_STATUS_SUCCESS = 1;
    private static final int REFUND_STATUS_SUCCESS = 1;

    private final ProductMapper productMapper;
    private final OrderItemMapper orderItemMapper;
    private final PaymentMapper paymentMapper;
    private final RefundMapper refundMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public OrderDetailResponse create(OrderCreateRequest request) {
        LoginUser loginUser = SecurityUtils.getLoginUser();
        List<Long> productIds = request.getItems().stream().map(OrderCreateItemRequest::getProductId).distinct().collect(Collectors.toList());
        List<ProductEntity> products = productMapper.selectBatchIds(productIds);
        if (CollUtil.isEmpty(products) || products.size() != productIds.size()) {
            throw new BusinessException("some products do not exist");
        }
        Map<Long, ProductEntity> productMap = new HashMap<>();
        products.forEach(product -> productMap.put(product.getId(), product));

        BigDecimal totalAmount = BigDecimal.ZERO;
        List<OrderItemEntity> orderItems = request.getItems().stream().map(item -> buildOrderItem(item, null, productMap)).collect(Collectors.toList());
        for (OrderItemEntity orderItem : orderItems) {
            totalAmount = totalAmount.add(orderItem.getSubtotalAmount());
        }

        BigDecimal discountAmount = request.getDiscountAmount() == null ? BigDecimal.ZERO : request.getDiscountAmount();
        if (discountAmount.compareTo(BigDecimal.ZERO) < 0) {
            throw new BusinessException("discount amount cannot be less than zero");
        }
        BigDecimal payAmount = totalAmount.subtract(discountAmount);
        if (payAmount.compareTo(BigDecimal.ZERO) < 0) {
            throw new BusinessException("pay amount cannot be less than zero");
        }

        OrderEntity order = new OrderEntity();
        order.setOrderNo(generateOrderNo());
        order.setCashierId(loginUser.getUserId());
        order.setMemberId(request.getMemberId());
        order.setPayType(request.getPayType());
        order.setStatus(ORDER_STATUS_PAID);
        order.setTotalAmount(totalAmount);
        order.setDiscountAmount(discountAmount);
        order.setPayAmount(payAmount);
        save(order);

        orderItems.forEach(orderItem -> {
            orderItem.setOrderId(order.getId());
            orderItemMapper.insert(orderItem);
        });

        PaymentEntity payment = new PaymentEntity();
        payment.setOrderId(order.getId());
        payment.setPayType(request.getPayType());
        payment.setPayAmount(payAmount);
        payment.setStatus(PAYMENT_STATUS_SUCCESS);
        paymentMapper.insert(payment);

        return OrderDetailResponse.builder()
            .order(order)
            .items(orderItems)
            .build();
    }

    @Override
    public OrderDetailResponse detail(Long id) {
        OrderEntity order = getById(id);
        if (order == null) {
            throw new BusinessException("order not found");
        }
        List<OrderItemEntity> items = orderItemMapper.selectList(new LambdaQueryWrapper<OrderItemEntity>()
            .eq(OrderItemEntity::getOrderId, id)
            .orderByAsc(OrderItemEntity::getId));
        return OrderDetailResponse.builder().order(order).items(items).build();
    }

    @Override
    public List<OrderEntity> list(String orderNo, Integer status) {
        return lambdaQuery()
            .like(orderNo != null && !orderNo.isBlank(), OrderEntity::getOrderNo, orderNo)
            .eq(status != null, OrderEntity::getStatus, status)
            .orderByDesc(OrderEntity::getCreateTime)
            .list();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void refund(Long id, OrderRefundRequest request) {
        OrderEntity order = getById(id);
        if (order == null) {
            throw new BusinessException("order not found");
        }
        if (ORDER_STATUS_REFUNDED == order.getStatus()) {
            throw new BusinessException("order already refunded");
        }
        if (request.getRefundAmount().compareTo(order.getPayAmount()) > 0) {
            throw new BusinessException("refund amount cannot exceed paid amount");
        }

        List<OrderItemEntity> items = orderItemMapper.selectList(new LambdaQueryWrapper<OrderItemEntity>()
            .eq(OrderItemEntity::getOrderId, id));
        for (OrderItemEntity item : items) {
            ProductEntity product = productMapper.selectById(item.getProductId());
            if (product == null) {
                throw new BusinessException("product not found during refund");
            }
            product.setStock(product.getStock() + item.getQuantity());
            productMapper.updateById(product);
        }

        RefundEntity refund = new RefundEntity();
        refund.setOrderId(order.getId());
        refund.setRefundAmount(request.getRefundAmount());
        refund.setReason(request.getReason());
        refund.setStatus(REFUND_STATUS_SUCCESS);
        refundMapper.insert(refund);

        order.setStatus(ORDER_STATUS_REFUNDED);
        updateById(order);
    }

    private OrderItemEntity buildOrderItem(OrderCreateItemRequest item, Long orderId, Map<Long, ProductEntity> productMap) {
        ProductEntity product = productMap.get(item.getProductId());
        if (product == null) {
            throw new BusinessException("product not found");
        }
        if (product.getStock() < item.getQuantity()) {
            throw new BusinessException("insufficient stock: " + product.getProductName());
        }

        product.setStock(product.getStock() - item.getQuantity());
        productMapper.updateById(product);

        OrderItemEntity orderItem = new OrderItemEntity();
        orderItem.setOrderId(orderId);
        orderItem.setProductId(product.getId());
        orderItem.setProductName(product.getProductName());
        orderItem.setPrice(product.getPrice());
        orderItem.setQuantity(item.getQuantity());
        orderItem.setSubtotalAmount(product.getPrice().multiply(BigDecimal.valueOf(item.getQuantity())));
        return orderItem;
    }

    private String generateOrderNo() {
        return DateUtil.formatDateTime(java.util.Date.from(java.time.Instant.now()))
            .replace("-", "")
            .replace(":", "")
            .replace(" ", "")
            + RandomUtil.randomNumbers(6);
    }
}
