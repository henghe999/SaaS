package com.cloudpos.merchant.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.cloudpos.merchant.entity.ProductEntity;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Update;

@Mapper
public interface ProductMapper extends BaseMapper<ProductEntity> {

    @Update("UPDATE t_product SET stock = stock - #{quantity} WHERE id = #{productId} AND stock >= #{quantity}")
    int deductStock(@Param("productId") Long productId, @Param("quantity") Integer quantity);

    @Update("UPDATE t_product SET stock = stock + #{quantity} WHERE id = #{productId}")
    int increaseStock(@Param("productId") Long productId, @Param("quantity") Integer quantity);

    @Update({
        "UPDATE t_product p",
        "SET p.stock = (",
        "  SELECT COALESCE(SUM(s.stock), 0)",
        "  FROM t_product_sku s",
        "  WHERE s.product_id = p.id AND s.status = 1",
        ")",
        "WHERE p.id = #{productId}"
    })
    int refreshSkuStock(@Param("productId") Long productId);
}
