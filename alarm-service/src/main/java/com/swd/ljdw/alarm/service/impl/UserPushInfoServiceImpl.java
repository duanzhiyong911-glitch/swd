package com.swd.ljdw.alarm.service.impl;

import com.swd.ljdw.alarm.constant.AppAlarmSwitch;
import com.swd.ljdw.alarm.convertor.UserPushInfoConvertor;
import com.swd.ljdw.alarm.entity.dto.req.PushInfoDto;
import com.swd.ljdw.alarm.entity.dto.res.PushInfoVo;
import com.swd.ljdw.alarm.entity.po.UserCarAlarmSwitch;
import com.swd.ljdw.alarm.entity.po.UserMsgPushRule;
import com.swd.ljdw.alarm.entity.po.UserPushInfo;
import com.swd.ljdw.alarm.feign.UserService;
import com.swd.ljdw.alarm.mapper.core.UserPushInfoMapper;
import com.swd.ljdw.alarm.service.UserCarAlarmSwitchService;
import com.swd.ljdw.alarm.service.UserMsgPushRuleService;
import com.swd.ljdw.alarm.service.UserPushInfoService;
import com.swd.ljdw.alarm.util.DateTimeUtil;
import com.swd.ljdw.api.pojo.alarm.GetByPushTypeDto;
import com.swd.ljdw.api.pojo.user.employee.RemoteEmployeeBriefInfoDto;
import com.swd.ljdw.commons.constant.FkIdType;
import com.swd.ljdw.commons.constant.UserConstant;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.util.UserUtils;
import io.seata.spring.annotation.GlobalTransactional;
import org.apache.commons.lang3.BooleanUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Objects;

/**
 * @author LSY
 * @since 2022/2/8
 */
@Service
public class UserPushInfoServiceImpl implements UserPushInfoService {

    @Autowired
    private UserPushInfoMapper userPushInfoMapper;

    @Autowired
    private UserCarAlarmSwitchService userCarAlarmSwitchService;
    @Autowired
    private UserService userService;
    @Autowired
    private UserMsgPushRuleService userMsgPushRuleService;

    @Override
    public PushInfoVo getPushInfo(TokenUser user) {
        long fkId = user.getUserId();
        Integer fkIdType = FkIdType.fromUserType(user.getUserType());
        UserPushInfo pushInfo = userPushInfoMapper.getPushInfo(fkIdType, fkId);
        if (Objects.isNull(pushInfo)) {
            pushInfo = new UserPushInfo();
            setDefaultValue(pushInfo);
        }
        PushInfoVo pushInfoVo = new PushInfoVo();
        BeanUtils.copyProperties(pushInfo, pushInfoVo);
        /* 获取打开的告警数量*/
        List<UserCarAlarmSwitch> userCarAlarmSwitchList = userCarAlarmSwitchService.getByUser(fkIdType, fkId);
        int offCount=0;
        for(UserCarAlarmSwitch cas:userCarAlarmSwitchList){
            if (Objects.isNull(cas)) {
                continue;
            }
            /* 风控用户判断*/
            if(Objects.equals(user.getUserType(), UserConstant.ACCOUNT_FK)){
                if(AppAlarmSwitch.FKAlarmSwitchMap.containsKey(cas.getType()) && !cas.getIsOpen()){
                    offCount++;
                }
            }else{
                if(AppAlarmSwitch.alarmSwitchMap.containsKey(cas.getType()) && !cas.getIsOpen()){
                    offCount++;
                }
            }
        }

        pushInfoVo.setOnCount(AppAlarmSwitch.alarmSwitchMap.size()-offCount);

        // 下级到期提醒推送开关
        UserMsgPushRule userMsgPushRule = userMsgPushRuleService.getByFkId(fkId, fkIdType);
        pushInfoVo.setSubExpirePushFlag(BooleanUtils.isTrue(userMsgPushRule.getSubExpirePushFlag()) ? 1 : 0);

        // 下级报警推送开关
        if (!UserUtils.singleDevice(user)) {
            RemoteEmployeeBriefInfoDto employee = userService.getEmployee(user.getUserId());
            pushInfoVo.setSubAlarmFlag(employee.getSubAlarm());
        }

        return pushInfoVo;
    }

    @Override
    @GlobalTransactional
    public void updatePushInfo(UserPushInfo userPushInfo, TokenUser user) {
        userPushInfo.setUpdateTime(DateTimeUtil.getNowTime());
        userPushInfoMapper.insertOrUpdate(userPushInfo);
        if (Objects.nonNull(userPushInfo.getSubExpirePushFlag())) {
            UserMsgPushRule userMsgPushRule = userMsgPushRuleService.getByFkId(userPushInfo.getFkId(), userPushInfo.getFkIdType());
            userMsgPushRule.setSubExpirePushFlag(Objects.equals(1, userPushInfo.getSubExpirePushFlag()));
            userMsgPushRuleService.updateByFkId(userMsgPushRule);
        }
        if (Objects.nonNull(userPushInfo.getSubAlarmFlag()) && !UserUtils.singleDevice(user)) {
            userService.updateSubAlarm(user, Objects.equals(userPushInfo.getSubAlarmFlag(), 1));
        }
    }

    @Override
    public void updatePushInfo(PushInfoDto pushInfoVo, TokenUser user) {
        UserPushInfo userPushInfo = UserPushInfoConvertor.INSTANCE.fromDto(pushInfoVo);
        userPushInfo.setFkId(user.getUserId());
        userPushInfo.setFkIdType(FkIdType.fromUserType(user.getUserType()));
        updatePushInfo(userPushInfo, user);
    }

    @Override
    public UserPushInfo getPushInfo(Integer fkIdType, Long fkId) {
        UserPushInfo pushInfo = userPushInfoMapper.getPushInfo(fkIdType, fkId);
        if (Objects.isNull(pushInfo)) {
            pushInfo = new UserPushInfo();
            setDefaultValue(pushInfo);
        }
        return pushInfo;
    }

    private void setDefaultValue(UserPushInfo pushInfo) {
        pushInfo.setIsOpen(true);
        pushInfo.setRing(0);
        pushInfo.setDisturb(true);
        pushInfo.setAlarmNotify(0);
        pushInfo.setOrderNotify(0);
        pushInfo.setVoiceNotify(0);
        pushInfo.setOffLineNotify(1);
        pushInfo.setSiteMsgPushFlag(0);
    }

    @Override
    public List<UserPushInfo> getPushInfos(List<GetByPushTypeDto> pushTypeDtos) {
        List<UserPushInfo> userPushInfos = userPushInfoMapper.getPushInfos(pushTypeDtos);
        pushTypeDtos.forEach(v -> {
            boolean exist = userPushInfos.stream()
                    .anyMatch(w -> Objects.equals(v.getFkId(), w.getFkId()) && Objects.equals(v.getFkIdType(), w.getFkIdType()));
            if (!exist) {
                userPushInfos.add(buildUserPushInfo(v));
            }
        });
        return userPushInfos;
    }

    private UserPushInfo buildUserPushInfo(GetByPushTypeDto pushTypeDto) {
        UserPushInfo pushInfo = new UserPushInfo();
        pushInfo.setFkId(pushTypeDto.getFkId());
        pushInfo.setFkIdType(pushTypeDto.getFkIdType());
        setDefaultValue(pushInfo);
        return pushInfo;
    }
}
