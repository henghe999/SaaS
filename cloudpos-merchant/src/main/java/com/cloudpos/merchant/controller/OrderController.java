package com.cloudpos.merchant.controller;

import com.cloudpos.common.result.Result;
import com.cloudpos.framework.annotation.RequirePackageFeature;
import com.cloudpos.framework.tenant.PackageFeatureCodes;
import com.cloudpos.merchant.dto.OrderCreateRequest;
import com.cloudpos.merchant.dto.OrderRefundRequest;
import com.cloudpos.merchant.entity.OrderEntity;
import com.cloudpos.merchant.service.OrderService;
import com.cloudpos.merchant.vo.OrderDetailResponse;
import com.cloudpos.merchant.vo.OrderExportRow;
import com.cloudpos.merchant.vo.OrderPreviewResponse;
import com.alibaba.excel.EasyExcel;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.List;
import javax.validation.Valid;
import javax.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * Order API shared by merchant order management and cashier checkout flows.
 */
@Api(tags = "订单管理")
@RestController
@RequestMapping("/api/order")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;

    /**
     * Creates a checkout order.
     *
     * @param request order creation request
     * @return created order detail
     */
    @ApiOperation("创建订单")
    @PostMapping
    @PreAuthorize("hasAuthority('order:create')")
    @RequirePackageFeature(anyOf = {
        PackageFeatureCodes.ORDER_MANAGEMENT,
        PackageFeatureCodes.POS_CHECKOUT
    })
    public Result<OrderDetailResponse> create(@Valid @RequestBody OrderCreateRequest request) {
        return Result.success(orderService.create(request));
    }

    /**
     * Previews order totals, member benefits, and coupon effects before checkout.
     *
     * @param request order preview request
     * @return order preview result
     */
    @ApiOperation("预览订单结算")
    @PostMapping("/preview")
    @PreAuthorize("hasAnyAuthority('order:create','order:view')")
    @RequirePackageFeature(anyOf = {
        PackageFeatureCodes.ORDER_MANAGEMENT,
        PackageFeatureCodes.POS_CHECKOUT
    })
    public Result<OrderPreviewResponse> preview(@Valid @RequestBody OrderCreateRequest request) {
        return Result.success(orderService.preview(request));
    }

    /**
     * Loads an order by identifier.
     *
     * @param id order identifier
     * @return order detail
     */
    @ApiOperation("查询订单详情")
    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('order:view')")
    @RequirePackageFeature(allOf = PackageFeatureCodes.ORDER_MANAGEMENT)
    public Result<OrderDetailResponse> detail(@PathVariable Long id) {
        return Result.success(orderService.detail(id));
    }

    /**
     * Lists orders with optional order number and status filters.
     *
     * @param orderNo optional order number
     * @param status optional order status
     * @return order list
     */
    @ApiOperation("查询订单列表")
    @GetMapping("/list")
    @PreAuthorize("hasAuthority('order:view')")
    @RequirePackageFeature(allOf = PackageFeatureCodes.ORDER_MANAGEMENT)
    public Result<List<OrderEntity>> list(@RequestParam(required = false) String orderNo,
                                          @RequestParam(required = false) Integer status,
                                          @RequestParam(required = false) Integer payType,
                                          @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate startDate,
                                          @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate endDate,
                                          @RequestParam(required = false) String memberKeyword,
                                          @RequestParam(required = false) String cashierKeyword) {
        return Result.success(orderService.list(orderNo, status, payType, startDate, endDate, memberKeyword, cashierKeyword));
    }

    /**
     * Exports orders to an Excel file for reconciliation or reporting.
     *
     * @param orderNo optional order number
     * @param status optional order status
     * @param response servlet response used to stream the generated file
     * @throws Exception when the file cannot be written
     */
    @ApiOperation("导出订单")
    @GetMapping("/export")
    @PreAuthorize("hasAnyAuthority('order:export','order:view')")
    @RequirePackageFeature(allOf = PackageFeatureCodes.ORDER_MANAGEMENT)
    public void export(@RequestParam(required = false) String orderNo,
                       @RequestParam(required = false) Integer status,
                       @RequestParam(required = false) Integer payType,
                       @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate startDate,
                       @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate endDate,
                       @RequestParam(required = false) String memberKeyword,
                       @RequestParam(required = false) String cashierKeyword,
                       HttpServletResponse response) throws Exception {
        List<OrderExportRow> rows = orderService.export(orderNo, status, payType, startDate, endDate, memberKeyword, cashierKeyword);
        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        response.setCharacterEncoding("utf-8");
        String fileName = URLEncoder.encode("cloudpos-orders", StandardCharsets.UTF_8).replaceAll("\\+", "%20");
        response.setHeader("Content-disposition", "attachment;filename*=utf-8''" + fileName + ".xlsx");
        EasyExcel.write(response.getOutputStream(), OrderExportRow.class)
            .sheet("orders")
            .doWrite(rows);
    }

    /**
     * Refunds an order that has already been paid.
     *
     * @param id order identifier
     * @param request refund request
     * @return empty success result
     */
    @ApiOperation("订单退款")
    @PostMapping("/{id}/refund")
    @PreAuthorize("hasAuthority('order:refund')")
    @RequirePackageFeature(allOf = PackageFeatureCodes.ORDER_MANAGEMENT)
    public Result<Void> refund(@PathVariable Long id, @Valid @RequestBody OrderRefundRequest request) {
        orderService.refund(id, request);
        return Result.success();
    }
}
