package com.cloudpos.platform.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.cloudpos.common.exception.BusinessException;
import com.cloudpos.framework.tenant.PackageFeatureCatalog;
import com.cloudpos.platform.dto.TenantSubscriptionSaveRequest;
import com.cloudpos.platform.entity.PackageDefinitionEntity;
import com.cloudpos.platform.entity.TenantSubscriptionEntity;
import com.cloudpos.platform.mapper.PackageDefinitionMapper;
import com.cloudpos.platform.mapper.TenantSubscriptionMapper;
import com.cloudpos.platform.service.TenantSubscriptionService;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class TenantSubscriptionServiceImpl extends ServiceImpl<TenantSubscriptionMapper, TenantSubscriptionEntity>
    implements TenantSubscriptionService {

    private final PackageDefinitionMapper packageDefinitionMapper;

    public TenantSubscriptionServiceImpl(PackageDefinitionMapper packageDefinitionMapper) {
        this.packageDefinitionMapper = packageDefinitionMapper;
    }

    @Override
    public TenantSubscriptionEntity create(TenantSubscriptionSaveRequest request) {
        TenantSubscriptionEntity entity = new TenantSubscriptionEntity();
        copy(request, entity);
        save(entity);
        return entity;
    }

    @Override
    public TenantSubscriptionEntity update(Long id, TenantSubscriptionSaveRequest request) {
        TenantSubscriptionEntity entity = getById(id);
        if (entity == null) {
            throw new BusinessException("subscription not found");
        }
        copy(request, entity);
        updateById(entity);
        return entity;
    }

    @Override
    public List<TenantSubscriptionEntity> listAll() {
        List<TenantSubscriptionEntity> entities = lambdaQuery()
            .orderByDesc(TenantSubscriptionEntity::getCreateTime)
            .list();
        entities.forEach(this::normalizeFeatureFields);
        return entities;
    }

    private void copy(TenantSubscriptionSaveRequest request, TenantSubscriptionEntity entity) {
        entity.setTenantId(request.getTenantId());
        entity.setPackageDefinitionId(request.getPackageDefinitionId());
        if (request.getPackageDefinitionId() != null) {
            PackageDefinitionEntity definition = packageDefinitionMapper.selectById(request.getPackageDefinitionId());
            if (definition == null) {
                throw new BusinessException("package definition not found");
            }
            entity.setPackageName(definition.getPackageName());
            entity.setPackageCode(definition.getPackageCode());
            entity.setSubscriptionPrice(definition.getPackagePrice());
            entity.setFeatureCodes(definition.getFeatureCodes());
            entity.setFeatureSummary(definition.getFeatureSummary());
        } else {
            entity.setPackageName(request.getPackageName());
            entity.setPackageCode(request.getPackageCode());
            entity.setSubscriptionPrice(request.getSubscriptionPrice());
            entity.setFeatureCodes(PackageFeatureCatalog.joinFeatureCodes(PackageFeatureCatalog.splitFeatureCodes(request.getFeatureCodes())));
            entity.setFeatureSummary(PackageFeatureCatalog.buildFeatureSummary(PackageFeatureCatalog.splitFeatureCodes(request.getFeatureCodes())));
        }
        entity.setStatus(request.getStatus());
        entity.setExpireTime(request.getExpireTime());
    }

    private void normalizeFeatureFields(TenantSubscriptionEntity entity) {
        List<String> featureCodes = PackageFeatureCatalog.resolveFeatureCodes(
            entity.getPackageCode(),
            entity.getFeatureCodes(),
            entity.getFeatureSummary()
        );
        entity.setFeatureCodes(PackageFeatureCatalog.joinFeatureCodes(featureCodes));
        entity.setFeatureSummary(PackageFeatureCatalog.buildFeatureSummary(featureCodes));
    }
}
