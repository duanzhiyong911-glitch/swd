package com.swd.ljdw.pay.config.interceptor;

import org.springframework.web.servlet.HandlerInterceptor;

/**
 * <p>微信支付拦截器</p>
 */
public class WxPayInterceptor implements HandlerInterceptor {

//    @Override
//    public boolean preHandle(HttpServletRequest httpServletRequest, HttpServletResponse httpServletResponse, Object handler) {
//        if (HandlerMethod.class.equals(handler.getClass())) {
//            HandlerMethod method = (HandlerMethod) handler;
//            Object controller = method.getBean();
//            if (!(controller instanceof AbstractPayCenterApiController)) {
//                throw new RuntimeException("控制器需要继承 AbstractPayCenterApiController");
//            }
//            WxPayApiConfigKit.setThreadLocalWxPayApiConfig(((AbstractPayCenterApiController) controller).getWxApiConfig());
//            return true;
//        }
//        return false;
//    }
}