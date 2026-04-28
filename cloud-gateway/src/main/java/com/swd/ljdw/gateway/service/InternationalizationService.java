package com.swd.ljdw.gateway.service;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Maps;
import com.swd.ljdw.base.core.util.UserContextHolder;
import com.swd.ljdw.commons.constant.RedisConstant;
import com.swd.ljdw.commons.constant.ResponseCode;
import com.swd.ljdw.commons.constant.TranslationTypeEnum;
import com.swd.ljdw.commons.enums.SourceErrorType;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.util.NormalizeTransUtil;
import com.swd.ljdw.gateway.entity.dto.FunctionDto;
import com.swd.ljdw.gateway.util.EhcacheUtils;
import com.swd.ljdw.gateway.util.RedisUtils;
import org.apache.commons.collections4.MapUtils;
import org.apache.commons.lang.StringUtils;
import org.apache.commons.lang.math.NumberUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.*;

/**
 * 国际化
 */
@Component
public class InternationalizationService {
    @Autowired
    private RedisUtils redisUtils;
    @Autowired
    private EhcacheUtils ehcacheUtils;

    /**
     * 语言国际化
     * @param response
     * @return
     */
    public String internationalize(String response, String lang) {
        JSONObject jsonObject = JSON.parseObject(response);
        int ret = ResponseCode.FAIL;
        if (jsonObject.containsKey(ResponseCode.RET)){
            ret = NumberUtils.toInt(jsonObject.get(ResponseCode.RET).toString(), ResponseCode.FAIL);
        }
//        String errMsg = Objects.nonNull(jsonObject.get(ResponseCode.MSG))?jsonObject.get(ResponseCode.MSG).toString():"";
        if (ResponseCode.SUCC == ret){
            return jsonObject.toJSONString();
        }
        if (jsonObject.containsKey(ResponseCode.TRANS_CODE)){
            String transCode = jsonObject.get(ResponseCode.TRANS_CODE).toString();
            jsonObject = doTranslate(jsonObject, transCode, lang);
            // 不存在翻译transCode值，直接返回原生的msg
//            jsonObject = doTranslate(jsonObject, SourceErrorType.SERVICE.getTransCode());
        }
        if (jsonObject.containsKey(ResponseCode.TRANS_CODE)){
            jsonObject.remove(ResponseCode.TRANS_CODE);
        }
        return jsonObject.toJSONString();
    }

    private JSONObject doTranslate(JSONObject jsonObject, String transCode,String lang) {
        lang = StringUtils.isBlank(lang)? "en": lang;
        lang = NormalizeTransUtil.normalizeLang(lang);
        if (StringUtils.isNotBlank(transCode)){
            String key = ehcacheUtils.getTranslationLangKey(TranslationTypeEnum.ERROR.getType(), lang);
            Map<String, String> localErrMap = Maps.newHashMap();
            Object o = ehcacheUtils.get(key, EhcacheUtils.InternationCacheName);
            if (Objects.nonNull(o)){
                localErrMap = (Map<String, String>)o;
            }
            if (MapUtils.isNotEmpty(localErrMap) && localErrMap.containsKey(transCode)){
                jsonObject.put(ResponseCode.MSG, localErrMap.get(transCode));
            } else {
                Map<String, String> errMap = redisUtils.hmget(RedisConstant.getTranslationLangKey(TranslationTypeEnum.ERROR.getType(), lang));
                String transLanges = errMap.get(transCode);
                if (StringUtils.isNotBlank(transLanges)){
                    jsonObject.put(ResponseCode.MSG, transLanges);
                }
                ehcacheUtils.put(key, errMap, EhcacheUtils.InternationCacheName);
            }
        }
        return jsonObject;
    }
}
