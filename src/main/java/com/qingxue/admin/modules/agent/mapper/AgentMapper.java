package com.qingxue.admin.modules.agent.mapper;

import java.util.List;
import java.util.Map;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import com.qingxue.admin.common.entity.Agent;
import com.qingxue.admin.common.entity.vo.AgentVO;

@Mapper
public interface AgentMapper {
    int insertAgent(Agent agent);

    int updateAgent(Agent agent);

    int deleteAgent(@Param("agentId") Long agentId);

    Agent selectById(@Param("agentId") Long agentId);

    List<Agent> selectAgentList(Map<String, Object> params);

    List<Agent> selectByParentId(@Param("parentId") Long parentId);

    List<AgentVO> selectAgentListWithParent(Map<String, Object> params);

    Agent selectByAreaCode(@Param("agent") Agent agent, @Param("level") Integer level);

    Agent selectExistingAgent(@Param("level") Integer level, @Param("provinceCode") String provinceCode,
        @Param("cityCode") String cityCode, @Param("districtCode") String districtCode);

}
