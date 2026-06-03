package com.cloudpos.merchant.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.cloudpos.merchant.dto.ProductSaveRequest;
import com.cloudpos.merchant.entity.ProductEntity;
import java.util.List;

public interface ProductService extends IService<ProductEntity> {

    ProductEntity create(ProductSaveRequest request);

    ProductEntity update(Long id, ProductSaveRequest request);

    void delete(Long id);

    List<ProductEntity> list(String keyword, Integer status);
}
