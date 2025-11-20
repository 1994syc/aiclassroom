package com.qingxue.admin.common.entity.dto;

import lombok.Data;

@Data
public class AgentCreateDTO {
    private String agentName;
    private String managerName;
    private String account; // phone
    private Integer level;
    private String provinceCode;
    private String cityCode;
    private String districtCode;
    private String createBy;
    private String email;
    private String regionName;
}
