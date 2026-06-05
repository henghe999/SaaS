package com.cloudpos.merchant.service.impl;

import cn.hutool.core.date.LocalDateTimeUtil;
import cn.hutool.core.util.RandomUtil;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.cloudpos.common.exception.BusinessException;
import com.cloudpos.merchant.dto.CouponIssueRequest;
import com.cloudpos.merchant.dto.CouponTemplateSaveRequest;
import com.cloudpos.merchant.entity.CouponEntity;
import com.cloudpos.merchant.entity.CouponTemplateEntity;
import com.cloudpos.merchant.entity.MemberEntity;
import com.cloudpos.merchant.vo.MemberCouponResponse;
import com.cloudpos.merchant.mapper.CouponMapper;
import com.cloudpos.merchant.mapper.CouponTemplateMapper;
import com.cloudpos.merchant.mapper.MemberMapper;
import com.cloudpos.merchant.service.CouponTemplateService;
import java.time.LocalDateTime;
import java.util.Map;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CouponTemplateServiceImpl extends ServiceImpl<CouponTemplateMapper, CouponTemplateEntity> implements CouponTemplateService {

    private final CouponMapper couponMapper;
    private final MemberMapper memberMapper;

    public CouponTemplateServiceImpl(CouponMapper couponMapper, MemberMapper memberMapper) {
        this.couponMapper = couponMapper;
        this.memberMapper = memberMapper;
    }

    @Override
    public CouponTemplateEntity create(CouponTemplateSaveRequest request) {
        CouponTemplateEntity entity = new CouponTemplateEntity();
        copy(request, entity);
        entity.setIssuedCount(0);
        save(entity);
        return entity;
    }

    @Override
    public CouponTemplateEntity update(Long id, CouponTemplateSaveRequest request) {
        CouponTemplateEntity entity = getById(id);
        if (entity == null) {
            throw new BusinessException("coupon template not found");
        }
        copy(request, entity);
        updateById(entity);
        return entity;
    }

    @Override
    public List<CouponTemplateEntity> listAll(Integer status) {
        return lambdaQuery()
            .eq(status != null, CouponTemplateEntity::getStatus, status)
            .orderByDesc(CouponTemplateEntity::getCreateTime)
            .list();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public CouponEntity issue(Long templateId, CouponIssueRequest request) {
        CouponTemplateEntity template = getById(templateId);
        if (template == null) {
            throw new BusinessException("coupon template not found");
        }
        if (template.getStatus() == null || template.getStatus() != 1) {
            throw new BusinessException("coupon template disabled");
        }
        if (template.getIssuedCount() >= template.getTotalCount()) {
            throw new BusinessException("coupon template out of stock");
        }
        if (template.getExpireTime().isBefore(LocalDateTime.now())) {
            throw new BusinessException("coupon template expired");
        }
        MemberEntity member = memberMapper.selectById(request.getMemberId());
        if (member == null) {
            throw new BusinessException("member not found");
        }

        CouponEntity coupon = new CouponEntity();
        coupon.setTemplateId(templateId);
        coupon.setMemberId(request.getMemberId());
        coupon.setCouponCode("CP" + LocalDateTimeUtil.formatNormal(LocalDateTime.now()).replace("-", "").replace(":", "").replace(" ", "") + RandomUtil.randomNumbers(4));
        coupon.setStatus(1);
        coupon.setReceivedTime(LocalDateTime.now());
        couponMapper.insert(coupon);

        template.setIssuedCount(template.getIssuedCount() + 1);
        updateById(template);
        return coupon;
    }

    @Override
    public List<MemberCouponResponse> listMemberCoupons(Long memberId, Integer status) {
        MemberEntity member = memberMapper.selectById(memberId);
        if (member == null) {
            throw new BusinessException("member not found");
        }
        List<CouponEntity> coupons = couponMapper.selectList(lambdaQueryCoupon(memberId, status));
        if (coupons == null || coupons.isEmpty()) {
            return List.of();
        }
        Set<Long> templateIds = coupons.stream().map(CouponEntity::getTemplateId).collect(Collectors.toSet());
        Map<Long, CouponTemplateEntity> templateMap = listByIds(templateIds).stream()
            .collect(Collectors.toMap(CouponTemplateEntity::getId, item -> item));
        return coupons.stream()
            .filter(coupon -> isVisibleMemberCoupon(coupon, templateMap.get(coupon.getTemplateId()), status))
            .map(coupon -> {
                CouponTemplateEntity template = templateMap.get(coupon.getTemplateId());
                return MemberCouponResponse.builder()
                    .couponId(coupon.getId())
                    .templateId(coupon.getTemplateId())
                    .templateName(template == null ? "" : template.getTemplateName())
                    .thresholdAmount(template == null ? null : template.getThresholdAmount())
                    .discountAmount(template == null ? null : template.getDiscountAmount())
                    .status(coupon.getStatus())
                    .expireTime(template == null ? null : template.getExpireTime())
                    .build();
            })
            .collect(Collectors.toList());
    }

    private boolean isVisibleMemberCoupon(CouponEntity coupon, CouponTemplateEntity template, Integer status) {
        if (status == null) {
            return true;
        }
        if (coupon.getStatus() == null || !coupon.getStatus().equals(status)) {
            return false;
        }
        if (status != 1) {
            return true;
        }
        return template != null
            && template.getStatus() != null
            && template.getStatus() == 1
            && template.getExpireTime() != null
            && !template.getExpireTime().isBefore(LocalDateTime.now());
    }

    private void copy(CouponTemplateSaveRequest request, CouponTemplateEntity entity) {
        entity.setTemplateName(request.getTemplateName());
        entity.setCouponType(request.getCouponType());
        entity.setThresholdAmount(request.getThresholdAmount());
        entity.setDiscountAmount(request.getDiscountAmount());
        entity.setTotalCount(request.getTotalCount());
        entity.setStatus(request.getStatus());
        entity.setExpireTime(request.getExpireTime());
    }

    private com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<CouponEntity> lambdaQueryCoupon(Long memberId, Integer status) {
        return new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<CouponEntity>()
            .eq(CouponEntity::getMemberId, memberId)
            .eq(status != null, CouponEntity::getStatus, status)
            .orderByDesc(CouponEntity::getReceivedTime);
    }
}
