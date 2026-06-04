package com.cloudpos.merchant.dto;

import com.alibaba.excel.annotation.ExcelProperty;
import java.math.BigDecimal;
import lombok.Data;

@Data
public class ProductImportRow {

    @ExcelProperty("分类ID")
    private Long categoryId;

    @ExcelProperty("商品名称")
    private String productName;

    @ExcelProperty("商品条码")
    private String barcode;

    @ExcelProperty("售价")
    private BigDecimal price;

    @ExcelProperty("成本价")
    private BigDecimal costPrice;

    @ExcelProperty("库存")
    private Integer stock;

    @ExcelProperty("图片地址")
    private String imageUrl;

    @ExcelProperty("状态")
    private Integer status;
}
