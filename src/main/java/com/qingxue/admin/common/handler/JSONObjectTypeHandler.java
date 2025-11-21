package com.qingxue.admin.common.handler;

import java.sql.CallableStatement;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import org.apache.ibatis.type.BaseTypeHandler;
import org.apache.ibatis.type.JdbcType;
import org.apache.ibatis.type.MappedJdbcTypes;
import org.apache.ibatis.type.MappedTypes;

import com.alibaba.fastjson2.JSONObject;

@MappedTypes(JSONObject.class)
@MappedJdbcTypes(JdbcType.VARCHAR)
public class JSONObjectTypeHandler extends BaseTypeHandler<JSONObject> {

    @Override
    public void setNonNullParameter(PreparedStatement ps, int i, JSONObject parameter, JdbcType jdbcType)
        throws SQLException {
        ps.setString(i, parameter.toJSONString());
    }

    @Override
    public JSONObject getNullableResult(ResultSet rs, String columnName) throws SQLException {
        String json = rs.getString(columnName);
        if (json != null && !json.isEmpty()) {
            try {
                return JSONObject.parseObject(json);
            } catch (Exception e) {
                // 解析失败时返回空JSONObject
                return new JSONObject();
            }
        }
        return new JSONObject();
    }

    @Override
    public JSONObject getNullableResult(ResultSet rs, int columnIndex) throws SQLException {
        String json = rs.getString(columnIndex);
        if (json != null && !json.isEmpty()) {
            try {
                return JSONObject.parseObject(json);
            } catch (Exception e) {
                // 解析失败时返回空JSONObject
                return new JSONObject();
            }
        }
        return new JSONObject();
    }

    @Override
    public JSONObject getNullableResult(CallableStatement cs, int columnIndex) throws SQLException {
        String json = cs.getString(columnIndex);
        if (json != null && !json.isEmpty()) {
            try {
                return JSONObject.parseObject(json);
            } catch (Exception e) {
                // 解析失败时返回空JSONObject
                return new JSONObject();
            }
        }
        return new JSONObject();
    }
}
