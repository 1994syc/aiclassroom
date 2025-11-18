package com.qingxue.admin.framework.filter;

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONObject;
import com.qingxue.admin.common.entity.RequestLog;
import com.qingxue.admin.common.utils.SpringContextUtil;
import com.qingxue.admin.framework.security.LoginUser;
import com.qingxue.admin.modules.system.server.RequestLogService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import org.springframework.web.util.ContentCachingRequestWrapper;
import org.springframework.web.util.ContentCachingResponseWrapper;

import javax.servlet.FilterChain;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Enumeration;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@Slf4j
@Component
public class DetailedLoggingFilter extends OncePerRequestFilter {

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {

        // 包装请求和响应以便能够读取其内容
        ContentCachingRequestWrapper requestWrapper = new ContentCachingRequestWrapper(request);
        ContentCachingResponseWrapper responseWrapper = new ContentCachingResponseWrapper(response);

        long startTime = System.currentTimeMillis();

        try {
            // 执行请求
            filterChain.doFilter(requestWrapper, responseWrapper);
        } finally {
            // 计算执行时间
            long duration = System.currentTimeMillis() - startTime;

            // 记录请求和响应信息到数据库
            saveRequestLogToDatabase(requestWrapper, responseWrapper, duration);

            // 重要：将响应内容写回响应对象
            responseWrapper.copyBodyToResponse();
        }
    }

    private void saveRequestLogToDatabase(ContentCachingRequestWrapper request, ContentCachingResponseWrapper response, long duration) {
        try {
            RequestLog requestLog = new RequestLog();
            requestLog.setRequestId(UUID.randomUUID().toString().replace("-", ""));

            // 获取当前用户信息
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            if (authentication != null && authentication.getPrincipal() instanceof LoginUser) {
                LoginUser loginUser = (LoginUser) authentication.getPrincipal();
                requestLog.setUserId(loginUser.getUserId());
                requestLog.setUsername(loginUser.getUsername());
            }

            // 设置请求相关信息
            requestLog.setRequestUri(request.getRequestURI());
            requestLog.setRequestMethod(request.getMethod());
            requestLog.setRequestParams(getParameters(request));
            requestLog.setRequestHeaders(getRequestHeaders(request));
            requestLog.setRequestBody(getRequestBody(request));
            requestLog.setResponseStatus(response.getStatus());
            requestLog.setResponseBody(getResponseBody(response));
            requestLog.setIpAddress(getClientIpAddress(request));
            requestLog.setUserAgent(request.getHeader("User-Agent"));
            requestLog.setExecutionTime(duration);

            // 异步保存到数据库
            saveLogAsync(requestLog);
        } catch (Exception e) {
            log.error("保存请求日志到数据库时出错", e);
        }
    }

    private void saveLogAsync(RequestLog requestLog) {
        log.info("{}", requestLog.toString());
        try {
            // 通过SpringContextUtil获取bean
            RequestLogService asyncRequestLogService = SpringContextUtil.getBean(RequestLogService.class);
            asyncRequestLogService.saveRequestLogAsync(requestLog);
        } catch (Exception e) {
            log.error("提交异步任务时出错", e);
            // 如果异步保存失败，则直接同步保存
            try {
                RequestLogService asyncRequestLogService = SpringContextUtil.getBean(RequestLogService.class);
                // 通过反射调用同步方法
                asyncRequestLogService.getClass().getMethod("saveRequestLogAsync", RequestLog.class)
                        .invoke(asyncRequestLogService, requestLog);
            } catch (Exception ex) {
                log.error("同步保存请求日志时出错", ex);
            }
        }
    }

    private String getRequestHeaders(HttpServletRequest request) {
        Map<String, String> headersMap = new HashMap<>();
        Enumeration<String> headerNames = request.getHeaderNames();

        while (headerNames.hasMoreElements()) {
            String headerName = headerNames.nextElement();
            String headerValue = request.getHeader(headerName);
            headersMap.put(headerName, headerValue);
        }

        return headersMap.toString();
    }

    private String getParameters(HttpServletRequest request) {
        StringBuilder sb = new StringBuilder();
        Map<String, String[]> paramMap = request.getParameterMap();

        if (!paramMap.isEmpty()) {
            sb.append("{");
            paramMap.forEach((key, values) ->
                    sb.append(key).append("=").append(String.join(",", values)).append(", ")
            );
            if (sb.length() > 1) {
                sb.setLength(sb.length() - 2);
            }
            sb.append("}");
        }

        return sb.toString();
    }

    private JSONObject getRequestBody(ContentCachingRequestWrapper request) {
        byte[] content = request.getContentAsByteArray();
        if (content.length > 0 && content.length <= 2048) { // 限制长度避免存储过大内容
            return JSON.parseObject(new String(content, StandardCharsets.UTF_8));
        }
        return new JSONObject();
    }

    private JSONObject getResponseBody(ContentCachingResponseWrapper response) {
        byte[] content = response.getContentAsByteArray();
        if (content.length > 0 && content.length <= 5000) { // 限制长度避免存储过大内容
            return JSON.parseObject(new String(content, StandardCharsets.UTF_8));
        }
        return new JSONObject();
    }

    /**
     * 获取客户端IP地址
     *
     * @param request HttpServletRequest对象
     * @return 客户端IP地址
     */
    private String getClientIpAddress(HttpServletRequest request) {
        String ip = request.getHeader("X-Forwarded-For");
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("Proxy-Client-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("WL-Proxy-Client-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getRemoteAddr();
        }
        return ip;
    }

}
