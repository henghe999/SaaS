package com.cloudpos.merchant.controller;

import com.cloudpos.common.result.Result;
import com.cloudpos.framework.annotation.RequirePackageFeature;
import com.cloudpos.framework.tenant.PackageFeatureCodes;
import com.cloudpos.merchant.dto.MemberRechargeRequest;
import com.cloudpos.merchant.dto.MemberSaveRequest;
import com.cloudpos.merchant.entity.MemberEntity;
import com.cloudpos.merchant.service.MemberService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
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

/**
 * Member profile and recharge API used by the merchant administration console.
 */
@Api(tags = "会员管理")
@RestController
@RequestMapping("/api/member")
@RequiredArgsConstructor
public class MemberController {

    private final MemberService memberService;

    /**
     * Creates a member profile.
     *
     * @param request member save request
     * @return created member
     */
    @ApiOperation("创建会员")
    @PostMapping
    @PreAuthorize("hasAuthority('member:add')")
    @RequirePackageFeature(allOf = PackageFeatureCodes.MEMBER_MANAGEMENT)
    public Result<MemberEntity> create(@Valid @RequestBody MemberSaveRequest request) {
        return Result.success(memberService.create(request));
    }

    /**
     * Updates a member profile.
     *
     * @param id member identifier
     * @param request member save request
     * @return updated member
     */
    @ApiOperation("更新会员")
    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('member:edit')")
    @RequirePackageFeature(allOf = PackageFeatureCodes.MEMBER_MANAGEMENT)
    public Result<MemberEntity> update(@PathVariable Long id, @Valid @RequestBody MemberSaveRequest request) {
        return Result.success(memberService.update(id, request));
    }

    /**
     * Loads a member profile.
     *
     * @param id member identifier
     * @return member detail
     */
    @ApiOperation("查询会员详情")
    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('member:view')")
    @RequirePackageFeature(anyOf = {
        PackageFeatureCodes.MEMBER_MANAGEMENT,
        PackageFeatureCodes.POS_CHECKOUT
    })
    public Result<MemberEntity> detail(@PathVariable Long id) {
        return Result.success(memberService.getById(id));
    }

    /**
     * Lists members with optional keyword and status filters.
     *
     * @param keyword optional member keyword
     * @param status optional member status
     * @return member list
     */
    @ApiOperation("查询会员列表")
    @GetMapping("/list")
    @PreAuthorize("hasAuthority('member:view')")
    @RequirePackageFeature(anyOf = {
        PackageFeatureCodes.MEMBER_MANAGEMENT,
        PackageFeatureCodes.POS_CHECKOUT
    })
    public Result<List<MemberEntity>> list(@RequestParam(required = false) String keyword,
                                           @RequestParam(required = false) Integer status) {
        return Result.success(memberService.list(keyword, status));
    }

    /**
     * Recharges a member account balance.
     *
     * @param id member identifier
     * @param request recharge request
     * @return updated member
     */
    @ApiOperation("会员充值")
    @PostMapping("/{id}/recharge")
    @PreAuthorize("hasAuthority('member:recharge')")
    @RequirePackageFeature(allOf = PackageFeatureCodes.MEMBER_MANAGEMENT)
    public Result<MemberEntity> recharge(@PathVariable Long id, @Valid @RequestBody MemberRechargeRequest request) {
        return Result.success(memberService.recharge(id, request));
    }
}
