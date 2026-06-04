package com.cloudpos.merchant.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.cloudpos.merchant.dto.CouponIssueRequest;
import com.cloudpos.merchant.dto.CouponTemplateSaveRequest;
import com.cloudpos.merchant.entity.CouponEntity;
import com.cloudpos.merchant.entity.CouponTemplateEntity;
import com.cloudpos.merchant.vo.MemberCouponResponse;
import java.util.List;

public interface CouponTemplateService extends IService<CouponTemplateEntity> {

    CouponTemplateEntity create(CouponTemplateSaveRequest request);

    CouponTemplateEntity update(Long id, CouponTemplateSaveRequest request);

    List<CouponTemplateEntity> listAll(Integer status);

    CouponEntity issue(Long templateId, CouponIssueRequest request);

    List<MemberCouponResponse> listMemberCoupons(Long memberId, Integer status);
}
