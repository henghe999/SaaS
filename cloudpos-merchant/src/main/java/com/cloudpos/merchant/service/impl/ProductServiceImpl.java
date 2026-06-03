package com.cloudpos.merchant.service.impl;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.cloudpos.common.exception.BusinessException;
import com.cloudpos.merchant.dto.ProductSaveRequest;
import com.cloudpos.merchant.entity.ProductEntity;
import com.cloudpos.merchant.mapper.ProductMapper;
import com.cloudpos.merchant.service.ProductService;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class ProductServiceImpl extends ServiceImpl<ProductMapper, ProductEntity> implements ProductService {

    @Override
    public ProductEntity create(ProductSaveRequest request) {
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
}
