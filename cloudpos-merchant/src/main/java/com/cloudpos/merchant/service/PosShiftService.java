package com.cloudpos.merchant.service;

import com.cloudpos.merchant.dto.ShiftCloseRequest;
import com.cloudpos.merchant.entity.ShiftHandoverEntity;

/**
 * POS 交班服务接口。
 */
public interface PosShiftService {

    ShiftHandoverEntity current();

    ShiftHandoverEntity open();

    ShiftHandoverEntity closeCurrent(ShiftCloseRequest request);
}
