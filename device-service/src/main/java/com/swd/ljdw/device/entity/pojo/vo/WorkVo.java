package com.swd.ljdw.device.entity.pojo.vo;

import com.google.common.collect.Lists;
import com.swd.ljdw.api.pojo.general.LanguageTransVo;
import com.swd.ljdw.api.pojo.general.RemoteGetLanguageByCodeReqDto;
import com.swd.ljdw.base.core.util.ApplicationContextUtils;
import com.swd.ljdw.device.enums.ResultMsgEnum;
import com.swd.ljdw.device.service.LanguageService;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 插入、更新定时任务的结果
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class WorkVo {
    private String imei;

    private String msg;

    private Boolean flag;

    public WorkVo(String imei, ResultMsgEnum resultMsgEnum, Boolean flag, String lang) {
        this.imei = imei;
        LanguageService languageService = ApplicationContextUtils.getBean(LanguageService.class);
        RemoteGetLanguageByCodeReqDto reqDto = new RemoteGetLanguageByCodeReqDto();
        reqDto.setLang(lang);
        reqDto.setCodes(Lists.newArrayList(Integer.valueOf(resultMsgEnum.getCode())));
        LanguageTransVo languageByCode = languageService.getLanguageByCode(reqDto);
        this.msg = languageByCode.getTrans();
        this.flag = flag;
    }
}
