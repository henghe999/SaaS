package com.cloudpos.merchant.service.impl;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.cloudpos.common.exception.BusinessException;
import com.cloudpos.merchant.dto.MemberRechargeRequest;
import com.cloudpos.merchant.dto.MemberSaveRequest;
import com.cloudpos.merchant.entity.MemberEntity;
import com.cloudpos.merchant.entity.MemberLevelEntity;
import com.cloudpos.merchant.entity.MemberPointsLogEntity;
import com.cloudpos.merchant.mapper.MemberLevelMapper;
import com.cloudpos.merchant.mapper.MemberMapper;
import com.cloudpos.merchant.mapper.MemberPointsLogMapper;
import com.cloudpos.merchant.service.MemberService;
import java.math.BigDecimal;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class MemberServiceImpl extends ServiceImpl<MemberMapper, MemberEntity> implements MemberService {

    private final MemberLevelMapper memberLevelMapper;
    private final MemberPointsLogMapper memberPointsLogMapper;

    public MemberServiceImpl(MemberLevelMapper memberLevelMapper, MemberPointsLogMapper memberPointsLogMapper) {
        this.memberLevelMapper = memberLevelMapper;
        this.memberPointsLogMapper = memberPointsLogMapper;
    }

    @Override
    public MemberEntity create(MemberSaveRequest request) {
        validatePhoneUnique(request.getPhone(), null);
        validateLevel(request.getLevelId());
        MemberEntity member = new MemberEntity();
        member.setMemberName(request.getMemberName());
        member.setPhone(request.getPhone());
        member.setLevelId(request.getLevelId());
        member.setBalance(BigDecimal.ZERO);
        member.setPoints(0);
        member.setStatus(request.getStatus());
        save(member);
        return member;
    }

    @Override
    public MemberEntity update(Long id, MemberSaveRequest request) {
        MemberEntity member = getById(id);
        if (member == null) {
            throw new BusinessException("member not found");
        }
        validatePhoneUnique(request.getPhone(), id);
        validateLevel(request.getLevelId());
        member.setMemberName(request.getMemberName());
        member.setPhone(request.getPhone());
        member.setLevelId(request.getLevelId());
        member.setStatus(request.getStatus());
        updateById(member);
        return member;
    }

    @Override
    public List<MemberEntity> list(String keyword, Integer status) {
        LambdaQueryWrapper<MemberEntity> wrapper = new LambdaQueryWrapper<>();
        if (StrUtil.isNotBlank(keyword)) {
            wrapper.and(query -> query.like(MemberEntity::getMemberName, keyword)
                .or()
                .like(MemberEntity::getPhone, keyword));
        }
        wrapper.eq(status != null, MemberEntity::getStatus, status)
            .orderByDesc(MemberEntity::getCreateTime);
        return list(wrapper);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public MemberEntity recharge(Long id, MemberRechargeRequest request) {
        MemberEntity member = getById(id);
        if (member == null) {
            throw new BusinessException("member not found");
        }
        if (request.getAmount().compareTo(BigDecimal.ZERO) <= 0) {
            throw new BusinessException("recharge amount must be greater than zero");
        }
        member.setBalance(member.getBalance().add(request.getAmount()));
        int addPoints = request.getAmount().intValue();
        member.setPoints(member.getPoints() + addPoints);
        updateById(member);

        MemberPointsLogEntity pointsLog = new MemberPointsLogEntity();
        pointsLog.setMemberId(member.getId());
        pointsLog.setChangePoints(addPoints);
        pointsLog.setAfterPoints(member.getPoints());
        pointsLog.setChangeType("RECHARGE");
        pointsLog.setRemark("Member recharge reward points");
        memberPointsLogMapper.insert(pointsLog);
        return member;
    }

    private void validatePhoneUnique(String phone, Long excludeId) {
        long count = lambdaQuery()
            .eq(MemberEntity::getPhone, phone)
            .ne(excludeId != null, MemberEntity::getId, excludeId)
            .count();
        if (count > 0) {
            throw new BusinessException("member phone already exists");
        }
    }

    private void validateLevel(Long levelId) {
        if (levelId == null) {
            return;
        }
        MemberLevelEntity level = memberLevelMapper.selectById(levelId);
        if (level == null) {
            throw new BusinessException("member level not found");
        }
    }
}
