package com.cloudpos.merchant.controller;

import com.cloudpos.common.result.Result;
import com.cloudpos.merchant.dto.CategorySaveRequest;
import com.cloudpos.merchant.entity.CategoryEntity;
import com.cloudpos.merchant.service.CategoryService;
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

@RestController
@RequestMapping("/api/category")
@RequiredArgsConstructor
public class CategoryController {

    private final CategoryService categoryService;

    @PostMapping
    @PreAuthorize("hasAuthority('category:add')")
    public Result<CategoryEntity> create(@Valid @RequestBody CategorySaveRequest request) {
        return Result.success(categoryService.create(request));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('category:edit')")
    public Result<CategoryEntity> update(@PathVariable Long id, @Valid @RequestBody CategorySaveRequest request) {
        return Result.success(categoryService.update(id, request));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('category:delete')")
    public Result<Void> delete(@PathVariable Long id) {
        categoryService.delete(id);
        return Result.success();
    }

    @GetMapping("/list")
    @PreAuthorize("hasAuthority('category:view')")
    public Result<List<CategoryEntity>> list() {
        return Result.success(categoryService.listAll());
    }
}
