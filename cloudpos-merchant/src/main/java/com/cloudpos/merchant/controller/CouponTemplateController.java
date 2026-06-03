package com.cloudpos.merchant.controller;

import com.cloudpos.common.result.Result;
import com.cloudpos.merchant.dto.CouponIssueRequest;
import com.cloudpos.merchant.dto.CouponTemplateSaveRequest;
import com.cloudpos.merchant.entity.CouponEntity;
import com.cloudpos.merchant.entity.CouponTemplateEntity;
import com.cloudpos.merchant.service.CouponTemplateService;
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

@RestController
@RequestMapping("/api/marketing/coupon-template")
@RequiredArgsConstructor
public class CouponTemplateController {

    private final CouponTemplateService couponTemplateService;

    @PostMapping
    @PreAuthorize("hasAuthority('coupon:add')")
    public Result<CouponTemplateEntity> create(@Valid @RequestBody CouponTemplateSaveRequest request) {
        return Result.success(couponTemplateService.create(request));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('coupon:edit')")
    public Result<CouponTemplateEntity> update(@PathVariable Long id, @Valid @RequestBody CouponTemplateSaveRequest request) {
        return Result.success(couponTemplateService.update(id, request));
    }

    @GetMapping("/list")
    @PreAuthorize("hasAuthority('coupon:view')")
    public Result<List<CouponTemplateEntity>> list(@RequestParam(required = false) Integer status) {
        return Result.success(couponTemplateService.listAll(status));
    }

    @PostMapping("/{id}/issue")
    @PreAuthorize("hasAuthority('coupon:issue')")
    public Result<CouponEntity> issue(@PathVariable Long id, @Valid @RequestBody CouponIssueRequest request) {
        return Result.success(couponTemplateService.issue(id, request));
    }
}
