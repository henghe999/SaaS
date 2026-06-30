package com.cloudpos.merchant.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.cloudpos.merchant.entity.ProductSkuEntity;
import java.util.List;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

@Mapper
public interface ProductSkuMapper extends BaseMapper<ProductSkuEntity> {

    @Update("UPDATE t_product_sku SET stock = stock - #{quantity} WHERE id = #{skuId} AND stock >= #{quantity}")
    int deductStock(@Param("skuId") Long skuId, @Param("quantity") Integer quantity);

    @Update("UPDATE t_product_sku SET stock = stock + #{quantity} WHERE id = #{skuId}")
    int increaseStock(@Param("skuId") Long skuId, @Param("quantity") Integer quantity);

    @Select({
        "<script>",
        "SELECT * FROM t_product_sku",
        "WHERE product_id IN",
        "<foreach collection='productIds' item='id' open='(' separator=',' close=')'>#{id}</foreach>",
        "ORDER BY product_id ASC, id ASC",
        "</script>"
    })
    List<ProductSkuEntity> selectByProductIds(@Param("productIds") List<Long> productIds);
}
