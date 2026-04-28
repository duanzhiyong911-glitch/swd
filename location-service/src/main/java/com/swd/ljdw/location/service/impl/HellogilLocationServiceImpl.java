package com.swd.ljdw.location.service.impl;

import com.alibaba.fastjson.JSONObject;
import com.swd.ljdw.location.entity.po.Position;
import com.swd.ljdw.location.service.HellogilLocationService;
import com.swd.ljdw.location.util.DesUtils;
import com.swd.ljdw.location.util.HttpClientUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

/**
 * @Description 浙江绿色惠联-定位数据主动推送
 * @Author ZCone
 * @Since 2022/12/19 18:23
 */
@Service
@Slf4j
public class HellogilLocationServiceImpl implements HellogilLocationService {

    /** secret_key */
    private static final String SECRET_KEY = "PTx8n0b7";
    /** iv */
    private static final String IV = "UDiYM6KP";

    @Value("${api.hellogil-url}")
    private String apiUrl;
    /** 测试环境 */
    private static final String TEST_URL = "https://htptest.lvsehuilian.cn/httpProtocol/swd/data/push";
    /** 正式环境 */
    private static final String PROD_URL = "https://htp.hellogil.com/httpProtocol/swd/data/push";

    @Override
    public void processLocation(Position position) {
        JSONObject params = new JSONObject();
        params.put("imei", position.getImei());
        params.put("pointTime", position.getPointDt());
        params.put("alarm", position.getAlarm() == null ? "" : position.getAlarm());
        params.put("status", position.getStatus());
        params.put("lat", position.getLat());
        params.put("lon", position.getLon());
        params.put("altitude", position.getAltitude() == null ? 0 : position.getAltitude());
        params.put("speed", position.getSpeed());
        params.put("dir", position.getDir());
        JSONObject pushObject = new JSONObject();
        String encrypt = "";
        try {
            encrypt = DesUtils.encrypt(params.toJSONString(), SECRET_KEY, IV);
            pushObject.put("data", encrypt);
        } catch (Exception e) {
            log.error("数据加密异常：" + e);
        }
        String response = HttpClientUtil.postJson(apiUrl, pushObject, String.class);
        log.info("浙江绿色惠联推送加密定位信息：{},返回结果：{}", encrypt, response);
    }
}
