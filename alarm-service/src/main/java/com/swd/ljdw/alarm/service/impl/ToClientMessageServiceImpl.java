package com.swd.ljdw.alarm.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.text.StrPool;
import com.swd.ljdw.alarm.entity.dto.mid.ClientFriendsInvite;
import com.swd.ljdw.alarm.entity.dto.req.AlarmDetailDto;
import com.swd.ljdw.alarm.entity.dto.req.CarAlarmReqDto;
import com.swd.ljdw.alarm.entity.dto.req.ToClientCarAlarmReqDto;
import com.swd.ljdw.alarm.entity.dto.res.ToClientCarAlarmCountVo;
import com.swd.ljdw.alarm.entity.dto.res.ToClientCarAlarmVo;
import com.swd.ljdw.alarm.entity.dto.res.ToClientUserMsgVo;
import com.swd.ljdw.alarm.entity.po.CarAlarm;
import com.swd.ljdw.alarm.entity.po.ToClientUser;
import com.swd.ljdw.alarm.entity.po.UserMsg;
import com.swd.ljdw.alarm.service.*;
import com.swd.ljdw.alarm.util.BeanUtil;
import com.swd.ljdw.alarm.util.StringUtil;
import com.swd.ljdw.commons.constant.MapConstant;
import com.swd.ljdw.commons.constant.UserConstant;
import com.swd.ljdw.commons.pojo.TokenUser;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * @Description C端APP-消息
 * @Author ZCone
 * @Since 2022/11/12 11:13
 */
@Service
public class ToClientMessageServiceImpl implements ToClientMessageService {

    @Autowired
    private CarAlarmService carAlarmService;
    @Autowired
    private UserMsgService userMsgService;
    @Autowired
    private ClientFriendsInviteService clientFriendsInviteService;
    @Autowired
    private ToClientUserCarBoundService toClientUserCarBoundService;

    @Override
    public ToClientCarAlarmCountVo getAlarmAndTypeCount(AlarmDetailDto req, TokenUser user) {
        req.setMapType(req.getMapType() == null ? MapConstant.MAP_BAIDU : req.getMapType());
        if (Objects.equals(user.getUserType(), UserConstant.ACCOUNT_CLIENT_USER)) {
            List<Long> carIdsByUserId = toClientUserCarBoundService.getCarIdsByUserId(user.getUserId());
            req.setBoundCarIds(CollUtil.join(carIdsByUserId, StrPool.COMMA));
        }
        Map<String, Object> result = carAlarmService.getByCarIdCount(user, req);
        ToClientCarAlarmCountVo carAlarmCountVo = new ToClientCarAlarmCountVo();
        carAlarmCountVo.setTotalCount(result.isEmpty() ? 0L : Long.parseLong(result.get("totalCount").toString()));
        carAlarmCountVo.setAlarmTypeCount(result.isEmpty() ? 0L : Long.parseLong(result.get("alarmTypeCount").toString()));
        return carAlarmCountVo;
    }

    @Override
    public List<ToClientCarAlarmVo> getNotReadList(ToClientCarAlarmReqDto params, ToClientUser toClientUser) {
        if (StringUtil.isBlank(params.getAlarmTypes())) {
            params.setAlarmTypes(null);
        }
        params.setUserId(toClientUser.getUserId());
        params.setUserType(toClientUser.getUserType());
        CarAlarmReqDto carAlarmReqVO = BeanUtil.copyToEntity(params, CarAlarmReqDto.class);
        List<Long> carIdsByUserId = toClientUserCarBoundService.getCarIdsByUserId(toClientUser.getUserId());
        String join = CollUtil.join(carIdsByUserId, StrPool.COMMA);
        carAlarmReqVO.setBoundCarIds(join);
        List<CarAlarm> carAlarms = carAlarmService.getNotReadList(carAlarmReqVO);
        return BeanUtil.copyToList(carAlarms,ToClientCarAlarmVo.class);
    }

    @Override
    public ToClientUserMsgVo getTop1UnRead(ToClientUser toClientUser) {
        ToClientUserMsgVo toClientUserMsgVo=new ToClientUserMsgVo();
        //1： 指令消息
        UserMsg userMsgOrder = userMsgService.getTop1UnReadByParam(toClientUser.getUserType(),toClientUser.getUserId(),1);

        toClientUserMsgVo.setOrderMsg(userMsgOrder == null ? Boolean.FALSE : Boolean.TRUE);
        /**录音消息*/
        UserMsg userMsgVoice = userMsgService.getTop1UnReadByParam(toClientUser.getUserType(),toClientUser.getUserId(),2);
        toClientUserMsgVo.setVoiceMsg(userMsgVoice == null ? Boolean.FALSE : Boolean.TRUE);

        /**查询最新一条的告警*/
        CarAlarm carAlarm = carAlarmService.getTop1UnReadByParam(toClientUser.getUserType(),toClientUser.getUserId());
        toClientUserMsgVo.setAlarmMsg(carAlarm == null ? Boolean.FALSE : Boolean.TRUE);

        /**好友消息*/
        ClientFriendsInvite invite = clientFriendsInviteService.getByUserId(toClientUser.getUserId());
        toClientUserMsgVo.setFriendsMsg(invite == null ? Boolean.FALSE : Boolean.TRUE);
        return toClientUserMsgVo;
    }
}
