package com.cloudpos.merchant.dto;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import lombok.Data;

@Data
public class MemberSaveRequest {

    @NotBlank(message = "memberName cannot be blank")
    private String memberName;

    @NotBlank(message = "phone cannot be blank")
    private String phone;

    private Long levelId;

    @NotNull(message = "status cannot be null")
    private Integer status;
}
