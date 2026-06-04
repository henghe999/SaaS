package com.cloudpos.common.exception;

import com.cloudpos.common.enums.ResultCode;

/**
 * Indicates that the current principal is authenticated but not allowed to continue.
 */
public class ForbiddenException extends BusinessException {

    /**
     * Creates a forbidden exception with the provided message.
     *
     * @param message forbidden reason
     */
    public ForbiddenException(String message) {
        super(ResultCode.FORBIDDEN.getCode(), message);
    }
}
