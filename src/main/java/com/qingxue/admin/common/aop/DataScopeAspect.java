package com.qingxue.admin.common.aop;

import com.qingxue.admin.common.Constant;
import com.qingxue.admin.common.annotation.DataScope;
import com.qingxue.admin.framework.security.LoginUser;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

/**
 * Aspect sets a ThreadLocal context with region filters for MyBatis interceptor to consume.
 * Supports t_store and t_agent targets.
 */
@Aspect
@Component
public class DataScopeAspect {
    private static final ThreadLocal<String> dataScopeSql = new ThreadLocal<>();

    public static String getDataScopeSql() {
        return dataScopeSql.get();
    }

    public static void clear() {
        dataScopeSql.remove();
    }

    @Around("@annotation(dataScope)")
    public Object around(ProceedingJoinPoint pjp, DataScope dataScope) throws Throwable {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        try {
            if (auth != null && auth.getPrincipal() instanceof LoginUser) {
                LoginUser user = (LoginUser) auth.getPrincipal();
                String role = user.getRoleKey();
                String condition = null;
                String deptAlias = dataScope.deptAlias();

                String s = deptAlias.isEmpty() ? "" : deptAlias + ".";
                if (role != null && role.contains(Constant.ROLE_AGENT_PROVINCE)) {
                    condition = " AND " + s + "province_code = '" + (user.getProvinceCode() == null ? "" : user.getProvinceCode()) + "' ";
                } else if (role != null && role.contains(Constant.ROLE_AGENT_CITY)) {
                    condition = " AND " + s + "city_code = '" + (user.getCityCode() == null ? "" : user.getCityCode()) + "' ";
                } else if (role != null && role.contains(Constant.ROLE_AGENT_DISTRICT)) {
                    condition = " AND " + s + "district_code = '" + (user.getDistrictCode() == null ? "" : user.getDistrictCode()) + "' ";
                } else if (role != null && role.contains(Constant.ROLE_STORE_MANAGER)) {
                    // 门店管理员只能查看自己的门店数据
                    // 通过deptId关联storeId
                    if (user.getDeptId() != null) {
                        condition = " AND " + s + "store_id = " + user.getDeptId();
                    } else {
                        // 如果没有分配门店，则无法查看任何数据
                        condition = " AND 1 = 2 ";
                    }
                }
                dataScopeSql.set(condition);
            }
            return pjp.proceed();
        } finally {
            clear();
        }
    }
}
