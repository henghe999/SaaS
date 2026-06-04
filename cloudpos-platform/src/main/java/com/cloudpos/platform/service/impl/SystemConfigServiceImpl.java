package com.cloudpos.platform.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.cloudpos.common.exception.BusinessException;
import com.cloudpos.platform.dto.SystemConfigSaveRequest;
import com.cloudpos.platform.entity.SystemConfigEntity;
import com.cloudpos.platform.mapper.SystemConfigMapper;
import com.cloudpos.platform.service.SystemConfigService;
import java.util.List;
import org.springframework.stereotype.Service;

/**
 * 系统配置服务实现。
 */
@Service
public class SystemConfigServiceImpl extends ServiceImpl<SystemConfigMapper, SystemConfigEntity>
    implements SystemConfigService {

    @Override
    public SystemConfigEntity create(SystemConfigSaveRequest request) {
        validateUniqueKey(request.getConfigKey(), null);
        SystemConfigEntity entity = new SystemConfigEntity();
        copy(request, entity);
        save(entity);
        return entity;
    }

    @Override
    public SystemConfigEntity update(Long id, SystemConfigSaveRequest request) {
        SystemConfigEntity entity = getById(id);
        if (entity == null) {
            throw new BusinessException("system config not found");
        }
        validateUniqueKey(request.getConfigKey(), id);
        copy(request, entity);
        updateById(entity);
        return entity;
    }

    @Override
    public List<SystemConfigEntity> listAll() {
        return lambdaQuery()
            .orderByAsc(SystemConfigEntity::getConfigGroup)
            .orderByAsc(SystemConfigEntity::getConfigKey)
            .list();
    }

    private void copy(SystemConfigSaveRequest request, SystemConfigEntity entity) {
        entity.setConfigGroup(request.getConfigGroup());
        entity.setConfigKey(request.getConfigKey());
        entity.setConfigName(request.getConfigName());
        entity.setConfigValue(request.getConfigValue());
        entity.setStatus(request.getStatus());
        entity.setRemark(request.getRemark());
    }

    private void validateUniqueKey(String configKey, Long excludeId) {
        long count = lambdaQuery()
            .eq(SystemConfigEntity::getConfigKey, configKey)
            .ne(excludeId != null, SystemConfigEntity::getId, excludeId)
            .count();
        if (count > 0) {
            throw new BusinessException("config key already exists");
        }
    }
}
