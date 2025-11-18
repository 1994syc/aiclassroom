package com.qingxue.admin.modules.system.domain;
import lombok.Data;
@Data
public class SysPermission {
    private Long permissionId;
    private String permissionName;
    private String permissionKey;
    private String description;
}
