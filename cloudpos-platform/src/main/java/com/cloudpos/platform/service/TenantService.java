package com.cloudpos.platform.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.cloudpos.platform.dto.TenantSaveRequest;
import com.cloudpos.platform.entity.TenantEntity;
import java.util.List;

public interface TenantService extends IService<TenantEntity> {

    TenantEntity create(TenantSaveRequest request);

    TenantEntity update(Long id, TenantSaveRequest request);

    List<TenantEntity> listAll();
}
