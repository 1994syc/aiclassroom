package com.qingxue.admin.common.entity.dto;

import lombok.Data;

@Data
public class AgentUpdateDTO {
    private Long agentId;
    private String agentName;
    private String account;
    private String managerName;
    private Integer status;
    private String email;
    // private Integer level;
    // private String provinceCode;
    // private String cityCode;
    // private String districtCode;
    // private Long parentId;
}
