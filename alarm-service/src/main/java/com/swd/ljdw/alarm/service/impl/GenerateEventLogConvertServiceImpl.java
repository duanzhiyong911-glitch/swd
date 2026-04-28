package com.swd.ljdw.alarm.service.impl;

import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import com.swd.ljdw.alarm.entity.dto.res.GenerateEventLogTypeVo;
import com.swd.ljdw.alarm.service.AbstractEventHandleLogConvertService;
import com.swd.ljdw.api.pojo.general.LanguageTransVo;
import com.swd.ljdw.api.pojo.general.RemoteGetLanguageByCodeReqDto;
import com.swd.ljdw.commons.constant.TabelHeadersTranscodeConstant;
import com.swd.ljdw.commons.enums.VideoAlarmTypeEnum;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 视频告警事件处理日志转换类
 *
 * @author lrk
 * @date 2025/5/29
 */
@Service("generateEventLogConvertService")
public class GenerateEventLogConvertServiceImpl extends AbstractEventHandleLogConvertService<GenerateEventLogTypeVo> {

    public static final String SPEED = "speed";
    public static final String SPEED_UNIT = "speedUnit";

    @Override
    public void setClass() {
        this.clazz = GenerateEventLogTypeVo.class;
    }

    @Override
    public String convert(String lang, Map<String, String> paramMap, String content) {
        GenerateEventLogTypeVo logTypeVo = JSONObject.parseObject(content, clazz);
        List<Integer> transCodes = Lists.newArrayList(
                TabelHeadersTranscodeConstant.EVENT_NAME,
                VideoAlarmTypeEnum.getTransCodeByAlarmType(logTypeVo.getAlarmType()),
                TabelHeadersTranscodeConstant.SPEED,
                TabelHeadersTranscodeConstant.OPERATOR,
                TabelHeadersTranscodeConstant.SYSTEM
        );
        RemoteGetLanguageByCodeReqDto transReq = RemoteGetLanguageByCodeReqDto.builder().lang(lang).codes(transCodes).build();
        Map<Integer, String> transMap = remoteLanguageTransService.getLanguageByCodes(transReq).getData()
                .stream()
                .collect(Collectors.toMap(LanguageTransVo::getCode, LanguageTransVo::getTrans, (a, b) -> a));

        return transMap.get(TabelHeadersTranscodeConstant.EVENT_NAME) + ": "
                + transMap.get(VideoAlarmTypeEnum.getTransCodeByAlarmType(logTypeVo.getAlarmType())) + "\n"
                + transMap.get(TabelHeadersTranscodeConstant.SPEED) + ": "
                + paramMap.get(SPEED) + paramMap.get(SPEED_UNIT) + "\n"
                + transMap.get(TabelHeadersTranscodeConstant.OPERATOR) + ": "
                + transMap.get(TabelHeadersTranscodeConstant.SYSTEM);
    }

    @Override
    public void afterPropertiesSet() throws Exception {
        setClass();
    }
}
