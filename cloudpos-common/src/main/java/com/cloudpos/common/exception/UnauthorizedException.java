package com.cloudpos.common.exception;

import com.cloudpos.common.enums.ResultCode;

public class UnauthorizedException extends BusinessException {

    public UnauthorizedException(String message) {
        super(ResultCode.UNAUTHORIZED.getCode(), message);
    }
}
