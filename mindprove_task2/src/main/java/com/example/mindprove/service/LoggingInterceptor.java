package com.example.mindprove.service;

import com.example.mindprove.entity.ApiLog;
import com.example.mindprove.repository.ApiLogRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.util.ContentCachingRequestWrapper;
import org.springframework.web.util.ContentCachingResponseWrapper;

import java.io.IOException;
import java.time.LocalDateTime;

@Slf4j
@Component
@RequiredArgsConstructor
public class LoggingInterceptor implements HandlerInterceptor {

    private final ApiLogRepository apiLogRepository;
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        request.setAttribute("startTime", System.currentTimeMillis());
        return true;
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) throws IOException {
        long startTime = (Long) request.getAttribute("startTime");
        long duration = System.currentTimeMillis() - startTime;

        String method = request.getMethod();
        String uri = request.getRequestURI();
        int status = response.getStatus();

        String requestBody = getRequestBody(request);

        // Log to console/file
        log.info("API Log => URL: {}, Method: {}, Status: {}, Duration: {}ms, Body: {}",
                uri, method, status, duration, requestBody);

        // Save to DB
        ApiLog apiLog = ApiLog.builder()
                .endpoint(uri)
                .httpMethod(method)
                .requestBody(requestBody)
                .responseStatus(status)
                .executionTime(duration)
                .timestamp(LocalDateTime.now())
                .build();

        apiLogRepository.save(apiLog);
    }

    private String getRequestBody(HttpServletRequest request) {
        if (request instanceof ContentCachingRequestWrapper wrapper) {
            byte[] buf = wrapper.getContentAsByteArray();
            if (buf.length > 0) {
                return new String(buf);
            }
        }
        return "";
    }
}
