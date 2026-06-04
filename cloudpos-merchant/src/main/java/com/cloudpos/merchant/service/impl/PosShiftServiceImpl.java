package com.cloudpos.merchant.service.impl;

import cn.hutool.core.util.RandomUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.cloudpos.common.exception.BusinessException;
import com.cloudpos.framework.security.LoginUser;
import com.cloudpos.framework.security.SecurityUtils;
import com.cloudpos.merchant.dto.ShiftCloseRequest;
import com.cloudpos.merchant.entity.OrderEntity;
import com.cloudpos.merchant.entity.ShiftHandoverEntity;
import com.cloudpos.merchant.mapper.OrderMapper;
import com.cloudpos.merchant.mapper.ShiftHandoverMapper;
import com.cloudpos.merchant.service.PosShiftService;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * POS 交班服务实现。
 */
@Service
public class PosShiftServiceImpl implements PosShiftService {

    private static final int SHIFT_STATUS_OPEN = 0;
    private static final int SHIFT_STATUS_CLOSED = 1;
    private static final int CASH_PAY_TYPE = 1;
    private static final int WECHAT_PAY_TYPE = 2;
    private static final int ALIPAY_PAY_TYPE = 3;
    private static final int MEMBER_PAY_TYPE = 4;
    private static final DateTimeFormatter SHIFT_NO_FORMATTER = DateTimeFormatter.ofPattern("yyyyMMddHHmmss");

    private final ShiftHandoverMapper shiftHandoverMapper;
    private final OrderMapper orderMapper;

    public PosShiftServiceImpl(ShiftHandoverMapper shiftHandoverMapper, OrderMapper orderMapper) {
        this.shiftHandoverMapper = shiftHandoverMapper;
        this.orderMapper = orderMapper;
    }

    @Override
    public ShiftHandoverEntity current() {
        LoginUser loginUser = SecurityUtils.getLoginUser();
        return shiftHandoverMapper.selectOne(new LambdaQueryWrapper<ShiftHandoverEntity>()
            .eq(ShiftHandoverEntity::getCashierId, loginUser.getUserId())
            .eq(ShiftHandoverEntity::getStatus, SHIFT_STATUS_OPEN)
            .orderByDesc(ShiftHandoverEntity::getStartedAt)
            .last("LIMIT 1"));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ShiftHandoverEntity open() {
        ShiftHandoverEntity current = current();
        if (current != null) {
            return current;
        }
        LoginUser loginUser = SecurityUtils.getLoginUser();
        ShiftHandoverEntity entity = new ShiftHandoverEntity();
        entity.setTenantId(loginUser.getTenantId());
        entity.setCashierId(loginUser.getUserId());
        entity.setShiftNo("SHIFT" + LocalDateTime.now().format(SHIFT_NO_FORMATTER) + RandomUtil.randomNumbers(4));
        entity.setStartedAt(LocalDateTime.now());
        entity.setOrderCount(0);
        entity.setTotalAmount(BigDecimal.ZERO);
        entity.setCashAmount(BigDecimal.ZERO);
        entity.setWechatAmount(BigDecimal.ZERO);
        entity.setAlipayAmount(BigDecimal.ZERO);
        entity.setMemberBalanceAmount(BigDecimal.ZERO);
        entity.setStatus(SHIFT_STATUS_OPEN);
        shiftHandoverMapper.insert(entity);
        return entity;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ShiftHandoverEntity closeCurrent(ShiftCloseRequest request) {
        ShiftHandoverEntity current = current();
        if (current == null) {
            throw new BusinessException("current shift not found");
        }
        List<OrderEntity> orders = orderMapper.selectList(new LambdaQueryWrapper<OrderEntity>()
            .eq(OrderEntity::getCashierId, current.getCashierId())
            .ge(OrderEntity::getCreateTime, current.getStartedAt())
            .orderByAsc(OrderEntity::getCreateTime));
        current.setEndedAt(LocalDateTime.now());
        current.setOrderCount(orders.size());
        current.setTotalAmount(sumByType(orders, null));
        current.setCashAmount(sumByType(orders, CASH_PAY_TYPE));
        current.setWechatAmount(sumByType(orders, WECHAT_PAY_TYPE));
        current.setAlipayAmount(sumByType(orders, ALIPAY_PAY_TYPE));
        current.setMemberBalanceAmount(sumByType(orders, MEMBER_PAY_TYPE));
        current.setStatus(SHIFT_STATUS_CLOSED);
        current.setRemark(request == null ? null : request.getRemark());
        shiftHandoverMapper.updateById(current);
        return current;
    }

    private BigDecimal sumByType(List<OrderEntity> orders, Integer payType) {
        return orders.stream()
            .filter(order -> payType == null || payType.equals(order.getPayType()))
            .map(OrderEntity::getPayAmount)
            .reduce(BigDecimal.ZERO, BigDecimal::add)
            .setScale(2, RoundingMode.HALF_UP);
    }
}
