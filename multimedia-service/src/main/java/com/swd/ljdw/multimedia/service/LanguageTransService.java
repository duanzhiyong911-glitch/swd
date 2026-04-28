package com.swd.ljdw.multimedia.service;

import com.swd.ljdw.commons.constant.TranslationTypeEnum;

import java.util.List;
import java.util.Map;

public interface LanguageTransService {

    String translate(String type, Integer code, String lang);

    Map<Integer,String> translate(String type, List<Integer> keys, String lang);

    String translate(TranslationTypeEnum type, Integer code, String lang);

    Map<Integer,String> translate(TranslationTypeEnum type, List<Integer> keys, String lang);
}
