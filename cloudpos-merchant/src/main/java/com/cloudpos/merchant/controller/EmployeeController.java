package com.cloudpos.merchant.controller;

import com.cloudpos.common.result.Result;
import com.cloudpos.framework.annotation.RequirePackageFeature;
import com.cloudpos.framework.tenant.PackageFeatureCodes;
import com.cloudpos.merchant.dto.EmployeeSaveRequest;
import com.cloudpos.merchant.entity.ShiftHandoverEntity;
import com.cloudpos.merchant.service.EmployeeService;
import com.cloudpos.merchant.vo.EmployeeListItemResponse;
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
 * Merchant employee management API. Store employees also act as cashier accounts.
 */
@Api(tags = "员工管理")
@RestController
@RequestMapping("/api/employee")
@RequiredArgsConstructor
public class EmployeeController {

    private final EmployeeService employeeService;

    /**
     * Creates an employee account for the current store.
     *
     * @param request employee save request
     * @return created employee
     */
    @ApiOperation("创建员工账号")
    @PostMapping
    @PreAuthorize("hasAuthority('employee:add')")
    @RequirePackageFeature(allOf = PackageFeatureCodes.EMPLOYEE_MANAGEMENT)
    public Result<EmployeeListItemResponse> create(@Valid @RequestBody EmployeeSaveRequest request) {
        return Result.success(employeeService.create(request));
    }

    /**
     * Updates an employee account.
     *
     * @param id employee identifier
     * @param request employee save request
     * @return updated employee
     */
    @ApiOperation("更新员工账号")
    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('employee:edit')")
    @RequirePackageFeature(allOf = PackageFeatureCodes.EMPLOYEE_MANAGEMENT)
    public Result<EmployeeListItemResponse> update(@PathVariable Long id, @Valid @RequestBody EmployeeSaveRequest request) {
        return Result.success(employeeService.update(id, request));
    }

    /**
     * Loads an employee by identifier.
     *
     * @param id employee identifier
     * @return employee detail
     */
    @ApiOperation("查询员工详情")
    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('employee:view')")
    @RequirePackageFeature(allOf = PackageFeatureCodes.EMPLOYEE_MANAGEMENT)
    public Result<EmployeeListItemResponse> detail(@PathVariable Long id) {
        return Result.success(employeeService.detail(id));
    }

    /**
     * Lists employees with optional keyword and status filters.
     *
     * @param keyword optional employee keyword
     * @param status optional employee status
     * @return employee list
     */
    @ApiOperation("查询员工列表")
    @GetMapping("/list")
    @PreAuthorize("hasAuthority('employee:view')")
    @RequirePackageFeature(allOf = PackageFeatureCodes.EMPLOYEE_MANAGEMENT)
    public Result<List<EmployeeListItemResponse>> list(@RequestParam(required = false) String keyword,
                                                       @RequestParam(required = false) Integer status) {
        return Result.success(employeeService.list(keyword, status));
    }

    /**
     * Lists recent shift handovers for an employee.
     *
     * @param id employee identifier
     * @return recent shift handover records
     */
    @ApiOperation("查询员工近一周班次记录")
    @GetMapping("/{id}/shifts")
    @PreAuthorize("hasAuthority('employee:view')")
    @RequirePackageFeature(allOf = PackageFeatureCodes.EMPLOYEE_MANAGEMENT)
    public Result<List<ShiftHandoverEntity>> shifts(@PathVariable Long id) {
        return Result.success(employeeService.listRecentShifts(id));
    }
}
