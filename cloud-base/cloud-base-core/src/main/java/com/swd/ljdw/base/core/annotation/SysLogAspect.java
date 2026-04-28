package com.swd.ljdw.base.core.annotation;


import cn.hutool.core.util.CharsetUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.swd.ljdw.base.core.util.CommonUtil;
import com.swd.ljdw.commons.constant.FkIdType;
import com.swd.ljdw.commons.constant.ResponseCode;
import com.swd.ljdw.commons.constant.RocketMQConstant;
import com.swd.ljdw.commons.pojo.SysLogMsg;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.commons.util.DateTimeUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.apache.rocketmq.spring.core.RocketMQTemplate;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.Signature;
import org.aspectj.lang.annotation.AfterReturning;
import org.aspectj.lang.annotation.AfterThrowing;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.commons.CommonsMultipartResolver;

import javax.servlet.http.HttpServletRequest;
import java.io.UnsupportedEncodingException;
import java.lang.reflect.Method;
import java.net.URLDecoder;
import java.util.Map;
import java.util.Optional;

/**
 * 系统日志，切面处理类
 * @author saiuna
 * @Date: 2020/9/4  14:31
 */
@Slf4j
@Aspect
@Component
@EnableAsync
public class SysLogAspect {
    @Autowired
    private HttpServletRequest httpRequest;

    @Autowired
    private RocketMQTemplate rocketMQTemplate;

    private static final int MAX_PARAMS_LENGTH = 10000;

    private static final int ERROR_MSG_LENGTH = 250;

    @Pointcut("@annotation(com.swd.ljdw.base.core.annotation.OperationLog)")
    public void logPointCut() {
    }

    /**
    *
    * @Author  saiuna
    * @Date   2020/9/7 19:15
    * @ParamjoinPoint 切点
    */
    @AfterReturning(returning="rvt", pointcut = "logPointCut()")
    public void doAfterReturn(JoinPoint joinPoint, Object rvt)
    {
        handleLog(getHttpRequestParamString(), CommonUtil.getIpAddr(httpRequest), getTokenUser(),joinPoint,rvt,null);
    }


    /**
     * 异常通知
     *
     * @param joinPoint
     * @param e
     */
    @AfterThrowing(value = "logPointCut()", throwing = "e")
    public void doAfterThrow(JoinPoint joinPoint, Exception e)
    {
        handleLog(getHttpRequestParamString(), CommonUtil.getIpAddr(httpRequest), getTokenUser(),joinPoint,null, e);
    }

    /**
     * 获取当前用户信息
     * 注意：本方法一定要在切面通知的方法里面调用，不能在异步方法里面调用
     * @return
     */
    private TokenUser getTokenUser() {
        //用户名
        //获取请求的token信息
        String userInfo = httpRequest.getHeader("userInfo");
        if (userInfo == null) {
            return (TokenUser) httpRequest.getAttribute("userInfo");
        }
        try {
            userInfo = URLDecoder.decode(userInfo, CharsetUtil.UTF_8);
        } catch (UnsupportedEncodingException e) {
            log.error("getLoginInfo error!!!",e);
        }
        return Optional.ofNullable(userInfo)
                .map(val -> JSON.parseObject(val, TokenUser.class))
                .orElse(null);
    }


    @Async
    protected void handleLog(
            String params,
            String ip,
            TokenUser user,
            JoinPoint joinPoint,
            Object rvt,
            Exception e)
    {
        SysLogMsg sysLog = new SysLogMsg();
        sysLog.setParams(params);
        //设置IP地址
        sysLog.setIp(ip);
        if (user != null){
            String userName = user.getUserName();
            Integer userType = user.getUserType();
            Long userId = user.getUserId();
            sysLog.setUserName(userName);
            sysLog.setFkId(userId);
            sysLog.setFkIdType(FkIdType.fromUserType(userType));
            sysLog.setEntId(user.getEntId());
        }
        sysLog.setCreateDate(DateTimeUtil.getUTCNowTime());

        OperationLog controllerLog;
        try {
            controllerLog = getAnnotationLog(joinPoint);
            if (controllerLog == null) {
                return;
            }
            getControllerMethodDescription(controllerLog, sysLog);
        } catch (Exception exp) {
        }

        // 异常
        if (e != null){
            String errorMsg = e.getMessage();
            if(errorMsg == null){
                sysLog.setErrorMsg("");
            }else{
                sysLog.setErrorMsg(CommonUtil.formatErrorMsg(errorMsg, ERROR_MSG_LENGTH));
            }
            //设置状态
            sysLog.setSuccess(Boolean.FALSE);
        } else {
            if(rvt != null && rvt instanceof JsonResult){
                JsonResult jr = (JsonResult)rvt;
                String msg = jr.getMsg();
                sysLog.setSuccess(ResponseCode.SUCC.equals(jr.getRet()));
                if (StringUtils.isNotBlank(msg) && msg.length() > ERROR_MSG_LENGTH){
                    msg = msg.substring(0, ERROR_MSG_LENGTH);
                }
                sysLog.setErrorMsg(msg);
            } else {
                sysLog.setSuccess(Boolean.TRUE);
                sysLog.setErrorMsg("");
            }
        }

        // get Method Name
        String className = joinPoint.getTarget().getClass().getName();
        String methodName = joinPoint.getSignature().getName();
        sysLog.setMethod(className + "." + methodName + "()");

        if (StringUtils.isBlank(params) || params.equals("{}")){
            //Get data in json format
            try {
                //避免文件流 引起json解析异常
                params = JSONObject.toJSONString(joinPoint.getArgs());
            } catch (Exception ex) {
                log.error("日志解析参数异常-《{}》---", JSON.toJSONString(sysLog), ex);
            }
        }

        try {
            if (params != null && params.length() >= MAX_PARAMS_LENGTH) {
                saveBatchLog(sysLog, params);
            } else {
                sysLog.setParams(params);
                rocketMQTemplate.syncSend(RocketMQConstant.TOPIC_SYS_LOG, JSON.toJSONString(sysLog));
            }
        } catch (Exception es) {
            log.error("日志记录异常-----《{}》---", JSON.toJSONString(sysLog), es);
        }

    }

    /**
     * 参数大于1000 时， 循环存储， 限制最多 12 次
     * @author: saiuna
     * @Date: 2020/9/30  9:25
     */
    private void saveBatchLog(SysLogMsg sysLog, String params) {
        int len = params.length();
        int count = len/MAX_PARAMS_LENGTH;
        int start = 0;
        int end = MAX_PARAMS_LENGTH;

        for (int i = 1; i < count + 2; i++) {
            sysLog.setParams(params.substring(start, end));
            sysLog.setErrorMsg("top " + i);
            rocketMQTemplate.syncSend(RocketMQConstant.TOPIC_SYS_LOG, JSON.toJSONString(sysLog));
            start = end;
            end = Math.min((MAX_PARAMS_LENGTH * (i + 1)), params.length());
        }
    }


    /**
     * 获取注解中对方法的描述信息 用于Controller层注解
     * @param log
     * @throws Exception
     */
    public void getControllerMethodDescription(OperationLog log, SysLogMsg sysLog)
    {
        //设置模块
        sysLog.setModuleTitle(log.module());
        //设置功能
        sysLog.setActionName(log.action());
    }

    /**
     * 将url参数序列化成json（只保留250个字符）
     * @return
     */
    private String getHttpRequestParamString(){
        String result = "";
        String header = httpRequest.getHeader("Content-Type");
        if (header != null && header.contains("json")) {
            return result;
        }
        boolean multipart = new CommonsMultipartResolver().isMultipart(httpRequest);
        if (multipart) {
            //这是一个文件流
            return "It is a File stream";
        }
        Map<String, String[]> map = httpRequest.getParameterMap();
        return JSON.toJSONString(map);
    }

    /**
     * 是否存在注解，如果存在就获取
     */
    private OperationLog getAnnotationLog(JoinPoint joinPoint)
    {
        Signature signature = joinPoint.getSignature();
        MethodSignature methodSignature = (MethodSignature) signature;
        Method method = methodSignature.getMethod();
        if (method != null) {
            return method.getAnnotation(OperationLog.class);
        }
        return null;
    }
}

