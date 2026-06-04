package com.cloudpos.platform.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.cloudpos.framework.security.SecurityUtils;
import com.cloudpos.common.exception.BusinessException;
import com.cloudpos.platform.dto.TenantAuditRequest;
import com.cloudpos.platform.dto.TenantSaveRequest;
import com.cloudpos.platform.entity.TenantEntity;
import com.cloudpos.platform.mapper.TenantMapper;
import com.cloudpos.platform.service.TenantService;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class TenantServiceImpl extends ServiceImpl<TenantMapper, TenantEntity> implements TenantService {

    @Override
    public TenantEntity create(TenantSaveRequest request) {
        TenantEntity tenant = new TenantEntity();
        copy(request, tenant);
        save(tenant);
        return tenant;
    }

    @Override
    public TenantEntity update(Long id, TenantSaveRequest request) {
        TenantEntity tenant = getById(id);
        if (tenant == null) {
            throw new BusinessException("tenant not found");
        }
        copy(request, tenant);
        updateById(tenant);
        return tenant;
    }

    @Override
    public TenantEntity audit(Long id, TenantAuditRequest request, Long auditorId) {
        TenantEntity tenant = getById(id);
        if (tenant == null) {
            throw new BusinessException("tenant not found");
        }
        tenant.setStatus(request.getStatus());
        tenant.setAuditRemark(request.getAuditRemark());
        tenant.setAuditTime(LocalDateTime.now());
        tenant.setAuditorId(auditorId);
        updateById(tenant);
        return tenant;
    }

    @Override
    public List<TenantEntity> listAll(String keyword, Integer status) {
        return lambdaQuery()
            .like(keyword != null && !keyword.isBlank(), TenantEntity::getTenantName, keyword)
            .eq(status != null, TenantEntity::getStatus, status)
            .orderByDesc(TenantEntity::getCreateTime)
            .list();
    }

    private void copy(TenantSaveRequest request, TenantEntity tenant) {
        tenant.setTenantName(request.getTenantName());
        tenant.setContactName(request.getContactName());
        tenant.setContactPhone(request.getContactPhone());
        tenant.setAddress(request.getAddress());
        tenant.setLogoUrl(request.getLogoUrl());
        tenant.setStatus(request.getStatus());
        tenant.setExpireTime(request.getExpireTime());
        tenant.setAuditRemark(request.getAuditRemark());
        if (tenant.getStatus() != null && tenant.getStatus() != 0) {
            tenant.setAuditTime(LocalDateTime.now());
            tenant.setAuditorId(SecurityUtils.getLoginUser().getUserId());
        }
    }
}
