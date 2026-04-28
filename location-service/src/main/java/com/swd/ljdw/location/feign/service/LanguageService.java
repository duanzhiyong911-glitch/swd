package com.swd.ljdw.location.feign.service;

import com.swd.ljdw.api.pojo.general.LanguageTransVo;
import com.swd.ljdw.api.pojo.general.RemoteGetLanguageByCodeReqDto;

import java.util.List;

/**
 * 翻译 LanguageTransService
 */
public interface LanguageService {

    void refreshCacheByCode(List<Integer> codeList);

    LanguageTransVo getLanguageByCode(RemoteGetLanguageByCodeReqDto reqDto);

    List<LanguageTransVo> getLanguageByCodes(RemoteGetLanguageByCodeReqDto reqDto);
}