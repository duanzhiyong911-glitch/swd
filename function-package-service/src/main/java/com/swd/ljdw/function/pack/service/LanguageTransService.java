package com.swd.ljdw.function.pack.service;

import com.swd.ljdw.commons.constant.TranslationTypeEnum;

import java.util.List;
import java.util.Map;

public interface LanguageTransService {

    Map<Integer, String> translateByCodes(List<Integer> keys, String lang);

    Map<String,String> translate(List<String> keys, String lang);

    Map<Integer,String> translate(String type, List<Integer> keys, String lang);

}
