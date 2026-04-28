package com.swd.ljdw.user.service.impl;

import cn.hutool.core.map.CaseInsensitiveMap;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.swd.ljdw.api.pojo.general.LanguageTransVo;
import com.swd.ljdw.api.pojo.general.RemoteGetLanguageByCodeReqDto;
import com.swd.ljdw.base.core.exception.BaseException;
import com.swd.ljdw.commons.constant.LangConstant;
import com.swd.ljdw.commons.constant.RedisConstant;
import com.swd.ljdw.commons.constant.TranslationTypeEnum;
import com.swd.ljdw.commons.service.translation.TranslationReader;
import com.swd.ljdw.user.constant.translate.DurationTranslation;
import com.swd.ljdw.user.service.LanguageService;
import com.swd.ljdw.user.service.LanguageTransService;
import com.swd.ljdw.user.service.RedisService;
import com.swd.ljdw.user.util.StringUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.math.NumberUtils;
import org.checkerframework.checker.units.qual.A;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
public class LanguageTransServiceImpl implements LanguageTransService {

    private static final int DAY = 24 * 60 * 60;
    private static final int HOUR = 60 * 60;
    private static final int MIN = 60;

    @Autowired
    private TranslationReader translationReader;

    @Autowired
    private LanguageService languageService;

    @Autowired
    private RedisService redisService;

    private String translate(String type, String code, String lang) {
        Map<Integer, String> translate = translate(type, Lists.newArrayList(NumberUtils.toInt(code, 0)), lang);
        return translate.get(Integer.parseInt(code));
    }

    @Override
    public String translate(String type, Integer code, String lang) {
        Map<Integer, String> translate = translate(type, Lists.newArrayList(code), lang);
        return translate.get(code);
    }

    @Override
    public Map<Integer, String> translate(String type, List<Integer> keys, String lang) {
        keys = keys.stream().distinct().collect(Collectors.toList());
        RemoteGetLanguageByCodeReqDto reqDto = RemoteGetLanguageByCodeReqDto.builder().codes(keys).lang(lang).build();
        List<LanguageTransVo> languageByCodes = languageService.getLanguageByCodes(reqDto);
        Map<Integer, String> result = Maps.newHashMap();
        languageByCodes.stream().forEach(language->result.put(language.getCode(), language.getTrans()));
        return result;
    }

    @Override
    public Map<String,String> translate(List<String> keys, String lang){
        if(CollectionUtils.isEmpty(keys)){
            return new HashMap<>();
        }
        lang = LangConstant.getTransLanCode(lang);
        Map<String, Map<String, String>> langMaps = redisService.getByHashIdsSlave(Lists.newArrayList(RedisConstant.LANG_TRANS), keys);
        Map<String, String> map = langMaps.get(RedisConstant.LANG_TRANS);
        // 忽略大小写
        CaseInsensitiveMap<String, String> caseInsensitiveMap = new CaseInsensitiveMap<>(map);
        Map<String,String> result = new HashMap<>();
        for (String key : keys) {
            String langStr = caseInsensitiveMap.get(key);
            if(StringUtil.isBlank(langStr)){
                result.put(key, key);
                continue;
            }
            String value = JSONObject.parseObject(langStr).getString(lang);
            if(StringUtil.isBlank(value)){
                result.put(key, key);
                continue;
            }
            result.put(key, value);
        }
        return result;
    }

    @Override
    public String getDateTimeString(Integer time, String lang) {
        Map<Integer, String> translate = translate(DurationTranslation.TRANS_TYPE.getType(), DurationTranslation.TRANS_CODE_LIST, lang);
        String dayTrans = translate.get(DurationTranslation.DAY.getTransCode());
        String hourTrans = translate.get(DurationTranslation.HOUR.getTransCode());
        String minuteTrans = translate.get(DurationTranslation.MINUTE.getTransCode());
        String secondTrans = translate.get(DurationTranslation.SECOND.getTransCode());
        StringBuilder result = new StringBuilder();
        Integer days,hours,mins,secs;
        if (time / DAY > 0) {
            days = time / DAY;
            hours = (time - DAY * days) / HOUR;
            mins = (time - DAY * days - hours * HOUR) / MIN;
            secs = time - DAY * days - hours * HOUR - MIN * mins;
            //D 天数 、 H 时  、 M 分、S 秒
            result.append(days).append(dayTrans)
                    .append(hours).append(hourTrans)
                    .append(mins).append(minuteTrans)
                    .append(secs).append(secondTrans);
        } else if (time / HOUR > 0) {
            hours = time / HOUR;
            mins = (time - hours * HOUR) / MIN;
            secs = time - HOUR * hours - MIN * mins;

            result.append(hours).append(hourTrans)
                    .append(mins).append(minuteTrans)
                    .append(secs).append(secondTrans);
        } else if (time / MIN > 0) {
            mins = time / MIN;
            secs = time - MIN * mins;

            result.append(mins).append(minuteTrans)
                    .append(secs).append(secondTrans);
        } else {
            secs = time;
            if (secs<0) {
                secs =0;
            }
            result.append(secs).append(secondTrans);
        }
        return result.toString();
    }

    @Override
    public String translate(TranslationTypeEnum type, Integer code, String lang) {
        return translate(type.getType(), code, lang);
    }

    @Override
    public String translateWithDefaultValue(TranslationTypeEnum type, Integer code, String lang, String defaultValue) {
        String translate = translate(type.getType(), code, lang);
        return StringUtil.isBlank(translate)?defaultValue:translate;
    }

    @Override
    public Map<Integer, String> translate(TranslationTypeEnum type, List<Integer> keys, String lang) {
        return translate(type.getType(), keys, lang);
    }
}
