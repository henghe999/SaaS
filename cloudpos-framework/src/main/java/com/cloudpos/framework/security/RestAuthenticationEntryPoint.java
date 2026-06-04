package com.cloudpos.framework.security;

import com.cloudpos.common.enums.ResultCode;
import java.io.IOException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.stereotype.Component;

/**
 * Returns the unified JSON envelope when an unauthenticated request is rejected.
 */
@Component
@RequiredArgsConstructor
public class RestAuthenticationEntryPoint implements AuthenticationEntryPoint {

    private final SecurityResponseWriter securityResponseWriter;

    /**
     * Writes the unauthorized response body.
     *
     * @param request current HTTP request
     * @param response current HTTP response
     * @param exception Spring Security authentication exception
     * @throws IOException when the response cannot be written
     */
    @Override
    public void commence(HttpServletRequest request, HttpServletResponse response, AuthenticationException exception)
        throws IOException {
        securityResponseWriter.write(response, HttpStatus.UNAUTHORIZED, ResultCode.UNAUTHORIZED);
    }
}
