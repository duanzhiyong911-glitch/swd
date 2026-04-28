package com.swd.ljdw.commons.service.translation;

import com.swd.ljdw.commons.constant.LangEnum;
import com.swd.ljdw.commons.constant.TranslationTypeEnum;

import java.util.List;
import java.util.Map;

/**
 * @author LSY
 * @since 2023/9/7
 */
public interface TranslationReader {
    Map<String,String> translate(TranslationTypeEnum typeEnum, List<String> codeList, LangEnum langEnum);
    Map<String,String> translate(String type, List<String> codeList, String lang);
}
