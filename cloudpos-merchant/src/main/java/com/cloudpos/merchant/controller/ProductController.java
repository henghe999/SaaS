package com.cloudpos.merchant.controller;

import com.alibaba.excel.EasyExcel;
import com.cloudpos.common.result.Result;
import com.cloudpos.framework.annotation.RequirePackageFeature;
import com.cloudpos.framework.tenant.PackageFeatureCodes;
import com.cloudpos.merchant.dto.ProductSaveRequest;
import com.cloudpos.merchant.entity.ProductEntity;
import com.cloudpos.merchant.service.ProductService;
import com.cloudpos.merchant.vo.ProductImportResult;
import com.cloudpos.merchant.vo.ProductImportTemplateRow;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import java.io.IOException;
import java.math.BigDecimal;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.List;
import javax.validation.Valid;
import javax.servlet.http.HttpServletResponse;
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
import org.springframework.web.multipart.MultipartFile;

/**
 * Product management API used by the merchant administration console.
 */
@Api(tags = "商品管理")
@RestController
@RequestMapping("/api/product")
@RequiredArgsConstructor
public class ProductController {

    private final ProductService productService;

    /**
     * Creates a product for the current tenant.
     *
     * @param request product save request
     * @return created product
     */
    @ApiOperation("创建商品")
    @PostMapping
    @PreAuthorize("hasAuthority('product:add')")
    @RequirePackageFeature(allOf = PackageFeatureCodes.PRODUCT_MANAGEMENT)
    public Result<ProductEntity> create(@Valid @RequestBody ProductSaveRequest request) {
        return Result.success(productService.create(request));
    }

    /**
     * Updates a product.
     *
     * @param id product identifier
     * @param request product save request
     * @return updated product
     */
    @ApiOperation("更新商品")
    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('product:edit')")
    @RequirePackageFeature(allOf = PackageFeatureCodes.PRODUCT_MANAGEMENT)
    public Result<ProductEntity> update(@PathVariable Long id, @Valid @RequestBody ProductSaveRequest request) {
        return Result.success(productService.update(id, request));
    }

    /**
     * Deletes a product.
     *
     * @param id product identifier
     * @return empty success result
     */
    @ApiOperation("删除商品")
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('product:delete')")
    @RequirePackageFeature(allOf = PackageFeatureCodes.PRODUCT_MANAGEMENT)
    public Result<Void> delete(@PathVariable Long id) {
        productService.delete(id);
        return Result.success();
    }

    /**
     * Loads a product by identifier.
     *
     * @param id product identifier
     * @return product detail
     */
    @ApiOperation("查询商品详情")
    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('product:view')")
    @RequirePackageFeature(anyOf = {
        PackageFeatureCodes.PRODUCT_MANAGEMENT,
        PackageFeatureCodes.POS_CHECKOUT
    })
    public Result<ProductEntity> detail(@PathVariable Long id) {
        return Result.success(productService.detail(id));
    }

    /**
     * Lists products with optional keyword and status filters.
     *
     * @param keyword optional product keyword
     * @param status optional product status
     * @return product list
     */
    @ApiOperation("查询商品列表")
    @GetMapping("/list")
    @PreAuthorize("hasAuthority('product:view')")
    @RequirePackageFeature(anyOf = {
        PackageFeatureCodes.PRODUCT_MANAGEMENT,
        PackageFeatureCodes.POS_CHECKOUT
    })
    public Result<List<ProductEntity>> list(@RequestParam(required = false) String keyword,
                                            @RequestParam(required = false) Integer status) {
        return Result.success(productService.list(keyword, status));
    }

    /**
     * Downloads the product import template used by bulk onboarding workflows.
     *
     * @param response servlet response used to stream the template file
     * @throws Exception when the template cannot be written
     */
    @ApiOperation("下载商品导入模板")
    @GetMapping("/import-template")
    @PreAuthorize("hasAnyAuthority('product:import','product:add','product:view')")
    @RequirePackageFeature(allOf = PackageFeatureCodes.PRODUCT_MANAGEMENT)
    public void downloadImportTemplate(HttpServletResponse response) throws Exception {
        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        response.setCharacterEncoding("utf-8");
        String fileName = URLEncoder.encode("cloudpos-product-import-template", StandardCharsets.UTF_8)
            .replaceAll("\\+", "%20");
        response.setHeader("Content-disposition", "attachment;filename*=utf-8''" + fileName + ".xlsx");
        EasyExcel.write(response.getOutputStream(), ProductImportTemplateRow.class)
            .sheet("template")
            .doWrite(List.of(ProductImportTemplateRow.builder()
                .categoryId(1L)
                .productName("示例商品")
                .barcode("690100000099")
                .price(new BigDecimal("19.90"))
                .costPrice(new BigDecimal("8.50"))
                .stock(100)
                .skuCode("690100000099-S")
                .skuName("小杯")
                .skuPrice(new BigDecimal("19.90"))
                .skuStock(60)
                .skuStatus(1)
                .imageUrl("https://example.com/product.png")
                .status(1)
                .build(),
                ProductImportTemplateRow.builder()
                .categoryId(1L)
                .productName("示例商品")
                .barcode("690100000099")
                .price(new BigDecimal("19.90"))
                .costPrice(new BigDecimal("8.50"))
                .stock(100)
                .skuCode("690100000099-L")
                .skuName("大杯")
                .skuPrice(new BigDecimal("24.90"))
                .skuStock(40)
                .skuStatus(1)
                .imageUrl("https://example.com/product.png")
                .status(1)
                .build()));
    }

    /**
     * Imports products from an uploaded Excel file.
     *
     * @param file uploaded import file
     * @return import summary
     * @throws IOException when the uploaded file cannot be read
     */
    @ApiOperation("导入商品")
    @PostMapping("/import")
    @PreAuthorize("hasAnyAuthority('product:import','product:add')")
    @RequirePackageFeature(allOf = PackageFeatureCodes.PRODUCT_MANAGEMENT)
    public Result<ProductImportResult> importProducts(@RequestParam("file") MultipartFile file) throws IOException {
        return Result.success(productService.importProducts(file.getInputStream()));
    }
}
