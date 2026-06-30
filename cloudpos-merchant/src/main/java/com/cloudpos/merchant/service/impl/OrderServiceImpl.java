package com.cloudpos.merchant.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.RandomUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.cloudpos.common.exception.BusinessException;
import com.cloudpos.framework.entity.UserEntity;
import com.cloudpos.framework.context.TenantContextHolder;
import com.cloudpos.framework.mapper.UserMapper;
import com.cloudpos.framework.security.LoginUser;
import com.cloudpos.framework.security.SecurityUtils;
import com.cloudpos.merchant.entity.CouponEntity;
import com.cloudpos.merchant.entity.CouponTemplateEntity;
import com.cloudpos.merchant.entity.MemberEntity;
import com.cloudpos.merchant.entity.MemberLevelEntity;
import com.cloudpos.merchant.entity.MemberPointsLogEntity;
import com.cloudpos.merchant.dto.OrderCreateItemRequest;
import com.cloudpos.merchant.dto.OrderCreateRequest;
import com.cloudpos.merchant.dto.OrderRefundRequest;
import com.cloudpos.merchant.entity.OrderEntity;
import com.cloudpos.merchant.entity.OrderItemEntity;
import com.cloudpos.merchant.entity.PaymentEntity;
import com.cloudpos.merchant.entity.ProductEntity;
import com.cloudpos.merchant.entity.ProductSkuEntity;
import com.cloudpos.merchant.entity.PromotionEntity;
import com.cloudpos.merchant.entity.RefundEntity;
import com.cloudpos.merchant.mapper.CouponMapper;
import com.cloudpos.merchant.mapper.CouponTemplateMapper;
import com.cloudpos.merchant.mapper.DailyReportMapper;
import com.cloudpos.merchant.mapper.MemberLevelMapper;
import com.cloudpos.merchant.mapper.OrderItemMapper;
import com.cloudpos.merchant.mapper.OrderMapper;
import com.cloudpos.merchant.mapper.MemberMapper;
import com.cloudpos.merchant.mapper.MemberPointsLogMapper;
import com.cloudpos.merchant.mapper.PaymentMapper;
import com.cloudpos.merchant.mapper.ProductMapper;
import com.cloudpos.merchant.mapper.ProductSkuMapper;
import com.cloudpos.merchant.mapper.PromotionMapper;
import com.cloudpos.merchant.mapper.RefundMapper;
import com.cloudpos.merchant.vo.OrderDetailResponse;
import com.cloudpos.merchant.vo.OrderExportRow;
import com.cloudpos.merchant.vo.OrderPreviewResponse;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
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
    private static final int MEMBER_BALANCE_PAY_TYPE = 4;
    private static final int COUPON_STATUS_UNUSED = 1;
    private static final int COUPON_STATUS_USED = 2;
    private static final int ENABLED_STATUS = 1;
    private static final DateTimeFormatter EXPORT_TIME_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private final ProductMapper productMapper;
    private final OrderItemMapper orderItemMapper;
    private final PaymentMapper paymentMapper;
    private final RefundMapper refundMapper;
    private final MemberMapper memberMapper;
    private final MemberLevelMapper memberLevelMapper;
    private final CouponMapper couponMapper;
    private final CouponTemplateMapper couponTemplateMapper;
    private final PromotionMapper promotionMapper;
    private final MemberPointsLogMapper memberPointsLogMapper;
    private final UserMapper userMapper;
    private final ProductSkuMapper productSkuMapper;
    private final DailyReportMapper dailyReportMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public OrderDetailResponse create(OrderCreateRequest request) {
        LoginUser loginUser = SecurityUtils.getLoginUser();
        OrderPreviewCalculation calculation = calculatePreview(request);
        List<OrderItemEntity> orderItems = calculation.orderItems;
        BigDecimal totalAmount = calculation.totalAmount;
        BigDecimal discountAmount = calculation.totalDiscountAmount;
        BigDecimal payAmount = calculation.payableAmount;
        MemberEntity member = calculation.member;
        handleMemberBalancePayment(member, request.getPayType(), payAmount);
        deductOrderItemStocks(orderItems);

        OrderEntity order = new OrderEntity();
        order.setOrderNo(generateOrderNo());
        order.setCashierId(loginUser.getUserId());
        order.setMemberId(request.getMemberId());
        order.setPayType(request.getPayType());
        order.setStatus(ORDER_STATUS_PAID);
        order.setTotalAmount(totalAmount);
        order.setDiscountAmount(discountAmount);
        order.setPayAmount(payAmount);
        applyCashierAccount(order, loginUser.getUsername());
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

        applyCouponUsage(request.getCouponId(), member, totalAmount);
        rewardMemberPoints(member, payAmount);
        refreshDailyReport(order.getCreateTime() == null ? LocalDate.now() : order.getCreateTime().toLocalDate());

        return OrderDetailResponse.builder()
            .order(order)
            .items(orderItems)
            .member(member)
            .cashierUsername(loginUser.getUsername())
            .cashierAccount(loginUser.getUsername())
            .build();
    }

    @Override
    public OrderPreviewResponse preview(OrderCreateRequest request) {
        OrderPreviewCalculation calculation = calculatePreview(request);
        return OrderPreviewResponse.builder()
            .totalAmount(calculation.totalAmount)
            .memberDiscountAmount(calculation.memberDiscountAmount)
            .promotionDiscountAmount(calculation.promotionDiscountAmount)
            .bestAutoDiscountAmount(calculation.bestAutoDiscountAmount)
            .bestAutoDiscountSource(calculation.bestAutoDiscountSource)
            .bestAutoDiscountLabel(calculation.bestAutoDiscountLabel)
            .couponDiscountAmount(calculation.couponDiscountAmount)
            .manualDiscountAmount(calculation.manualDiscountAmount)
            .totalDiscountAmount(calculation.totalDiscountAmount)
            .payableAmount(calculation.payableAmount)
            .estimatedRewardPoints(calculation.estimatedRewardPoints)
            .build();
    }

    @Override
    public OrderDetailResponse detail(Long id) {
        OrderEntity order = baseMapper.selectDetailById(id);
        if (order == null) {
            throw new BusinessException("order not found");
        }
        List<OrderItemEntity> items = orderItemMapper.selectList(new LambdaQueryWrapper<OrderItemEntity>()
            .eq(OrderItemEntity::getOrderId, id)
            .orderByAsc(OrderItemEntity::getId));
        MemberEntity member = order.getMemberId() == null ? null : memberMapper.selectById(order.getMemberId());
        String cashierAccount = order.getCashierAccount();
        if (cashierAccount == null || cashierAccount.isBlank()) {
            cashierAccount = resolveCashierAccount(order.getCashierId());
        }
        applyCashierAccount(order, cashierAccount);
        return OrderDetailResponse.builder()
            .order(order)
            .items(items)
            .member(member)
            .cashierUsername(cashierAccount)
            .cashierAccount(cashierAccount)
            .build();
    }

    @Override
    public List<OrderEntity> list(String orderNo, Integer status, Integer payType, LocalDate startDate, LocalDate endDate,
                                  String memberKeyword, String cashierKeyword) {
        return baseMapper.selectByQuery(
            currentTenantId(),
            normalizeKeyword(orderNo),
            status,
            payType,
            toStart(startDate),
            toEnd(endDate),
            normalizeKeyword(memberKeyword),
            normalizeKeyword(cashierKeyword)
        );
    }

    @Override
    public List<OrderExportRow> export(String orderNo, Integer status, Integer payType, LocalDate startDate, LocalDate endDate,
                                       String memberKeyword, String cashierKeyword) {
        return list(orderNo, status, payType, startDate, endDate, memberKeyword, cashierKeyword).stream()
            .map(order -> OrderExportRow.builder()
                .orderNo(order.getOrderNo())
                .memberId(order.getMemberId())
                .memberText(formatMemberText(order))
                .cashierAccount(order.getCashierAccount())
                .payType(order.getPayType())
                .payTypeText(payTypeText(order.getPayType()))
                .status(order.getStatus())
                .statusText(orderStatusText(order.getStatus()))
                .itemSummary(formatOrderItemSummary(order.getId()))
                .totalAmount(formatAmount(order.getTotalAmount()))
                .discountAmount(formatAmount(order.getDiscountAmount()))
                .payAmount(formatAmount(order.getPayAmount()))
                .createTime(order.getCreateTime() == null ? "" : order.getCreateTime().format(EXPORT_TIME_FORMATTER))
                .build())
            .collect(Collectors.toList());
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
            if (item.getSkuId() != null) {
                int affectedRows = productSkuMapper.increaseStock(item.getSkuId(), item.getQuantity());
                if (affectedRows == 0) {
                    throw new BusinessException("sku not found during refund");
                }
                productMapper.refreshSkuStock(item.getProductId());
            } else {
                ProductEntity product = productMapper.selectById(item.getProductId());
                if (product == null) {
                    throw new BusinessException("product not found during refund");
                }
                productMapper.increaseStock(product.getId(), item.getQuantity());
            }
        }

        RefundEntity refund = new RefundEntity();
        refund.setOrderId(order.getId());
        refund.setRefundAmount(request.getRefundAmount());
        refund.setReason(request.getReason());
        refund.setStatus(REFUND_STATUS_SUCCESS);
        refundMapper.insert(refund);

        order.setStatus(ORDER_STATUS_REFUNDED);
        updateById(order);
        refreshDailyReport(order.getCreateTime() == null ? LocalDate.now() : order.getCreateTime().toLocalDate());
    }

    private OrderItemEntity buildOrderItem(OrderCreateItemRequest item, Long orderId, Map<Long, ProductEntity> productMap) {
        ProductEntity product = productMap.get(item.getProductId());
        if (product == null) {
            throw new BusinessException("product not found");
        }
        ProductSkuEntity sku = resolveOrderSku(item, product);
        if (sku.getStock() < item.getQuantity()) {
            throw new BusinessException("insufficient stock: " + product.getProductName() + "/" + sku.getSkuName());
        }

        OrderItemEntity orderItem = new OrderItemEntity();
        orderItem.setOrderId(orderId);
        orderItem.setProductId(product.getId());
        orderItem.setSkuId(sku.getId());
        orderItem.setSkuCode(sku.getSkuCode());
        orderItem.setSkuName(sku.getSkuName());
        orderItem.setProductName(product.getProductName());
        orderItem.setPrice(sku.getPrice());
        orderItem.setQuantity(item.getQuantity());
        orderItem.setSubtotalAmount(sku.getPrice().multiply(BigDecimal.valueOf(item.getQuantity())).setScale(2, RoundingMode.HALF_UP));
        return orderItem;
    }

    private void deductOrderItemStocks(List<OrderItemEntity> orderItems) {
        for (OrderItemEntity orderItem : orderItems) {
            if (orderItem.getSkuId() != null) {
                int affectedRows = productSkuMapper.deductStock(orderItem.getSkuId(), orderItem.getQuantity());
                if (affectedRows == 0) {
                    throw new BusinessException("insufficient stock: " + orderItem.getProductName() + "/" + orderItem.getSkuName());
                }
                productMapper.refreshSkuStock(orderItem.getProductId());
            } else {
                int affectedRows = productMapper.deductStock(orderItem.getProductId(), orderItem.getQuantity());
                if (affectedRows == 0) {
                    throw new BusinessException("insufficient stock: " + orderItem.getProductName());
                }
            }
        }
    }

    private OrderPreviewCalculation calculatePreview(OrderCreateRequest request) {
        Map<Long, ProductEntity> productMap = loadProducts(request);
        List<OrderItemEntity> orderItems = request.getItems().stream()
            .map(item -> buildPreviewOrderItem(item, productMap))
            .collect(Collectors.toList());
        BigDecimal totalAmount = orderItems.stream()
            .map(OrderItemEntity::getSubtotalAmount)
            .reduce(BigDecimal.ZERO, BigDecimal::add)
            .setScale(2, RoundingMode.HALF_UP);

        MemberEntity member = loadMember(request.getMemberId());
        BigDecimal manualDiscount = request.getDiscountAmount() == null ? BigDecimal.ZERO : request.getDiscountAmount().setScale(2, RoundingMode.HALF_UP);
        if (manualDiscount.compareTo(BigDecimal.ZERO) < 0) {
            throw new BusinessException("discount amount cannot be less than zero");
        }

        DiscountChoice bestAutoDiscount = calculateBestMemberOrPromotionDiscount(totalAmount, member);
        BigDecimal couponDiscount = calculateCouponDiscount(totalAmount, member, request.getCouponId());
        BigDecimal totalDiscountAmount = bestAutoDiscount.amount.add(couponDiscount).add(manualDiscount);
        if (totalDiscountAmount.compareTo(totalAmount) > 0) {
            totalDiscountAmount = totalAmount;
        }
        BigDecimal payableAmount = totalAmount.subtract(totalDiscountAmount).setScale(2, RoundingMode.HALF_UP);
        if (payableAmount.compareTo(BigDecimal.ZERO) < 0) {
            throw new BusinessException("pay amount cannot be less than zero");
        }

        return new OrderPreviewCalculation(
            member,
            orderItems,
            totalAmount,
            bestAutoDiscount.memberDiscountAmount,
            bestAutoDiscount.promotionDiscountAmount,
            bestAutoDiscount.amount,
            bestAutoDiscount.source,
            bestAutoDiscount.label,
            couponDiscount,
            manualDiscount,
            totalDiscountAmount,
            payableAmount,
            calculateRewardPoints(payableAmount)
        );
    }

    private Map<Long, ProductEntity> loadProducts(OrderCreateRequest request) {
        List<Long> productIds = request.getItems().stream().map(OrderCreateItemRequest::getProductId).distinct().collect(Collectors.toList());
        List<ProductEntity> products = productMapper.selectBatchIds(productIds);
        if (CollUtil.isEmpty(products) || products.size() != productIds.size()) {
            throw new BusinessException("some products do not exist");
        }
        Map<Long, ProductEntity> productMap = new HashMap<>();
        products.forEach(product -> productMap.put(product.getId(), product));
        return productMap;
    }

    private OrderItemEntity buildPreviewOrderItem(OrderCreateItemRequest item, Map<Long, ProductEntity> productMap) {
        ProductEntity product = productMap.get(item.getProductId());
        if (product == null) {
            throw new BusinessException("product not found");
        }
        ProductSkuEntity sku = resolveOrderSku(item, product);
        if (sku.getStock() < item.getQuantity()) {
            throw new BusinessException("insufficient stock: " + product.getProductName() + "/" + sku.getSkuName());
        }

        OrderItemEntity orderItem = new OrderItemEntity();
        orderItem.setProductId(product.getId());
        orderItem.setSkuId(sku.getId());
        orderItem.setSkuCode(sku.getSkuCode());
        orderItem.setSkuName(sku.getSkuName());
        orderItem.setProductName(product.getProductName());
        orderItem.setPrice(sku.getPrice());
        orderItem.setQuantity(item.getQuantity());
        orderItem.setSubtotalAmount(sku.getPrice().multiply(BigDecimal.valueOf(item.getQuantity())).setScale(2, RoundingMode.HALF_UP));
        return orderItem;
    }

    private ProductSkuEntity resolveOrderSku(OrderCreateItemRequest item, ProductEntity product) {
        ProductSkuEntity sku = null;
        if (item.getSkuId() != null) {
            sku = productSkuMapper.selectById(item.getSkuId());
            if (sku == null || !Objects.equals(sku.getProductId(), product.getId())) {
                throw new BusinessException("sku not found: " + item.getSkuId());
            }
        } else {
            sku = productSkuMapper.selectOne(new LambdaQueryWrapper<ProductSkuEntity>()
                .eq(ProductSkuEntity::getProductId, product.getId())
                .eq(ProductSkuEntity::getStatus, ENABLED_STATUS)
                .orderByAsc(ProductSkuEntity::getId)
                .last("LIMIT 1"));
            if (sku == null) {
                sku = createDefaultSku(product);
            }
        }
        if (sku.getStatus() == null || sku.getStatus() != ENABLED_STATUS) {
            throw new BusinessException("sku disabled: " + sku.getSkuName());
        }
        return sku;
    }

    private ProductSkuEntity createDefaultSku(ProductEntity product) {
        ProductSkuEntity sku = new ProductSkuEntity();
        sku.setProductId(product.getId());
        sku.setSkuCode(product.getBarcode());
        sku.setSkuName("默认规格");
        sku.setPrice(product.getPrice());
        sku.setStock(product.getStock());
        sku.setStatus(product.getStatus());
        productSkuMapper.insert(sku);
        productMapper.refreshSkuStock(product.getId());
        return sku;
    }

    private String generateOrderNo() {
        return DateUtil.formatDateTime(java.util.Date.from(java.time.Instant.now()))
            .replace("-", "")
            .replace(":", "")
            .replace(" ", "")
            + RandomUtil.randomNumbers(6);
    }

    private String resolveCashierAccount(Long cashierId) {
        if (cashierId == null) {
            return null;
        }
        UserEntity cashier = userMapper.selectById(cashierId);
        if (cashier == null || cashier.getUsername() == null || cashier.getUsername().isBlank()) {
            return null;
        }
        return cashier.getUsername();
    }

    private void applyCashierAccount(OrderEntity order, String cashierAccount) {
        order.setCashierUsername(cashierAccount);
        order.setCashierAccount(cashierAccount);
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

    private String normalizeKeyword(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }

    private void refreshDailyReport(LocalDate reportDate) {
        dailyReportMapper.refreshForDate(currentTenantId(), reportDate);
    }

    private String formatMemberText(OrderEntity order) {
        if (order.getMemberId() == null) {
            return "散客";
        }
        String name = order.getMemberName() == null || order.getMemberName().isBlank() ? "" : order.getMemberName();
        String phone = order.getMemberPhone() == null || order.getMemberPhone().isBlank() ? "" : order.getMemberPhone();
        if (name.isBlank() && phone.isBlank()) {
            return "#" + order.getMemberId();
        }
        return (name + " " + phone).trim();
    }

    private String formatOrderItemSummary(Long orderId) {
        List<OrderItemEntity> items = orderItemMapper.selectList(new LambdaQueryWrapper<OrderItemEntity>()
            .eq(OrderItemEntity::getOrderId, orderId)
            .orderByAsc(OrderItemEntity::getId));
        return items.stream()
            .map(item -> item.getProductName()
                + (item.getSkuName() == null || item.getSkuName().isBlank() ? "" : "/" + item.getSkuName())
                + " x" + item.getQuantity())
            .collect(Collectors.joining("; "));
    }

    private String payTypeText(Integer payType) {
        if (payType == null) {
            return "未知";
        }
        switch (payType) {
            case 1:
                return "现金";
            case 2:
                return "微信";
            case 3:
                return "支付宝";
            case 4:
                return "会员余额";
            default:
                return "未知";
        }
    }

    private String orderStatusText(Integer status) {
        if (status == null) {
            return "未知";
        }
        switch (status) {
            case ORDER_STATUS_PAID:
                return "已支付";
            case ORDER_STATUS_REFUNDED:
                return "已退款";
            default:
                return "未知";
        }
    }

    private MemberEntity loadMember(Long memberId) {
        if (memberId == null) {
            return null;
        }
        MemberEntity member = memberMapper.selectById(memberId);
        if (member == null) {
            throw new BusinessException("member not found");
        }
        if (member.getStatus() == null || member.getStatus() != ENABLED_STATUS) {
            throw new BusinessException("member disabled");
        }
        return member;
    }

    private DiscountChoice calculateBestMemberOrPromotionDiscount(BigDecimal totalAmount, MemberEntity member) {
        BigDecimal memberDiscountAmount = BigDecimal.ZERO;
        BigDecimal promotionDiscountAmount = BigDecimal.ZERO;
        BigDecimal bestDiscount = BigDecimal.ZERO;
        String bestSource = "NONE";
        String bestLabel = "无自动优惠";
        if (member != null && member.getLevelId() != null) {
            MemberLevelEntity level = memberLevelMapper.selectById(member.getLevelId());
            if (level != null && level.getStatus() != null && level.getStatus() == ENABLED_STATUS
                && level.getDiscountRate() != null && level.getDiscountRate().compareTo(BigDecimal.ONE) < 0) {
                memberDiscountAmount = totalAmount.multiply(BigDecimal.ONE.subtract(level.getDiscountRate()))
                    .setScale(2, RoundingMode.HALF_UP);
                if (memberDiscountAmount.compareTo(bestDiscount) > 0) {
                    bestDiscount = memberDiscountAmount;
                    bestSource = "MEMBER";
                    bestLabel = level.getLevelName() == null ? "会员折扣" : level.getLevelName();
                }
            }
        }

        LocalDateTime now = LocalDateTime.now();
        List<PromotionEntity> activePromotions = promotionMapper.selectList(new LambdaQueryWrapper<PromotionEntity>()
            .eq(PromotionEntity::getStatus, ENABLED_STATUS)
            .le(PromotionEntity::getStartTime, now)
            .ge(PromotionEntity::getEndTime, now));
        for (PromotionEntity promotion : activePromotions) {
            if (isMemberOnlyPromotion(promotion) && member == null) {
                continue;
            }
            BigDecimal promotionDiscount = calculatePromotionDiscount(totalAmount, promotion);
            if (promotionDiscount.compareTo(promotionDiscountAmount) > 0) {
                promotionDiscountAmount = promotionDiscount;
            }
            if (promotionDiscount.compareTo(bestDiscount) > 0) {
                bestDiscount = promotionDiscount;
                bestSource = "PROMOTION";
                bestLabel = promotion.getPromotionName() == null ? "促销活动" : promotion.getPromotionName();
            }
        }
        return new DiscountChoice(
            memberDiscountAmount.min(totalAmount),
            promotionDiscountAmount.min(totalAmount),
            bestDiscount.min(totalAmount),
            bestSource,
            bestLabel
        );
    }

    private boolean isMemberOnlyPromotion(PromotionEntity promotion) {
        return promotion.getMemberOnly() != null && promotion.getMemberOnly() == 1;
    }

    private BigDecimal calculatePromotionDiscount(BigDecimal totalAmount, PromotionEntity promotion) {
        if (promotion.getDiscountValue() == null) {
            return BigDecimal.ZERO;
        }
        if (promotion.getPromotionType() != null && promotion.getPromotionType() == 1) {
            return totalAmount.multiply(BigDecimal.ONE.subtract(promotion.getDiscountValue()))
                .max(BigDecimal.ZERO)
                .setScale(2, RoundingMode.HALF_UP);
        }
        return promotion.getDiscountValue().min(totalAmount).setScale(2, RoundingMode.HALF_UP);
    }

    private BigDecimal calculateCouponDiscount(BigDecimal totalAmount, MemberEntity member, Long couponId) {
        if (couponId == null) {
            return BigDecimal.ZERO;
        }
        if (member == null) {
            throw new BusinessException("coupon usage requires member");
        }
        CouponValidationResult couponResult = validateCoupon(couponId, member, totalAmount);
        return couponResult.template.getDiscountAmount().min(totalAmount).setScale(2, RoundingMode.HALF_UP);
    }

    private void applyCouponUsage(Long couponId, MemberEntity member, BigDecimal totalAmount) {
        if (couponId == null) {
            return;
        }
        CouponValidationResult couponResult = validateCoupon(couponId, member, totalAmount);
        couponResult.coupon.setStatus(COUPON_STATUS_USED);
        couponResult.coupon.setUsedTime(LocalDateTime.now());
        couponMapper.updateById(couponResult.coupon);
    }

    private CouponValidationResult validateCoupon(Long couponId, MemberEntity member, BigDecimal totalAmount) {
        CouponEntity coupon = couponMapper.selectById(couponId);
        if (coupon == null || coupon.getStatus() == null || coupon.getStatus() != COUPON_STATUS_UNUSED) {
            throw new BusinessException("coupon unavailable");
        }
        if (!coupon.getMemberId().equals(member.getId())) {
            throw new BusinessException("coupon does not belong to current member");
        }
        CouponTemplateEntity template = couponTemplateMapper.selectById(coupon.getTemplateId());
        if (template == null || template.getStatus() == null || template.getStatus() != ENABLED_STATUS) {
            throw new BusinessException("coupon template unavailable");
        }
        if (template.getExpireTime() != null && template.getExpireTime().isBefore(LocalDateTime.now())) {
            throw new BusinessException("coupon expired");
        }
        if (template.getThresholdAmount() != null && totalAmount.compareTo(template.getThresholdAmount()) < 0) {
            throw new BusinessException("coupon threshold not met");
        }
        return new CouponValidationResult(coupon, template);
    }

    private void handleMemberBalancePayment(MemberEntity member, Integer payType, BigDecimal payAmount) {
        if (payType == null || payType != MEMBER_BALANCE_PAY_TYPE) {
            return;
        }
        if (member == null) {
            throw new BusinessException("member balance payment requires member");
        }
        if (member.getBalance().compareTo(payAmount) < 0) {
            throw new BusinessException("余额不足");
        }
        member.setBalance(member.getBalance().subtract(payAmount).setScale(2, RoundingMode.HALF_UP));
        memberMapper.updateById(member);
    }

    private void rewardMemberPoints(MemberEntity member, BigDecimal payAmount) {
        if (member == null || payAmount.compareTo(BigDecimal.ZERO) <= 0) {
            return;
        }
        int rewardPoints = calculateRewardPoints(payAmount);
        if (rewardPoints <= 0) {
            return;
        }
        member.setPoints(member.getPoints() + rewardPoints);
        memberMapper.updateById(member);

        MemberPointsLogEntity pointsLog = new MemberPointsLogEntity();
        pointsLog.setMemberId(member.getId());
        pointsLog.setChangePoints(rewardPoints);
        pointsLog.setAfterPoints(member.getPoints());
        pointsLog.setChangeType("ORDER_REWARD");
        pointsLog.setRemark("Member reward points from order payment");
        memberPointsLogMapper.insert(pointsLog);
    }

    private String formatAmount(BigDecimal amount) {
        return amount == null ? "0.00" : amount.setScale(2, RoundingMode.HALF_UP).toPlainString();
    }

    private int calculateRewardPoints(BigDecimal payAmount) {
        return payAmount.setScale(0, RoundingMode.DOWN).intValue();
    }

    private static class CouponValidationResult {
        private final CouponEntity coupon;
        private final CouponTemplateEntity template;

        private CouponValidationResult(CouponEntity coupon, CouponTemplateEntity template) {
            this.coupon = coupon;
            this.template = template;
        }
    }

    private static class DiscountChoice {
        private final BigDecimal memberDiscountAmount;
        private final BigDecimal promotionDiscountAmount;
        private final BigDecimal amount;
        private final String source;
        private final String label;

        private DiscountChoice(BigDecimal memberDiscountAmount,
                               BigDecimal promotionDiscountAmount,
                               BigDecimal amount,
                               String source,
                               String label) {
            this.memberDiscountAmount = memberDiscountAmount;
            this.promotionDiscountAmount = promotionDiscountAmount;
            this.amount = amount;
            this.source = source;
            this.label = label;
        }
    }

    private static class OrderPreviewCalculation {
        private final MemberEntity member;
        private final List<OrderItemEntity> orderItems;
        private final BigDecimal totalAmount;
        private final BigDecimal memberDiscountAmount;
        private final BigDecimal promotionDiscountAmount;
        private final BigDecimal bestAutoDiscountAmount;
        private final String bestAutoDiscountSource;
        private final String bestAutoDiscountLabel;
        private final BigDecimal couponDiscountAmount;
        private final BigDecimal manualDiscountAmount;
        private final BigDecimal totalDiscountAmount;
        private final BigDecimal payableAmount;
        private final Integer estimatedRewardPoints;

        private OrderPreviewCalculation(MemberEntity member,
                                        List<OrderItemEntity> orderItems,
                                        BigDecimal totalAmount,
                                        BigDecimal memberDiscountAmount,
                                        BigDecimal promotionDiscountAmount,
                                        BigDecimal bestAutoDiscountAmount,
                                        String bestAutoDiscountSource,
                                        String bestAutoDiscountLabel,
                                        BigDecimal couponDiscountAmount,
                                        BigDecimal manualDiscountAmount,
                                        BigDecimal totalDiscountAmount,
                                        BigDecimal payableAmount,
                                        Integer estimatedRewardPoints) {
            this.member = member;
            this.orderItems = orderItems;
            this.totalAmount = totalAmount;
            this.memberDiscountAmount = memberDiscountAmount;
            this.promotionDiscountAmount = promotionDiscountAmount;
            this.bestAutoDiscountAmount = bestAutoDiscountAmount;
            this.bestAutoDiscountSource = bestAutoDiscountSource;
            this.bestAutoDiscountLabel = bestAutoDiscountLabel;
            this.couponDiscountAmount = couponDiscountAmount;
            this.manualDiscountAmount = manualDiscountAmount;
            this.totalDiscountAmount = totalDiscountAmount;
            this.payableAmount = payableAmount;
            this.estimatedRewardPoints = estimatedRewardPoints;
        }
    }
}
