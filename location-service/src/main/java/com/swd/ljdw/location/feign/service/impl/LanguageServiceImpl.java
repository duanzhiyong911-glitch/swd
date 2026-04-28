package com.swd.ljdw.location.feign.service.impl;

import com.swd.ljdw.api.feign.general.RemoteLanguageTransService;
import com.swd.ljdw.api.pojo.general.LanguageTransVo;
import com.swd.ljdw.api.pojo.general.RemoteGetLanguageByCodeReqDto;
import com.swd.ljdw.base.core.exception.BaseException;
import com.swd.ljdw.commons.enums.DetailedErrorType;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.location.feign.service.LanguageService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class LanguageServiceImpl implements LanguageService {

    @Autowired
    private RemoteLanguageTransService remoteLanguageTransService;

    @Override
    public void refreshCacheByCode(List<Integer> codeList) {
        remoteLanguageTransService.refreshCacheByCode(codeList);
    }

    @Override
    public LanguageTransVo getLanguageByCode(RemoteGetLanguageByCodeReqDto reqDto) {
        JsonResult<LanguageTransVo> jsonResult = remoteLanguageTransService.getLanguageByCode(reqDto);
        return Optional.ofNullable(jsonResult)
                .map(JsonResult::getData)
                .orElseThrow(()->new BaseException(DetailedErrorType.BUSINESS_DATA_NOT_EXISTS));
    }

    @Override
    public List<LanguageTransVo> getLanguageByCodes(RemoteGetLanguageByCodeReqDto reqDto) {
        JsonResult<List<LanguageTransVo>> jsonResult = remoteLanguageTransService.getLanguageByCodes(reqDto);
        return Optional.ofNullable(jsonResult)
                .map(JsonResult::getData)
                .orElseThrow(()->new BaseException(DetailedErrorType.BUSINESS_DATA_NOT_EXISTS));
    }



}
