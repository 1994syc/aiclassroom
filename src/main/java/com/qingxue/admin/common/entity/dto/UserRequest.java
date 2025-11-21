package com.qingxue.admin.common.entity.dto;

import javax.validation.constraints.NotBlank;

import com.qingxue.admin.common.validation.ValidationGroups;

import lombok.Data;

@Data
public class UserRequest {

    @NotBlank(message = "用户名不能为空", groups = {ValidationGroups.ChangePassword.class, ValidationGroups.ForgotPassword.class,
        ValidationGroups.ResetPassword.class})
    private String username;

    @NotBlank(message = "密码不能为空", groups = {ValidationGroups.ChangePassword.class})
    private String password;

    @NotBlank(message = "新密码不能为空", groups = {ValidationGroups.ChangePassword.class, ValidationGroups.ForgotPassword.class})
    private String newPassword;

    @NotBlank(message = "短信验证码不能为空", groups = ValidationGroups.ForgotPassword.class)
    private String smsCode;

    private Integer status;// 0=正常, 1=停用, 2=删除
    private Long agentId;
    private Long storeId;
    private Integer pageNum = 1;
    private Integer pageSize = 10;

    private String provinceCode;
    private String cityCode;
    private String districtCode;
    private Integer deptType;
    private Long deptId;

}
