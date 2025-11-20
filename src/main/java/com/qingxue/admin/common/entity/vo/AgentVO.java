package com.qingxue.admin.common.entity.vo;

import com.qingxue.admin.common.entity.Agent;
import lombok.Data;

/**
 * 代码描述:
 * Company: 北京执象科技有限公司
 *
 * @author ShiYongChuang
 * @since 2025/11/17 18:11
 */

@Data
public class AgentVO extends Agent {
    /**
     * 父级代理商信息
     */
    private Agent parentAgent;
    /**
     * 门店数量
     */
    private Integer storeCount;

    private String email;
}
