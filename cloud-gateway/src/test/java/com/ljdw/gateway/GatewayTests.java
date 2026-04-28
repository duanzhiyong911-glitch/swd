package com.ljdw.gateway;

import com.alibaba.fastjson.JSON;
import com.swd.ljdw.commons.constant.RedisConstant;
import com.swd.ljdw.commons.constant.TranslationTypeEnum;
import com.swd.ljdw.gateway.ApiGatewayApplication;
import com.swd.ljdw.gateway.constant.SaasConstant;
import com.swd.ljdw.gateway.entity.TokenUser;
import com.swd.ljdw.gateway.entity.dto.FunctionDto;
import com.swd.ljdw.gateway.service.FunctionService;
import com.swd.ljdw.gateway.util.RedisUtils;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.Map;

@SpringBootTest(classes = ApiGatewayApplication.class)
public class GatewayTests {

    @Autowired
    private FunctionService functionService;
    @Autowired
    private RedisUtils redisUtils;

    @Test
    void contextLoads() {
        Map<String, String> errMap = redisUtils.hmget(RedisConstant.getTranslationLangKey(TranslationTypeEnum.ERROR.getType(), "cn"));
        System.err.println(errMap);
    }
}
