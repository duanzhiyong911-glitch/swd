package com.swd.ljdw.device.service.impl;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.swd.ljdw.api.pojo.general.LanguageTransVo;
import com.swd.ljdw.api.pojo.general.RemoteGetLanguageByCodeReqDto;
import com.swd.ljdw.commons.constant.LangConstant;
import com.swd.ljdw.commons.constant.TranslationTypeEnum;
import com.swd.ljdw.commons.service.translation.TranslationReader;
import com.swd.ljdw.commons.util.NormalizeTransUtil;
import com.swd.ljdw.device.constant.translate.DurationTranslation;
import com.swd.ljdw.device.service.LanguageService;
import com.swd.ljdw.device.service.LanguageTransService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@Slf4j
public class LanguageTransServiceImpl implements LanguageTransService, InitializingBean {

    /**
     * key：语言，value：翻译码 --> 翻译
     */
    private final Map<String,Map<Integer, String>> frequentTranslateMap = new HashMap<>();

    private static final int DAY = 24 * 60 * 60;
    private static final int HOUR = 60 * 60;
    private static final int MIN = 60;

    @Autowired
    private TranslationReader translationReader;
    @Autowired
    private LanguageService languageService;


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
    public String getDateTimeString(Integer time, String lang) {
        Map<Integer, String> translate = frequentTranslateMap.get(NormalizeTransUtil.normalizeLang(lang));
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
        Map<Integer, String> translate = translate(type.getType(), Lists.newArrayList(code), lang);
        return translate.get(code);
    }

    @Override
    public String translateWithDefaultValue(TranslationTypeEnum type, Integer code, String lang, String defaultValue) {
        String translate = translate(type.getType(), code, lang);
        return StringUtils.isBlank(translate)?defaultValue:translate;
    }

    @Override
    public Map<Integer, String> translate(TranslationTypeEnum type, List<Integer> keys, String lang) {
        return translate(type.getType(), keys, lang);
    }

    @Override
    public void afterPropertiesSet() throws Exception {
        for (String lang : LangConstant.allLanCodes) {
            Map<Integer, String> itemTranslateMap = translate(DurationTranslation.TRANS_TYPE.getType(), DurationTranslation.TRANS_CODE_LIST, lang);
            frequentTranslateMap.put(lang, itemTranslateMap);
        }
        log.info("完成初始化各语言常用翻译");
    }
}
