package com.swd.ljdw.general.service.impl;


import com.alibaba.fastjson.JSON;
import com.swd.ljdw.api.feign.alarm.RemoteCarAlarmService;
import com.swd.ljdw.api.pojo.alarm.api.CarAlarm;
import com.swd.ljdw.api.pojo.alarm.api.RemoteCarAlarm;
import com.swd.ljdw.api.pojo.device.RemoteCarResDto;
import com.swd.ljdw.api.pojo.device.RemoteCarsByDeptReqDto;
import com.swd.ljdw.commons.constant.PointTypeConstant;
import com.swd.ljdw.commons.constant.RedisConstant;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.commons.util.DateTimeUtil;
import com.swd.ljdw.commons.util.JsonResponseUtil;
import com.swd.ljdw.general.config.properties.TaobaoProperty;
import com.swd.ljdw.general.config.websocket.WebSocketSessionHolder;
import com.swd.ljdw.general.constant.taobao.TaobaoEventTypeConstant;
import com.swd.ljdw.general.entity.api.taobao.TrackDetail;
import com.swd.ljdw.general.entity.pojo.Position;
import com.swd.ljdw.general.feign.CarService;
import com.swd.ljdw.general.feign.PositionService;
import com.swd.ljdw.general.service.MapService;
import com.swd.ljdw.general.service.websocket.strategy.WebscoketConnectionAlarmMsgHandler;
import com.swd.ljdw.general.util.AlarmUtil;
import com.swd.ljdw.general.util.HistoryFilterUtil;
import com.swd.ljdw.general.util.openApi.TaobaoSignUtils;
import com.swd.ljdw.general.util.websocket.WebSocketUtils;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.MapUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

import javax.websocket.Session;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 推送告警未读消息
 */
@Component
@Slf4j
public class AlarmUnReadMsgServiceImpl {

    @Autowired
    private RedisServiceImpl redisService;
    @Autowired
    private RemoteCarAlarmService remoteCarAlarmService;

    /**
     * 推送告警未读消息
     */
    public void pushAlarmUnReadMsg(){
        Map<Long/**entId**/, Map<Integer/**sceneType**/, Map<Session, Map<String, Object>>>> sessionsAllOriginalSession = WebSocketSessionHolder.getSessionsAllOriginalSession();
        if (MapUtils.isEmpty(sessionsAllOriginalSession)){
            return;
        }
        for (Long entId : sessionsAllOriginalSession.keySet()) {
            Map<Integer/**sceneType**/, Map<Session, Map<String, Object>>> sceneTypeMap = sessionsAllOriginalSession.get(entId);
            if (MapUtils.isEmpty(sceneTypeMap)){
                continue;
            }
            for (Integer sceneType : sceneTypeMap.keySet()) {
                Map<Session, Map<String, Object>> sessionParamMap = sceneTypeMap.get(sceneType);
                if (MapUtils.isEmpty(sessionParamMap)){
                    continue;
                }
                for (Session session : sessionParamMap.keySet()) {
                    Map<String, Object> params = sessionParamMap.get(session);
                    if (!params.containsKey(WebscoketConnectionAlarmMsgHandler.FK_ID) &&
                            !params.containsKey(WebscoketConnectionAlarmMsgHandler.FK_TYPE)) {
                        continue;
                    }
                    Long fkId = (Long) params.get(WebscoketConnectionAlarmMsgHandler.FK_ID);
                    Integer fkType = (Integer) params.get(WebscoketConnectionAlarmMsgHandler.FK_TYPE);
                    String redisKey = RedisConstant.getAlarmUnReadKey(fkId, fkType);
                    String carAlarmStr = redisService.get(redisKey);
                    if(StringUtils.isNotBlank(carAlarmStr)){
                        CarAlarm carAlarm = JSON.parseObject(carAlarmStr, CarAlarm.class);
                        JsonResult<CarAlarm> data = JsonResponseUtil.succ(carAlarm);
                        WebSocketUtils.sendMessage(session, JSON.toJSONString(data));
                    } else {
                        RemoteCarAlarm carAlarm = remoteCarAlarmService.getOneNotReadForApi(fkId, fkType).getData();
                        if (carAlarm != null){
                            redisService.add(redisKey, JSON.toJSONString(carAlarm), 24 * 60 * 60);
                            JsonResult<RemoteCarAlarm> data = JsonResponseUtil.succ(carAlarm);
                            WebSocketUtils.sendMessage(session, JSON.toJSONString(data));
                        }
                    }
                }
            }
        }
    }
}
