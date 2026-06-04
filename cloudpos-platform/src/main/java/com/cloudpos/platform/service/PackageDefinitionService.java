package com.cloudpos.platform.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.cloudpos.platform.dto.PackageDefinitionSaveRequest;
import com.cloudpos.platform.entity.PackageDefinitionEntity;
import com.cloudpos.platform.vo.PackageFeatureOptionResponse;
import java.util.List;

/**
 * 套餐定义服务接口。
 */
public interface PackageDefinitionService extends IService<PackageDefinitionEntity> {

    PackageDefinitionEntity create(PackageDefinitionSaveRequest request);

    PackageDefinitionEntity update(Long id, PackageDefinitionSaveRequest request);

    List<PackageDefinitionEntity> listAll();

    List<PackageFeatureOptionResponse> listFeatureOptions();
}
