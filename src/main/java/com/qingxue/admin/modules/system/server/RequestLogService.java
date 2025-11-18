package com.qingxue.admin.modules.system.server;

/**
 * 代码描述:
 * Company: 北京执象科技有限公司
 *
 * @author ShiYongChuang
 * @since 2025/11/14 13:47
 */

import com.qingxue.admin.common.entity.RequestLog;
import com.qingxue.admin.modules.system.mapper.RequestLogMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

@Service
public class RequestLogService {

    @Autowired
    private RequestLogMapper requestLogMapper;

    @Async("logTaskExecutor")
    public void saveRequestLogAsync(RequestLog requestLog) {
        requestLogMapper.insertRequestLog(requestLog);
    }
}
