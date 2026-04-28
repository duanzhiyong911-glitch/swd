package com.swd.ljdw.general.service.orc;


import cn.hutool.core.util.StrUtil;
import cn.hutool.http.HttpUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.swd.ljdw.general.service.RedisService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.HashMap;

/**
 * 获取token类
 */
@Slf4j
@Service
public class BaiduOcrAuthService {

    /**
     * 官网获取的 API Key 更新为你注册的
     */
    @Value("${ocr.baidu.apiKey:67KNnYv0refN2RzbaRUlqC4V}")
    private String apiKey;

    /**
     * 官网获取的 Secret Key 更新为你注册的
     */
    @Value("${ocr.baidu.secretKey:2mUmN0p4iMU4nVpRjyz0tu9ZDt6ZsbCL}")
    private String secretKey;

    private String baiduTokenKey = "withdraw:baiduOcrToken";


    @Autowired
    private RedisService redisService;

    /**
     * 获取访问token
     */
    public String getAccessToken() {
        // 获取缓存token
        String token = redisService.get(baiduTokenKey);
        // 如果无缓存，请求百度接口获取
        if (StrUtil.isEmpty(token)) {
            token = getAuth(apiKey, secretKey);
            if (!StrUtil.isEmpty(token)) {
                redisService.add(baiduTokenKey, token, 2592000);
            } else {
                log.error("获取百度OCR访问token失败");
            }
        }
        return token;
    }

    /**
     * 获取API访问token
     * 该token有一定的有效期，需要自行管理，当失效时需重新获取.
     *
     * @param apiKey    - 百度云官网获取的 API Key
     * @param secretKey - 百度云官网获取的 Securet Key
     */
    private String getAuth(String apiKey, String secretKey) {
        try {
            String accessTokenUrlStr = "https://aip.baidubce.com/oauth/2.0/token";
            HashMap<String, Object> paramsMap = new HashMap<>();
            paramsMap.put("grant_type", "client_credentials");
            paramsMap.put("client_id", apiKey);
            paramsMap.put("client_secret", secretKey);
            String resStr = HttpUtil.get(accessTokenUrlStr, paramsMap);
            System.out.println(JSON.toJSONString(resStr));
            JSONObject jsonObject = JSON.parseObject(resStr);
            String access_token = jsonObject.getString("access_token");
            return access_token;
        } catch (Exception e) {
            log.error("获取百度OCR访问token异常!");
            e.printStackTrace();
        }
        return null;
    }

}
