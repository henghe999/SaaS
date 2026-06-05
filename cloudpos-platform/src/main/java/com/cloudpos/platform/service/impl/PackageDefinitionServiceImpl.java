package com.cloudpos.platform.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.cloudpos.common.exception.BusinessException;
import com.cloudpos.framework.tenant.PackageFeatureCatalog;
import com.cloudpos.framework.tenant.PackageFeatureCodes;
import com.cloudpos.platform.dto.PackageDefinitionSaveRequest;
import com.cloudpos.platform.entity.PackageDefinitionEntity;
import com.cloudpos.platform.mapper.PackageDefinitionMapper;
import com.cloudpos.platform.mapper.TenantSubscriptionMapper;
import com.cloudpos.platform.service.PackageDefinitionService;
import com.cloudpos.platform.vo.PackageFeatureOptionResponse;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;

/**
 * 套餐定义服务实现。
 */
@Service
public class PackageDefinitionServiceImpl extends ServiceImpl<PackageDefinitionMapper, PackageDefinitionEntity>
    implements PackageDefinitionService {

    private final TenantSubscriptionMapper tenantSubscriptionMapper;

    public PackageDefinitionServiceImpl(TenantSubscriptionMapper tenantSubscriptionMapper) {
        this.tenantSubscriptionMapper = tenantSubscriptionMapper;
    }

    @Override
    public PackageDefinitionEntity create(PackageDefinitionSaveRequest request) {
        String packageCode = normalizePackageCode(request.getPackageCode());
        validateUniqueCode(packageCode, null);
        validateUniqueSortOrder(request.getSortOrder(), null);
        request.setPackageCode(packageCode);
        PackageDefinitionEntity entity = new PackageDefinitionEntity();
        copy(request, entity);
        save(entity);
        return entity;
    }

    @Override
    public PackageDefinitionEntity update(Long id, PackageDefinitionSaveRequest request) {
        PackageDefinitionEntity entity = getById(id);
        if (entity == null) {
            throw new BusinessException("package definition not found");
        }
        String previousPackageCode = entity.getPackageCode();
        String packageCode = normalizePackageCode(request.getPackageCode());
        validateUniqueCode(packageCode, id);
        validateUniqueSortOrder(request.getSortOrder(), id);
        request.setPackageCode(packageCode);
        copy(request, entity);
        updateById(entity);
        tenantSubscriptionMapper.syncPackageDefinition(entity, previousPackageCode);
        return entity;
    }

    @Override
    public List<PackageDefinitionEntity> listAll() {
        List<PackageDefinitionEntity> entities = lambdaQuery()
            .orderByAsc(PackageDefinitionEntity::getSortOrder)
            .orderByDesc(PackageDefinitionEntity::getCreateTime)
            .list();
        entities.forEach(this::normalizeFeatureFields);
        return entities;
    }

    @Override
    public List<PackageFeatureOptionResponse> listFeatureOptions() {
        return PackageFeatureCatalog.featureLabels().entrySet().stream()
            .map(entry -> PackageFeatureOptionResponse.builder()
                .code(entry.getKey())
                .label(entry.getValue())
                .build())
            .collect(Collectors.toList());
    }

    private void copy(PackageDefinitionSaveRequest request, PackageDefinitionEntity entity) {
        validateFeatureSelection(request.getFeatureCodes());
        String normalizedFeatureCodes = PackageFeatureCatalog.joinFeatureCodes(request.getFeatureCodes());
        entity.setPackageName(request.getPackageName().trim());
        entity.setPackageCode(request.getPackageCode());
        entity.setPackagePrice(request.getPackagePrice());
        entity.setFeatureCodes(normalizedFeatureCodes);
        entity.setFeatureSummary(PackageFeatureCatalog.buildFeatureSummary(request.getFeatureCodes()));
        entity.setSortOrder(request.getSortOrder());
        entity.setStatus(request.getStatus());
    }

    private void validateUniqueCode(String packageCode, Long excludeId) {
        long count = lambdaQuery()
            .apply("LOWER(package_code) = {0}", packageCode)
            .ne(excludeId != null, PackageDefinitionEntity::getId, excludeId)
            .count();
        if (count > 0) {
            throw new BusinessException("package code already exists");
        }
    }

    private void validateUniqueSortOrder(Integer sortOrder, Long excludeId) {
        if (sortOrder == null || sortOrder < 0) {
            throw new BusinessException("package sort order must be greater than or equal to zero");
        }
        long count = lambdaQuery()
            .eq(PackageDefinitionEntity::getSortOrder, sortOrder)
            .ne(excludeId != null, PackageDefinitionEntity::getId, excludeId)
            .count();
        if (count > 0) {
            throw new BusinessException("package sort order already exists");
        }
    }

    private String normalizePackageCode(String packageCode) {
        if (packageCode == null || packageCode.isBlank()) {
            throw new BusinessException("package code cannot be blank");
        }
        return packageCode.trim().toLowerCase(Locale.ROOT);
    }

    private void validateFeatureSelection(List<String> featureCodes) {
        List<String> normalizedFeatureCodes = PackageFeatureCatalog.normalizeFeatureCodes(featureCodes);
        if (normalizedFeatureCodes.isEmpty()) {
            throw new BusinessException("package features cannot be empty");
        }
        boolean containsPosCheckout = normalizedFeatureCodes.contains(PackageFeatureCodes.POS_CHECKOUT);
        boolean containsPosShift = normalizedFeatureCodes.contains(PackageFeatureCodes.POS_SHIFT);
        if (containsPosCheckout != containsPosShift) {
            throw new BusinessException("pos checkout and shift features must be enabled together");
        }
    }

    private void normalizeFeatureFields(PackageDefinitionEntity entity) {
        List<String> featureCodes = PackageFeatureCatalog.resolveFeatureCodes(
            entity.getPackageCode(),
            entity.getFeatureCodes(),
            entity.getFeatureSummary()
        );
        entity.setFeatureCodes(PackageFeatureCatalog.joinFeatureCodes(featureCodes));
        entity.setFeatureSummary(PackageFeatureCatalog.buildFeatureSummary(featureCodes));
    }
}
