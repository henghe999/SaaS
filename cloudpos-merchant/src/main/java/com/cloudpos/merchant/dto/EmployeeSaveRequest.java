package com.cloudpos.merchant.dto;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import lombok.Data;

@Data
public class EmployeeSaveRequest {

    @NotBlank(message = "username cannot be blank")
    private String username;

    @NotBlank(message = "nickname cannot be blank")
    private String nickname;

    @NotBlank(message = "phone cannot be blank")
    private String phone;

    private String password;

    @NotNull(message = "status cannot be null")
    private Integer status;
}
