package com.cloudpos.platform.controller;

import com.cloudpos.common.result.Result;
import com.cloudpos.platform.dto.TenantSubscriptionSaveRequest;
import com.cloudpos.platform.entity.TenantSubscriptionEntity;
import com.cloudpos.platform.service.TenantSubscriptionService;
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
import org.springframework.web.bind.annotation.RestController;

/**
 * Platform tenant subscription API.
 */
@Api(tags = "租户订阅")
@RestController
@RequestMapping("/api/platform/subscription")
@RequiredArgsConstructor
public class TenantSubscriptionController {

    private final TenantSubscriptionService tenantSubscriptionService;

    /**
     * Creates a tenant subscription.
     *
     * @param request subscription save request
     * @return created subscription
     */
    @ApiOperation("创建租户订阅")
    @PostMapping
    @PreAuthorize("hasAuthority('subscription:add')")
    public Result<TenantSubscriptionEntity> create(@Valid @RequestBody TenantSubscriptionSaveRequest request) {
        return Result.success(tenantSubscriptionService.create(request));
    }

    /**
     * Updates a tenant subscription.
     *
     * @param id subscription identifier
     * @param request subscription save request
     * @return updated subscription
     */
    @ApiOperation("更新租户订阅")
    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('subscription:edit')")
    public Result<TenantSubscriptionEntity> update(@PathVariable Long id,
                                                   @Valid @RequestBody TenantSubscriptionSaveRequest request) {
        return Result.success(tenantSubscriptionService.update(id, request));
    }

    /**
     * Loads a tenant subscription by identifier.
     *
     * @param id subscription identifier
     * @return subscription detail
     */
    @ApiOperation("查询租户订阅详情")
    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('subscription:view')")
    public Result<TenantSubscriptionEntity> detail(@PathVariable Long id) {
        return Result.success(tenantSubscriptionService.getById(id));
    }

    /**
     * Lists every tenant subscription.
     *
     * @return subscription list
     */
    @ApiOperation("查询租户订阅列表")
    @GetMapping("/list")
    @PreAuthorize("hasAuthority('subscription:view')")
    public Result<List<TenantSubscriptionEntity>> list() {
        return Result.success(tenantSubscriptionService.listAll());
    }
}
