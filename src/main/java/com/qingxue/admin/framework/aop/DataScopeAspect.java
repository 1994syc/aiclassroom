package com.qingxue.admin.framework.aop;

import com.qingxue.admin.common.Constant;
import com.qingxue.admin.common.DataScopeContext;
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
    @Around("@annotation(dataScope)")
    public Object around(ProceedingJoinPoint pjp, DataScope dataScope) throws Throwable {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        DataScopeContext.DataScopeHolder holder = new DataScopeContext.DataScopeHolder();

        String alias = dataScope.deptAlias();
        holder.setTableAlias(alias.isEmpty() ? "" : alias + ".");

        try {
            if (auth != null && auth.getPrincipal() instanceof LoginUser) {
                LoginUser loginUser = (LoginUser) auth.getPrincipal();
                String roleKey = loginUser.getRoleKey();

                if (roleKey != null) {
                    if (roleKey.contains(Constant.ROLE_AGENT_PROVINCE)) {
                        holder.setProvinceCode(loginUser.getProvinceCode());
                    } else if (roleKey.contains(Constant.ROLE_AGENT_CITY)) {
                        holder.setProvinceCode(loginUser.getProvinceCode());
                        holder.setCityCode(loginUser.getCityCode());
                    } else if (roleKey.contains(Constant.ROLE_AGENT_DISTRICT)) {
                        holder.setProvinceCode(loginUser.getProvinceCode());
                        holder.setCityCode(loginUser.getCityCode());
                        holder.setDistrictCode(loginUser.getDistrictCode());
                    } else if (roleKey.contains(Constant.ROLE_STORE_MANAGER)) {
                        // 门店管理员只能看自己的门店
                        if (loginUser.getDeptId() != null) {
                            holder.setStoreId(loginUser.getDeptId());
                        } else {
                            holder.setStoreId(-1L); // 不可能存在，让结果为空
                        }
                    }
                }
            }

            DataScopeContext.set(holder);
            return pjp.proceed();
        } finally {
            DataScopeContext.clear();
        }
    }
}
