package com.cloudpos.merchant.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.cloudpos.merchant.entity.StoreSettingEntity;
import org.apache.ibatis.annotations.Mapper;

/**
 * 店铺设置访问接口。
 */
@Mapper
public interface StoreSettingMapper extends BaseMapper<StoreSettingEntity> {
}
