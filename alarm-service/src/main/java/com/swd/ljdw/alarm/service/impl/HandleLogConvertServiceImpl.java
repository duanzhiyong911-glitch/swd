package com.swd.ljdw.alarm.service.impl;

import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import com.swd.ljdw.alarm.entity.dto.res.HandleLogTypeVo;
import com.swd.ljdw.alarm.enums.AlarmEventHandleResultEnum;
import com.swd.ljdw.alarm.enums.AlarmEventHandleTypeEnum;
import com.swd.ljdw.alarm.service.AbstractEventHandleLogConvertService;
import com.swd.ljdw.api.pojo.general.LanguageTransVo;
import com.swd.ljdw.api.pojo.general.RemoteGetLanguageByCodeReqDto;
import com.swd.ljdw.commons.constant.TabelHeadersTranscodeConstant;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * @author lrk
 * @date 2025/5/30
 */
@Service("handleLogConvertService")
public class HandleLogConvertServiceImpl extends AbstractEventHandleLogConvertService<HandleLogTypeVo> {

    @Override
    public void setClass() {
        this.clazz = HandleLogTypeVo.class;
    }

    @Override
    public String convert(String lang, Map<String, String> paramMap, String content) {
        HandleLogTypeVo logTypeVo = JSONObject.parseObject(content, clazz);
        List<Integer> transCodes = Lists.newArrayList(
                TabelHeadersTranscodeConstant.OPERATOR,
                TabelHeadersTranscodeConstant.SYSTEM,
                TabelHeadersTranscodeConstant.PROCESSING_WAY,
                TabelHeadersTranscodeConstant.PROCESSING_RESULTS,
                TabelHeadersTranscodeConstant.REMARKS,
                AlarmEventHandleTypeEnum.getTransCodeByType(logTypeVo.getHandleType()),
                AlarmEventHandleResultEnum.getTransCodeByType(logTypeVo.getHandleResult())
        );
        RemoteGetLanguageByCodeReqDto transReq = RemoteGetLanguageByCodeReqDto.builder().lang(lang).codes(transCodes).build();
        Map<Integer, String> transMap = remoteLanguageTransService.getLanguageByCodes(transReq).getData()
                .stream()
                .collect(Collectors.toMap(LanguageTransVo::getCode, LanguageTransVo::getTrans, (a, b) -> a));

        return transMap.get(TabelHeadersTranscodeConstant.OPERATOR) + ": "
                + logTypeVo.getUserName() + "\n"
                + transMap.get(TabelHeadersTranscodeConstant.PROCESSING_WAY) + ": "
                + transMap.get(AlarmEventHandleTypeEnum.getTransCodeByType(logTypeVo.getHandleType())) + "\n"
                + transMap.get(TabelHeadersTranscodeConstant.PROCESSING_RESULTS) + ": "
                + transMap.get(AlarmEventHandleResultEnum.getTransCodeByType(logTypeVo.getHandleResult())) + "\n"
                + transMap.get(TabelHeadersTranscodeConstant.REMARKS) + ": "
                + logTypeVo.getHandleRemark();
    }

    @Override
    public void afterPropertiesSet() throws Exception {
        setClass();
    }
}
