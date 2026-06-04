package com.cloudpos.platform.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.cloudpos.platform.entity.PackageDefinitionEntity;
import org.apache.ibatis.annotations.Mapper;

/**
 * 套餐定义数据访问接口。
 */
@Mapper
public interface PackageDefinitionMapper extends BaseMapper<PackageDefinitionEntity> {
}
