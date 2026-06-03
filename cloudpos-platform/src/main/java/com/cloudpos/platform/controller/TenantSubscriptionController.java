package com.cloudpos.platform.controller;

import com.cloudpos.common.result.Result;
import com.cloudpos.platform.dto.TenantSubscriptionSaveRequest;
import com.cloudpos.platform.entity.TenantSubscriptionEntity;
import com.cloudpos.platform.service.TenantSubscriptionService;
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
@RequestMapping("/api/platform/subscription")
@RequiredArgsConstructor
public class TenantSubscriptionController {

    private final TenantSubscriptionService tenantSubscriptionService;

    @PostMapping
    @PreAuthorize("hasAuthority('subscription:add')")
    public Result<TenantSubscriptionEntity> create(@Valid @RequestBody TenantSubscriptionSaveRequest request) {
        return Result.success(tenantSubscriptionService.create(request));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('subscription:edit')")
    public Result<TenantSubscriptionEntity> update(@PathVariable Long id,
                                                   @Valid @RequestBody TenantSubscriptionSaveRequest request) {
        return Result.success(tenantSubscriptionService.update(id, request));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('subscription:view')")
    public Result<TenantSubscriptionEntity> detail(@PathVariable Long id) {
        return Result.success(tenantSubscriptionService.getById(id));
    }

    @GetMapping("/list")
    @PreAuthorize("hasAuthority('subscription:view')")
    public Result<List<TenantSubscriptionEntity>> list() {
        return Result.success(tenantSubscriptionService.listAll());
    }
}
