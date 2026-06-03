package com.cloudpos.merchant.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.cloudpos.merchant.entity.ProductEntity;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface ProductMapper extends BaseMapper<ProductEntity> {
}
