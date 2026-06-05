package com.cloudpos.merchant.controller;

import com.cloudpos.common.result.Result;
import com.cloudpos.framework.annotation.RequirePackageFeature;
import com.cloudpos.framework.tenant.PackageFeatureCodes;
import com.cloudpos.merchant.dto.CouponIssueRequest;
import com.cloudpos.merchant.dto.CouponTemplateSaveRequest;
import com.cloudpos.merchant.entity.CouponEntity;
import com.cloudpos.merchant.entity.CouponTemplateEntity;
import com.cloudpos.merchant.service.CouponTemplateService;
import com.cloudpos.merchant.vo.MemberCouponResponse;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import java.util.List;
import javax.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * Coupon template and coupon issuance API used by merchant marketing operations.
 */
@Api(tags = "优惠券模板")
@RestController
@RequestMapping("/api/marketing/coupon-template")
@RequiredArgsConstructor
public class CouponTemplateController {

    private final CouponTemplateService couponTemplateService;

    /**
     * Creates a coupon template for the current tenant.
     *
     * @param request coupon template request
     * @return created coupon template
     */
    @ApiOperation("创建优惠券模板")
    @PostMapping
    @PreAuthorize("hasAuthority('coupon:add')")
    @RequirePackageFeature(allOf = PackageFeatureCodes.MARKETING_MANAGEMENT)
    public Result<CouponTemplateEntity> create(@Valid @RequestBody CouponTemplateSaveRequest request) {
        return Result.success(couponTemplateService.create(request));
    }

    /**
     * Updates a coupon template.
     *
     * @param id coupon template identifier
     * @param request coupon template request
     * @return updated coupon template
     */
    @ApiOperation("更新优惠券模板")
    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('coupon:edit')")
    @RequirePackageFeature(allOf = PackageFeatureCodes.MARKETING_MANAGEMENT)
    public Result<CouponTemplateEntity> update(@PathVariable Long id, @Valid @RequestBody CouponTemplateSaveRequest request) {
        return Result.success(couponTemplateService.update(id, request));
    }

    /**
     * Lists coupon templates with an optional status filter.
     *
     * @param status optional coupon template status
     * @return coupon template list
     */
    @ApiOperation("查询优惠券模板列表")
    @GetMapping("/list")
    @PreAuthorize("hasAuthority('coupon:view')")
    @RequirePackageFeature(allOf = PackageFeatureCodes.MARKETING_MANAGEMENT)
    public Result<List<CouponTemplateEntity>> list(@RequestParam(required = false) Integer status) {
        return Result.success(couponTemplateService.listAll(status));
    }

    /**
     * Issues a coupon to a target member from a template.
     *
     * @param id coupon template identifier
     * @param request coupon issue request
     * @return issued coupon detail
     */
    @ApiOperation("发放优惠券")
    @PostMapping("/{id}/issue")
    @PreAuthorize("hasAuthority('coupon:issue')")
    @RequirePackageFeature(allOf = PackageFeatureCodes.MARKETING_MANAGEMENT)
    public Result<CouponEntity> issue(@PathVariable Long id, @Valid @RequestBody CouponIssueRequest request) {
        return Result.success(couponTemplateService.issue(id, request));
    }

    /**
     * Lists coupons already issued to a member.
     *
     * @param memberId member identifier
     * @param status optional coupon status
     * @return member coupon list
     */
    @ApiOperation("查询会员优惠券列表")
    @GetMapping("/member/{memberId}/list")
    @PreAuthorize("hasAnyAuthority('coupon:view','order:create')")
    @RequirePackageFeature(anyOf = {
        PackageFeatureCodes.MARKETING_MANAGEMENT,
        PackageFeatureCodes.POS_CHECKOUT
    })
    public Result<List<MemberCouponResponse>> listMemberCoupons(@PathVariable Long memberId,
                                                                @RequestParam(required = false) Integer status) {
        return Result.success(couponTemplateService.listMemberCoupons(memberId, status));
    }
}
