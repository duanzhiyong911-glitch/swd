package com.swd.ljdw.base.web.handler;

import com.swd.ljdw.base.core.util.UserContextHolder;
import com.swd.ljdw.commons.pojo.TokenUser;
import org.slf4j.MDC;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

/**
 * 读取请求头中的用户信息，并将其存入UserContextHolder
 *
 * @author huangjd
 * @date 2024/7/18 10:35
 */
@Component
public class UserContextInterceptor implements HandlerInterceptor {

    private static final String USER_HEADER = "userInfo";

    /**
     * 在请求处理之前进行调用（Controller方法调用之前），将用户信息存入ThreadLocal
     */
    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        String userInfo = request.getHeader(USER_HEADER);
        TokenUser tokenUser;
        if (userInfo == null) {
            tokenUser = (TokenUser) request.getAttribute(USER_HEADER);
        } else {
            tokenUser = UserContextHolder.parseTokenUserFromUserInfo(userInfo);
        }
        if (tokenUser != null) {
            UserContextHolder.setCurrentUser(tokenUser);

            // 记录日志，设置MDC的userId
            if (tokenUser.getUserId() != null) {
                MDC.put("userId", String.valueOf(tokenUser.getUserId()));
            }
        }
        return true;
    }

    /**
     * 请求完全处理完毕后调用，但是在视图被渲染之前（Controller方法调用之后），清除ThreadLocal中的用户信息，避免内存泄漏
     */
    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) throws Exception {
        UserContextHolder.clearCurrentUser();
        MDC.remove("userId");
    }
}
