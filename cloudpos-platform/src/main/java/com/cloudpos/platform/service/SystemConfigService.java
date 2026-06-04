package com.cloudpos.platform.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.cloudpos.platform.dto.SystemConfigSaveRequest;
import com.cloudpos.platform.entity.SystemConfigEntity;
import java.util.List;

/**
 * 系统配置服务接口。
 */
public interface SystemConfigService extends IService<SystemConfigEntity> {

    SystemConfigEntity create(SystemConfigSaveRequest request);

    SystemConfigEntity update(Long id, SystemConfigSaveRequest request);

    List<SystemConfigEntity> listAll();
}
