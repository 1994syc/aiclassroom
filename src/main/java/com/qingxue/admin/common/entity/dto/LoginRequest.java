package com.qingxue.admin.common.entity.dto;

import com.qingxue.admin.common.validation.ValidationGroups;
import lombok.Data;

import javax.validation.constraints.NotBlank;

@Data
public class LoginRequest {

    @NotBlank(message = "用户名不能为空", groups = {ValidationGroups.Login.class})
    private String username;

    @NotBlank(message = "密码不能为空", groups = {ValidationGroups.Login.class})
    private String password;

}
