package com.swd.ljdw.general.service;

import com.swd.ljdw.general.entity.dto.mid.LangTransDto;
import com.swd.ljdw.general.entity.dto.req.LanguageTransDto;
import com.swd.ljdw.general.entity.po.LanguageTrans;

import java.util.List;

/**
 * @author LSY
 * @since 2023/9/8
 */
public interface TranslationWriter {
    void save(LanguageTransDto languageTrans);

    void delete(String type, Integer code);

    void refreshCacheByLang(String lang, List<LangTransDto> langTransDtoList);

    void refreshCacheByCode(List<LanguageTrans> languageTransList);

}
