package com.cloudpos.merchant.service;

import com.cloudpos.merchant.dto.EmployeeSaveRequest;
import com.cloudpos.merchant.entity.ShiftHandoverEntity;
import com.cloudpos.merchant.vo.EmployeeListItemResponse;
import java.util.List;

public interface EmployeeService {

    EmployeeListItemResponse create(EmployeeSaveRequest request);

    EmployeeListItemResponse update(Long id, EmployeeSaveRequest request);

    EmployeeListItemResponse detail(Long id);

    List<EmployeeListItemResponse> list(String keyword, Integer status);

    List<ShiftHandoverEntity> listRecentShifts(Long id);
}
