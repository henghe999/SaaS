package com.cloudpos.merchant.service.impl;

import cn.hutool.core.util.RandomUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.cloudpos.common.exception.BusinessException;
import com.cloudpos.framework.security.LoginUser;
import com.cloudpos.framework.security.SecurityUtils;
import com.cloudpos.merchant.dto.ShiftCloseRequest;
import com.cloudpos.merchant.entity.ShiftHandoverEntity;
import com.cloudpos.merchant.mapper.PaymentMapper;
import com.cloudpos.merchant.mapper.ShiftHandoverMapper;
import com.cloudpos.merchant.service.PosShiftService;
import com.cloudpos.merchant.vo.ShiftPaymentSummaryResponse;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * POS 交班服务实现。
 */
@Service
public class PosShiftServiceImpl implements PosShiftService {

    private static final int SHIFT_STATUS_OPEN = 0;
    private static final int SHIFT_STATUS_CLOSED = 1;
    private static final DateTimeFormatter SHIFT_NO_FORMATTER = DateTimeFormatter.ofPattern("yyyyMMddHHmmss");

    private final ShiftHandoverMapper shiftHandoverMapper;
    private final PaymentMapper paymentMapper;

    public PosShiftServiceImpl(ShiftHandoverMapper shiftHandoverMapper, PaymentMapper paymentMapper) {
        this.shiftHandoverMapper = shiftHandoverMapper;
        this.paymentMapper = paymentMapper;
    }

    @Override
    public ShiftHandoverEntity current() {
        LoginUser loginUser = SecurityUtils.getLoginUser();
        ShiftHandoverEntity current = shiftHandoverMapper.selectOne(new LambdaQueryWrapper<ShiftHandoverEntity>()
            .eq(ShiftHandoverEntity::getCashierId, loginUser.getUserId())
            .eq(ShiftHandoverEntity::getStatus, SHIFT_STATUS_OPEN)
            .orderByDesc(ShiftHandoverEntity::getStartedAt)
            .last("LIMIT 1"));
        if (current != null) {
            refreshSummary(current, null);
        }
        return current;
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
        LocalDateTime endedAt = LocalDateTime.now();
        current.setEndedAt(endedAt);
        refreshSummary(current, endedAt);
        current.setStatus(SHIFT_STATUS_CLOSED);
        current.setRemark(request == null ? null : request.getRemark());
        shiftHandoverMapper.updateById(current);
        return current;
    }

    private void refreshSummary(ShiftHandoverEntity shift, LocalDateTime endedAt) {
        ShiftPaymentSummaryResponse summary = paymentMapper.summarizeShiftPayments(
            shift.getTenantId(),
            shift.getCashierId(),
            shift.getStartedAt(),
            endedAt
        );
        shift.setOrderCount(summary == null || summary.getOrderCount() == null ? 0 : summary.getOrderCount());
        shift.setTotalAmount(normalizeAmount(summary == null ? null : summary.getTotalAmount()));
        shift.setCashAmount(normalizeAmount(summary == null ? null : summary.getCashAmount()));
        shift.setWechatAmount(normalizeAmount(summary == null ? null : summary.getWechatAmount()));
        shift.setAlipayAmount(normalizeAmount(summary == null ? null : summary.getAlipayAmount()));
        shift.setMemberBalanceAmount(normalizeAmount(summary == null ? null : summary.getMemberBalanceAmount()));
    }

    private BigDecimal normalizeAmount(BigDecimal amount) {
        return (amount == null ? BigDecimal.ZERO : amount).setScale(2, RoundingMode.HALF_UP);
    }
}
