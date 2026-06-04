package com.cloudpos.platform.controller;

import com.cloudpos.common.result.Result;
import com.cloudpos.platform.dto.PackageDefinitionSaveRequest;
import com.cloudpos.platform.entity.PackageDefinitionEntity;
import com.cloudpos.platform.service.PackageDefinitionService;
import com.cloudpos.platform.vo.PackageFeatureOptionResponse;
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
 * 套餐定义接口。
 */
@Api(tags = "套餐定义")
@RestController
@RequestMapping("/api/platform/package")
@RequiredArgsConstructor
public class PackageDefinitionController {

    private final PackageDefinitionService packageDefinitionService;

    /**
     * Creates a package definition.
     *
     * @param request package definition request
     * @return created package definition
     */
    @ApiOperation("创建套餐定义")
    @PostMapping
    @PreAuthorize("hasAuthority('package:add')")
    public Result<PackageDefinitionEntity> create(@Valid @RequestBody PackageDefinitionSaveRequest request) {
        return Result.success(packageDefinitionService.create(request));
    }

    /**
     * Updates a package definition.
     *
     * @param id package definition identifier
     * @param request package definition request
     * @return updated package definition
     */
    @ApiOperation("更新套餐定义")
    @PutMapping("/{id:\\d+}")
    @PreAuthorize("hasAuthority('package:edit')")
    public Result<PackageDefinitionEntity> update(@PathVariable Long id,
                                                  @Valid @RequestBody PackageDefinitionSaveRequest request) {
        return Result.success(packageDefinitionService.update(id, request));
    }

    /**
     * Loads a package definition by identifier.
     *
     * @param id package definition identifier
     * @return package definition detail
     */
    @ApiOperation("查询套餐定义详情")
    @GetMapping("/{id:\\d+}")
    @PreAuthorize("hasAuthority('package:view')")
    public Result<PackageDefinitionEntity> detail(@PathVariable Long id) {
        return Result.success(packageDefinitionService.getById(id));
    }

    /**
     * Lists every package definition.
     *
     * @return package definition list
     */
    @ApiOperation("查询套餐定义列表")
    @GetMapping("/list")
    @PreAuthorize("hasAuthority('package:view')")
    public Result<List<PackageDefinitionEntity>> list() {
        return Result.success(packageDefinitionService.listAll());
    }

    /**
     * Lists selectable package feature options for the platform package editor.
     *
     * @return package feature option list
     */
    @ApiOperation("查询套餐功能选项")
    @GetMapping("/features")
    @PreAuthorize("hasAuthority('package:view')")
    public Result<List<PackageFeatureOptionResponse>> features() {
        return Result.success(packageDefinitionService.listFeatureOptions());
    }
}
