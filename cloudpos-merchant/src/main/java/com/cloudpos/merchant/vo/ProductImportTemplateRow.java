package com.cloudpos.merchant.vo;

import com.alibaba.excel.annotation.ExcelProperty;
import java.math.BigDecimal;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class ProductImportTemplateRow {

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

    @ExcelProperty("规格编码")
    private String skuCode;

    @ExcelProperty("规格名称")
    private String skuName;

    @ExcelProperty("规格售价")
    private BigDecimal skuPrice;

    @ExcelProperty("规格库存")
    private Integer skuStock;

    @ExcelProperty("规格状态")
    private Integer skuStatus;

    @ExcelProperty("图片地址")
    private String imageUrl;

    @ExcelProperty("状态")
    private Integer status;
}
