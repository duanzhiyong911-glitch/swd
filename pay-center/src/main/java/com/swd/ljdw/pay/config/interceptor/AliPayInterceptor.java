package com.swd.ljdw.pay.config.interceptor;

import com.alipay.api.AlipayApiException;

import com.swd.ljdw.pay.config.aliPayConfig.AliPayApiConfigKit;
import com.swd.ljdw.pay.controller.AbstractPayCenterApiController;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

/**
 * <p>支付宝支付拦截器</p>
 */
public class AliPayInterceptor implements HandlerInterceptor {

//    @Override
//    public boolean preHandle(HttpServletRequest httpServletRequest, HttpServletResponse httpServletResponse, Object handler) throws AlipayApiException {
//        String requestPath = httpServletRequest.getRequestURI();
//        // 提现放行
//        if (requestPath.contains("withdrawals")){
//            return true;
//        }
//        if (HandlerMethod.class.equals(handler.getClass())) {
//            HandlerMethod method = (HandlerMethod) handler;
//            Object controller = method.getBean();
//            if (!(controller instanceof AbstractPayCenterApiController)) {
//                throw new RuntimeException("控制器需要继承 AbstractPayCenterApiController");
//            }
//            AliPayApiConfigKit.setThreadLocalAliPayApiConfig(((AbstractPayCenterApiController) controller).getAliApiConfig());
//            return true;
//        }
//        return false;
//    }
}