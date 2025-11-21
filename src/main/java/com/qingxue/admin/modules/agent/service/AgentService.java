package com.qingxue.admin.modules.agent.service;

import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.qingxue.admin.common.Constant;
import com.qingxue.admin.common.entity.Agent;
import com.qingxue.admin.common.entity.PageResult;
import com.qingxue.admin.common.entity.SysUser;
import com.qingxue.admin.common.entity.dto.AgentCreateDTO;
import com.qingxue.admin.common.entity.dto.AgentUpdateDTO;
import com.qingxue.admin.common.entity.vo.AgentVO;
import com.qingxue.admin.common.utils.SecurityUtils;
import com.qingxue.admin.modules.agent.mapper.AgentMapper;
import com.qingxue.admin.modules.system.mapper.SysUserMapper;

@Service
public class AgentService {

    @Autowired
    private AgentMapper agentMapper;
    @Autowired
    private SysUserMapper sysUserMapper;

    @Transactional(rollbackFor = Exception.class)
    public Agent createAgent(AgentCreateDTO dto) {

        // 新增之前，先判断是否有重复的代理商
        Agent existingAgent =
            agentMapper.selectExistingAgent(dto.getLevel(), dto.getProvinceCode(), dto.getCityCode(), dto.getDistrictCode());
        if (existingAgent != null) {
            throw new RuntimeException("已存在相同级别的代理商");
        }

        // 1. create user in sys_user
        SysUser user = new SysUser();
        String username = dto.getAccount();
        user.setUsername(username);
        user.setPassword(SecurityUtils.getEncodedDefaultPassword(username));
        user.setNickName(dto.getManagerName());
        user.setDeptType(1); // agent
        user.setIsPrimary(0);
        user.setCreateBy(dto.getCreateBy());
        sysUserMapper.insertUser(user);
        // 2. create agent record with userId
        Agent agent = new Agent();
        agent.setAgentName(dto.getAgentName());
        agent.setManagerName(dto.getManagerName());
        agent.setUserId(user.getUserId());
        agent.setAccount(dto.getAccount());
        agent.setStatus(0);
        agent.setLevel(dto.getLevel());
        agent.setProvinceCode(dto.getProvinceCode());
        agent.setCityCode(dto.getCityCode());
        agent.setDistrictCode(dto.getDistrictCode());
        agent.setRegionName(dto.getRegionName());

        // 查询是否有 上级代理商
        Long parentId = 0L;
        Agent parentAgent = agentMapper.selectByAreaCode(agent, agent.getLevel() - 1);
        if (parentAgent == null) {
            parentAgent = agentMapper.selectByAreaCode(agent, agent.getLevel() - 2);
        }
        if (parentAgent != null) {
            parentId = parentAgent.getAgentId();
        }

        agent.setParentId(parentId);
        agentMapper.insertAgent(agent);

        // 查询下级代理商信息
        if (agent.getLevel() < 3) {
            Agent subAgent = agentMapper.selectByAreaCode(agent, agent.getLevel() + 1);
            if (subAgent == null) {
                subAgent = agentMapper.selectByAreaCode(agent, agent.getLevel() + 2);
            }
            if (subAgent != null) {
                // 更新子级代理商 的父级id
                subAgent.setParentId(agent.getAgentId());
                agentMapper.updateAgent(subAgent);
            }
        }

        // 3. update user dept_id to agent id
        sysUserMapper.updateUserDept(user.getUserId(), agent.getAgentId(), 1);
        // 4. insert user role depending on level
        Long roleId = Constant.ROLE_AGENT_DISTRICT_ID;
        if (agent.getLevel() != null) {
            if (agent.getLevel() == 1)
                roleId = Constant.ROLE_AGENT_PROVINCE_ID;
            else if (agent.getLevel() == 2)
                roleId = Constant.ROLE_AGENT_CITY_ID;
            else
                roleId = Constant.ROLE_AGENT_DISTRICT_ID;
        }
        sysUserMapper.insertUserRole(user.getUserId(), roleId);
        return agent;
    }

    @Transactional(rollbackFor = Exception.class)
    public Agent updateAgent(AgentUpdateDTO dto) {
        Agent a = agentMapper.selectById(dto.getAgentId());
        if (a == null)
            throw new RuntimeException("代理商不存在");
        a.setAgentName(dto.getAgentName());
        a.setManagerName(dto.getManagerName());
        a.setStatus(dto.getStatus());

        agentMapper.updateAgent(a);
        if (dto.getEmail() != null && dto.getAccount() != null) {
            SysUser sysUser = new SysUser();
            sysUser.setUsername(dto.getAccount());
            sysUser.setEmail(dto.getEmail());
            sysUserMapper.updateUserInfo(sysUser);
        }
        return a;
    }

    @Transactional(rollbackFor = Exception.class)
    public void deleteAgent(Long agentId) {
        Agent a = agentMapper.selectById(agentId);
        if (a == null)
            throw new RuntimeException("代理商不存在");
        agentMapper.deleteAgent(agentId);
        // 删除用户
        sysUserMapper.deleteUser(a.getAccount());
        // 删除用户角色
        sysUserMapper.deleteUserRole(a.getUserId());
    }

    public Agent getById(Long agentId) {
        return agentMapper.selectById(agentId);
    }

    public List<Agent> list(Map<String, Object> params) {
        return agentMapper.selectAgentList(params);
    }

    public PageResult<AgentVO> listPageWithParent(Integer page, Integer pageSize, Map<String, Object> params) {
        PageHelper.startPage(page, pageSize);
        List<AgentVO> list = agentMapper.selectAgentListWithParent(params);
        PageInfo<AgentVO> pageInfo = new PageInfo<>(list);
        return PageResult.of(pageInfo);
    }

}
