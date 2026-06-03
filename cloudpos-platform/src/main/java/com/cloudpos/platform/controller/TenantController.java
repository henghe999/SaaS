package com.cloudpos.platform.controller;

import com.cloudpos.common.result.Result;
import com.cloudpos.platform.dto.TenantSaveRequest;
import com.cloudpos.platform.entity.TenantEntity;
import com.cloudpos.platform.service.TenantService;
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
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/platform/tenant")
@RequiredArgsConstructor
public class TenantController {

    private final TenantService tenantService;

    @PostMapping
    @PreAuthorize("hasAuthority('tenant:add')")
    public Result<TenantEntity> create(@Valid @RequestBody TenantSaveRequest request) {
        return Result.success(tenantService.create(request));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('tenant:edit')")
    public Result<TenantEntity> update(@PathVariable Long id, @Valid @RequestBody TenantSaveRequest request) {
        return Result.success(tenantService.update(id, request));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('tenant:view')")
    public Result<TenantEntity> detail(@PathVariable Long id) {
        return Result.success(tenantService.getById(id));
    }

    @GetMapping("/list")
    @PreAuthorize("hasAuthority('tenant:view')")
    public Result<List<TenantEntity>> list() {
        return Result.success(tenantService.listAll());
    }
}
