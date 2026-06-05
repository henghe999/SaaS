package com.cloudpos.framework.handler;

import com.cloudpos.common.enums.ResultCode;
import com.cloudpos.common.exception.BusinessException;
import com.cloudpos.common.exception.ForbiddenException;
import com.cloudpos.common.exception.UnauthorizedException;
import com.cloudpos.common.result.Result;
import javax.validation.ConstraintViolationException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.BindException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

/**
 * Global REST exception handler shared by all CloudPOS services.
 */
@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    /**
     * Handles business exceptions raised by the application layer.
     *
     * @param exception business exception
     * @return wrapped business error result
     */
    @ExceptionHandler(UnauthorizedException.class)
    public ResponseEntity<Result<Void>> handleUnauthorizedException(UnauthorizedException exception) {
        return buildResponse(HttpStatus.UNAUTHORIZED, ResultCode.UNAUTHORIZED.getCode(), exception.getMessage());
    }

    /**
     * Handles forbidden business exceptions raised by the application layer.
     *
     * @param exception forbidden exception
     * @return wrapped forbidden error result
     */
    @ExceptionHandler(ForbiddenException.class)
    public ResponseEntity<Result<Void>> handleForbiddenException(ForbiddenException exception) {
        return buildResponse(HttpStatus.FORBIDDEN, ResultCode.FORBIDDEN.getCode(), exception.getMessage());
    }

    /**
     * Handles business exceptions raised by the application layer.
     *
     * @param exception business exception
     * @return wrapped business error result
     */
    @ExceptionHandler(BusinessException.class)
    public ResponseEntity<Result<Void>> handleBusinessException(BusinessException exception) {
        return buildResponse(resolveStatus(exception.getCode()), exception.getCode(), exception.getMessage());
    }

    /**
     * Handles validation errors from controller input binding.
     *
     * @param exception validation exception
     * @return wrapped validation error result
     */
    @ExceptionHandler({
        MethodArgumentNotValidException.class,
        BindException.class,
        ConstraintViolationException.class,
        HttpMessageNotReadableException.class,
        MethodArgumentTypeMismatchException.class
    })
    public ResponseEntity<Result<Void>> handleValidationException(Exception exception) {
        return buildResponse(HttpStatus.BAD_REQUEST, ResultCode.BAD_REQUEST.getCode(), exception.getMessage());
    }

    /**
     * Handles permission denial from Spring Security.
     *
     * @param exception access denied exception
     * @return wrapped forbidden error result
     */
    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<Result<Void>> handleAccessDeniedException(AccessDeniedException exception) {
        return buildResponse(HttpStatus.FORBIDDEN, ResultCode.FORBIDDEN.getCode(), ResultCode.FORBIDDEN.getMessage());
    }

    /**
     * Handles requests that target an existing endpoint with an unsupported HTTP method.
     *
     * @param exception method mismatch exception
     * @return wrapped method-not-allowed result
     */
    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public ResponseEntity<Result<Void>> handleMethodNotSupportedException(HttpRequestMethodNotSupportedException exception) {
        return buildResponse(
            HttpStatus.METHOD_NOT_ALLOWED,
            ResultCode.METHOD_NOT_ALLOWED.getCode(),
            ResultCode.METHOD_NOT_ALLOWED.getMessage()
        );
    }

    /**
     * Handles any uncaught server exception.
     *
     * @param exception uncaught exception
     * @return wrapped server error result
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<Result<Void>> handleException(Exception exception) {
        log.error("Unhandled exception", exception);
        return buildResponse(
            HttpStatus.INTERNAL_SERVER_ERROR,
            ResultCode.SERVER_ERROR.getCode(),
            ResultCode.SERVER_ERROR.getMessage()
        );
    }

    private ResponseEntity<Result<Void>> buildResponse(HttpStatus status, int code, String message) {
        return ResponseEntity.status(status).body(Result.failure(code, message));
    }

    private HttpStatus resolveStatus(int code) {
        try {
            return HttpStatus.valueOf(code);
        } catch (IllegalArgumentException exception) {
            return HttpStatus.BAD_REQUEST;
        }
    }
}
