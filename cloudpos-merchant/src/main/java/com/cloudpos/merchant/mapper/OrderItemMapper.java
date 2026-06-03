package com.cloudpos.merchant.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.cloudpos.merchant.entity.OrderItemEntity;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface OrderItemMapper extends BaseMapper<OrderItemEntity> {
}
