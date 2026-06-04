package com.cloudpos.platform.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.cloudpos.platform.entity.SystemConfigEntity;
import org.apache.ibatis.annotations.Mapper;

/**
 * 系统配置数据访问接口。
 */
@Mapper
public interface SystemConfigMapper extends BaseMapper<SystemConfigEntity> {
}
