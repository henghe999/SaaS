package com.cloudpos.merchant.controller;

import com.cloudpos.common.result.Result;
import com.cloudpos.framework.annotation.RequirePackageFeature;
import com.cloudpos.framework.tenant.PackageFeatureCodes;
import com.cloudpos.merchant.dto.StoreSettingSaveRequest;
import com.cloudpos.merchant.entity.StoreSettingEntity;
import com.cloudpos.merchant.service.StoreSettingService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import javax.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 店铺设置接口。
 */
@Api(tags = "店铺设置")
@RestController
@RequestMapping("/api/store/setting")
@RequiredArgsConstructor
public class StoreSettingController {

    private final StoreSettingService storeSettingService;

    /**
     * Returns the current store setting aggregate for the tenant.
     *
     * @return current store setting
     */
    @ApiOperation("查询店铺设置")
    @GetMapping
    @PreAuthorize("hasAuthority('store:setting')")
    @RequirePackageFeature(allOf = PackageFeatureCodes.STORE_SETTING)
    public Result<StoreSettingEntity> current() {
        return Result.success(storeSettingService.current());
    }

    /**
     * Saves store metadata, receipt configuration, payment switches, and notice text.
     *
     * @param request store setting save request
     * @return saved store setting
     */
    @ApiOperation("保存店铺设置")
    @PutMapping
    @PreAuthorize("hasAuthority('store:setting')")
    @RequirePackageFeature(allOf = PackageFeatureCodes.STORE_SETTING)
    public Result<StoreSettingEntity> save(@Valid @RequestBody StoreSettingSaveRequest request) {
        return Result.success(storeSettingService.save(request));
    }
}
