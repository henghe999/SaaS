package com.cloudpos.framework.vo.auth;

import java.util.List;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class LoginResponse {

    private Long userId;
    private Long tenantId;
    private String username;
    private String nickname;
    private String roleCode;
    private String packageName;
    private String packageCode;
    private String accessToken;
    private String refreshToken;
    private List<String> authorities;
    private List<String> featureCodes;
}
