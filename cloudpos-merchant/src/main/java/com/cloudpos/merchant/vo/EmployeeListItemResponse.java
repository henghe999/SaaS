package com.cloudpos.merchant.vo;

import java.time.LocalDateTime;
import lombok.Builder;
import lombok.Data;

/**
 * 门店收银员信息响应对象。
 */
@Data
@Builder
public class EmployeeListItemResponse {

    private Long id;
    private Long tenantId;
    private String username;
    private String nickname;
    private String phone;
    private Integer status;
    private String roleCode;
    private String roleName;
    private LocalDateTime createTime;
}
