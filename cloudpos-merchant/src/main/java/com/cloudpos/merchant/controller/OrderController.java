package com.cloudpos.merchant.controller;

import com.cloudpos.common.result.Result;
import com.cloudpos.merchant.dto.OrderCreateRequest;
import com.cloudpos.merchant.dto.OrderRefundRequest;
import com.cloudpos.merchant.entity.OrderEntity;
import com.cloudpos.merchant.service.OrderService;
import com.cloudpos.merchant.vo.OrderDetailResponse;
import java.util.List;
import javax.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/order")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;

    @PostMapping
    @PreAuthorize("hasAuthority('order:create')")
    public Result<OrderDetailResponse> create(@Valid @RequestBody OrderCreateRequest request) {
        return Result.success(orderService.create(request));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('order:view')")
    public Result<OrderDetailResponse> detail(@PathVariable Long id) {
        return Result.success(orderService.detail(id));
    }

    @GetMapping("/list")
    @PreAuthorize("hasAuthority('order:view')")
    public Result<List<OrderEntity>> list(@RequestParam(required = false) String orderNo,
                                          @RequestParam(required = false) Integer status) {
        return Result.success(orderService.list(orderNo, status));
    }

    @PostMapping("/{id}/refund")
    @PreAuthorize("hasAuthority('order:refund')")
    public Result<Void> refund(@PathVariable Long id, @Valid @RequestBody OrderRefundRequest request) {
        orderService.refund(id, request);
        return Result.success();
    }
}
