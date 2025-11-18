package com.qingxue.admin.modules.agent.domain;
import lombok.Data;
@Data
public class Agent {
    private Long agentId;
    private String agentName;
    private String provinceCode;
    private String cityCode;
    private String districtCode;
}
