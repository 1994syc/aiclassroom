package com.qingxue.admin.modules.system.controller;
import com.qingxue.admin.common.R;
import com.qingxue.admin.modules.system.domain.SysRole;
import com.qingxue.admin.modules.system.service.RolePermissionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.util.List;
@RestController
@RequestMapping("/system/roles")
public class RoleController {
    @Autowired private RolePermissionService rpService;

    @GetMapping("/list") public R<List<SysRole>> list(){ return R.ok(rpService.listRoles()); }
    @GetMapping("/page") public R<List<SysRole>> page(@RequestParam(defaultValue="0") int page, @RequestParam(defaultValue="10") int size){ return R.ok(rpService.listRolesPage(page,size)); }
    @PostMapping("/create") public R<SysRole> create(@RequestBody SysRole r){ return R.ok(rpService.createRole(r)); }
    @PostMapping("/update") public R<SysRole> update(@RequestBody SysRole r){ return R.ok(rpService.updateRole(r)); }
    @DeleteMapping("/delete/{roleId}") public R<?> delete(@PathVariable Long roleId){ rpService.deleteRole(roleId); return R.ok(null); }

    @PostMapping("/assignPerm") public R<?> assignPerm(@RequestBody AssignReq req){ rpService.assignPermToRole(req.roleId, req.permId); return R.ok(null); }
    @PostMapping("/assignRoleToUser") public R<?> assignRoleToUser(@RequestBody AssignRoleReq req){ rpService.assignRoleToUser(req.userId, req.roleId); return R.ok(null); }

    public static class AssignReq{ public Long roleId; public Long permId; }
    public static class AssignRoleReq{ public Long userId; public Long roleId; }
}
