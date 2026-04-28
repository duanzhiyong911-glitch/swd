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

import java.util.ArrayList;
import java.util.List;

/**
 * 批量插入、更新定时任务结果
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class WorkVerifyListVo {

    private List<WorkVo> workVoList = new ArrayList<>();

    private Boolean flag;

    private String msg;

    private Integer total;

    public WorkVerifyListVo(List<WorkVo> workVoList, Boolean flag, ResultMsgEnum resultMsgEnum, Integer total, String lang) {
        this.workVoList = workVoList;
        this.flag = flag;
        LanguageService languageService = ApplicationContextUtils.getBean(LanguageService.class);
        RemoteGetLanguageByCodeReqDto reqDto = new RemoteGetLanguageByCodeReqDto();
        reqDto.setLang(lang);
        reqDto.setCodes(Lists.newArrayList(Integer.valueOf(resultMsgEnum.getCode())));
        LanguageTransVo languageByCode = languageService.getLanguageByCode(reqDto);
        this.msg = languageByCode.getTrans();
        this.total = total;
    }
}
