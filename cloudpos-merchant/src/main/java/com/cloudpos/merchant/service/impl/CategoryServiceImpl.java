package com.cloudpos.merchant.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.cloudpos.common.exception.BusinessException;
import com.cloudpos.merchant.dto.CategorySaveRequest;
import com.cloudpos.merchant.entity.CategoryEntity;
import com.cloudpos.merchant.mapper.CategoryMapper;
import com.cloudpos.merchant.service.CategoryService;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class CategoryServiceImpl extends ServiceImpl<CategoryMapper, CategoryEntity> implements CategoryService {

    @Override
    public CategoryEntity create(CategorySaveRequest request) {
        CategoryEntity category = new CategoryEntity();
        copy(request, category);
        save(category);
        return category;
    }

    @Override
    public CategoryEntity update(Long id, CategorySaveRequest request) {
        CategoryEntity category = getById(id);
        if (category == null) {
            throw new BusinessException("category not found");
        }
        copy(request, category);
        updateById(category);
        return category;
    }

    @Override
    public void delete(Long id) {
        if (!removeById(id)) {
            throw new BusinessException("category not found");
        }
    }

    @Override
    public List<CategoryEntity> listAll() {
        return lambdaQuery()
            .orderByAsc(CategoryEntity::getSortOrder)
            .orderByDesc(CategoryEntity::getCreateTime)
            .list();
    }

    private void copy(CategorySaveRequest request, CategoryEntity category) {
        category.setCategoryName(request.getCategoryName());
        category.setSortOrder(request.getSortOrder());
        category.setStatus(request.getStatus());
    }
}
