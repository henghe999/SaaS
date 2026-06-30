package com.cloudpos.platform.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.cloudpos.platform.dto.TenantAuditRequest;
import com.cloudpos.platform.dto.TenantRegisterRequest;
import com.cloudpos.platform.dto.TenantSaveRequest;
import com.cloudpos.platform.entity.TenantEntity;
import java.util.List;

public interface TenantService extends IService<TenantEntity> {

    TenantEntity create(TenantSaveRequest request);

    TenantEntity register(TenantRegisterRequest request);

    TenantEntity update(Long id, TenantSaveRequest request);

    TenantEntity audit(Long id, TenantAuditRequest request, Long auditorId);

    void deleteTenant(Long id);

    List<TenantEntity> listAll(String keyword, Integer status);
}
