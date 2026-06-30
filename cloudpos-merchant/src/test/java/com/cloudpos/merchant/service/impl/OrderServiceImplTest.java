package com.cloudpos.merchant.service.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.cloudpos.common.exception.BusinessException;
import com.cloudpos.framework.context.TenantContextHolder;
import com.cloudpos.framework.security.LoginUser;
import com.cloudpos.framework.mapper.UserMapper;
import com.cloudpos.merchant.dto.OrderCreateItemRequest;
import com.cloudpos.merchant.dto.OrderCreateRequest;
import com.cloudpos.merchant.dto.OrderRefundRequest;
import com.cloudpos.merchant.entity.CouponEntity;
import com.cloudpos.merchant.entity.CouponTemplateEntity;
import com.cloudpos.merchant.entity.MemberEntity;
import com.cloudpos.merchant.entity.MemberLevelEntity;
import com.cloudpos.merchant.entity.MemberPointsLogEntity;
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
import com.cloudpos.merchant.mapper.MemberMapper;
import com.cloudpos.merchant.mapper.MemberPointsLogMapper;
import com.cloudpos.merchant.mapper.OrderItemMapper;
import com.cloudpos.merchant.mapper.OrderMapper;
import com.cloudpos.merchant.mapper.PaymentMapper;
import com.cloudpos.merchant.mapper.ProductMapper;
import com.cloudpos.merchant.mapper.ProductSkuMapper;
import com.cloudpos.merchant.mapper.PromotionMapper;
import com.cloudpos.merchant.mapper.RefundMapper;
import com.cloudpos.merchant.vo.OrderDetailResponse;
import com.cloudpos.merchant.vo.OrderPreviewResponse;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.util.ReflectionTestUtils;

@ExtendWith(MockitoExtension.class)
class OrderServiceImplTest {

    @Mock
    private ProductMapper productMapper;
    @Mock
    private OrderItemMapper orderItemMapper;
    @Mock
    private PaymentMapper paymentMapper;
    @Mock
    private RefundMapper refundMapper;
    @Mock
    private MemberMapper memberMapper;
    @Mock
    private MemberLevelMapper memberLevelMapper;
    @Mock
    private CouponMapper couponMapper;
    @Mock
    private CouponTemplateMapper couponTemplateMapper;
    @Mock
    private PromotionMapper promotionMapper;
    @Mock
    private MemberPointsLogMapper memberPointsLogMapper;
    @Mock
    private OrderMapper orderMapper;
    @Mock
    private UserMapper userMapper;
    @Mock
    private ProductSkuMapper productSkuMapper;
    @Mock
    private DailyReportMapper dailyReportMapper;

    @InjectMocks
    private OrderServiceImpl orderService;

    @BeforeEach
    void setUp() {
        ReflectionTestUtils.setField(orderService, "baseMapper", orderMapper);

        LoginUser loginUser = new LoginUser(
            2L,
            1L,
            "merchant_admin",
            "encoded",
            "商户管理员",
            "merchant_admin",
            1,
            List.of("order:create")
        );
        SecurityContext context = SecurityContextHolder.createEmptyContext();
        context.setAuthentication(new UsernamePasswordAuthenticationToken(loginUser, null, loginUser.getAuthorities()));
        SecurityContextHolder.setContext(context);
        TenantContextHolder.setTenantId(1L);
    }

    @AfterEach
    void tearDown() {
        SecurityContextHolder.clearContext();
        TenantContextHolder.clear();
    }

    @Test
    void shouldApplyBestDiscountCouponAndRewardPoints() {
        OrderCreateRequest request = new OrderCreateRequest();
        request.setMemberId(1L);
        request.setCouponId(2L);
        request.setPayType(1);
        request.setDiscountAmount(new BigDecimal("5.00"));

        OrderCreateItemRequest item = new OrderCreateItemRequest();
        item.setProductId(11L);
        item.setQuantity(1);
        request.setItems(List.of(item));

        ProductEntity product = new ProductEntity();
        product.setId(11L);
        product.setProductName("招牌果茶");
        product.setPrice(new BigDecimal("100.00"));
        product.setStock(10);

        MemberEntity member = new MemberEntity();
        member.setId(1L);
        member.setLevelId(3L);
        member.setBalance(new BigDecimal("200.00"));
        member.setPoints(10);
        member.setStatus(1);

        MemberLevelEntity level = new MemberLevelEntity();
        level.setId(3L);
        level.setStatus(1);
        level.setDiscountRate(new BigDecimal("0.90"));

        PromotionEntity promotion = new PromotionEntity();
        promotion.setId(7L);
        promotion.setStatus(1);
        promotion.setPromotionType(1);
        promotion.setDiscountValue(new BigDecimal("0.85"));
        promotion.setStartTime(LocalDateTime.now().minusDays(1));
        promotion.setEndTime(LocalDateTime.now().plusDays(1));

        CouponEntity coupon = new CouponEntity();
        coupon.setId(2L);
        coupon.setMemberId(1L);
        coupon.setTemplateId(5L);
        coupon.setStatus(1);

        CouponTemplateEntity template = new CouponTemplateEntity();
        template.setId(5L);
        template.setStatus(1);
        template.setThresholdAmount(new BigDecimal("50.00"));
        template.setDiscountAmount(new BigDecimal("10.00"));
        template.setExpireTime(LocalDateTime.now().plusDays(30));

        when(productMapper.selectBatchIds(List.of(11L))).thenReturn(List.of(product));
        when(productSkuMapper.selectOne(any())).thenReturn(defaultSku(product));
        when(productSkuMapper.deductStock(1101L, 1)).thenReturn(1);
        when(memberMapper.selectById(1L)).thenReturn(member);
        when(memberLevelMapper.selectById(3L)).thenReturn(level);
        when(promotionMapper.selectList(any())).thenReturn(List.of(promotion));
        when(couponMapper.selectById(2L)).thenReturn(coupon);
        when(couponTemplateMapper.selectById(5L)).thenReturn(template);
        when(orderMapper.insert(any(OrderEntity.class))).thenAnswer(invocation -> {
            OrderEntity order = invocation.getArgument(0);
            order.setId(99L);
            return 1;
        });
        when(orderItemMapper.insert(any(OrderItemEntity.class))).thenReturn(1);
        when(paymentMapper.insert(any(PaymentEntity.class))).thenReturn(1);
        when(memberMapper.updateById(any(MemberEntity.class))).thenReturn(1);
        when(couponMapper.updateById(any(CouponEntity.class))).thenReturn(1);
        when(memberPointsLogMapper.insert(any(MemberPointsLogEntity.class))).thenReturn(1);

        OrderDetailResponse response = orderService.create(request);

        assertEquals(new BigDecimal("100.00"), response.getOrder().getTotalAmount());
        assertEquals(new BigDecimal("30.00"), response.getOrder().getDiscountAmount());
        assertEquals(new BigDecimal("70.00"), response.getOrder().getPayAmount());
        verify(couponMapper).updateById(any(CouponEntity.class));
        verify(memberPointsLogMapper).insert(any(MemberPointsLogEntity.class));
        verify(memberMapper).updateById(eq(member));
        assertEquals(80, member.getPoints());
    }

    @Test
    void shouldRejectMemberBalancePaymentWhenBalanceIsInsufficient() {
        OrderCreateRequest request = new OrderCreateRequest();
        request.setMemberId(1L);
        request.setPayType(4);

        OrderCreateItemRequest item = new OrderCreateItemRequest();
        item.setProductId(11L);
        item.setQuantity(1);
        request.setItems(List.of(item));

        ProductEntity product = new ProductEntity();
        product.setId(11L);
        product.setProductName("招牌果茶");
        product.setPrice(new BigDecimal("100.00"));
        product.setStock(10);

        MemberEntity member = new MemberEntity();
        member.setId(1L);
        member.setBalance(new BigDecimal("20.00"));
        member.setPoints(0);
        member.setStatus(1);

        when(productMapper.selectBatchIds(List.of(11L))).thenReturn(List.of(product));
        when(productSkuMapper.selectOne(any())).thenReturn(defaultSku(product));
        when(memberMapper.selectById(1L)).thenReturn(member);
        when(promotionMapper.selectList(any())).thenReturn(List.of());

        assertThrows(BusinessException.class, () -> orderService.create(request));

        verify(orderMapper, never()).insert(any(OrderEntity.class));
    }

    @Test
    void shouldPreviewBestPromotionWithoutWritingData() {
        OrderCreateRequest request = new OrderCreateRequest();
        request.setMemberId(1L);
        request.setCouponId(2L);
        request.setPayType(2);
        request.setDiscountAmount(new BigDecimal("5.00"));

        OrderCreateItemRequest item = new OrderCreateItemRequest();
        item.setProductId(11L);
        item.setQuantity(1);
        request.setItems(List.of(item));

        ProductEntity product = new ProductEntity();
        product.setId(11L);
        product.setProductName("招牌果茶");
        product.setPrice(new BigDecimal("100.00"));
        product.setStock(10);

        MemberEntity member = new MemberEntity();
        member.setId(1L);
        member.setLevelId(3L);
        member.setBalance(new BigDecimal("200.00"));
        member.setPoints(10);
        member.setStatus(1);

        MemberLevelEntity level = new MemberLevelEntity();
        level.setId(3L);
        level.setLevelName("黄金会员");
        level.setStatus(1);
        level.setDiscountRate(new BigDecimal("0.92"));

        PromotionEntity promotion = new PromotionEntity();
        promotion.setId(7L);
        promotion.setPromotionName("夏日折扣");
        promotion.setStatus(1);
        promotion.setPromotionType(1);
        promotion.setDiscountValue(new BigDecimal("0.80"));
        promotion.setStartTime(LocalDateTime.now().minusDays(1));
        promotion.setEndTime(LocalDateTime.now().plusDays(1));

        CouponEntity coupon = new CouponEntity();
        coupon.setId(2L);
        coupon.setMemberId(1L);
        coupon.setTemplateId(5L);
        coupon.setStatus(1);

        CouponTemplateEntity template = new CouponTemplateEntity();
        template.setId(5L);
        template.setStatus(1);
        template.setThresholdAmount(new BigDecimal("50.00"));
        template.setDiscountAmount(new BigDecimal("10.00"));
        template.setExpireTime(LocalDateTime.now().plusDays(30));

        when(productMapper.selectBatchIds(List.of(11L))).thenReturn(List.of(product));
        when(productSkuMapper.selectOne(any())).thenReturn(defaultSku(product));
        when(memberMapper.selectById(1L)).thenReturn(member);
        when(memberLevelMapper.selectById(3L)).thenReturn(level);
        when(promotionMapper.selectList(any())).thenReturn(List.of(promotion));
        when(couponMapper.selectById(2L)).thenReturn(coupon);
        when(couponTemplateMapper.selectById(5L)).thenReturn(template);

        OrderPreviewResponse response = orderService.preview(request);

        assertEquals(new BigDecimal("100.00"), response.getTotalAmount());
        assertEquals(new BigDecimal("8.00"), response.getMemberDiscountAmount());
        assertEquals(new BigDecimal("20.00"), response.getPromotionDiscountAmount());
        assertEquals(new BigDecimal("20.00"), response.getBestAutoDiscountAmount());
        assertEquals("PROMOTION", response.getBestAutoDiscountSource());
        assertEquals("夏日折扣", response.getBestAutoDiscountLabel());
        assertEquals(new BigDecimal("10.00"), response.getCouponDiscountAmount());
        assertEquals(new BigDecimal("5.00"), response.getManualDiscountAmount());
        assertEquals(new BigDecimal("35.00"), response.getTotalDiscountAmount());
        assertEquals(new BigDecimal("65.00"), response.getPayableAmount());
        assertEquals(65, response.getEstimatedRewardPoints());
        verify(orderMapper, never()).insert(any(OrderEntity.class));
        verify(couponMapper, never()).updateById(any(CouponEntity.class));
    }

    @Test
    void shouldSkipMemberOnlyPromotionWithoutMember() {
        OrderCreateRequest request = new OrderCreateRequest();
        request.setPayType(1);

        OrderCreateItemRequest item = new OrderCreateItemRequest();
        item.setProductId(11L);
        item.setQuantity(1);
        request.setItems(List.of(item));

        ProductEntity product = new ProductEntity();
        product.setId(11L);
        product.setProductName("招牌果茶");
        product.setPrice(new BigDecimal("100.00"));
        product.setStock(10);

        PromotionEntity promotion = new PromotionEntity();
        promotion.setId(7L);
        promotion.setPromotionName("会员专享半价");
        promotion.setStatus(1);
        promotion.setPromotionType(1);
        promotion.setDiscountValue(new BigDecimal("0.50"));
        promotion.setMemberOnly(1);
        promotion.setStartTime(LocalDateTime.now().minusDays(1));
        promotion.setEndTime(LocalDateTime.now().plusDays(1));

        when(productMapper.selectBatchIds(List.of(11L))).thenReturn(List.of(product));
        when(productSkuMapper.selectOne(any())).thenReturn(defaultSku(product));
        when(promotionMapper.selectList(any())).thenReturn(List.of(promotion));

        OrderPreviewResponse response = orderService.preview(request);

        assertEquals(BigDecimal.ZERO, response.getPromotionDiscountAmount());
        assertEquals(BigDecimal.ZERO, response.getBestAutoDiscountAmount());
        assertEquals("NONE", response.getBestAutoDiscountSource());
        assertEquals(new BigDecimal("100.00"), response.getPayableAmount());
    }

    @Test
    void shouldApplyMemberOnlyPromotionWithMember() {
        OrderCreateRequest request = new OrderCreateRequest();
        request.setMemberId(1L);
        request.setPayType(1);

        OrderCreateItemRequest item = new OrderCreateItemRequest();
        item.setProductId(11L);
        item.setQuantity(1);
        request.setItems(List.of(item));

        ProductEntity product = new ProductEntity();
        product.setId(11L);
        product.setProductName("招牌果茶");
        product.setPrice(new BigDecimal("100.00"));
        product.setStock(10);

        MemberEntity member = new MemberEntity();
        member.setId(1L);
        member.setBalance(BigDecimal.ZERO);
        member.setPoints(0);
        member.setStatus(1);

        PromotionEntity promotion = new PromotionEntity();
        promotion.setId(7L);
        promotion.setPromotionName("会员专享半价");
        promotion.setStatus(1);
        promotion.setPromotionType(1);
        promotion.setDiscountValue(new BigDecimal("0.50"));
        promotion.setMemberOnly(1);
        promotion.setStartTime(LocalDateTime.now().minusDays(1));
        promotion.setEndTime(LocalDateTime.now().plusDays(1));

        when(productMapper.selectBatchIds(List.of(11L))).thenReturn(List.of(product));
        when(productSkuMapper.selectOne(any())).thenReturn(defaultSku(product));
        when(memberMapper.selectById(1L)).thenReturn(member);
        when(promotionMapper.selectList(any())).thenReturn(List.of(promotion));

        OrderPreviewResponse response = orderService.preview(request);

        assertEquals(new BigDecimal("50.00"), response.getPromotionDiscountAmount());
        assertEquals(new BigDecimal("50.00"), response.getBestAutoDiscountAmount());
        assertEquals("PROMOTION", response.getBestAutoDiscountSource());
        assertEquals("会员专享半价", response.getBestAutoDiscountLabel());
        assertEquals(new BigDecimal("50.00"), response.getPayableAmount());
    }

    @Test
    void shouldLoadOrderDetailWithSkuItemsAndCashierAccount() {
        OrderEntity order = new OrderEntity();
        order.setId(99L);
        order.setOrderNo("202606220001");
        order.setCashierId(5L);
        order.setCashierAccount("cashier_01");
        order.setPayType(2);
        order.setStatus(1);
        order.setTotalAmount(new BigDecimal("30.00"));
        order.setDiscountAmount(new BigDecimal("3.00"));
        order.setPayAmount(new BigDecimal("27.00"));

        OrderItemEntity item = new OrderItemEntity();
        item.setId(100L);
        item.setOrderId(99L);
        item.setProductId(11L);
        item.setSkuId(1101L);
        item.setSkuCode("690100000001");
        item.setSkuName("默认规格");
        item.setProductName("招牌果茶");
        item.setPrice(new BigDecimal("30.00"));
        item.setQuantity(1);
        item.setSubtotalAmount(new BigDecimal("30.00"));

        when(orderMapper.selectDetailById(99L)).thenReturn(order);
        when(orderItemMapper.selectList(any())).thenReturn(List.of(item));

        OrderDetailResponse response = orderService.detail(99L);

        assertEquals("cashier_01", response.getCashierAccount());
        assertEquals(1, response.getItems().size());
        assertEquals(1101L, response.getItems().get(0).getSkuId());
        assertEquals("默认规格", response.getItems().get(0).getSkuName());
    }

    @Test
    void shouldRefundSkuOrderAndRefreshStockAndDailyReport() {
        OrderEntity order = new OrderEntity();
        order.setId(99L);
        order.setPayAmount(new BigDecimal("18.00"));
        order.setStatus(1);
        order.setCreateTime(LocalDateTime.of(2026, 6, 22, 10, 30));

        OrderItemEntity item = new OrderItemEntity();
        item.setOrderId(99L);
        item.setProductId(11L);
        item.setSkuId(1101L);
        item.setProductName("招牌果茶");
        item.setSkuName("默认规格");
        item.setQuantity(2);

        OrderRefundRequest request = new OrderRefundRequest();
        request.setRefundAmount(new BigDecimal("18.00"));
        request.setReason("客户退款");

        when(orderMapper.selectById(99L)).thenReturn(order);
        when(orderItemMapper.selectList(any())).thenReturn(List.of(item));
        when(productSkuMapper.increaseStock(1101L, 2)).thenReturn(1);
        when(productMapper.refreshSkuStock(11L)).thenReturn(1);
        when(refundMapper.insert(any(RefundEntity.class))).thenReturn(1);
        when(orderMapper.updateById(any(OrderEntity.class))).thenReturn(1);
        when(dailyReportMapper.refreshForDate(1L, LocalDate.of(2026, 6, 22))).thenReturn(1);

        orderService.refund(99L, request);

        assertEquals(2, order.getStatus());
        verify(productSkuMapper).increaseStock(1101L, 2);
        verify(productMapper).refreshSkuStock(11L);
        verify(refundMapper).insert(any(RefundEntity.class));
        verify(dailyReportMapper).refreshForDate(1L, LocalDate.of(2026, 6, 22));
    }

    private ProductSkuEntity defaultSku(ProductEntity product) {
        ProductSkuEntity sku = new ProductSkuEntity();
        sku.setId(product.getId() * 100 + 1);
        sku.setProductId(product.getId());
        sku.setSkuCode(product.getBarcode() == null ? "SKU-" + product.getId() : product.getBarcode());
        sku.setSkuName("默认规格");
        sku.setPrice(product.getPrice());
        sku.setStock(product.getStock());
        sku.setStatus(product.getStatus() == null ? 1 : product.getStatus());
        return sku;
    }
}
