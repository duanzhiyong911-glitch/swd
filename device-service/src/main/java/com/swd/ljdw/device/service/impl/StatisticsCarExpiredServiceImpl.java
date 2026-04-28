package com.swd.ljdw.device.service.impl;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import com.swd.ljdw.api.feign.alarm.RemoteUserMsgPushRuleService;
import com.swd.ljdw.api.helper.MsgPushHelper;
import com.swd.ljdw.api.pojo.alarm.RemoteUserPushInfoVo;
import com.swd.ljdw.api.pojo.alarm.UserIdDto;
import com.swd.ljdw.api.pojo.alarm.UserMsgPushRuleDto;
import com.swd.ljdw.commons.constant.BatchLimitConstant;
import com.swd.ljdw.commons.constant.CarConstant;
import com.swd.ljdw.commons.constant.EmailChannelConstant;
import com.swd.ljdw.commons.constant.EmailTypeConstant;
import com.swd.ljdw.commons.constant.FkIdType;
import com.swd.ljdw.commons.constant.MsgPushParamConstant;
import com.swd.ljdw.commons.constant.MsgPushTransConstant;
import com.swd.ljdw.commons.constant.MsgPushTypeConstant;
import com.swd.ljdw.commons.constant.RocketMQConstant;
import com.swd.ljdw.commons.pojo.AppPush;
import com.swd.ljdw.commons.pojo.AppPushMsgDto;
import com.swd.ljdw.commons.pojo.EmailPushDto;
import com.swd.ljdw.commons.pojo.sync.EnterpriseJoin;
import com.swd.ljdw.commons.sync.enterprise.mapper.EnterpriseJoinMapper;
import com.swd.ljdw.commons.util.DateTimeUtil;
import com.swd.ljdw.commons.util.ShardingIdHandlerUtil;
import com.swd.ljdw.commons.util.UserPushInfoUtils;
import com.swd.ljdw.device.constant.UserMsgDigestKindConstant;
import com.swd.ljdw.device.entity.dto.CarDto;
import com.swd.ljdw.device.entity.dto.mid.UserMsgDigestDto;
import com.swd.ljdw.device.entity.dto.res.ExpireMsgResDto;
import com.swd.ljdw.device.entity.po.ExpirePool;
import com.swd.ljdw.device.feign.UserMsgDigestService;
import com.swd.ljdw.device.feign.UserService;
import com.swd.ljdw.device.service.CarService;
import com.swd.ljdw.device.service.ExpireMsgService;
import com.swd.ljdw.device.service.ExpirePoolService;
import com.swd.ljdw.device.service.StatisticsCarExpiredService;
import com.swd.ljdw.device.service.mq.MQProducer;
import com.swd.ljdw.device.util.StringUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.collections4.MapUtils;
import org.apache.commons.lang3.BooleanUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;

/**
 * @author lrk
 * @date 2025/11/3
 */
@Slf4j
@Service
public class StatisticsCarExpiredServiceImpl implements StatisticsCarExpiredService {

    @Autowired
    private CarService carService;
    @Autowired
    private ExpirePoolService expirePoolService;
    @Autowired
    private UserService userService;
    @Autowired
    private ExpireMsgService expireMsgService;
    @Autowired
    private RemoteUserMsgPushRuleService remoteUserMsgPushRuleService;
    @Autowired
    private UserMsgDigestService userMsgDigestService;
    @Autowired(required = false)
    private MsgPushHelper msgPushHelper;
    @Autowired
    private MQProducer mqProducer;
    @Autowired
    private EnterpriseJoinMapper enterpriseJoinMapper;

    @Override
    public void statisticsCarExpired() {
        String nowTimeStr = DateTimeUtil.getNowTime();
        Date nowTime = new Date();
        updateExpirePool(nowTimeStr, nowTime);
        statistics(nowTimeStr);
    }

    /**
     * 执行统计，发送提醒
     */
    private void statistics(String nowTimeStr) {
        long startTime = System.currentTimeMillis();
        log.info("开始执行到期提醒统计，发送提醒");

        // 从企业切入，分别统计出包含下级、不包含下级的结果，然后查询出成员，根据成员的设置直接应用结果即可
        Long lastEntId = null;
        for (; ; ) {
            List<EnterpriseJoin> enterpriseJoins = enterpriseJoinMapper.pageByStartEntId(lastEntId, BatchLimitConstant.MAX_COUNT_1000);
            if (CollectionUtils.isEmpty(enterpriseJoins)) {
                break;
            }

            for (EnterpriseJoin enterprise : enterpriseJoins) {
                // 预先统计包含、不包含下级
                UserMsgDigestDto userMsgDigestIncludeSub = saveExpireMsgAndBuildUserMsgDigest(true, enterprise, nowTimeStr);
                UserMsgDigestDto userMsgDigestExcludeSub = saveExpireMsgAndBuildUserMsgDigest(false, enterprise, nowTimeStr);

                // 遍历成员，进行通知
                handleEmployee(userMsgDigestIncludeSub, userMsgDigestExcludeSub, enterprise);
                log.info("完成执行到期提醒统计，企业：[{}]", JSONObject.toJSONString(enterprise));
            }
            lastEntId = enterpriseJoins.get(enterpriseJoins.size() - 1).getEntId();
        }

        log.info("完成执行到期提醒统计，发送提醒，耗时：[{}]", System.currentTimeMillis() - startTime);
    }

    private void handleEmployee(UserMsgDigestDto userMsgDigestIncludeSub, UserMsgDigestDto userMsgDigestExcludeSub, EnterpriseJoin enterprise) {
        List<Long> employeeList = userService.getAllEmployeeIdByEnt(enterprise.getEntId());
        if (CollectionUtils.isEmpty(employeeList)) {
            return;
        }

        // 设置fkId、fkIdType，保存usermsgdigest，app推送、邮箱推送
        for (List<Long> batchEmployees : Lists.partition(employeeList, BatchLimitConstant.MAX_COUNT_1000)) {
            UserIdDto userIdDto = new UserIdDto();
            userIdDto.setEmpIds(batchEmployees);
            List<UserMsgPushRuleDto> userMsgPushRuleDtos = remoteUserMsgPushRuleService.getByEmployeeFkIds(userIdDto).getData();
            List<UserMsgDigestDto> userMsgDigestDtos = generateUserMsgDigests(userMsgDigestIncludeSub, userMsgDigestExcludeSub, userMsgPushRuleDtos);

            if (CollectionUtils.isEmpty(userMsgDigestDtos)) {
                continue;
            }

            userMsgDigestDtos.forEach(v -> userMsgDigestService.insert(v));
            push2AppAndEmail(userMsgDigestDtos);
        }
    }

    private void push2AppAndEmail(List<UserMsgDigestDto> userMsgDigestDtos) {
        userMsgDigestDtos.forEach(this::sendExpireEmail);

        Map<String, List<AppPush>> key2AppPushs = msgPushHelper.getKey2AppPush(userMsgDigestDtos);
        if (MapUtils.isEmpty(key2AppPushs)) {
            return;
        }
        Map<String, RemoteUserPushInfoVo> key2PushInfo = msgPushHelper.getKey2PushInfo(userMsgDigestDtos);
        userMsgDigestDtos.forEach(v -> {
            List<AppPush> appPushs = key2AppPushs.get(UserPushInfoUtils.joinFkIdAndFkIdType(v.getFkId(), v.getFkIdType()));
            if (CollectionUtils.isEmpty(appPushs)) {
                return;
            }

            RemoteUserPushInfoVo userPushInfoVo = key2PushInfo.get(UserPushInfoUtils.joinFkIdAndFkIdType(v.getFkId(), v.getFkIdType()));
            appPushs.forEach(appPush -> msgPushHelper.sendAppIfSiteMsgPushOpen(userPushInfoVo, () -> buildAppPushMsg(v, userPushInfoVo, appPush)));
        });
    }

    private void sendExpireEmail(UserMsgDigestDto userMsgDigestDto) {
        UserMsgPushRuleDto userMsgPushRuleDto = remoteUserMsgPushRuleService.getByFkIdAndFkIdType(userMsgDigestDto.getFkId(), userMsgDigestDto.getFkIdType()).getData();
        if (BooleanUtils.isNotTrue(userMsgPushRuleDto.getEmailPushFlag()) || StringUtils.isBlank(userMsgPushRuleDto.getEmailAddress())) {
            log.info("用户未开启邮件推送或者未设置邮箱，不推送到期提醒邮件，userMsgPushRuleDto：[{}]", JSONObject.toJSONString(userMsgPushRuleDto));
            return;
        }
        Integer contentTransCode = userMsgDigestDto.getMinorKind() == 1 ? MsgPushTransConstant.CODE_101014 : MsgPushTransConstant.CODE_101015;
        Map<Integer, String> transMap = msgPushHelper.getTransMap(userMsgPushRuleDto.getLang(),
                Lists.newArrayList(MsgPushTransConstant.CODE_101012, MsgPushTransConstant.CODE_101013, contentTransCode, MsgPushTransConstant.CODE_101016));

        Map<String, Object> extParam = new HashMap<>();
        extParam.put(MsgPushParamConstant.DETAIL_ID, userMsgDigestDto.getDetailId());
        extParam.put(MsgPushParamConstant.LANG, userMsgPushRuleDto.getLang());
        String title = transMap.get(MsgPushTransConstant.CODE_101012);
        String emailContent = buildExpireEmailContent(userMsgDigestDto, transMap, contentTransCode);
        EmailPushDto emailPushDto = EmailPushDto.builder()
                .subject(title)
                .context(emailContent)
                .recipients(userMsgPushRuleDto.getEmailAddress())
                .messageType(EmailTypeConstant.EXPIRE_EMAIL)
                .extParam(extParam)
                .channel(EmailChannelConstant.COMMON)
                .build();
        mqProducer.send(RocketMQConstant.TOPIC_EMAIL_PUSH, JSON.toJSONString(emailPushDto));
    }

    private String buildExpireEmailContent(UserMsgDigestDto userMsgDigestDto, Map<Integer, String> transMap, Integer contentTransCode) {
        return transMap.get(MsgPushTransConstant.CODE_101013)
                + "<br><br>   "
                + transMap.get(contentTransCode).replace(MsgPushTransConstant.PLACEHOLDER, userMsgDigestDto.getTitle())
                + "<br><br>   "
                + transMap.get(MsgPushTransConstant.CODE_101016);
    }

    private AppPushMsgDto buildAppPushMsg(UserMsgDigestDto userMsgDigestDto, RemoteUserPushInfoVo userPushInfoVo, AppPush appPush) {
        // minorKind为1是已过期，2是即将过期
        Integer contentTransCode = userMsgDigestDto.getMinorKind() == 1 ? MsgPushTransConstant.CODE_101010 : MsgPushTransConstant.CODE_101011;
        Map<Integer, String> transMap = msgPushHelper.getTransMap(appPush.getLang(), Lists.newArrayList(MsgPushTransConstant.CODE_101012, contentTransCode));

        JSONObject param = new JSONObject();
        param.put(MsgPushParamConstant.MSG, MsgPushTypeConstant.EXPIRE_MESSAGE_PUSH);

        String content = transMap.get(contentTransCode).replace(MsgPushTransConstant.PLACEHOLDER, userMsgDigestDto.getTitle());
        return AppPushMsgDto.builder()
                .clientType(appPush.getClientType())
                .registrationId(appPush.getClientId())
                .msgTitle(transMap.get(MsgPushTransConstant.CODE_101012))
                .msgContent(content)
                .alertContent(content)
                .extrasParams(param.toJSONString())
                .extrasParamMap(param)
                .ring(userPushInfoVo.getRing())
                .disturb(userPushInfoVo.getDisturb())
                .pushType(appPush.getPushType())
                .build();
    }

    private List<UserMsgDigestDto> generateUserMsgDigests(UserMsgDigestDto userMsgDigestIncludeSub, UserMsgDigestDto userMsgDigestExcludeSub, List<UserMsgPushRuleDto> userMsgPushRuleDtos) {
        return userMsgPushRuleDtos.stream()
                .map(v -> {
                    // 判断是否接收下级过期提醒
                    UserMsgDigestDto ret = new UserMsgDigestDto();
                    if (BooleanUtils.isTrue(v.getSubExpirePushFlag())) {
                        if (Objects.isNull(userMsgDigestIncludeSub)) {
                            return null;
                        }
                        BeanUtils.copyProperties(userMsgDigestIncludeSub, ret);
                    } else {
                        if (Objects.isNull(userMsgDigestExcludeSub)) {
                            return null;
                        }
                        BeanUtils.copyProperties(userMsgDigestExcludeSub, ret);
                    }
                    ret.setFkId(v.getFkId());
                    ret.setFkIdType(FkIdType.EMPLOYEE);
                    ret.setDigestId(ShardingIdHandlerUtil.genUserMsgDigestId(v.getFkId(), ret.getFkIdType(), UserMsgDigestKindConstant.CAR_EXPIRE_REMIND));
                    return ret;
                })
                .filter(Objects::nonNull)
                .collect(Collectors.toList());
    }

    private UserMsgDigestDto saveExpireMsgAndBuildUserMsgDigest(boolean includeSub, EnterpriseJoin enterprise, String updateTime) {
        return innerSaveExpireMsgAndBuildUserMsgDigest(enterprise.getEntId(), BooleanUtils.isTrue(includeSub) ? enterprise.getParentLink() : null, updateTime);
    }

    private UserMsgDigestDto innerSaveExpireMsgAndBuildUserMsgDigest(Long entId, String parentLink, String updateTime) {
        // 判断是否有处于通知天数的
        if (BooleanUtils.isNotTrue(expirePoolService.existsInCarExpireDays(entId, parentLink, updateTime, CarConstant.CAR_EXPIRE_DAYS))) {
            return null;
        }

        int pageIndex = 1;
        // 即将过期
        AtomicInteger expiring = new AtomicInteger();
        // 已经过期
        AtomicInteger alreadyExpire = new AtomicInteger();
        String detailId = UserMsgDigestKindConstant.CAR_EXPIRE_REMIND + "-" + StringUtil.getSimpleUUID();
        String utcNowTime = DateTimeUtil.getUTCNowTime();
        // 遍历今天的expirepool，统计即将到期数、已到期数，保存expiremsg
        for (; ; pageIndex++) {
            List<ExpirePool> expirePools = expirePoolService.pageListByEntAndUpdateTime(entId, parentLink, updateTime,
                    pageIndex, BatchLimitConstant.MAX_COUNT_1000, CarConstant.CAR_EXPIRE_DAYS);
            if (CollectionUtils.isEmpty(expirePools)) {
                break;
            }

            expirePools.forEach(v -> {
                if (v.getExpireDay() >= 0 && v.getExpireDay() <= CarConstant.SOON_EXPIRING_DAY) {
                    expiring.getAndIncrement();
                } else if (v.getExpireDay() < 0) {
                    alreadyExpire.getAndIncrement();
                }
            });

            saveExpireMsg(detailId, expirePools, utcNowTime);
        }

        // 返回一个公共的UserMsgDigestDto
        UserMsgDigestDto userMsgDigestDto = new UserMsgDigestDto();
        userMsgDigestDto.setTitle(alreadyExpire.get() > 0 ? String.valueOf(alreadyExpire.get()) : String.valueOf(expiring.get()));
        userMsgDigestDto.setCreateUTCTime(utcNowTime);
        userMsgDigestDto.setReadFlag(Boolean.FALSE);
        userMsgDigestDto.setPrimaryKind(UserMsgDigestKindConstant.CAR_EXPIRE_REMIND);
        userMsgDigestDto.setMinorKind(alreadyExpire.get() > 0 ? 1 : 2);
        userMsgDigestDto.setDetailId(detailId);
        userMsgDigestDto.setExData(String.format("expiring=%d;expire=%d", expiring.get(), alreadyExpire.get()));
        return userMsgDigestDto;
    }

    private void saveExpireMsg(String detailId, List<ExpirePool> expirePools, String utcNowTime) {
        List<ExpireMsgResDto> expireMsgResDtos = expirePools.stream()
                .map(v -> new ExpireMsgResDto(v.getCarId(), v.getExpireDay(), v.getCustomExpireTime(),
                        v.getServiceTime(), utcNowTime, detailId))
                .collect(Collectors.toList());
        expireMsgService.insertBatch(expireMsgResDtos);
    }

    /**
     * 更新texpirepool
     */
    private void updateExpirePool(String nowTimeStr, Date nowTime) {
        long startTime = System.currentTimeMillis();
        long total = 0L;
        log.info("开始更新ExpirePool");

        int pageIndex = 1;
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");

        // 遍历，查询出设备更新texpirepool
        for (; ; pageIndex++) {
            List<CarDto> carDtos = carService.getRecentExpireByEntIdIncludeSubAndExcludeNoRenewal(1L,
                    "1.", pageIndex, BatchLimitConstant.MAX_COUNT_1000);
            if (CollectionUtils.isEmpty(carDtos)) {
                break;
            }

            List<ExpirePool> expirePools = generateExpirePools(carDtos, sdf, nowTime, nowTimeStr);
            expirePoolService.addOrUpdateBatchNew(expirePools);
            total += expirePools.size();
        }

        log.info("完成更新ExpirePool，总数：[{}]，耗时：[{}] ms", total, System.currentTimeMillis() - startTime);
    }

    private List<ExpirePool> generateExpirePools(List<CarDto> carDtos, SimpleDateFormat sdf, Date nowTime, String nowTimeStr) {
        return carDtos.stream()
                .map(v -> {
                    int diffDay = (int) DateTimeUtil.diffDaysByMinDay(sdf, nowTime, v.getCustomExpireTime(), v.getServiceTime());
                    return new ExpirePool(v.getCarId(), v.getImei(), diffDay, nowTimeStr, v.getCustomExpireTime(), v.getServiceTime());
                }).collect(Collectors.toList());
    }
}
