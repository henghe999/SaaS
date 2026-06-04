package com.cloudpos.merchant.vo;

import com.alibaba.excel.annotation.ExcelProperty;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class OrderExportRow {

    @ExcelProperty("订单号")
    private String orderNo;

    @ExcelProperty("会员ID")
    private Long memberId;

    @ExcelProperty("支付方式")
    private Integer payType;

    @ExcelProperty("订单状态")
    private Integer status;

    @ExcelProperty("商品总额")
    private String totalAmount;

    @ExcelProperty("优惠金额")
    private String discountAmount;

    @ExcelProperty("实付金额")
    private String payAmount;

    @ExcelProperty("创建时间")
    private String createTime;
}
