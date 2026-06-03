package com.cloudpos.framework.dto.auth;

import javax.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class LoginRequest {

    private Long tenantId;

    @NotBlank(message = "username cannot be blank")
    private String username;

    @NotBlank(message = "password cannot be blank")
    private String password;
}
