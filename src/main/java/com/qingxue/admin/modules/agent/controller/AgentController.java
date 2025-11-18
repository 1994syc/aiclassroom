package com.qingxue.admin.modules.agent.controller;

import com.qingxue.admin.common.Constant;
import com.qingxue.admin.common.annotation.DataScope;
import com.qingxue.admin.common.entity.Agent;
import com.qingxue.admin.common.entity.ApiResponse;
import com.qingxue.admin.common.entity.PageResult;
import com.qingxue.admin.common.entity.dto.AgentCreateDTO;
import com.qingxue.admin.common.entity.dto.AgentUpdateDTO;
import com.qingxue.admin.common.entity.vo.AgentVO;
import com.qingxue.admin.common.utils.SecurityUtil;
import com.qingxue.admin.framework.security.LoginUser;
import com.qingxue.admin.modules.agent.service.AgentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/agent")
public class AgentController {

    @Autowired
    private AgentService agentService;

    @PostMapping
    @PreAuthorize("hasRole('" + Constant.ROLE_ADMIN + "')")
    public ApiResponse<Agent> create(@RequestBody AgentCreateDTO dto) {
        LoginUser user = SecurityUtil.getCurrentUser();
        dto.setCreateBy(user.getUsername());
        return ApiResponse.success(agentService.createAgent(dto));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('" + Constant.ROLE_ADMIN + "') or hasRole('" + Constant.ROLE_AGENT_PROVINCE + "') " +
            "or hasRole('" + Constant.ROLE_AGENT_CITY + "') or hasRole('" + Constant.ROLE_AGENT_DISTRICT + "')")
    public ApiResponse<Agent> update(@PathVariable("id") Long id, @RequestBody AgentUpdateDTO dto) {
        dto.setAgentId(id);
        return ApiResponse.success(agentService.updateAgent(dto));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('" + Constant.ROLE_ADMIN + "')")
    public ApiResponse delete(@PathVariable("id") Long id) {
        agentService.deleteAgent(id);
        return ApiResponse.success();
    }

    @DataScope(deptAlias = "a")
    @GetMapping("/list")
    public ApiResponse<List<Agent>> list(@RequestParam Map<String, Object> params) {
        return ApiResponse.success(agentService.list(params));
    }

    @DataScope(deptAlias = "a")
    @GetMapping("/list/page")
    @PreAuthorize("hasRole('" + Constant.ROLE_ADMIN + "') or hasRole('" + Constant.ROLE_AGENT_PROVINCE + "') " +
            "or hasRole('" + Constant.ROLE_AGENT_CITY + "') or hasRole('" + Constant.ROLE_AGENT_DISTRICT + "')")
    public ApiResponse<PageResult<AgentVO>> listPage(@RequestParam Map<String, Object> params,
                                                     @RequestParam(defaultValue = "1") Integer page,
                                                     @RequestParam(defaultValue = "10") Integer pageSize) {
        PageResult<AgentVO> result = agentService.listPageWithParent(page, pageSize, params);
        return ApiResponse.success(result);
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasRole('" + Constant.ROLE_ADMIN + "') or hasRole('" + Constant.ROLE_AGENT_PROVINCE + "') " +
            "or hasRole('" + Constant.ROLE_AGENT_CITY + "') or hasRole('" + Constant.ROLE_AGENT_DISTRICT + "')")
    public ApiResponse<Agent> get(@PathVariable("id") Long id) {
        return ApiResponse.success(agentService.getById(id));
    }

}
