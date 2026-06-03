package com.cloudpos.merchant.controller;

import com.cloudpos.common.result.Result;
import com.cloudpos.merchant.dto.MemberRechargeRequest;
import com.cloudpos.merchant.dto.MemberSaveRequest;
import com.cloudpos.merchant.entity.MemberEntity;
import com.cloudpos.merchant.service.MemberService;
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
@RequestMapping("/api/member")
@RequiredArgsConstructor
public class MemberController {

    private final MemberService memberService;

    @PostMapping
    @PreAuthorize("hasAuthority('member:add')")
    public Result<MemberEntity> create(@Valid @RequestBody MemberSaveRequest request) {
        return Result.success(memberService.create(request));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('member:edit')")
    public Result<MemberEntity> update(@PathVariable Long id, @Valid @RequestBody MemberSaveRequest request) {
        return Result.success(memberService.update(id, request));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('member:view')")
    public Result<MemberEntity> detail(@PathVariable Long id) {
        return Result.success(memberService.getById(id));
    }

    @GetMapping("/list")
    @PreAuthorize("hasAuthority('member:view')")
    public Result<List<MemberEntity>> list(@RequestParam(required = false) String keyword,
                                           @RequestParam(required = false) Integer status) {
        return Result.success(memberService.list(keyword, status));
    }

    @PostMapping("/{id}/recharge")
    @PreAuthorize("hasAuthority('member:recharge')")
    public Result<MemberEntity> recharge(@PathVariable Long id, @Valid @RequestBody MemberRechargeRequest request) {
        return Result.success(memberService.recharge(id, request));
    }
}
