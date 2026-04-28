package com.swd.ljdw.alarm.service.impl;

import cn.hutool.core.bean.BeanUtil;
import com.swd.ljdw.alarm.entity.dto.mid.UserVo;
import com.swd.ljdw.alarm.entity.po.UserCarAlarmSwitch;
import com.swd.ljdw.alarm.entity.po.UserMsgPushRule;
import com.swd.ljdw.alarm.feign.UserService;
import com.swd.ljdw.alarm.mapper.core.UserMsgPushRuleMapper;
import com.swd.ljdw.alarm.service.UserCarAlarmSwitchService;
import com.swd.ljdw.alarm.service.UserMsgPushRuleService;
import com.swd.ljdw.alarm.util.JacksonUtils;
import com.swd.ljdw.alarm.util.RedisUtils;
import com.swd.ljdw.api.feign.user.RemoteDepartmentService;
import com.swd.ljdw.api.feign.user.RemoteEnterpriseService;
import com.swd.ljdw.api.pojo.user.department.RemoteDepartmentDto;
import com.swd.ljdw.api.pojo.user.enterprise.RemoteEnterprise;
import com.swd.ljdw.commons.constant.AlarmTypeEnum;
import com.swd.ljdw.commons.constant.BatchLimitConstant;
import com.swd.ljdw.commons.constant.FkIdType;
import com.swd.ljdw.commons.constant.RedisConstant;
import com.swd.ljdw.commons.pojo.CarAlarmType;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.pojo.User;
import com.swd.ljdw.commons.result.JsonResult;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import javax.annotation.PostConstruct;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;


@Slf4j
@Service
public class UserMsgPushRuleServiceImpl implements UserMsgPushRuleService {

    @Autowired
    private UserMsgPushRuleMapper userMsgPushRuleMapper;
    @Autowired
    private UserService userService;
    @Autowired
    private UserCarAlarmSwitchService userCarAlarmSwitchService;
    @Autowired
    private RedisUtils redisUtils;
    @Autowired
    private RemoteEnterpriseService remoteEnterpriseService;
    @Autowired
    private RemoteDepartmentService remoteDepartmentService;
    @PostConstruct
    public void init() {
        boolean hasKey = redisUtils.hasKey(RedisConstant.REDIS_TABLE_USERMSG_PUSHRULES);
        if (hasKey) {
            log.info("userMsgPushRules已经初始化至Redis");
            return;
        }

        log.info("初始化userMsgPushRules至Redis====>start");

        Long startRuleId = 0L;
        for (; ; ) {
            List<UserMsgPushRule> userMsgPushRuleList = userMsgPushRuleMapper.pageByStartRuleId(startRuleId, BatchLimitConstant.MAX_COUNT_3000);
            if (CollectionUtils.isEmpty(userMsgPushRuleList)) {
                break;
            }
            Map<String, Object> multipleHash = buildMultipleHash(userMsgPushRuleList);
            redisUtils.hmset(RedisConstant.REDIS_TABLE_USERMSG_PUSHRULES, multipleHash);
            startRuleId = userMsgPushRuleList.get(userMsgPushRuleList.size() - 1).getRuleId();
            log.info("初始化userMsgPushRules至Redis====>Ing 数量是=" + userMsgPushRuleList.size());
        }
        log.info("初始化userMsgPushRules至Redis====>End");
    }

    private Map<String, Object> buildMultipleHash(List<UserMsgPushRule> userMsgPushRuleList) {
        return userMsgPushRuleList.stream()
                .collect(Collectors.toMap(v -> RedisConstant.getUserMsgPushRulesField(v.getFkIdType(), v.getFkId()), JacksonUtils::getBeanToJson));
    }

    @Override
    public void insert(UserMsgPushRule pushRule) {
        userMsgPushRuleMapper.insert(pushRule);
        redisUtils.hset(RedisConstant.REDIS_TABLE_USERMSG_PUSHRULES, RedisConstant.getUserMsgPushRulesField(pushRule.getFkIdType(), pushRule.getFkId()), JacksonUtils.getBeanToJson(pushRule));
    }

    @Override
    public void editByUserId(UserMsgPushRule pushRule) {
        UserMsgPushRule pushRuleDB = userMsgPushRuleMapper.getByFkId(pushRule.getFkId(), pushRule.getFkIdType());
        if (pushRuleDB == null) {
            insert(pushRule);
        } else {
            updateByFkId(pushRule);
        }
    }

    @Override
    public void updateByFkId(UserMsgPushRule pushRule) {
        userMsgPushRuleMapper.updateByFkId(pushRule);
        redisUtils.hset(RedisConstant.REDIS_TABLE_USERMSG_PUSHRULES, RedisConstant.getUserMsgPushRulesField(pushRule.getFkIdType(), pushRule.getFkId()), JacksonUtils.getBeanToJson(pushRule));
    }

    @Override
//    @Transactional(rollbackFor = Exception.class)
    public void editMsgPush(TokenUser user, Boolean subAlarm, UserMsgPushRule pushRule, List<UserCarAlarmSwitch> pushSwitches) {
        if (subAlarm != null) {
            userService.updateSubAlarm(user, subAlarm);
        }
        editByUserId(pushRule);
        userCarAlarmSwitchService.editPushSwitchByUserId(pushSwitches);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void addDefaultMsgPush(UserVo user) {
        Long fkId = user.getUserId();
        Integer fkIdType = FkIdType.fromUserType(user.getUserType());
        UserMsgPushRule pushRule = new UserMsgPushRule();
        pushRule.setGeneratePush(true);
        pushRule.setEmailAddress("");
        pushRule.setPushUTCTimePeriod("16,16");
        pushRule.setClientPushFlag(true);
        pushRule.setFkId(fkId);
        pushRule.setLang(user.getLang());
        List<com.swd.ljdw.commons.pojo.CarAlarmType> alarmTypes = AlarmTypeEnum.getAlarmTypes();
        List<CarAlarmType> allConfigTypes = BeanUtil.copyToList(alarmTypes, CarAlarmType.class);
        List<UserCarAlarmSwitch> allSwitches = new ArrayList<>(allConfigTypes.size() + 1);
        for (CarAlarmType configType : allConfigTypes) {
            UserCarAlarmSwitch userCarAlarmSwitch = new UserCarAlarmSwitch();
            Integer alarmType = configType.getType();
            userCarAlarmSwitch.setIsOpen(configType.getIsOpen());
            //默认值
            userCarAlarmSwitch.setEmailOpen(false);
            //汽车金融开关默认关闭
            userCarAlarmSwitch.setFinanceOpen(false);
            userCarAlarmSwitch.setType(alarmType);
            userCarAlarmSwitch.setFkId(fkId);
            userCarAlarmSwitch.setFkIdType(fkIdType);
            userCarAlarmSwitch.setName(configType.getName());
            allSwitches.add(userCarAlarmSwitch);
        }

        allSwitches.sort(Comparator.comparingInt(UserCarAlarmSwitch::getType));
        editMsgPush(null, null, pushRule, allSwitches);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteMsgPush(long fkId){
        userMsgPushRuleMapper.deleteByUserId(fkId);
        userCarAlarmSwitchService.deleteByUserId(fkId);
    }

    @Override
    @Transactional()
    public void editMsgPushEnt(User subAlarmUser, UserMsgPushRule pushRuleView, List<UserCarAlarmSwitch> pushSwitches) {
        if (subAlarmUser != null) {
            //TODO 变成部门或者企业组织  加个包含下级的字段
            JsonResult<RemoteEnterprise> jsonResult = remoteEnterpriseService.getEnterpriseByEntId(subAlarmUser.getEntId());
            RemoteEnterprise byEntId = Optional.ofNullable(jsonResult)
                    .map(JsonResult::getData)
                    .orElse(null);
            RemoteDepartmentDto department = remoteDepartmentService.getDeptBrief(subAlarmUser.getEntId());
            if (byEntId != null){
                if (byEntId.getSubAlarm() == null || !byEntId.getSubAlarm().equals(subAlarmUser.getSubAlarm())){
                    remoteEnterpriseService.updateSubAlarm(subAlarmUser.getSubAlarm(),subAlarmUser.getEntId());
                }
            }else if(department != null){
                if (department.getSubAlarm() == null || !department.getSubAlarm().equals(subAlarmUser.getSubAlarm())){
                    remoteDepartmentService.updateSubAlarm(subAlarmUser.getSubAlarm(),subAlarmUser.getEntId());
                }
            }else {
                throw new NullPointerException();
            }
//            userDao.updateSubAlarm(subAlarmUser);
        }
        editByEntId(pushRuleView);
        userCarAlarmSwitchService.editPushSwitchByUserId(pushSwitches);
    }

    @Override
    public UserMsgPushRule getByFkId(Long fkId, Integer fkIdType) {
        String userMsgPushRulesField = RedisConstant.getUserMsgPushRulesField(fkIdType, fkId);
        String pushRuleStr = redisUtils.hget(RedisConstant.REDIS_TABLE_USERMSG_PUSHRULES, userMsgPushRulesField);
        UserMsgPushRule userMsgPushRuleDB;
        if (StringUtils.isNotBlank(pushRuleStr)) {
            userMsgPushRuleDB = JacksonUtils.getJsonToBean(pushRuleStr, UserMsgPushRule.class);
        } else {
            userMsgPushRuleDB = userMsgPushRuleMapper.getByFkId(fkId, fkIdType);
            if(Objects.nonNull(userMsgPushRuleDB)){
                redisUtils.hset(RedisConstant.REDIS_TABLE_USERMSG_PUSHRULES, userMsgPushRulesField, JacksonUtils.getBeanToJson(userMsgPushRuleDB));
            }
        }

        if (Objects.isNull(userMsgPushRuleDB)) {
            //构造默认值
            userMsgPushRuleDB = new UserMsgPushRule();
            userMsgPushRuleDB.setFkId(fkId);
            userMsgPushRuleDB.setFkIdType(fkIdType);
            userMsgPushRuleDB.setGeneratePush(true);
            userMsgPushRuleDB.setSubExpirePushFlag(false);
            userMsgPushRuleDB.setEmailPushFlag(false);
        }
        if (Objects.isNull(userMsgPushRuleDB.getClientPushFlag())) {
            userMsgPushRuleDB.setClientPushFlag(true);
        }
        return userMsgPushRuleDB;
    }

    @Override
    public List<UserMsgPushRule> getByEmployeeFkIds(List<Long> fkIds) {
        List<UserMsgPushRule> userMsgPushRules = userMsgPushRuleMapper.getByEmployeeFkIds(fkIds);
        Set<Long> existsFkIds = userMsgPushRules.stream().map(UserMsgPushRule::getFkId).collect(Collectors.toSet());
        fkIds.forEach(v -> {
            if (!existsFkIds.contains(v)) {
                UserMsgPushRule defaultRule = new UserMsgPushRule();
                defaultRule.setFkId(v);
                defaultRule.setFkIdType(FkIdType.EMPLOYEE);
                defaultRule.setGeneratePush(true);
                defaultRule.setSubExpirePushFlag(false);
                defaultRule.setEmailPushFlag(false);
                userMsgPushRules.add(defaultRule);
            }
        });
        userMsgPushRules.forEach(v -> {
            if (Objects.isNull(v.getClientPushFlag())) {
                v.setClientPushFlag(true);
            }
        });
        return userMsgPushRules;
    }

    public void editByEntId(UserMsgPushRule pushRule) {
        UserMsgPushRule pushRuleDB = userMsgPushRuleMapper.getByFkId(pushRule.getFkId(), pushRule.getFkIdType());
        if (pushRuleDB == null) {
            insert(pushRule);
        } else {
            updateByFkId(pushRule);
        }
    }
}
