package com.qingxue.admin.modules.system.mapper;

import com.qingxue.admin.common.entity.RequestLog;
import org.apache.ibatis.annotations.Mapper;

/**
 * 代码描述:
 * Company: 北京执象科技有限公司
 *
 * @author ShiYongChuang
 * @since 2025/11/14 13:48
 */

@Mapper
public interface RequestLogMapper {
    /**
     * 插入请求日志
     *
     * @param requestLog 请求日志实体
     * @return 影响行数
     */
    int insertRequestLog(RequestLog requestLog);
}