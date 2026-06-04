package com.cloudpos.merchant.service.impl;

import com.alibaba.excel.EasyExcel;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.cloudpos.common.exception.BusinessException;
import com.cloudpos.merchant.dto.ProductImportRow;
import com.cloudpos.merchant.dto.ProductSaveRequest;
import com.cloudpos.merchant.entity.ProductEntity;
import com.cloudpos.merchant.mapper.ProductMapper;
import com.cloudpos.merchant.service.ProductService;
import com.cloudpos.merchant.vo.ProductImportResult;
import java.io.InputStream;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ProductServiceImpl extends ServiceImpl<ProductMapper, ProductEntity> implements ProductService {

    @Override
    public ProductEntity create(ProductSaveRequest request) {
        validateBarcodeUnique(request.getBarcode(), null);
        ProductEntity product = new ProductEntity();
        copy(request, product);
        save(product);
        return product;
    }

    @Override
    public ProductEntity update(Long id, ProductSaveRequest request) {
        ProductEntity product = getById(id);
        if (product == null) {
            throw new BusinessException("product not found");
        }
        validateBarcodeUnique(request.getBarcode(), id);
        copy(request, product);
        updateById(product);
        return product;
    }

    @Override
    public void delete(Long id) {
        if (!removeById(id)) {
            throw new BusinessException("product not found");
        }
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
        return list(wrapper);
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
        int successCount = 0;
        for (int i = 0; i < rows.size(); i++) {
            ProductImportRow row = rows.get(i);
            validateImportRow(row, i + 1);
            ProductSaveRequest request = new ProductSaveRequest();
            request.setCategoryId(row.getCategoryId());
            request.setProductName(row.getProductName());
            request.setBarcode(row.getBarcode());
            request.setPrice(row.getPrice());
            request.setCostPrice(row.getCostPrice());
            request.setStock(row.getStock());
            request.setImageUrl(row.getImageUrl());
            request.setStatus(row.getStatus());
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
    }
}
