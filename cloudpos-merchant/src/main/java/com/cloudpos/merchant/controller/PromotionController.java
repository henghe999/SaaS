package com.cloudpos.merchant.controller;

import com.cloudpos.common.result.Result;
import com.cloudpos.framework.annotation.RequirePackageFeature;
import com.cloudpos.framework.tenant.PackageFeatureCodes;
import com.cloudpos.merchant.dto.PromotionSaveRequest;
import com.cloudpos.merchant.entity.PromotionEntity;
import com.cloudpos.merchant.service.PromotionService;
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
 * Promotion management API used by merchant marketing operations.
 */
@Api(tags = "促销活动")
@RestController
@RequestMapping("/api/marketing/promotion")
@RequiredArgsConstructor
public class PromotionController {

    private final PromotionService promotionService;

    /**
     * Creates a promotion activity.
     *
     * @param request promotion save request
     * @return created promotion
     */
    @ApiOperation("创建促销活动")
    @PostMapping
    @PreAuthorize("hasAuthority('promotion:add')")
    @RequirePackageFeature(allOf = PackageFeatureCodes.MARKETING_MANAGEMENT)
    public Result<PromotionEntity> create(@Valid @RequestBody PromotionSaveRequest request) {
        return Result.success(promotionService.create(request));
    }

    /**
     * Updates a promotion activity.
     *
     * @param id promotion identifier
     * @param request promotion save request
     * @return updated promotion
     */
    @ApiOperation("更新促销活动")
    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('promotion:edit')")
    @RequirePackageFeature(allOf = PackageFeatureCodes.MARKETING_MANAGEMENT)
    public Result<PromotionEntity> update(@PathVariable Long id, @Valid @RequestBody PromotionSaveRequest request) {
        return Result.success(promotionService.update(id, request));
    }

    /**
     * Lists promotion activities with an optional status filter.
     *
     * @param status optional promotion status
     * @return promotion list
     */
    @ApiOperation("查询促销活动列表")
    @GetMapping("/list")
    @PreAuthorize("hasAuthority('promotion:view')")
    @RequirePackageFeature(allOf = PackageFeatureCodes.MARKETING_MANAGEMENT)
    public Result<List<PromotionEntity>> list(@RequestParam(required = false) Integer status) {
        return Result.success(promotionService.listAll(status));
    }
}
