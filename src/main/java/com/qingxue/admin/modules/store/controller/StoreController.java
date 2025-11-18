package com.qingxue.admin.modules.store.controller;

import com.qingxue.admin.common.Constant;
import com.qingxue.admin.common.annotation.DataScope;
import com.qingxue.admin.common.entity.ApiResponse;
import com.qingxue.admin.common.entity.PageResult;
import com.qingxue.admin.common.entity.Store;
import com.qingxue.admin.common.utils.SecurityUtil;
import com.qingxue.admin.framework.security.LoginUser;
import com.qingxue.admin.modules.store.service.StoreService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/stores")
public class StoreController {
    @Autowired
    private StoreService storeService;
    @Autowired
    private SecurityUtil securityUtil;

    @GetMapping("/list")
    @DataScope(deptAlias = "")
    public ApiResponse<List<Store>> list(@RequestParam Map<String, Object> params) {
        return ApiResponse.success(storeService.list(params));
    }

    @DataScope(deptAlias = "")
    @GetMapping("/list/page")
    @PreAuthorize("hasRole('" + Constant.ROLE_ADMIN + "') or hasRole('" + Constant.ROLE_AGENT_PROVINCE + "') " +
            "or hasRole('" + Constant.ROLE_AGENT_CITY + "') or hasRole('" + Constant.ROLE_AGENT_DISTRICT + "')")
    public ApiResponse<PageResult<Store>> listPage(@RequestParam Map<String, Object> params,
                                                   @RequestParam(defaultValue = "1") Integer page,
                                                   @RequestParam(defaultValue = "10") Integer pageSize) {
        PageResult<Store> result = storeService.listPage(page, pageSize, params);
        return ApiResponse.success(result);
    }

    //新增
    @PostMapping
    @PreAuthorize("hasRole('" + Constant.ROLE_ADMIN + "') or hasRole('" + Constant.ROLE_AGENT_PROVINCE + "') " +
            "or hasRole('" + Constant.ROLE_AGENT_CITY + "') or hasRole('" + Constant.ROLE_AGENT_DISTRICT + "')")
    public ApiResponse<Boolean> save(@RequestBody Store store) {
        LoginUser user = SecurityUtil.getCurrentUser();
        boolean success = storeService.save(store, user.getUsername());
        if (success) {
            return ApiResponse.success(true);
        } else {
            return ApiResponse.error("门店管理员账号已存在");
        }
    }


    //修改
    @PutMapping
    @PreAuthorize("hasRole('" + Constant.ROLE_ADMIN + "') or hasRole('" + Constant.ROLE_AGENT_PROVINCE + "') " +
            "or hasRole('" + Constant.ROLE_AGENT_CITY + "') or hasRole('" + Constant.ROLE_AGENT_DISTRICT + "')")
    public ApiResponse<Boolean> update(@RequestBody Store store) {
        try {
            boolean success = storeService.update(store);
            if (success) {
                return ApiResponse.success(true);
            } else {
                return ApiResponse.error("门店不存在或修改失败");
            }
        } catch (Exception e) {
            return ApiResponse.error(e.getMessage());
        }
    }

}
