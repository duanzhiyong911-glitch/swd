package com.swd.ljdw.location.service;

import com.swd.ljdw.commons.constant.TranslationTypeEnum;

import java.util.List;
import java.util.Map;

public interface LanguageTransService {

    /**
     * 查询翻译中心，这个方法已经废弃，请使用第二个方法
     * @param type
     * @param code
     * @param lang
     * @return
     */
    @Deprecated
    String translate(TranslationTypeEnum type, String code, String lang);

    Map<String,String> translate(TranslationTypeEnum typeEnum, List<String> keys, String lang, List<Integer> transCodeList);
    
    Map<Integer,String> translate(TranslationTypeEnum type, List<Integer> keys, String lang);
    
    Map<Integer, String> translate(String type, List<Integer> keys, String lang);
    
    /**
     * 时间翻译
     * @param time 时间
     * @param lang 语言
     * @return 时间翻译值
     */
    String getDateTimeString(Integer time, String lang);
}
