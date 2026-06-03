package com.cloudpos.framework.dto.auth;

import javax.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class RefreshTokenRequest {

    @NotBlank(message = "refreshToken cannot be blank")
    private String refreshToken;
}
