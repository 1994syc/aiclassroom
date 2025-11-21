package com.qingxue.admin.common.entity;

import java.io.Serializable;
import java.util.Date;

import com.fasterxml.jackson.annotation.JsonInclude;

import lombok.Data;

@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
public class SysUser implements Serializable {
    private Long userId;
    private String username;
    private String password;
    private String nickName;
    private Integer status;
    private Long deptId;
    private Integer deptType;
    private Integer isPrimary;
    private String email;

    private String createBy;
    private Date createTime;
    private Date updateTime;
    private String remark;

    // 非数据库
    private String provinceCode;
    private String cityCode;
    private String districtCode;
    private String agentName;
    private String storeName;
    private Integer agentId;

}
