package com.swd.ljdw.location.service.impl;

import com.alibaba.fastjson.JSON;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.swd.ljdw.api.pojo.general.LanguageTransVo;
import com.swd.ljdw.api.pojo.general.RemoteGetLanguageByCodeReqDto;
import com.swd.ljdw.base.core.exception.BaseException;
import com.swd.ljdw.commons.constant.TranslationTypeEnum;
import com.swd.ljdw.commons.enums.AbbreviatedErrorType;
import com.swd.ljdw.commons.enums.DetailedErrorType;
import com.swd.ljdw.commons.service.translation.TranslationReader;
import com.swd.ljdw.location.feign.service.LanguageService;
import com.swd.ljdw.location.service.LanguageTransService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Map;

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



    private String translate(String type, String code, String lang) {
        return translationReader.translate(type, Collections.singletonList(code), lang)
                .get(code);
    }

    @Override
    public String translate(TranslationTypeEnum type, String code, String lang) {
        return translate(type.getType(), code, lang);
    }

    @Override
    public Map<String, String> translate(TranslationTypeEnum typeEnum, List<String> keys, String lang, List<Integer> transCodeList) {
        RemoteGetLanguageByCodeReqDto reqDto = RemoteGetLanguageByCodeReqDto.builder().codes(transCodeList).lang(lang).build();
        List<LanguageTransVo> languageByCodes = languageService.getLanguageByCodes(reqDto);
        Map<Integer, String> translate = Maps.newHashMap();
        languageByCodes.stream().forEach(item->translate.put(item.getCode(), item.getTrans()));
        Map<String, String> newTranslate = Maps.newHashMap();
        for (int i = 0; i < keys.size(); i++) {
            String key = keys.get(i);
            Integer code = transCodeList.get(i);
            String trans = translate.get(code);
            newTranslate.put(key, trans);
        }
        return newTranslate;
    }
    
    @Override
    public Map<Integer, String> translate(TranslationTypeEnum type, List<Integer> keys, String lang) {
        return translate(type.getType(), keys, lang);
    }
    
    @Override
    public Map<Integer, String> translate(String type, List<Integer> keys, String lang) {
        RemoteGetLanguageByCodeReqDto reqDto = RemoteGetLanguageByCodeReqDto.builder().codes(keys).lang(lang).build();
        List<LanguageTransVo> languageByCodes = languageService.getLanguageByCodes(reqDto);
        if (org.apache.commons.collections.CollectionUtils.isEmpty(languageByCodes)||languageByCodes.size()!=keys.size()){
            log.error("LanguageTransService translate error, reqDto:{},keys:{}", JSON.toJSONString(reqDto), keys);
            throw new BaseException(AbbreviatedErrorType.BUSINESS_DATA_ERROR);
        }
        Map<Integer, String> result = Maps.newHashMap();
        languageByCodes.stream().forEach(language->result.put(language.getCode(), language.getTrans()));
        return result;
        
    }

    @Override
    public String getDateTimeString(Integer time, String lang) {
        List<String> timeList = Arrays.asList("D", "H", "M", "S");
        List<Integer> transCodeList = Lists.newArrayList(40,41,42,43);
        Map<String, String> translate = this.translate(TranslationTypeEnum.OTHER,timeList, lang, transCodeList);
        String dayTrans = translate.get(timeList.get(0));
        String hourTrans = translate.get(timeList.get(1));
        String minuteTrans = translate.get(timeList.get(2));
        String secondTrans = translate.get(timeList.get(3));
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
}
