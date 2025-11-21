package com.qingxue.admin.modules.store.controller;

import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import com.qingxue.admin.common.Constant;
import com.qingxue.admin.common.annotation.DataScope;
import com.qingxue.admin.common.entity.ApiResponse;
import com.qingxue.admin.common.entity.PageResult;
import com.qingxue.admin.common.entity.Store;
import com.qingxue.admin.common.utils.SecurityUtils;
import com.qingxue.admin.framework.security.LoginUser;
import com.qingxue.admin.modules.store.service.StoreService;

@RestController
@RequestMapping("/api/stores")
public class StoreController {
    @Autowired
    private StoreService storeService;

    @GetMapping("/list")
    @DataScope(deptAlias = "")
    public ApiResponse<List<Store>> list(@RequestParam Map<String, Object> params) {
        return ApiResponse.success(storeService.list(params));
    }

    @DataScope(deptAlias = "")
    @GetMapping("/list/page")
    public ApiResponse<PageResult<Store>> listPage(@RequestParam Map<String, Object> params,
        @RequestParam(defaultValue = "1") Integer pageNum, @RequestParam(defaultValue = "10") Integer pageSize) {
        PageResult<Store> result = storeService.listPage(pageNum, pageSize, params);
        return ApiResponse.success(result);
    }

    // 新增
    @PostMapping
    @PreAuthorize("hasRole('" + Constant.ROLE_ADMIN + "') or hasRole('" + Constant.ROLE_AGENT_PROVINCE + "') "
        + "or hasRole('" + Constant.ROLE_AGENT_CITY + "') or hasRole('" + Constant.ROLE_AGENT_DISTRICT + "')")
    public ApiResponse<Boolean> create(@RequestBody Store store) {
        LoginUser user = SecurityUtils.getCurrentUser();
        boolean success = storeService.create(store, user.getUsername());
        if (success) {
            return ApiResponse.success();
        } else {
            return ApiResponse.customError("门店管理员账号已存在");
        }
    }

    // 修改
    @PutMapping
    public ApiResponse<Boolean> update(@RequestBody Store store) {
        try {
            boolean success = storeService.update(store);
            if (success) {
                return ApiResponse.success();
            } else {
                return ApiResponse.customError("门店修改失败");
            }
        } catch (Exception e) {
            throw new RuntimeException("门店修改失败");
        }
    }

    @GetMapping("/{id}")
    public ApiResponse<Store> get(@PathVariable("id") Long id) {
        return ApiResponse.success(storeService.getById(id));
    }

}
