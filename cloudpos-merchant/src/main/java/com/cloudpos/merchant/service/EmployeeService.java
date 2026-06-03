package com.cloudpos.merchant.service;

import com.cloudpos.framework.entity.UserEntity;
import com.cloudpos.merchant.dto.EmployeeSaveRequest;
import java.util.List;

public interface EmployeeService {

    UserEntity create(EmployeeSaveRequest request);

    UserEntity update(Long id, EmployeeSaveRequest request);

    UserEntity detail(Long id);

    List<UserEntity> list(String keyword, Integer status);
}
