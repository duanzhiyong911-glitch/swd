package com.swd.ljdw.base.core.handler;

import com.alibaba.druid.support.json.JSONUtils;
import com.alibaba.fastjson.JSONObject;
import com.swd.ljdw.base.core.util.UserContextHolder;
import com.swd.ljdw.commons.pojo.TokenUser;
import feign.RequestInterceptor;
import feign.RequestTemplate;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import javax.servlet.http.HttpServletRequest;
import java.util.Collection;
import java.util.Map;

/**
 * 每次Feign调用前被调用，读取请求头中的用户信息，并将其存入UserContextHolder
 *
 * @author huangjd
 * @date 2024/7/18 10:50
 */
@Component
public class FeignUserContextInterceptor implements RequestInterceptor {
    private static final String USER_HEADER = "userInfo";

    @Override
    public void apply(RequestTemplate requestTemplate) {
        // 获取请求头信息
        Map<String, Collection<String>> headers = requestTemplate.headers();
        if (headers.containsKey(USER_HEADER)) {
            // 获取用户信息
            String userInfo = headers.get(USER_HEADER).iterator().next();
            // 将用户信息存入UserContextHolder
            UserContextHolder.setCurrentUser(UserContextHolder.parseTokenUserFromUserInfo(userInfo));
        }
        
        ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        if (attributes != null) {
            HttpServletRequest request = attributes.getRequest();
            String userToken = request.getHeader(USER_HEADER);
            if (userToken != null) {
                requestTemplate.header(USER_HEADER, userToken);
            } else {
                TokenUser user = (TokenUser) request.getAttribute("userInfo");
                if (user != null) {
                    requestTemplate.header(USER_HEADER, JSONObject.toJSONString(user));
                }
            }
        }
        
    }
}
