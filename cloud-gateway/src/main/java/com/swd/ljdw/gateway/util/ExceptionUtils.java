package com.swd.ljdw.gateway.util;

import com.alibaba.fastjson.JSONObject;
import com.swd.ljdw.commons.constant.ResponseCode;
import com.swd.ljdw.commons.enums.ErrorTranslateCode;
import com.swd.ljdw.commons.result.JsonApiResult;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.commons.util.JsonResponseUtil;
import com.swd.ljdw.gateway.constant.NotAuthUrlProperties;
import com.swd.ljdw.gateway.service.InternationalizationService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.server.reactive.ServerHttpResponse;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @Description ExceptionUtil
 * @Author wangyi
 * @Date 2025-01-14
 */
@Slf4j
@Component
public class ExceptionUtils {
    private static NotAuthUrlProperties notAuthUrlProperties;
    
    private static InternationalizationService internationalizationService;
    
    @Autowired
    public ExceptionUtils(InternationalizationService internationalizationService, NotAuthUrlProperties notAuthUrlProperties) {
        ExceptionUtils.internationalizationService = internationalizationService;
        ExceptionUtils.notAuthUrlProperties = notAuthUrlProperties;
    }
    
    public static String getNormalExceptionString(ServerHttpResponse response, String lang, ErrorTranslateCode errorTranslateCode) {
        // 拒绝访问
        response.setStatusCode(HttpStatus.OK);
        response.getHeaders().setContentType(MediaType.APPLICATION_JSON);
        JsonResult<Object> fail = JsonResponseUtil.fail();
        fail.setCode(errorTranslateCode.getErrorCode());
        fail.setTransCode(errorTranslateCode.getTransCode());
        fail.setMsg(errorTranslateCode.getErrorDesc());
        
        String responseBody = JSONObject.toJSONString(fail);
        
        responseBody = internationalizationService.internationalize(responseBody, lang);
        
        //修改响应结果长度
        byte[] responseBytes = responseBody.getBytes(StandardCharsets.UTF_8);
        response.getHeaders().setContentLength(responseBytes.length);
        return responseBody;
    }
    
    public static String getApiExceptionString(ServerHttpResponse response, String lang, ErrorTranslateCode errorTranslateCode) {
        List<String> contactInformation = notAuthUrlProperties.getContactInformation();
        
        // 拒绝访问
        response.setStatusCode(HttpStatus.OK);
        response.getHeaders().setContentType(MediaType.APPLICATION_JSON);
        JsonApiResult<Object> fail = new JsonApiResult<>(ResponseCode.FAIL);
        fail.setCode(errorTranslateCode.getErrorCode());
        fail.setTransCode(errorTranslateCode.getTransCode());
        // fail.setMsg(errorTranslateCode.getErrorDesc());
        Map<String, Object> map1 = new HashMap<>();
        Map<String, String> map2 = new HashMap<>();
        map2.put("msg", errorTranslateCode.getErrorDesc());
        map2.put("serviceName", contactInformation.get(0));
        map2.put("linkName", contactInformation.get(1));
        map2.put("address", contactInformation.get(2));
        map2.put("email", contactInformation.get(3));
        map2.put("linkPhone", contactInformation.get(4));
        map1.put("saasErrorVo", map2);
        fail.setErrorData(map1);
        
        String responseBody = JSONObject.toJSONString(fail);
        
        responseBody = internationalizationService.internationalize(responseBody, lang);
        
        //修改响应结果长度
        byte[] responseBytes = responseBody.getBytes(StandardCharsets.UTF_8);
        response.getHeaders().setContentLength(responseBytes.length);
        return responseBody;
    }
    
    public static String getApiExceptionString(ServerHttpResponse response, String lang, String updatePrompt) {
        List<String> contactInformation = notAuthUrlProperties.getContactInformation();
        
        // 拒绝访问
        response.setStatusCode(HttpStatus.OK);
        response.getHeaders().setContentType(MediaType.APPLICATION_JSON);
        JsonApiResult<Object> fail = new JsonApiResult<>(ResponseCode.FAIL);
        fail.setCode("-11001");
        Map<String, Object> map1 = new HashMap<>();
        Map<String, String> map2 = new HashMap<>();
        map2.put("msg", updatePrompt);
        map2.put("serviceName", contactInformation.get(0));
        map2.put("linkName", contactInformation.get(1));
        map2.put("address", contactInformation.get(2));
        map2.put("email", contactInformation.get(3));
        map2.put("linkPhone", contactInformation.get(4));
        map1.put("saasErrorVo", map2);
        fail.setErrorData(map1);
        
        String responseBody = JSONObject.toJSONString(fail);
        
        responseBody = internationalizationService.internationalize(responseBody, lang);
        
        //修改响应结果长度
        byte[] responseBytes = responseBody.getBytes(StandardCharsets.UTF_8);
        response.getHeaders().setContentLength(responseBytes.length);
        return responseBody;
    }
}
