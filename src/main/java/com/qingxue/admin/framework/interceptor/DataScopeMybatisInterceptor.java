package com.qingxue.admin.framework.interceptor;

import com.qingxue.admin.common.DataScopeContext;
import org.apache.commons.lang3.StringUtils;
import org.apache.ibatis.executor.statement.StatementHandler;
import org.apache.ibatis.mapping.BoundSql;
import org.apache.ibatis.plugin.*;
import org.apache.ibatis.reflection.MetaObject;
import org.apache.ibatis.reflection.SystemMetaObject;

import java.sql.Connection;
import java.util.Properties;


@Intercepts({@Signature(type = StatementHandler.class, method = "prepare", args = {Connection.class, Integer.class})})
public class DataScopeMybatisInterceptor implements Interceptor {
    @Override
    public Object intercept(Invocation invocation) throws Throwable {
        StatementHandler statementHandler = (StatementHandler) invocation.getTarget();

        // 兼容 RoutingStatementHandler 的多层代理
        MetaObject metaStatementHandler = SystemMetaObject.forObject(statementHandler);
        while (metaStatementHandler.hasGetter("h")) {
            Object h = metaStatementHandler.getValue("h");
            metaStatementHandler = SystemMetaObject.forObject(h);
        }
        while (metaStatementHandler.hasGetter("target")) {
            Object target = metaStatementHandler.getValue("target");
            metaStatementHandler = SystemMetaObject.forObject(target);
        }

        BoundSql boundSql = (BoundSql) metaStatementHandler.getValue("delegate.boundSql");
        String originalSql = boundSql.getSql();
        if (StringUtils.isBlank(originalSql)) {
            return invocation.proceed();
        }

        String lowerSql = originalSql.toLowerCase();
        // 只对需要数据权限的表生效（可自行扩展）
        boolean needScope = lowerSql.contains("t_agent")
                || lowerSql.contains("t_store")
                || lowerSql.contains("sys_user");
        if (!needScope) {
            return invocation.proceed();
        }

        DataScopeContext.DataScopeHolder holder = DataScopeContext.get();
        if (holder == null) {
            return invocation.proceed();
        }

        String aliasPrefix = holder.getTableAlias(); // 如 "a." 或 ""

        StringBuilder whereCondition = new StringBuilder();

        // 门店管理员：只能看自己门店
        if (holder.getStoreId() != null) {
            whereCondition.append(" AND ").append(aliasPrefix).append("store_id = " + holder.getStoreId());
            metaStatementHandler.setValue("delegate.boundSql.additionalParameters.dataScope_storeId", holder.getStoreId());
        } else {
            // 代理商权限
            if (StringUtils.isNotBlank(holder.getProvinceCode())) {
                whereCondition.append(" AND ").append(aliasPrefix).append("province_code = " + holder.getProvinceCode());
                metaStatementHandler.setValue("delegate.boundSql.additionalParameters.dataScope_provinceCode", holder.getProvinceCode());
            }
            if (StringUtils.isNotBlank(holder.getCityCode())) {
                whereCondition.append(" AND ").append(aliasPrefix).append("city_code = " + holder.getCityCode());
                metaStatementHandler.setValue("delegate.boundSql.additionalParameters.dataScope_cityCode", holder.getCityCode());
            }
            if (StringUtils.isNotBlank(holder.getDistrictCode())) {
                whereCondition.append(" AND ").append(aliasPrefix).append("district_code = " + holder.getDistrictCode());
                metaStatementHandler.setValue("delegate.boundSql.additionalParameters.dataScope_districtCode", holder.getDistrictCode());
            }
        }

        if (whereCondition.length() == 0) {
            return invocation.proceed();
        }

        // 智能追加 WHERE 条件
        String newSql = appendWhereClause(originalSql, whereCondition.toString());

        // 替换 SQL
        metaStatementHandler.setValue("delegate.boundSql.sql", newSql);
        System.out.println("Final SQL: " + newSql);
        return invocation.proceed();
    }

    /**
     * 智能追加 WHERE 条件（处理已有 WHERE 和 ORDER BY）
     */
    private String appendWhereClause(String sql, String condition) {
        String lowerSql = sql.toLowerCase();

        int orderByIndex = lowerSql.lastIndexOf("order by");
        String sqlBeforeOrderBy = orderByIndex != -1 ? sql.substring(0, orderByIndex) : sql;
        String orderByPart = orderByIndex != -1 ? sql.substring(orderByIndex) : "";

        int whereIndex = sqlBeforeOrderBy.toLowerCase().lastIndexOf("where");
        if (whereIndex != -1) {
            return sqlBeforeOrderBy + condition + " " + orderByPart;
            // 已有 WHERE，追加 AND
//            int insertPos = sqlBeforeOrderBy.length();
//            while (insertPos > whereIndex && Character.isWhitespace(sqlBeforeOrderBy.charAt(insertPos - 1))) {
//                insertPos--;
//            }
//            // 把开头的 " AND" 改成 "AND" 去掉空格问题
//            return sqlBeforeOrderBy.substring(0, insertPos)
//                    + " " + condition.substring(5)  // 去掉 " AND"
//                    + sqlBeforeOrderBy.substring(insertPos)
//                    + orderByPart;
        } else {
            // 没有 WHERE，直接追加
            return sqlBeforeOrderBy + " WHERE 1=1" + condition + " " + orderByPart;
        }
    }

    @Override
    public Object plugin(Object target) {
        if (target instanceof StatementHandler) {
            return Plugin.wrap(target, this);
        }
        return target;
    }

    @Override
    public void setProperties(Properties properties) {
    }
}