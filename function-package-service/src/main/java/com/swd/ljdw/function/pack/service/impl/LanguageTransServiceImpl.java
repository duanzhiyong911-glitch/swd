package com.swd.ljdw.function.pack.service.impl;

import cn.hutool.core.map.CaseInsensitiveMap;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.swd.ljdw.api.pojo.general.LanguageTransVo;
import com.swd.ljdw.api.pojo.general.RemoteGetLanguageByCodeReqDto;
import com.swd.ljdw.commons.constant.LangConstant;
import com.swd.ljdw.commons.constant.RedisConstant;
import com.swd.ljdw.commons.service.translation.TranslationReader;
import com.swd.ljdw.function.pack.service.LanguageService;
import com.swd.ljdw.function.pack.service.LanguageTransService;
import com.swd.ljdw.function.pack.service.RedisService;
import com.swd.ljdw.function.pack.util.StringUtil;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.math.NumberUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class LanguageTransServiceImpl implements LanguageTransService {

    private static final int DAY = 24 * 60 * 60;
    private static final int HOUR = 60 * 60;
    private static final int MIN = 60;

    @Autowired
    private TranslationReader translationReader;

    @Autowired
    private RedisService redisService;

    @Autowired
    private LanguageService languageService;

    private String translate(String type, String code, String lang) {
        Map<Integer, String> translate = translate(type, Lists.newArrayList(NumberUtils.toInt(code, 0)), lang);
        return translate.get(Integer.parseInt(code));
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
    public Map<Integer, String> translateByCodes(List<Integer> codes, String lang) {
        codes = codes.stream().distinct().collect(Collectors.toList());
        RemoteGetLanguageByCodeReqDto reqDto = RemoteGetLanguageByCodeReqDto.builder().codes(codes).lang(lang).build();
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

}
