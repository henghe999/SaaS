package com.cloudpos.merchant.service.impl;

import com.alibaba.excel.EasyExcel;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.cloudpos.common.exception.BusinessException;
import com.cloudpos.merchant.dto.ProductSkuSaveRequest;
import com.cloudpos.merchant.dto.ProductImportRow;
import com.cloudpos.merchant.dto.ProductSaveRequest;
import com.cloudpos.merchant.entity.ProductEntity;
import com.cloudpos.merchant.entity.ProductSkuEntity;
import com.cloudpos.merchant.mapper.CategoryMapper;
import com.cloudpos.merchant.mapper.ProductMapper;
import com.cloudpos.merchant.mapper.ProductSkuMapper;
import com.cloudpos.merchant.service.ProductService;
import com.cloudpos.merchant.vo.ProductImportResult;
import java.io.InputStream;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ProductServiceImpl extends ServiceImpl<ProductMapper, ProductEntity> implements ProductService {

    private static final String DEFAULT_SKU_NAME = "默认规格";

    private final ProductSkuMapper productSkuMapper;
    private final CategoryMapper categoryMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ProductEntity create(ProductSaveRequest request) {
        validateCategory(request.getCategoryId());
        validateBarcodeUnique(request.getBarcode(), null);
        List<ProductSkuSaveRequest> skuRequests = normalizeSkuRequests(request);
        validateSkuCodes(request, null, skuRequests);
        ProductEntity product = new ProductEntity();
        copy(request, product);
        save(product);
        saveSkus(product, skuRequests);
        syncProductSummary(product.getId());
        return detail(product.getId());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ProductEntity update(Long id, ProductSaveRequest request) {
        ProductEntity product = getById(id);
        if (product == null) {
            throw new BusinessException("product not found");
        }
        validateCategory(request.getCategoryId());
        validateBarcodeUnique(request.getBarcode(), id);
        List<ProductSkuSaveRequest> skuRequests = normalizeSkuRequests(request);
        validateSkuCodes(request, id, skuRequests);
        copy(request, product);
        updateById(product);
        saveSkus(product, skuRequests);
        syncProductSummary(product.getId());
        return detail(product.getId());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        productSkuMapper.delete(new LambdaQueryWrapper<ProductSkuEntity>().eq(ProductSkuEntity::getProductId, id));
        if (!removeById(id)) {
            throw new BusinessException("product not found");
        }
    }

    @Override
    public ProductEntity detail(Long id) {
        ProductEntity product = getById(id);
        if (product == null) {
            throw new BusinessException("product not found");
        }
        attachSkusAndEnsureDefaults(List.of(product));
        return product;
    }

    @Override
    public List<ProductEntity> list(String keyword, Integer status) {
        LambdaQueryWrapper<ProductEntity> wrapper = new LambdaQueryWrapper<>();
        if (StrUtil.isNotBlank(keyword)) {
            wrapper.and(query -> query.like(ProductEntity::getProductName, keyword)
                .or()
                .like(ProductEntity::getBarcode, keyword));
        }
        wrapper.eq(status != null, ProductEntity::getStatus, status)
            .orderByDesc(ProductEntity::getCreateTime);
        List<ProductEntity> products = list(wrapper);
        attachSkusAndEnsureDefaults(products);
        return products;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ProductImportResult importProducts(InputStream inputStream) {
        List<ProductImportRow> rows = EasyExcel.read(inputStream)
            .head(ProductImportRow.class)
            .sheet()
            .doReadSync();
        if (rows == null || rows.isEmpty()) {
            throw new BusinessException("import file contains no product data");
        }
        Map<String, ProductSaveRequest> groupedRequests = new LinkedHashMap<>();
        int successCount = 0;
        for (int i = 0; i < rows.size(); i++) {
            ProductImportRow row = rows.get(i);
            validateImportRow(row, i + 1);
            ProductSaveRequest request = groupedRequests.computeIfAbsent(row.getBarcode().trim(), ignored -> {
                ProductSaveRequest created = new ProductSaveRequest();
                created.setCategoryId(row.getCategoryId());
                created.setProductName(row.getProductName());
                created.setBarcode(row.getBarcode());
                created.setPrice(row.getPrice());
                created.setCostPrice(row.getCostPrice());
                created.setStock(row.getStock());
                created.setImageUrl(row.getImageUrl());
                created.setStatus(row.getStatus());
                created.setSkus(new ArrayList<>());
                return created;
            });
            request.getSkus().add(toSkuRequest(row));
        }
        for (ProductSaveRequest request : groupedRequests.values()) {
            create(request);
            successCount++;
        }
        return ProductImportResult.builder()
            .totalCount(rows.size())
            .successCount(successCount)
            .build();
    }

    private void copy(ProductSaveRequest request, ProductEntity product) {
        product.setCategoryId(request.getCategoryId());
        product.setProductName(request.getProductName());
        product.setBarcode(request.getBarcode());
        product.setPrice(request.getPrice());
        product.setCostPrice(request.getCostPrice());
        product.setStock(request.getStock());
        product.setImageUrl(request.getImageUrl());
        product.setStatus(request.getStatus());
    }

    private void validateCategory(Long categoryId) {
        if (categoryId == null || categoryMapper.selectById(categoryId) == null) {
            throw new BusinessException("category not found");
        }
    }

    private void validateBarcodeUnique(String barcode, Long excludeId) {
        long count = lambdaQuery()
            .eq(ProductEntity::getBarcode, barcode)
            .ne(excludeId != null, ProductEntity::getId, excludeId)
            .count();
        if (count > 0) {
            throw new BusinessException("product barcode already exists");
        }
    }

    private void validateImportRow(ProductImportRow row, int rowNumber) {
        if (row.getCategoryId() == null || StrUtil.isBlank(row.getProductName()) || StrUtil.isBlank(row.getBarcode())
            || row.getPrice() == null || row.getStock() == null || row.getStatus() == null) {
            throw new BusinessException("invalid product data at row " + rowNumber);
        }
        if (row.getSkuPrice() != null && row.getSkuPrice().compareTo(BigDecimal.ZERO) < 0) {
            throw new BusinessException("invalid sku price at row " + rowNumber);
        }
        if (row.getSkuStock() != null && row.getSkuStock() < 0) {
            throw new BusinessException("invalid sku stock at row " + rowNumber);
        }
    }

    private ProductSkuSaveRequest toSkuRequest(ProductImportRow row) {
        ProductSkuSaveRequest sku = new ProductSkuSaveRequest();
        sku.setSkuCode(StrUtil.blankToDefault(row.getSkuCode(), row.getBarcode()).trim());
        sku.setSkuName(StrUtil.blankToDefault(row.getSkuName(), DEFAULT_SKU_NAME).trim());
        sku.setPrice(row.getSkuPrice() == null ? row.getPrice() : row.getSkuPrice());
        sku.setStock(row.getSkuStock() == null ? row.getStock() : row.getSkuStock());
        sku.setStatus(row.getSkuStatus() == null ? row.getStatus() : row.getSkuStatus());
        return sku;
    }

    private List<ProductSkuSaveRequest> normalizeSkuRequests(ProductSaveRequest request) {
        List<ProductSkuSaveRequest> skuRequests = request.getSkus() == null ? List.of() : request.getSkus();
        if (!skuRequests.isEmpty()) {
            return skuRequests.stream().map(this::normalizeSkuRequest).collect(Collectors.toList());
        }
        ProductSkuSaveRequest defaultSku = new ProductSkuSaveRequest();
        defaultSku.setSkuCode(request.getBarcode());
        defaultSku.setSkuName(DEFAULT_SKU_NAME);
        defaultSku.setPrice(request.getPrice());
        defaultSku.setStock(request.getStock());
        defaultSku.setStatus(request.getStatus());
        return List.of(normalizeSkuRequest(defaultSku));
    }

    private ProductSkuSaveRequest normalizeSkuRequest(ProductSkuSaveRequest request) {
        if (request == null || StrUtil.isBlank(request.getSkuCode()) || StrUtil.isBlank(request.getSkuName())) {
            throw new BusinessException("sku code and name cannot be blank");
        }
        ProductSkuSaveRequest normalized = new ProductSkuSaveRequest();
        normalized.setId(request.getId());
        normalized.setSkuCode(request.getSkuCode().trim());
        normalized.setSkuName(request.getSkuName().trim());
        normalized.setPrice(request.getPrice() == null ? BigDecimal.ZERO : request.getPrice().setScale(2, RoundingMode.HALF_UP));
        normalized.setStock(request.getStock() == null ? 0 : request.getStock());
        normalized.setStatus(request.getStatus() == null ? 1 : request.getStatus());
        if (normalized.getPrice().compareTo(BigDecimal.ZERO) < 0 || normalized.getStock() < 0) {
            throw new BusinessException("sku price and stock cannot be negative");
        }
        return normalized;
    }

    private void validateSkuCodes(ProductSaveRequest request, Long productId, List<ProductSkuSaveRequest> skuRequests) {
        Set<String> codes = new HashSet<>();
        for (ProductSkuSaveRequest skuRequest : skuRequests) {
            if (!codes.add(skuRequest.getSkuCode())) {
                throw new BusinessException("sku code duplicated: " + skuRequest.getSkuCode());
            }
            ProductSkuEntity existing = productSkuMapper.selectOne(new LambdaQueryWrapper<ProductSkuEntity>()
                .eq(ProductSkuEntity::getSkuCode, skuRequest.getSkuCode())
                .last("LIMIT 1"));
            if (existing != null && !Objects.equals(existing.getProductId(), productId)) {
                throw new BusinessException("sku code already exists: " + skuRequest.getSkuCode());
            }
        }
        if (skuRequests.stream().noneMatch(item -> item.getStatus() != null && item.getStatus() == 1)) {
            throw new BusinessException("at least one sku must be enabled");
        }
    }

    private void saveSkus(ProductEntity product, List<ProductSkuSaveRequest> skuRequests) {
        List<ProductSkuEntity> existingSkus = productSkuMapper.selectList(new LambdaQueryWrapper<ProductSkuEntity>()
            .eq(ProductSkuEntity::getProductId, product.getId()));
        Map<Long, ProductSkuEntity> existingById = existingSkus.stream()
            .filter(item -> item.getId() != null)
            .collect(Collectors.toMap(ProductSkuEntity::getId, item -> item));
        Map<String, ProductSkuEntity> existingByCode = existingSkus.stream()
            .collect(Collectors.toMap(ProductSkuEntity::getSkuCode, item -> item, (first, second) -> first));
        Set<Long> keptIds = new HashSet<>();

        for (ProductSkuSaveRequest skuRequest : skuRequests) {
            ProductSkuEntity sku = skuRequest.getId() == null ? null : existingById.get(skuRequest.getId());
            if (sku == null) {
                sku = existingByCode.get(skuRequest.getSkuCode());
            }
            if (sku == null) {
                sku = new ProductSkuEntity();
                sku.setProductId(product.getId());
                copySku(skuRequest, sku);
                productSkuMapper.insert(sku);
            } else {
                copySku(skuRequest, sku);
                productSkuMapper.updateById(sku);
            }
            keptIds.add(sku.getId());
        }

        existingSkus.stream()
            .filter(item -> item.getId() != null && !keptIds.contains(item.getId()))
            .forEach(item -> {
                item.setStatus(0);
                item.setStock(0);
                productSkuMapper.updateById(item);
            });
    }

    private void copySku(ProductSkuSaveRequest request, ProductSkuEntity sku) {
        sku.setSkuCode(request.getSkuCode());
        sku.setSkuName(request.getSkuName());
        sku.setPrice(request.getPrice());
        sku.setStock(request.getStock());
        sku.setStatus(request.getStatus());
    }

    private void syncProductSummary(Long productId) {
        List<ProductSkuEntity> skus = productSkuMapper.selectList(new LambdaQueryWrapper<ProductSkuEntity>()
            .eq(ProductSkuEntity::getProductId, productId));
        int stock = skus.stream()
            .filter(item -> item.getStatus() != null && item.getStatus() == 1)
            .map(ProductSkuEntity::getStock)
            .filter(Objects::nonNull)
            .reduce(0, Integer::sum);
        BigDecimal price = skus.stream()
            .filter(item -> item.getStatus() != null && item.getStatus() == 1)
            .map(ProductSkuEntity::getPrice)
            .filter(Objects::nonNull)
            .findFirst()
            .orElse(BigDecimal.ZERO);
        ProductEntity product = getById(productId);
        if (product != null) {
            product.setStock(stock);
            product.setPrice(price);
            updateById(product);
        }
    }

    private void attachSkusAndEnsureDefaults(List<ProductEntity> products) {
        if (products == null || products.isEmpty()) {
            return;
        }
        List<Long> productIds = products.stream().map(ProductEntity::getId).collect(Collectors.toList());
        Map<Long, List<ProductSkuEntity>> skuMap = new HashMap<>();
        productSkuMapper.selectByProductIds(productIds).forEach(sku ->
            skuMap.computeIfAbsent(sku.getProductId(), ignored -> new ArrayList<>()).add(sku));
        for (ProductEntity product : products) {
            List<ProductSkuEntity> skus = skuMap.get(product.getId());
            if (skus == null || skus.isEmpty()) {
                ProductSkuEntity defaultSku = createDefaultSku(product);
                skus = List.of(defaultSku);
                syncProductSummary(product.getId());
            }
            product.setSkus(skus);
        }
    }

    private ProductSkuEntity createDefaultSku(ProductEntity product) {
        ProductSkuEntity sku = new ProductSkuEntity();
        sku.setProductId(product.getId());
        sku.setSkuCode(product.getBarcode());
        sku.setSkuName(DEFAULT_SKU_NAME);
        sku.setPrice(product.getPrice());
        sku.setStock(product.getStock());
        sku.setStatus(product.getStatus());
        productSkuMapper.insert(sku);
        return sku;
    }
}
