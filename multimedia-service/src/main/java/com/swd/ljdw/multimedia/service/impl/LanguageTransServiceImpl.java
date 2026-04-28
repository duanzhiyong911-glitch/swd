package com.swd.ljdw.multimedia.service.impl;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.swd.ljdw.api.pojo.general.LanguageTransVo;
import com.swd.ljdw.api.pojo.general.RemoteGetLanguageByCodeReqDto;
import com.swd.ljdw.commons.constant.TranslationTypeEnum;
import com.swd.ljdw.commons.service.translation.TranslationReader;
import com.swd.ljdw.multimedia.service.LanguageService;
import com.swd.ljdw.multimedia.service.LanguageTransService;
import org.apache.commons.lang3.math.NumberUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

@Service
public class LanguageTransServiceImpl implements LanguageTransService {

    @Autowired
    private TranslationReader translationReader;

    @Autowired
    private LanguageService languageService;

    private String translate(String type, String code, String lang) {
        Map<Integer, String> translate = translate(type, Lists.newArrayList(NumberUtils.toInt(code, 0)), lang);
        return translate.get(Integer.parseInt(code));
    }

    @Override
    public String translate(String type, Integer code, String lang) {
        return translate(type, Objects.toString(code), lang);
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
    public String translate(TranslationTypeEnum type, Integer code, String lang) {
        return translate(type.getType(), code, lang);
    }

    @Override
    public Map<Integer, String> translate(TranslationTypeEnum type, List<Integer> keys, String lang) {
        return translate(type.getType(), keys, lang);
    }
}
