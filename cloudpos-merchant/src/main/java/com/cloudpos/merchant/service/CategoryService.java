package com.cloudpos.merchant.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.cloudpos.merchant.dto.CategorySaveRequest;
import com.cloudpos.merchant.entity.CategoryEntity;
import java.util.List;

public interface CategoryService extends IService<CategoryEntity> {

    CategoryEntity create(CategorySaveRequest request);

    CategoryEntity update(Long id, CategorySaveRequest request);

    void delete(Long id);

    List<CategoryEntity> listAll();
}
