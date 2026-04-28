package com.swd.ljdw.multimedia.entity.pojo;

import cn.hutool.http.HttpResponse;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;

/**
 * @ClassName : CplusResponse
 * @Description :
 * @Author : huangzhaokun
 * @Date: 2023/12/6  16:31
 */
@Slf4j
public class CplusResponse {

    public static final String VOICE_SUCCESS_RET = "0";


    public static String getResult(HttpResponse response, String par) {
        JSONObject resObj = JSONObject.parseObject(response.body());
        String ret = resObj.getString("ret");
        log.info("CplusResponse getResult_{}", JSONObject.toJSONString(resObj));
        if(!VOICE_SUCCESS_RET.equals(ret)){
            log.error("voiceShare error");
            return null;
        }
        return resObj.getString(par);
    }
}
