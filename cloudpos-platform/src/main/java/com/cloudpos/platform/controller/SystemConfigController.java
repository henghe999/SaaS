package com.cloudpos.platform.controller;

import com.cloudpos.common.result.Result;
import com.cloudpos.platform.dto.SystemConfigSaveRequest;
import com.cloudpos.platform.entity.SystemConfigEntity;
import com.cloudpos.platform.service.SystemConfigService;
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
 * 系统配置接口。
 */
@Api(tags = "系统配置")
@RestController
@RequestMapping("/api/platform/config")
@RequiredArgsConstructor
public class SystemConfigController {

    private final SystemConfigService systemConfigService;

    /**
     * Creates a system configuration item.
     *
     * @param request configuration save request
     * @return created configuration
     */
    @ApiOperation("创建系统配置")
    @PostMapping
    @PreAuthorize("hasAuthority('config:edit')")
    public Result<SystemConfigEntity> create(@Valid @RequestBody SystemConfigSaveRequest request) {
        return Result.success(systemConfigService.create(request));
    }

    /**
     * Updates a system configuration item.
     *
     * @param id configuration identifier
     * @param request configuration save request
     * @return updated configuration
     */
    @ApiOperation("更新系统配置")
    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('config:edit')")
    public Result<SystemConfigEntity> update(@PathVariable Long id,
                                             @Valid @RequestBody SystemConfigSaveRequest request) {
        return Result.success(systemConfigService.update(id, request));
    }

    /**
     * Loads a system configuration item by identifier.
     *
     * @param id configuration identifier
     * @return configuration detail
     */
    @ApiOperation("查询系统配置详情")
    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('config:view')")
    public Result<SystemConfigEntity> detail(@PathVariable Long id) {
        return Result.success(systemConfigService.getById(id));
    }

    /**
     * Lists all system configuration items.
     *
     * @return configuration list
     */
    @ApiOperation("查询系统配置列表")
    @GetMapping("/list")
    @PreAuthorize("hasAuthority('config:view')")
    public Result<List<SystemConfigEntity>> list() {
        return Result.success(systemConfigService.listAll());
    }
}
