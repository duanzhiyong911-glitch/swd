package com.swd.ljdw.device.service;

import com.swd.ljdw.commons.constant.TranslationTypeEnum;

import java.util.List;
import java.util.Map;

public interface LanguageTransService {

    String translate(String type, Integer code, String lang);

    Map<Integer,String> translate(String type, List<Integer> keys, String lang);

    String translate(TranslationTypeEnum type, Integer code, String lang);

    String translateWithDefaultValue(TranslationTypeEnum type, Integer code, String lang, String defaultValue);

    Map<Integer,String> translate(TranslationTypeEnum type, List<Integer> keys, String lang);
    /**
     * 时间翻译
     * @param time 时间
     * @param lang 语言
     * @return 时间翻译值
     */
    String getDateTimeString(Integer time, String lang);

}
