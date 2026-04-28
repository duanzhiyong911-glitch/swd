package com.swd.ljdw.device.service.impl;

import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import com.swd.ljdw.api.constant.UserMsgDigestKindConstant;
import com.swd.ljdw.api.feign.user.RemoteEmployeeService;
import com.swd.ljdw.api.feign.user.RemoteUserMsgDigestService;
import com.swd.ljdw.api.helper.MsgPushHelper;
import com.swd.ljdw.api.pojo.alarm.RemoteUserPushInfoVo;
import com.swd.ljdw.api.pojo.device.RemoteCarResDto;
import com.swd.ljdw.api.pojo.device.RemoteCarsByUserReqDto;
import com.swd.ljdw.api.pojo.general.LanguageTransVo;
import com.swd.ljdw.api.pojo.general.RemoteGetLanguageByCodeReqDto;
import com.swd.ljdw.api.pojo.user.usermsgdigestdto.RemoteUserMsgDigest;
import com.swd.ljdw.commons.constant.BatchLimitConstant;
import com.swd.ljdw.commons.constant.CarServiceStateConstant;
import com.swd.ljdw.commons.constant.FkIdType;
import com.swd.ljdw.commons.constant.MsgPushParamConstant;
import com.swd.ljdw.commons.constant.MsgPushTransConstant;
import com.swd.ljdw.commons.constant.MsgPushTypeConstant;
import com.swd.ljdw.commons.enums.VideoDataStatusEnum;
import com.swd.ljdw.commons.pojo.AppPush;
import com.swd.ljdw.commons.pojo.AppPushMsgDto;
import com.swd.ljdw.commons.pojo.sync.EnterpriseJoin;
import com.swd.ljdw.commons.sync.enterprise.mapper.EnterpriseJoinMapper;
import com.swd.ljdw.commons.util.DateTimeUtil;
import com.swd.ljdw.commons.util.ShardingIdHandlerUtil;
import com.swd.ljdw.commons.util.UserPushInfoUtils;
import com.swd.ljdw.device.entity.VideoDataMonthStat;
import com.swd.ljdw.device.mapper.core.VideoDataMonthStatMapper;
import com.swd.ljdw.device.service.CarService;
import com.swd.ljdw.device.service.LanguageService;
import com.swd.ljdw.device.service.VideoDataUsageRemindService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.collections4.MapUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * @author lrk
 * @date 2025/6/3
 */
@Slf4j
@Service
public class VideoDataUsageRemindServiceImpl implements VideoDataUsageRemindService {

    @Autowired
    private VideoDataMonthStatMapper videoDataMonthStatMapper;

    @Autowired
    private CarService carService;
    @Autowired
    private RemoteUserMsgDigestService remoteUserMsgDigestService;
    @Autowired
    private RemoteEmployeeService remoteEmployeeService;
    @Autowired
    private LanguageService languageService;
    @Autowired(required = false)
    private MsgPushHelper msgPushHelper;
    @Autowired
    private EnterpriseJoinMapper enterpriseJoinMapper;

    @Override
    public void remind() {
        try {
            Long lastEntId = null;
            String utcNowTime = DateTimeUtil.getUTCNowTime();
            String utcNowMonth = DateTimeUtil.getUTCNowMonth();
            List<RemoteUserMsgDigest> userMsgDigests = Lists.newArrayList();
            // 从企业到成员
            for (; ; ) {
                List<EnterpriseJoin> enterpriseJoins = enterpriseJoinMapper.pageByStartEntId(lastEntId, BatchLimitConstant.MAX_COUNT_1000);
                if (CollectionUtils.isEmpty(enterpriseJoins)) {
                    Lists.partition(userMsgDigests, BatchLimitConstant.MAX_COUNT_500)
                            .forEach(this::saveThenPushUserMsgDigestBatch);
                    break;
                }

                for (EnterpriseJoin enterprise : enterpriseJoins) {
                    List<VideoDataMonthStat> videoDataMonthStats = getNeedRemindVideoIncludeSub(enterprise, utcNowTime, utcNowMonth);
                    if (CollectionUtils.isEmpty(videoDataMonthStats)) {
                        continue;
                    }

                    List<Long> empIds = remoteEmployeeService.getAllEmployeeIdByEnt(enterprise.getEntId()).getData();
                    userMsgDigests.addAll(generateUserMsgDigest(empIds, videoDataMonthStats));

                    if (userMsgDigests.size() >= BatchLimitConstant.MAX_COUNT_1000) {
                        Lists.partition(userMsgDigests, BatchLimitConstant.MAX_COUNT_500)
                                .forEach(this::saveThenPushUserMsgDigestBatch);
                        userMsgDigests.clear();
                    }
                }
                lastEntId = enterpriseJoins.get(enterpriseJoins.size() - 1).getEntId();
            }
        } catch (Exception e) {
            log.error("执行用户视频流量使用情况站内消息提醒任务时发生异常, caused by ", e);
        }
    }

    /**
     * 查出包含下级的视频设备，再查出需要提醒的记录
     */
    private List<VideoDataMonthStat> getNeedRemindVideoIncludeSub(EnterpriseJoin enterprise, String utcNowTime, String utcNowMonth) {
        List<Long> carIds = carService.getAllVideoCars(buildReqDto(enterprise))
                .stream()
                .filter(this::filterActiveAndNotExpired)
                .map(RemoteCarResDto::getCarId)
                .collect(Collectors.toList());
        if (CollectionUtils.isEmpty(carIds)) {
            return Collections.emptyList();
        }
        // 数据库格式
        String month = utcNowMonth + "-01 00:00:00";
        return Lists.partition(carIds, BatchLimitConstant.MAX_COUNT_1000).stream()
                .flatMap(v -> videoDataMonthStatMapper.queryNeedRemindVideoMachine(v, month).stream())
                .collect(Collectors.toList());
    }

    /**
     * APP消息推送
     */
    private void push2App(List<RemoteUserMsgDigest> userMsgDigests) {
        Map<String, List<AppPush>> key2AppPushs = msgPushHelper.getKey2AppPush(userMsgDigests);
        if (MapUtils.isEmpty(key2AppPushs)) {
            return;
        }

        Map<String, RemoteUserPushInfoVo> key2PushInfo = msgPushHelper.getKey2PushInfo(userMsgDigests);
        userMsgDigests.forEach(v -> {
            List<AppPush> appPushes = key2AppPushs.get(UserPushInfoUtils.joinFkIdAndFkIdType(v.getFkId(), v.getFkIdType()));
            if (CollectionUtils.isEmpty(appPushes)) {
                return;
            }

            RemoteUserPushInfoVo userPushInfoVo = key2PushInfo.get(UserPushInfoUtils.joinFkIdAndFkIdType(v.getFkId(), v.getFkIdType()));
            appPushes.forEach(appPush -> msgPushHelper.sendAppIfSiteMsgPushOpen(
                    userPushInfoVo,
                    () -> buildAppPushMsg(v, userPushInfoVo, appPush)
            ));
        });
    }

    private AppPushMsgDto buildAppPushMsg(RemoteUserMsgDigest userMsgDigest, RemoteUserPushInfoVo userPushInfoVo, AppPush appPush) {
        if (Objects.isNull(appPush)) {
            return null;
        }

        // 判断预警还是耗尽，获取对应翻译
        Integer titleTransCode = VideoDataStatusEnum.EXHAUSTED.getType().equals(userMsgDigest.getMinorKind())
                ? MsgPushTransConstant.CODE_101002 : MsgPushTransConstant.CODE_101001;
        Integer contentTransCode = VideoDataStatusEnum.EXHAUSTED.getType().equals(userMsgDigest.getMinorKind())
                ? MsgPushTransConstant.CODE_101004 : MsgPushTransConstant.CODE_101003;
        List<LanguageTransVo> languageTransVos = languageService.getLanguageByCodes(RemoteGetLanguageByCodeReqDto.builder()
                .lang(appPush.getLang())
                .codes(Lists.newArrayList(titleTransCode, contentTransCode))
                .build());
        Map<Integer, String> code2Trans = languageTransVos.stream()
                .collect(Collectors.toMap(LanguageTransVo::getCode, LanguageTransVo::getTrans, (a, b) -> a));

        JSONObject param = new JSONObject();
        param.put(MsgPushParamConstant.MSG, MsgPushTypeConstant.VIDEO_DATA_MESSAGE_PUSH);
        // 透传子消息类型（耗尽还是预警）
        param.put(MsgPushParamConstant.PARAM_A, userMsgDigest.getMinorKind());

        // userMsgDigest的title是数量
        String content = replaceCount(code2Trans.get(contentTransCode), userMsgDigest.getTitle());
        return AppPushMsgDto.builder()
                .clientType(appPush.getClientType())
                .registrationId(appPush.getClientId())
                .msgTitle(code2Trans.get(titleTransCode))
                .msgContent(content)
                .alertContent(content)
                .extrasParams(param.toJSONString())
                .extrasParamMap(param)
                .ring(userPushInfoVo.getRing())
                .disturb(userPushInfoVo.getDisturb())
                .pushType(appPush.getPushType())
                .build();
    }

    private String replaceCount(String trans, String count) {
        return StringUtils.replaceIgnoreCase(trans, MsgPushTransConstant.PLACEHOLDER, count);
    }

    private List<RemoteUserMsgDigest> generateUserMsgDigest(List<Long> empIds, List<VideoDataMonthStat> videoDataMonthStats) {
        if (CollectionUtils.isEmpty(videoDataMonthStats)) {
            return Collections.emptyList();
        }

        return empIds.stream()
                .flatMap(v -> {
                    RemoteUserMsgDigest warningDigest = buildUserMsgDigest(v, videoDataMonthStats, VideoDataStatusEnum.ALERT);
                    RemoteUserMsgDigest exhaustDigest = buildUserMsgDigest(v, videoDataMonthStats, VideoDataStatusEnum.EXHAUSTED);
                    return Lists.newArrayList(warningDigest, exhaustDigest).stream().filter(Objects::nonNull);
                }).collect(Collectors.toList());
    }

    private boolean filterActiveAndNotExpired(RemoteCarResDto car) {
        if (StringUtils.isBlank(car.getActiveTime())) {
            return false;
        }
        return !CarServiceStateConstant.EXPIRED.equals(car.getServiceState());
    }

    private RemoteCarsByUserReqDto buildReqDto(EnterpriseJoin enterprise) {
        RemoteCarsByUserReqDto userReqDto = new RemoteCarsByUserReqDto();
        userReqDto.setSubFlag(true);
        userReqDto.setEntId(enterprise.getEntId());
        return userReqDto;
    }

    private RemoteUserMsgDigest buildUserMsgDigest(Long empId,
                                                   List<VideoDataMonthStat> dataMonthStatDtos,
                                                   VideoDataStatusEnum dataStatusEnum) {
        long count = calCount(dataMonthStatDtos, dataStatusEnum);
        if (count > 0) {
            String utcNowTime = DateTimeUtil.getUTCNowTime();
            String digestId = ShardingIdHandlerUtil.genUserMsgDigestId(empId, FkIdType.EMPLOYEE, UserMsgDigestKindConstant.USER_DATA_USAGE_REMIND);
            RemoteUserMsgDigest userMsgDigest = new RemoteUserMsgDigest();
            userMsgDigest.setTitle(String.valueOf(count));
            userMsgDigest.setFkId(empId);
            userMsgDigest.setFkIdType(FkIdType.EMPLOYEE);
            userMsgDigest.setPrimaryKind(UserMsgDigestKindConstant.USER_DATA_USAGE_REMIND);
            userMsgDigest.setMinorKind(dataStatusEnum.getType());
            userMsgDigest.setReadFlag(false);
            userMsgDigest.setCreateUTCTime(utcNowTime);
            userMsgDigest.setDetailId(digestId);
            userMsgDigest.setDigestId(digestId);
            return userMsgDigest;
        }
        return null;
    }

    private void saveThenPushUserMsgDigestBatch(List<RemoteUserMsgDigest> userMsgDigests) {
        remoteUserMsgDigestService.insertBatch(userMsgDigests);
        push2App(userMsgDigests);
    }

    private long calCount(List<VideoDataMonthStat> dataMonthStats, VideoDataStatusEnum dataStatusEnum) {
        return dataMonthStats.stream()
                .filter(v -> dataStatusEnum.getType().equals(v.getDataStatus()))
                .count();
    }

}
