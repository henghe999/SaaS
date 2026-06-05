package com.cloudpos.merchant.dto;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Pattern;
import lombok.Data;

@Data
public class MemberSaveRequest {

    @NotBlank(message = "memberName cannot be blank")
    private String memberName;

    @NotBlank(message = "phone cannot be blank")
    @Pattern(regexp = "^\\d{11}$", message = "手机号必须为11位数字")
    private String phone;

    private Long levelId;

    @NotNull(message = "status cannot be null")
    private Integer status;
}
