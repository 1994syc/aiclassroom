package com.qingxue.admin.modules.system.controller;
import com.qingxue.admin.common.R;
import com.qingxue.admin.modules.system.domain.SysPermission;
import com.qingxue.admin.modules.system.service.RolePermissionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.util.List;
@RestController
@RequestMapping("/system/permissions")
public class PermissionController {
    @Autowired private RolePermissionService rpService;
    @GetMapping("/list") public R<List<SysPermission>> list(){ return R.ok(rpService.listPermissions()); }
    @GetMapping("/page") public R<List<SysPermission>> page(@RequestParam(defaultValue="0") int page, @RequestParam(defaultValue="10") int size){ return R.ok(rpService.listPermissionsPage(page,size)); }
    @PostMapping("/create") public R<SysPermission> create(@RequestBody SysPermission p){ return R.ok(rpService.createPermission(p)); }
    @PostMapping("/update") public R<SysPermission> update(@RequestBody SysPermission p){ return R.ok(rpService.updatePermission(p)); }
    @DeleteMapping("/delete/{permId}") public R<?> delete(@PathVariable Long permId){ rpService.deletePermission(permId); return R.ok(null); }
}
