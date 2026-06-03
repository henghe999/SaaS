package com.cloudpos.platform.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.cloudpos.platform.entity.TenantEntity;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface TenantMapper extends BaseMapper<TenantEntity> {
}
