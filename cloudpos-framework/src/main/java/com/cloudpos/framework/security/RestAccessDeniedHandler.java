package com.cloudpos.framework.security;

import com.cloudpos.common.enums.ResultCode;
import java.io.IOException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.stereotype.Component;

/**
 * Returns the unified JSON envelope when an authenticated user lacks permission.
 */
@Component
@RequiredArgsConstructor
public class RestAccessDeniedHandler implements AccessDeniedHandler {

    private final SecurityResponseWriter securityResponseWriter;

    /**
     * Writes the forbidden response body.
     *
     * @param request current HTTP request
     * @param response current HTTP response
     * @param exception Spring Security access denied exception
     * @throws IOException when the response cannot be written
     */
    @Override
    public void handle(HttpServletRequest request, HttpServletResponse response, AccessDeniedException exception)
        throws IOException {
        securityResponseWriter.write(response, HttpStatus.FORBIDDEN, ResultCode.FORBIDDEN);
    }
}
