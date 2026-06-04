package com.cloudpos.merchant.controller;

import com.cloudpos.common.result.Result;
import com.cloudpos.framework.annotation.RequirePackageFeature;
import com.cloudpos.framework.tenant.PackageFeatureCodes;
import com.cloudpos.merchant.dto.ShiftCloseRequest;
import com.cloudpos.merchant.entity.ShiftHandoverEntity;
import com.cloudpos.merchant.service.PosShiftService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * POS 交班接口。
 */
@Api(tags = "POS 交班")
@RestController
@RequestMapping("/api/pos/shift")
@RequiredArgsConstructor
public class PosShiftController {

    private final PosShiftService posShiftService;

    /**
     * Returns the current cashier shift, opening one implicitly when business rules allow.
     *
     * @return current shift handover detail
     */
    @ApiOperation("查询当前班次")
    @GetMapping("/current")
    @PreAuthorize("hasAuthority('pos:shift')")
    @RequirePackageFeature(allOf = PackageFeatureCodes.POS_SHIFT)
    public Result<ShiftHandoverEntity> current() {
        return Result.success(posShiftService.current());
    }

    /**
     * Opens a new cashier shift for the current user.
     *
     * @return opened shift handover detail
     */
    @ApiOperation("开始交班班次")
    @PostMapping("/open")
    @PreAuthorize("hasAuthority('pos:shift')")
    @RequirePackageFeature(allOf = PackageFeatureCodes.POS_SHIFT)
    public Result<ShiftHandoverEntity> open() {
        return Result.success(posShiftService.open());
    }

    /**
     * Closes the active cashier shift and records reconciliation notes.
     *
     * @param request optional shift closing request
     * @return closed shift handover detail
     */
    @ApiOperation("结束交班班次")
    @PostMapping("/close")
    @PreAuthorize("hasAuthority('pos:shift')")
    @RequirePackageFeature(allOf = PackageFeatureCodes.POS_SHIFT)
    public Result<ShiftHandoverEntity> close(@RequestBody(required = false) ShiftCloseRequest request) {
        return Result.success(posShiftService.closeCurrent(request));
    }
}
