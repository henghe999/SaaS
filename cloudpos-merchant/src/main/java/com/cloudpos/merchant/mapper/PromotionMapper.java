package com.cloudpos.merchant.mapper;

import com.baomidou.mybatisplus.annotation.InterceptorIgnore;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.cloudpos.merchant.entity.PromotionEntity;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Update;

@Mapper
public interface PromotionMapper extends BaseMapper<PromotionEntity> {

    /**
     * Disables all active promotions whose end time has already passed.
     *
     * @return affected row count
     */
    @InterceptorIgnore(tenantLine = "true")
    @Update({
        "UPDATE t_promotion",
        "SET status = 0, update_time = NOW()",
        "WHERE status = 1",
        "  AND end_time IS NOT NULL",
        "  AND end_time < NOW()"
    })
    int expireEndedActivePromotions();
}
