package com.qingxue.admin.framework.interceptor;

import com.qingxue.admin.common.aop.DataScopeAspect;
import org.apache.ibatis.executor.statement.StatementHandler;
import org.apache.ibatis.plugin.*;
import org.apache.ibatis.reflection.MetaObject;
import org.apache.ibatis.reflection.SystemMetaObject;

import java.sql.Connection;
import java.util.Properties;

@Intercepts({@Signature(type = StatementHandler.class, method = "prepare", args = {Connection.class, Integer.class})})
public class DataScopeMybatisInterceptor implements Interceptor {
    @Override
    public Object intercept(Invocation invocation) throws Throwable {
        StatementHandler handler = (StatementHandler) invocation.getTarget();
        MetaObject metaObject = MetaObject.forObject(handler,
                SystemMetaObject.DEFAULT_OBJECT_FACTORY,
                SystemMetaObject.DEFAULT_OBJECT_WRAPPER_FACTORY,
                new org.apache.ibatis.reflection.DefaultReflectorFactory());

        org.apache.ibatis.mapping.BoundSql boundSql = (org.apache.ibatis.mapping.BoundSql) metaObject.getValue("delegate.boundSql");
        String sql = boundSql.getSql();
        String add = DataScopeAspect.getDataScopeSql();
        if (add != null) {
            String lower = sql.toLowerCase();
            if ((lower.contains("from sys_user") || lower.contains("t_store") || lower.contains("t_agent"))) {
                int orderIdx = lower.lastIndexOf("order by");
                String newSql;
                if (orderIdx > 0) {
                    newSql = sql.substring(0, orderIdx) + add + " " + sql.substring(orderIdx);
                } else {
                    newSql = sql + add;
                }
                metaObject.setValue("delegate.boundSql.sql", newSql);
            }
        }
        return invocation.proceed();
    }

    @Override
    public Object plugin(Object target) {
        return Plugin.wrap(target, this);
    }

    @Override
    public void setProperties(Properties properties) {
    }
}