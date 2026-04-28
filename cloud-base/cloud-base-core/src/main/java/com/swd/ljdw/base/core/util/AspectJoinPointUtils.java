package com.swd.ljdw.base.core.util;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.swd.ljdw.base.core.annotation.FunctionVersionCheck;
import org.apache.commons.lang3.ClassUtils;
import org.apache.commons.lang3.ObjectUtils;
import org.apache.commons.lang3.StringUtils;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.core.DefaultParameterNameDiscoverer;
import org.springframework.core.ParameterNameDiscoverer;
import org.springframework.web.bind.annotation.GetMapping;

import javax.servlet.http.HttpServletResponse;
import java.lang.reflect.Method;
import java.util.*;

public class AspectJoinPointUtils {


    public static String getFieldsValue(JoinPoint joinPoint, FunctionVersionCheck arg, String key) {
        String fieldsValue = parseFieldsValue(joinPoint, arg, key);
        if (StringUtils.isNotBlank(fieldsValue) && fieldsValue.contains("\"")){
            fieldsValue = fieldsValue.replace("\"", "");
        }
        return fieldsValue;
    }

    private static String parseFieldsValue(JoinPoint joinPoint, FunctionVersionCheck arg, String key) {
        MethodSignature signature = (MethodSignature) joinPoint.getSignature();
        Method method = signature.getMethod();
        GetMapping getMapping = method.getAnnotation(GetMapping.class);
        // 参数值
        Object[] args = joinPoint.getArgs();
        ParameterNameDiscoverer pnd = new DefaultParameterNameDiscoverer();
        List<String> parameterNames = Arrays.asList(pnd.getParameterNames(method));
        if (parameterNames.contains(key)){
//            if (Objects.nonNull(getMapping)){
            for (int i = 0; i < parameterNames.size(); i++) {
                if (parameterNames.get(i).equals(key)){
                    return ObjectUtils.isEmpty(args[i])?"":args[i].toString();
                }
            }
//            }
        }
        // 过滤response
        args = Arrays.stream(args).filter(a -> a != null
                        && !(a instanceof HttpServletResponse)
                        && !(a instanceof String)
                        && !(a instanceof Collection)
                        && !ClassUtils.isPrimitiveOrWrapper(a.getClass())
                ).toArray();
        String argsJSON = JSON.toJSONString(args);
        for (JSONObject object : JSON.parseArray(argsJSON, JSONObject.class)) {
            Object value = object.get(key);
            if (Objects.nonNull(value)) {
                return Objects.toString(value);
            }
        }

        return "";
    }
}
