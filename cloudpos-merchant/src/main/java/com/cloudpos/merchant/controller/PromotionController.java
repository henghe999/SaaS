package com.cloudpos.merchant.controller;

import com.cloudpos.common.result.Result;
import com.cloudpos.merchant.dto.PromotionSaveRequest;
import com.cloudpos.merchant.entity.PromotionEntity;
import com.cloudpos.merchant.service.PromotionService;
import java.util.List;
import javax.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/marketing/promotion")
@RequiredArgsConstructor
public class PromotionController {

    private final PromotionService promotionService;

    @PostMapping
    @PreAuthorize("hasAuthority('promotion:add')")
    public Result<PromotionEntity> create(@Valid @RequestBody PromotionSaveRequest request) {
        return Result.success(promotionService.create(request));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('promotion:edit')")
    public Result<PromotionEntity> update(@PathVariable Long id, @Valid @RequestBody PromotionSaveRequest request) {
        return Result.success(promotionService.update(id, request));
    }

    @GetMapping("/list")
    @PreAuthorize("hasAuthority('promotion:view')")
    public Result<List<PromotionEntity>> list(@RequestParam(required = false) Integer status) {
        return Result.success(promotionService.listAll(status));
    }
}
