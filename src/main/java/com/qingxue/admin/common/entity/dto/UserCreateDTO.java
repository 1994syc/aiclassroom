package com.qingxue.admin.common.entity.dto;

import java.io.Serializable;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

import lombok.Data;

@Data
public class UserCreateDTO implements Serializable {

    @NotBlank(message = "用户名不能为空")
    private String username;

    @NotBlank(message = "昵称不能为空")
    private String nickName;

    @NotNull(message = "deptId不能为空")
    private Integer deptId;

    @NotNull(message = "deptType不能为空")
    private Integer deptType;

    private String email;

    private String remark;

    private Integer level; // 1省 2市 3区

}
