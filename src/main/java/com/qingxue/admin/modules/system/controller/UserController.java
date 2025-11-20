package com.qingxue.admin.modules.system.controller;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.qingxue.admin.common.Constant;
import com.qingxue.admin.common.entity.ApiResponse;
import com.qingxue.admin.common.entity.PageResult;
import com.qingxue.admin.common.entity.SysUser;
import com.qingxue.admin.common.entity.dto.UserCreateDTO;
import com.qingxue.admin.common.entity.dto.UserRequest;
import com.qingxue.admin.common.utils.SecurityUtils;
import com.qingxue.admin.common.validation.ValidationGroups;
import com.qingxue.admin.framework.security.LoginUser;
import com.qingxue.admin.modules.system.mapper.SysUserMapper;
import com.qingxue.admin.modules.system.server.AuthService;
import com.qingxue.admin.modules.system.server.UserPermissionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 代码描述: 用户管理
 * Company: 北京执象科技有限公司
 *
 * @author ShiYongChuang
 * @since 2025/11/19 09:27
 */

@RestController
@RequestMapping("/api/user")
public class UserController {

    @Autowired
    private AuthService authService;
    @Autowired
    private SecurityUtils securityUtils;
    @Autowired
    private UserPermissionService userPermissionService;
    @Autowired
    private SysUserMapper sysUserMapper;
    @Autowired
    private BCryptPasswordEncoder passwordEncoder;

    @PostMapping("/listPage")
    public ApiResponse<PageResult<SysUser>> getUserPage(@RequestBody UserRequest request) {
        try {
            LoginUser currentUser = SecurityUtils.getCurrentUser();
            if (currentUser == null) {
                return ApiResponse.error(HttpStatus.UNAUTHORIZED.value(), "用户未登录");
            }
            // 设置分页参数
            PageHelper.startPage(request.getPageNum(), request.getPageSize());

            String role = currentUser.getRoleKey();
            boolean isAdmin = role.equals(Constant.ROLE_ADMIN);
            request.setProvinceCode(currentUser.getProvinceCode());
            request.setCityCode(currentUser.getCityCode());
            request.setDistrictCode(currentUser.getDistrictCode());
            request.setDeptId(currentUser.getDeptId());
            request.setDeptType(currentUser.getDeptType());


            PageHelper.startPage(request.getPageNum(), request.getPageSize(), true);
            // 查询用户列表
            List<SysUser> userList = sysUserMapper.selectUserList(request, isAdmin);

            // 封装分页结果
            PageInfo<SysUser> pageInfo = new PageInfo<>(userList);

            return ApiResponse.success(PageResult.of(pageInfo));
        } catch (Exception e) {
            return ApiResponse.error("查询失败：" + e.getMessage());
        }
    }

    @PostMapping("/create")
    @Transactional(rollbackFor = Exception.class)
    public ApiResponse createUser(@Validated @RequestBody UserCreateDTO userCreateDTO) {
        try {
            // 获取当前登录用户
            LoginUser currentUser = SecurityUtils.getCurrentUser();
            if (currentUser == null) {
                return ApiResponse.error(HttpStatus.UNAUTHORIZED.value(), "用户未登录");
            }

            // 检查用户名是否已存在
            SysUser existingUser = sysUserMapper.selectByUsername(userCreateDTO.getUsername());
            if (existingUser != null) {
                return ApiResponse.error("用户名已存在");
            }

            //
            Long.valueOf(userCreateDTO.getDeptId());
            Long roleId = 5L;
            if (userCreateDTO.getDeptType() == 1) {
                //代理商
                if (userCreateDTO.getLevel() != null) {
                    if (userCreateDTO.getLevel() == 1) roleId = Constant.ROLE_AGENT_PROVINCE_ID;
                    else if (userCreateDTO.getLevel() == 2) roleId = Constant.ROLE_AGENT_CITY_ID;
                    else roleId = Constant.ROLE_AGENT_DISTRICT_ID;
                }
            } else {
                //门店
                roleId = Constant.ROLE_STORE_MANAGER_ID;
            }

            // 转换DTO为实体
            SysUser user = new SysUser();
            user.setUsername(userCreateDTO.getUsername());
            user.setNickName(userCreateDTO.getNickName());
            user.setDeptId(Long.valueOf(userCreateDTO.getDeptId()));
            user.setDeptType(userCreateDTO.getDeptType());
            user.setEmail(userCreateDTO.getEmail());
            user.setRemark(userCreateDTO.getRemark());

            // 设置创建者
            user.setCreateBy(currentUser.getUsername());
            user.setIsPrimary(1); //否
            user.setPassword(securityUtils.getDefaultPassword(user.getUsername()));

            // 插入用户
            int result = sysUserMapper.insertUser(user);
            result = sysUserMapper.insertUserRole(user.getUserId(), roleId);
            if (result > 0) {
                return ApiResponse.success("用户创建成功");
            } else {
                throw new RuntimeException("用户创建失败");
            }
        } catch (Exception e) {
            // 重新抛出异常以触发事务回滚
            throw new RuntimeException("创建失败：" + e.getMessage(), e);
        }
    }

    @PostMapping("/changePassword")
    public ApiResponse changePassword(@Validated(ValidationGroups.ChangePassword.class) @RequestBody UserRequest request) {
        try {
            // 获取当前登录用户
            LoginUser currentUser = SecurityUtils.getCurrentUser();
            if (currentUser == null) {
                return ApiResponse.error(HttpStatus.UNAUTHORIZED.value(), "用户未登录");
            }

            // 权限校验 - 检查是否有权限修改目标用户的密码
            if (!userPermissionService.hasPermissionToOperateUser(currentUser, request.getUsername())) {
                return ApiResponse.error(HttpStatus.FORBIDDEN.value(), "没有权限修改该用户的密码");
            }

            // 调用服务修改密码
            authService.changePassword(request.getUsername(), request.getPassword(), request.getNewPassword(), 1);
            return ApiResponse.success("密码修改成功");
        } catch (Exception e) {
            return ApiResponse.error("密码修改失败：" + e.getMessage());
        }
    }

    @PostMapping("/resetPassword")
    public ApiResponse resetPassword(@Validated(ValidationGroups.ResetPassword.class) @RequestBody UserRequest request) {
        try {
            // 获取当前登录用户
            LoginUser currentUser = SecurityUtils.getCurrentUser();
            if (currentUser == null) {
                return ApiResponse.error(HttpStatus.UNAUTHORIZED.value(), "用户未登录");
            }

            // 权限校验 - 检查是否有权限修改目标用户的密码
            if (!userPermissionService.hasPermissionToOperateUser(currentUser, request.getUsername())) {
                return ApiResponse.error(HttpStatus.FORBIDDEN.value(), "没有权限重置该用户的密码");
            }

            // 调用服务修改密码
            authService.changePassword(request.getUsername(), null, null, 2);
            return ApiResponse.success("密码重置成功");
        } catch (Exception e) {
            return ApiResponse.error("密码重置失败：" + e.getMessage());
        }
    }

    @PostMapping("/forgotPassword")
    @Transactional
    public ApiResponse forgotPassword(@Validated(ValidationGroups.ForgotPassword.class) @RequestBody UserRequest request) {
        try {
            authService.forgotPassword(request.getUsername(), request.getSmsCode(), request.getNewPassword());
            return ApiResponse.success("密码重置成功");
        } catch (Exception e) {
            return ApiResponse.error("密码重置失败：" + e.getMessage());
        }
    }

    @DeleteMapping("/{username}")
    @Transactional
    public ApiResponse deleteUser(@PathVariable("username") String username) {
        try {
            // 不能删除自己
            LoginUser currentUser = SecurityUtils.getCurrentUser();
            if (currentUser == null) {
                return ApiResponse.error(HttpStatus.UNAUTHORIZED.value(), "用户未登录");
            }

            if (currentUser.getUsername().equals(username)) {
                return ApiResponse.error("不能删除当前登录用户");
            }

            // 权限校验 - 检查是否有权限删除目标用户
            if (!userPermissionService.hasPermissionToOperateUser(currentUser, username)) {
                return ApiResponse.error(HttpStatus.FORBIDDEN.value(), "没有权限删除该用户");
            }

            authService.deleteUser(username);
            return ApiResponse.success("用户删除成功");
        } catch (Exception e) {
            return ApiResponse.error("删除失败：" + e.getMessage());
        }
    }

    @PostMapping("/update")
    @Transactional
    public ApiResponse updateUser(@Validated @RequestBody UserCreateDTO request) {
        try {
            // 获取当前登录用户
            LoginUser currentUser = SecurityUtils.getCurrentUser();
            if (currentUser == null) {
                return ApiResponse.error(HttpStatus.UNAUTHORIZED.value(), "用户未登录");
            }

            // 检查要修改的用户是否存在
            SysUser existingUser = sysUserMapper.selectByUsername(request.getUsername());
            if (existingUser == null) {
                return ApiResponse.error("用户不存在");
            }

            // 权限校验 - 检查是否有权限修改目标用户
            if (!userPermissionService.hasPermissionToOperateUser(currentUser, request.getUsername())) {
                return ApiResponse.error(HttpStatus.FORBIDDEN.value(), "没有权限修改该用户信息");
            }

            // 转换DTO为实体
            SysUser user = new SysUser();
            user.setUsername(request.getUsername());
            user.setNickName(request.getNickName());
//            user.setDeptId(Long.valueOf(request.getDeptId()));
//            user.setDeptType(request.getDeptType());
            user.setEmail(request.getEmail());
            user.setRemark(request.getRemark());

            // 更新用户信息
            int result = sysUserMapper.updateUserInfo(user);
            if (result > 0) {
                return ApiResponse.success("用户信息更新成功");
            } else {
                return ApiResponse.error("用户信息更新失败");
            }
        } catch (Exception e) {
            return ApiResponse.error("更新失败：" + e.getMessage());
        }
    }

}
