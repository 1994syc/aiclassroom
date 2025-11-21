package com.qingxue.admin.framework.filter;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Enumeration;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import javax.servlet.FilterChain;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import org.springframework.web.util.ContentCachingRequestWrapper;
import org.springframework.web.util.ContentCachingResponseWrapper;

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONObject;
import com.qingxue.admin.common.entity.RequestLog;
import com.qingxue.admin.common.utils.SpringContextUtil;
import com.qingxue.admin.framework.security.LoginUser;
import com.qingxue.admin.modules.system.server.RequestLogService;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@Component
public class RequestLoggingFilter extends OncePerRequestFilter {

    private RequestLogService requestLogService;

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

    private void saveRequestLogToDatabase(ContentCachingRequestWrapper request, ContentCachingResponseWrapper response,
        long duration) {
        try {
            RequestLog requestLog = new RequestLog();
            requestLog.setRequestId(UUID.randomUUID().toString().replace("-", ""));

            // 获取当前用户信息
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            if (authentication != null && authentication.getPrincipal() instanceof LoginUser) {
                LoginUser loginUser = (LoginUser)authentication.getPrincipal();
                requestLog.setUserId(loginUser.getUserId());
                requestLog.setUsername(loginUser.getUsername());
            }

            // 对于文件上传/下载等二进制内容，跳过日志记录
            boolean isBinaryContent = shouldSkipLogging(request);

            // 设置请求相关信息
            requestLog.setRequestUri(request.getRequestURI());
            requestLog.setRequestMethod(request.getMethod());
            requestLog.setRequestParams(getParameters(request));
            requestLog.setRequestHeaders(getRequestHeaders(request));
            requestLog.setRequestBody(isBinaryContent ? new JSONObject() : getRequestBody(request));
            requestLog.setResponseStatus(response.getStatus());
            requestLog.setResponseBody(isBinaryContent ? new JSONObject() : getResponseBody(response));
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
            if (requestLogService == null) {
                requestLogService = SpringContextUtil.getBean(RequestLogService.class);
            }
            requestLogService.saveRequestLogAsync(requestLog);
        } catch (Exception e) {
            log.error("提交异步任务时出错", e);
        }
    }

    /**
     * 判断是否应该跳过日志记录
     *
     * @param request 请求对象
     * @return true表示跳过，false表示不跳过
     */
    private boolean shouldSkipLogging(ContentCachingRequestWrapper request) {
        // 获取Content-Type
        String contentType = request.getContentType();

        // 跳过文件上传请求
        if (contentType != null && (contentType.toLowerCase().startsWith("multipart/form-data")
            || contentType.toLowerCase().startsWith("application/octet-stream"))) {
            return true;
        }

        // 跳过明确的文件下载接口（可以根据实际接口路径调整）
        String requestUri = request.getRequestURI();
        return requestUri.contains("/download") || requestUri.contains("/export") || requestUri.endsWith(".xlsx")
            || requestUri.endsWith(".xls") || requestUri.endsWith(".pdf") || requestUri.endsWith(".doc")
            || requestUri.endsWith(".docx");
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
            paramMap.forEach((key, values) -> sb.append(key).append("=").append(String.join(",", values)).append(", "));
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
            String contentString = new String(content, StandardCharsets.UTF_8);
            try {
                // 尝试解析为JSON对象
                return JSON.parseObject(contentString);
            } catch (Exception e) {
                // 如果不是有效的JSON，创建一个包含原始内容的JSONObject
                JSONObject jsonObject = new JSONObject();
                jsonObject.put("_raw", contentString);
                return jsonObject;
            }
        }
        return new JSONObject();
    }

    private JSONObject getResponseBody(ContentCachingResponseWrapper response) {
        byte[] content = response.getContentAsByteArray();
        if (content.length > 0 && content.length <= 5000) { // 限制长度避免存储过大内容
            String contentString = new String(content, StandardCharsets.UTF_8);
            try {
                // 尝试解析为JSON对象
                return JSON.parseObject(contentString);
            } catch (Exception e) {
                // 如果不是有效的JSON，创建一个包含原始内容的JSONObject
                JSONObject jsonObject = new JSONObject();
                jsonObject.put("_raw", contentString);
                return jsonObject;
            }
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
