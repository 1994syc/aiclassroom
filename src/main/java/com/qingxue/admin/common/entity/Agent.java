package com.qingxue.admin.common.entity;

import java.io.Serializable;
import java.util.Date;

import lombok.Data;

@Data
public class Agent implements Serializable {
    private Long agentId;
    private String agentName;
    private String managerName;
    private Long userId;
    private String account;
    private Integer status;
    private Integer level;
    private String provinceCode;
    private String cityCode;
    private String districtCode;
    private String regionName;
    private Long parentId;
    private Date createTime;
    private Date updateTime;
}
