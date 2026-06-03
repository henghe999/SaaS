package com.cloudpos.merchant.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.cloudpos.merchant.dto.PromotionSaveRequest;
import com.cloudpos.merchant.entity.PromotionEntity;
import java.util.List;

public interface PromotionService extends IService<PromotionEntity> {

    PromotionEntity create(PromotionSaveRequest request);

    PromotionEntity update(Long id, PromotionSaveRequest request);

    List<PromotionEntity> listAll(Integer status);
}
