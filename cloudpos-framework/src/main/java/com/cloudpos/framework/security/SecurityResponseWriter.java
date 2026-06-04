package com.cloudpos.framework.security;

import com.cloudpos.common.constant.HeaderConstants;
import com.cloudpos.common.enums.ResultCode;
import com.cloudpos.common.result.Result;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import javax.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.slf4j.MDC;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;

/**
 * Writes unified JSON responses for authentication and authorization failures.
 */
@Component
@RequiredArgsConstructor
public class SecurityResponseWriter {

    private static final String MDC_REQUEST_ID_KEY = "requestId";

    private final ObjectMapper objectMapper;

    /**
     * Writes a response using the default result message.
     *
     * @param response current HTTP response
     * @param httpStatus HTTP status to expose
     * @param resultCode result envelope code
     * @throws IOException when the response stream cannot be written
     */
    public void write(HttpServletResponse response, HttpStatus httpStatus, ResultCode resultCode) throws IOException {
        write(response, httpStatus, resultCode.getCode(), resultCode.getMessage());
    }

    /**
     * Writes a response with a custom business message.
     *
     * @param response current HTTP response
     * @param httpStatus HTTP status to expose
     * @param code result envelope code
     * @param message result envelope message
     * @throws IOException when the response stream cannot be written
     */
    public void write(HttpServletResponse response, HttpStatus httpStatus, int code, String message) throws IOException {
        if (response.isCommitted()) {
            return;
        }
        String requestId = MDC.get(MDC_REQUEST_ID_KEY);
        if (requestId != null && !requestId.isBlank()) {
            response.setHeader(HeaderConstants.REQUEST_ID, requestId);
        }
        response.setStatus(httpStatus.value());
        response.setCharacterEncoding(StandardCharsets.UTF_8.name());
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        objectMapper.writeValue(response.getWriter(), Result.failure(code, message));
    }
}
