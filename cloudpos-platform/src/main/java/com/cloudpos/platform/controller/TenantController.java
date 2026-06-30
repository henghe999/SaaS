package com.cloudpos.platform.controller;

import com.cloudpos.common.result.Result;
import com.cloudpos.framework.security.SecurityUtils;
import com.cloudpos.platform.dto.TenantAuditRequest;
import com.cloudpos.platform.dto.TenantRegisterRequest;
import com.cloudpos.platform.dto.TenantSaveRequest;
import com.cloudpos.platform.entity.TenantEntity;
import com.cloudpos.platform.service.TenantService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import java.util.List;
import javax.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * Platform tenant lifecycle API.
 */
@Api(tags = "租户管理")
@RestController
@RequestMapping("/api/platform/tenant")
@RequiredArgsConstructor
public class TenantController {

    private final TenantService tenantService;

    /**
     * Creates a tenant record.
     *
     * @param request tenant creation request
     * @return created tenant
     */
    @ApiOperation("创建租户")
    @PostMapping
    @PreAuthorize("hasAuthority('tenant:add')")
    public Result<TenantEntity> create(@Valid @RequestBody TenantSaveRequest request) {
        return Result.success(tenantService.create(request));
    }

    /**
     * Registers a merchant tenant application from the public login page.
     *
     * @param request tenant registration request
     * @return pending tenant application
     */
    @ApiOperation("商户自助注册")
    @PostMapping("/register")
    public Result<TenantEntity> register(@Valid @RequestBody TenantRegisterRequest request) {
        return Result.success(tenantService.register(request));
    }

    /**
     * Updates a tenant record.
     *
     * @param id tenant identifier
     * @param request tenant update request
     * @return updated tenant
     */
    @ApiOperation("更新租户")
    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('tenant:edit')")
    public Result<TenantEntity> update(@PathVariable Long id, @Valid @RequestBody TenantSaveRequest request) {
        return Result.success(tenantService.update(id, request));
    }

    /**
     * Loads a tenant by identifier.
     *
     * @param id tenant identifier
     * @return tenant detail
     */
    @ApiOperation("查询租户详情")
    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('tenant:view')")
    public Result<TenantEntity> detail(@PathVariable Long id) {
        return Result.success(tenantService.getById(id));
    }

    /**
     * Lists tenants by keyword and status.
     *
     * @param keyword tenant keyword
     * @param status tenant status
     * @return tenant list
     */
    @ApiOperation("查询租户列表")
    @GetMapping("/list")
    @PreAuthorize("hasAuthority('tenant:view')")
    public Result<List<TenantEntity>> list(@RequestParam(required = false) String keyword,
                                           @RequestParam(required = false) Integer status) {
        return Result.success(tenantService.listAll(keyword, status));
    }

    /**
     * Audits a tenant application or status change.
     *
     * @param id tenant identifier
     * @param request tenant audit request
     * @return audited tenant
     */
    @ApiOperation("审核租户")
    @PostMapping("/{id}/audit")
    @PreAuthorize("hasAuthority('tenant:audit')")
    public Result<TenantEntity> audit(@PathVariable Long id, @Valid @RequestBody TenantAuditRequest request) {
        return Result.success(tenantService.audit(id, request, SecurityUtils.getLoginUser().getUserId()));
    }

    /**
     * Permanently deletes a frozen tenant and all tenant-scoped business data.
     *
     * @param id tenant identifier
     * @return empty result
     */
    @ApiOperation("删除租户")
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('tenant:delete') or hasAuthority('tenant:audit')")
    public Result<Void> delete(@PathVariable Long id) {
        tenantService.deleteTenant(id);
        return Result.success();
    }
}
