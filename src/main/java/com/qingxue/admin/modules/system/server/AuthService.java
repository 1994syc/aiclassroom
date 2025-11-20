package com.qingxue.admin.modules.system.server;

import com.qingxue.admin.common.Constant;
import com.qingxue.admin.common.entity.SysUser;
import com.qingxue.admin.common.utils.SecurityUtils;
import com.qingxue.admin.modules.system.mapper.CheckcodeMapper;
import com.qingxue.admin.modules.system.mapper.SysUserMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {
    @Autowired
    private SysUserMapper sysUserMapper;
    @Autowired
    private BCryptPasswordEncoder passwordEncoder;
    @Autowired
    private CheckcodeMapper checkcodeMapper;
    @Autowired
    private SecurityUtils securityUtils;

    public SysUser authenticate(String username, String rawPassword) {
        SysUser u = sysUserMapper.selectByUsername(username);
        if (u == null) throw new RuntimeException("用户不存在");
        if (!securityUtils.matches(rawPassword, u.getPassword())) throw new RuntimeException("用户名或密码错误");
        return u;
    }

    public String getRoleKey(Long userId) {
        return sysUserMapper.selectRoleKeyByUserId(userId);
    }

    @Transactional
    public void changePassword(String username, String oldPassword, String newPassword, Integer type) {
        // 获取用户信息
        SysUser user = sysUserMapper.selectByUsername(username);
        if (user == null) {
            throw new RuntimeException("用户不存在");
        }

        if (type == 1) { //更新密码
            // 验证旧密码
            if (!securityUtils.matches(oldPassword, user.getPassword())) {
                throw new RuntimeException("旧密码错误");
            }

            // 验证新密码与旧密码不相同
            if (securityUtils.matches(newPassword, user.getPassword())) {
                throw new RuntimeException("新密码不能与旧密码相同");
            }
        } else { //重置密码
            newPassword = username.length() >= 6 ?
                    username.substring(username.length() - 6) :
                    Constant.DEFAULT_PASSWORD;
        }
        updatePasswordWithValidation(user.getUserId(), newPassword);
    }

    @Transactional
    public void forgotPassword(String phone, String smsCode, String newPassword) {
        // 1. 验证验证码
        if (checkcodeMapper.verifyCheckCode(phone, smsCode) <= 0) {
            throw new RuntimeException("验证码错误或已过期");
        }

        SysUser user = sysUserMapper.selectByUsername(phone);
        if (user == null) {
            throw new RuntimeException("该手机号未注册");
        }

        updatePasswordWithValidation(user.getUserId(), newPassword);

    }

    /**
     * 更新密码的公共方法，包含密码强度验证
     *
     * @param userId      用户ID
     * @param newPassword 新密码
     */
    private void updatePasswordWithValidation(Long userId, String newPassword) {
        // 验证新密码强度
        if (newPassword == null || newPassword.length() < 6) {
            throw new RuntimeException("密码长度不能少于6位");
        }

        // 可以添加更多密码强度验证规则
        // 例如：必须包含数字、字母、特殊字符等
        // if (!securityUtils.matches("^(?=.*[A-Za-z])(?=.*\\d)[A-Za-z\\d@$!%*#?&]{6,}$")) {
        //     throw new RuntimeException("密码必须包含字母和数字");
        // }

        // 更新密码
        String encodedPassword = passwordEncoder.encode(newPassword);
        int result = sysUserMapper.updatePassword(userId, encodedPassword);

        if (result <= 0) {
            throw new RuntimeException("密码更新失败");
        }
    }

    public void deleteUser(String username) {
        // 检查用户是否存在
        SysUser user = sysUserMapper.selectByUsername(username);
        if (user == null) {
            throw new RuntimeException("用户不存在");
        }

        // 检查是否是管理员用户
        String roleKey = sysUserMapper.selectRoleKeyByUserId(user.getUserId());
        if (Constant.ROLE_ADMIN.equals(roleKey)) {
            throw new RuntimeException("不能删除管理员用户");
        }

        // 执行删除操作（逻辑删除，将status设置为2）
        sysUserMapper.deleteUser(username);
    }

}
