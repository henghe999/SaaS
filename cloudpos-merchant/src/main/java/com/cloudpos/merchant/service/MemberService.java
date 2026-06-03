package com.cloudpos.merchant.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.cloudpos.merchant.dto.MemberRechargeRequest;
import com.cloudpos.merchant.dto.MemberSaveRequest;
import com.cloudpos.merchant.entity.MemberEntity;
import java.util.List;

public interface MemberService extends IService<MemberEntity> {

    MemberEntity create(MemberSaveRequest request);

    MemberEntity update(Long id, MemberSaveRequest request);

    List<MemberEntity> list(String keyword, Integer status);

    MemberEntity recharge(Long id, MemberRechargeRequest request);
}
