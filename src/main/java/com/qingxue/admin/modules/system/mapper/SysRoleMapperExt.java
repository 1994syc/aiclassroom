package com.qingxue.admin.modules.system.mapper;
import com.qingxue.admin.modules.system.domain.SysRole;
import org.apache.ibatis.annotations.Select;
import java.util.List;
public interface SysRoleMapperExt {
    @Select("SELECT * FROM sys_role ORDER BY role_id DESC") List<SysRole> selectAll();
}
