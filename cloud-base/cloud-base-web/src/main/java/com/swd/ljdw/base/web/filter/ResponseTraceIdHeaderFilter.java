package com.swd.ljdw.base.web.filter;

import io.sentry.Sentry;
import org.apache.skywalking.apm.toolkit.trace.TraceContext;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import javax.servlet.FilterChain;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

/**
 * @author LSY
 * @since 2024/11/28
 */
@Component
public class ResponseTraceIdHeaderFilter extends OncePerRequestFilter {
    private static final String TRACE_ID = "X-Trace-Id";

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {
        Sentry.configureScope(scope -> {
            scope.setContexts("skywalking_trace_id", TraceContext.traceId());
        });

        response.addHeader(TRACE_ID, TraceContext.traceId());

        filterChain.doFilter(request, response);
    }
}
