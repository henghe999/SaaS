package com.cloudpos.merchant.controller;

import com.cloudpos.common.result.Result;
import com.cloudpos.framework.annotation.RequirePackageFeature;
import com.cloudpos.framework.tenant.PackageFeatureCodes;
import com.cloudpos.merchant.dto.CategorySaveRequest;
import com.cloudpos.merchant.entity.CategoryEntity;
import com.cloudpos.merchant.service.CategoryService;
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
import org.springframework.web.bind.annotation.RestController;

/**
 * Category management API used by the merchant administration console.
 */
@Api(tags = "商品分类")
@RestController
@RequestMapping("/api/category")
@RequiredArgsConstructor
public class CategoryController {

    private final CategoryService categoryService;

    /**
     * Creates a product category for the current tenant.
     *
     * @param request category save request
     * @return created category
     */
    @ApiOperation("创建商品分类")
    @PostMapping
    @PreAuthorize("hasAuthority('category:add')")
    @RequirePackageFeature(allOf = PackageFeatureCodes.PRODUCT_MANAGEMENT)
    public Result<CategoryEntity> create(@Valid @RequestBody CategorySaveRequest request) {
        return Result.success(categoryService.create(request));
    }

    /**
     * Updates an existing product category.
     *
     * @param id category identifier
     * @param request category save request
     * @return updated category
     */
    @ApiOperation("更新商品分类")
    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('category:edit')")
    @RequirePackageFeature(allOf = PackageFeatureCodes.PRODUCT_MANAGEMENT)
    public Result<CategoryEntity> update(@PathVariable Long id, @Valid @RequestBody CategorySaveRequest request) {
        return Result.success(categoryService.update(id, request));
    }

    /**
     * Deletes a product category.
     *
     * @param id category identifier
     * @return empty success result
     */
    @ApiOperation("删除商品分类")
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('category:delete')")
    @RequirePackageFeature(allOf = PackageFeatureCodes.PRODUCT_MANAGEMENT)
    public Result<Void> delete(@PathVariable Long id) {
        categoryService.delete(id);
        return Result.success();
    }

    /**
     * Lists all categories visible to the current tenant.
     *
     * @return category list
     */
    @ApiOperation("查询商品分类列表")
    @GetMapping("/list")
    @PreAuthorize("hasAuthority('category:view')")
    @RequirePackageFeature(anyOf = {
        PackageFeatureCodes.PRODUCT_MANAGEMENT,
        PackageFeatureCodes.POS_CHECKOUT
    })
    public Result<List<CategoryEntity>> list() {
        return Result.success(categoryService.listAll());
    }
}
