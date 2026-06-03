package com.cloudpos.merchant.controller;

import com.cloudpos.common.result.Result;
import com.cloudpos.framework.entity.UserEntity;
import com.cloudpos.merchant.dto.EmployeeSaveRequest;
import com.cloudpos.merchant.service.EmployeeService;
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
@RequestMapping("/api/employee")
@RequiredArgsConstructor
public class EmployeeController {

    private final EmployeeService employeeService;

    @PostMapping
    @PreAuthorize("hasAuthority('employee:add')")
    public Result<UserEntity> create(@Valid @RequestBody EmployeeSaveRequest request) {
        return Result.success(employeeService.create(request));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('employee:edit')")
    public Result<UserEntity> update(@PathVariable Long id, @Valid @RequestBody EmployeeSaveRequest request) {
        return Result.success(employeeService.update(id, request));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('employee:view')")
    public Result<UserEntity> detail(@PathVariable Long id) {
        return Result.success(employeeService.detail(id));
    }

    @GetMapping("/list")
    @PreAuthorize("hasAuthority('employee:view')")
    public Result<List<UserEntity>> list(@RequestParam(required = false) String keyword,
                                         @RequestParam(required = false) Integer status) {
        return Result.success(employeeService.list(keyword, status));
    }
}
