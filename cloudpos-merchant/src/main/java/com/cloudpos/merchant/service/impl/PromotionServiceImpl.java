package com.cloudpos.merchant.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.cloudpos.common.exception.BusinessException;
import com.cloudpos.merchant.dto.PromotionSaveRequest;
import com.cloudpos.merchant.entity.PromotionEntity;
import com.cloudpos.merchant.mapper.PromotionMapper;
import com.cloudpos.merchant.service.PromotionService;
import java.util.List;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PromotionServiceImpl extends ServiceImpl<PromotionMapper, PromotionEntity> implements PromotionService {

    private static final int ENABLED_STATUS = 1;

    @Override
    public PromotionEntity create(PromotionSaveRequest request) {
        PromotionEntity entity = new PromotionEntity();
        copy(request, entity);
        save(entity);
        return entity;
    }

    @Override
    public PromotionEntity update(Long id, PromotionSaveRequest request) {
        PromotionEntity entity = getById(id);
        if (entity == null) {
            throw new BusinessException("promotion not found");
        }
        copy(request, entity);
        updateById(entity);
        return entity;
    }

    @Override
    public List<PromotionEntity> listAll(Integer status) {
        expireEndedPromotions();
        return lambdaQuery()
            .eq(status != null, PromotionEntity::getStatus, status)
            .orderByDesc(PromotionEntity::getCreateTime)
            .list();
    }

    /**
     * Disables ended promotions so the UI and database status stay consistent.
     */
    @Scheduled(fixedDelay = 60_000L)
    @Transactional(rollbackFor = Exception.class)
    public void expireEndedPromotions() {
        baseMapper.expireEndedActivePromotions();
    }

    private void copy(PromotionSaveRequest request, PromotionEntity entity) {
        Integer memberOnly = request.getMemberOnly() == null ? 0 : request.getMemberOnly();
        if (memberOnly != 0 && memberOnly != 1) {
            throw new BusinessException("memberOnly must be 0 or 1");
        }
        entity.setPromotionName(request.getPromotionName());
        entity.setPromotionType(request.getPromotionType());
        entity.setDiscountValue(request.getDiscountValue());
        entity.setStartTime(request.getStartTime());
        entity.setEndTime(request.getEndTime());
        entity.setStatus(request.getStatus());
        entity.setMemberOnly(memberOnly);
    }
}
