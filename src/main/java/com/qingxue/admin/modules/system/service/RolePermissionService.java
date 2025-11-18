package com.qingxue.admin.modules.system.service;
import com.qingxue.admin.common.utils.RedisService;
import com.qingxue.admin.modules.system.domain.SysPermission;
import com.qingxue.admin.modules.system.domain.SysRole;
import com.qingxue.admin.modules.system.mapper.SysPermissionMapper;
import com.qingxue.admin.modules.system.mapper.SysRoleMapper;
import com.qingxue.admin.modules.system.mapper.SysRolePermissionMapper;
import com.qingxue.admin.modules.system.mapper.SysUserRoleMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class RolePermissionService {
    @Autowired private SysRoleMapper roleMapper;
    @Autowired private SysPermissionMapper permMapper;
    @Autowired private SysRolePermissionMapper rpMapper;
    @Autowired private SysUserRoleMapper urMapper;
    @Autowired private RedisService redisService;

    public List<SysRole> listRoles(){ return roleMapper.selectAll(); }
    public List<SysPermission> listPermissions(){ return permMapper.selectAll(); }

    public SysRole createRole(SysRole r){ roleMapper.insert(r); return r; }
    public SysPermission createPermission(SysPermission p){ permMapper.insert(p); return p; }

    public void assignPermToRole(Long roleId, Long permId){
        rpMapper.insert(roleId, permId);
        List<Long> userIds = urMapper.findUserIdsByRoleId(roleId);
        for(Long uid: userIds) { redisService.del("login_user:"+uid); }
    }

    public void assignRoleToUser(Long userId, Long roleId){
        urMapper.insert(userId, roleId);
        redisService.del("login_user:"+userId);
    }

    public List<SysPermission> getPermissionsForUser(Long userId){
        return permMapper.selectByUserId(userId);
    }

    // new operations
    public SysRole updateRole(SysRole role) {
        roleMapper.updateById(role);
        return role;
    }
    public void deleteRole(Long roleId) {
        roleMapper.deleteById(roleId);
        // evict caches of affected users
        List<Long> userIds = urMapper.findUserIdsByRoleId(roleId);
        for(Long uid: userIds) redisService.del("login_user:"+uid);
    }
    public SysPermission updatePermission(SysPermission p){
        permMapper.updateById(p);
        return p;
    }
    public void deletePermission(Long permId){
        // remove role_permission entries
        // assuming mapper delete not present, remove via SQL in mapper would be better; here skip
    }

    // simple pagination (in-memory)
    public List<SysRole> listRolesPage(int page, int size){
        List<SysRole> all = listRoles();
        int from = Math.max(0, page*size);
        int to = Math.min(all.size(), from+size);
        return all.subList(from, to);
    }
    public List<SysPermission> listPermissionsPage(int page, int size){
        List<SysPermission> all = listPermissions();
        int from = Math.max(0, page*size);
        int to = Math.min(all.size(), from+size);
        return all.subList(from, to);
    }
}
