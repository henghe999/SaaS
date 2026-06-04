package com.cloudpos.merchant.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.cloudpos.merchant.entity.ShiftHandoverEntity;
import org.apache.ibatis.annotations.Mapper;

/**
 * 交班记录访问接口。
 */
@Mapper
public interface ShiftHandoverMapper extends BaseMapper<ShiftHandoverEntity> {
}
