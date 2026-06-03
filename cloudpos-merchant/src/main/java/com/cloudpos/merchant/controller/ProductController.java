package com.cloudpos.merchant.controller;

import com.cloudpos.common.result.Result;
import com.cloudpos.merchant.dto.ProductSaveRequest;
import com.cloudpos.merchant.entity.ProductEntity;
import com.cloudpos.merchant.service.ProductService;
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

@RestController
@RequestMapping("/api/product")
@RequiredArgsConstructor
public class ProductController {

    private final ProductService productService;

    @PostMapping
    @PreAuthorize("hasAuthority('product:add')")
    public Result<ProductEntity> create(@Valid @RequestBody ProductSaveRequest request) {
        return Result.success(productService.create(request));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('product:edit')")
    public Result<ProductEntity> update(@PathVariable Long id, @Valid @RequestBody ProductSaveRequest request) {
        return Result.success(productService.update(id, request));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('product:delete')")
    public Result<Void> delete(@PathVariable Long id) {
        productService.delete(id);
        return Result.success();
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('product:view')")
    public Result<ProductEntity> detail(@PathVariable Long id) {
        return Result.success(productService.getById(id));
    }

    @GetMapping("/list")
    @PreAuthorize("hasAuthority('product:view')")
    public Result<List<ProductEntity>> list(@RequestParam(required = false) String keyword,
                                            @RequestParam(required = false) Integer status) {
        return Result.success(productService.list(keyword, status));
    }
}
