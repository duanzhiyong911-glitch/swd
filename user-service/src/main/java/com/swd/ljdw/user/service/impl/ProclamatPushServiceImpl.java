package com.swd.ljdw.user.service.impl;

import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import com.swd.ljdw.api.feign.alarm.RemoteAppPushService;
import com.swd.ljdw.api.helper.MsgPushHelper;
import com.swd.ljdw.api.pojo.user.userdto.RemoteFkIdResDto;
import com.swd.ljdw.commons.constant.BatchLimitConstant;
import com.swd.ljdw.commons.constant.FkIdType;
import com.swd.ljdw.commons.constant.MsgPushParamConstant;
import com.swd.ljdw.commons.constant.MsgPushTransConstant;
import com.swd.ljdw.commons.constant.MsgPushTypeConstant;
import com.swd.ljdw.commons.pojo.AppPush;
import com.swd.ljdw.commons.pojo.AppPushMsgDto;
import com.swd.ljdw.commons.util.DateTimeUtil;
import com.swd.ljdw.user.entity.po.Employee;
import com.swd.ljdw.user.entity.pojo.Activity;
import com.swd.ljdw.user.entity.pojo.ActivityRelation;
import com.swd.ljdw.user.entity.pojo.Proclamat;
import com.swd.ljdw.user.entity.pojo.ProclamatRecipients;
import com.swd.ljdw.user.entity.pojo.UserPushInfo;
import com.swd.ljdw.user.enums.NotificationScopeEnum;
import com.swd.ljdw.user.service.ActivityRelationService;
import com.swd.ljdw.user.service.EmployeeService;
import com.swd.ljdw.user.service.ProclamatPushService;
import com.swd.ljdw.user.service.ProclamatRecipientsService;
import com.swd.ljdw.user.service.ProclamatService;
import com.swd.ljdw.user.service.UserPushInfoService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.BooleanUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Objects;
import java.util.concurrent.ScheduledThreadPoolExecutor;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;

/**
 * @author lrk
 * @date 2025/10/24
 */
@Slf4j
@Service
public class ProclamatPushServiceImpl implements ProclamatPushService {

    @Autowired(required = false)
    private MsgPushHelper msgPushHelper;

    @Autowired
    private RemoteAppPushService remoteAppPushService;
    @Autowired
    private UserPushInfoService userPushInfoService;
    @Autowired
    private ProclamatService proclamatService;
    @Autowired
    private ActivityRelationService activityRelationService;
    @Autowired
    private ProclamatRecipientsService proclamatRecipientsService;
    @Autowired
    private EmployeeService employeeService;

    private final static AtomicInteger THREAD_NUMBER = new AtomicInteger(1);
    private final static ScheduledThreadPoolExecutor PROCLAMATION_PUSH_THREAD_POOL_EXECUTOR = new ScheduledThreadPoolExecutor(
            8,
            r -> new Thread(r, "proclamationPushThreadPoolExecutor-" + THREAD_NUMBER.getAndIncrement()),
            new ThreadPoolExecutor.AbortPolicy()
    );

    @Override
    public void pushActivity2App(Activity activity) {
        PROCLAMATION_PUSH_THREAD_POOL_EXECUTOR.execute(() -> {
            log.info("开始推送活动公告，公告Id：[{}]，公告标题：[{}]", activity.getActivityId(), activity.getTitle());
            try {
                List<ActivityRelation> activityRelations = activityRelationService.getBaseByActivityId(activity.getActivityId());
                if (CollectionUtils.isEmpty(activityRelations)) {
                    return;
                }

                Lists.partition(activityRelations, BatchLimitConstant.MAX_COUNT_1000).forEach(batch -> {
                    List<AppPush> appPushList = remoteAppPushService.getByFkIdDtos(buildFkIdResDtos(batch)).getData();
                    if (CollectionUtils.isEmpty(appPushList)) {
                        return;
                    }

                    appPushList.forEach(appPush -> {
                        msgPushHelper.sendApp(buildAppPushMsg(activity, appPush));
                    });
                });
                log.info("活动公告推送完毕，公告Id：[{}]，公告标题：[{}]", activity.getActivityId(), activity.getTitle());
            } catch (Exception e) {
                log.error("活动公告推送异常，公告：[{}], caused by", activity, e);
            }
        });
    }

    @Override
    public void schedulePushProclamat2App(Proclamat proclamat) {
        long delaySeconds = 10L;
        if (StringUtils.isNotBlank(proclamat.getEffectiveStartTime())) {
            // effectiveTime是utc0，获取延迟需与当前utc0对比
            long diffSeconds = DateTimeUtil.diffSeconds(proclamat.getEffectiveStartTime(), DateTimeUtil.getUTCNowTime());
            if (diffSeconds > 10) {
                delaySeconds = diffSeconds;
            }
        }

        log.info("延迟推送系统公告，公告Id：[{}]，公告标题：[{}]，延迟秒数：[{}] ", proclamat.getProclamatId(), proclamat.getTitle(), delaySeconds);
        PROCLAMATION_PUSH_THREAD_POOL_EXECUTOR.schedule(() -> {
            try {
                push2App(proclamat);
            } catch (Exception e) {
                log.error("系统公告推送异常，公告：[{}], caused by", proclamat, e);
            }
        }, delaySeconds, TimeUnit.SECONDS);
    }

    private void push2App(Proclamat originalProclamat) {
        Proclamat dbProclamat = proclamatService.selectById(originalProclamat.getProclamatId());
        // 不是立马发布的公告，需要判断是否已经被删除
        if (Objects.nonNull(dbProclamat) && BooleanUtils.isTrue(dbProclamat.getDeleted())) {
            log.info("系统公告已经删除，不进行推送，公告Id：[{}]", originalProclamat.getProclamatId());
            return;
        }

        if (Objects.equals(originalProclamat.getPlatform(), 1)) {
            log.info("系统公告不包括APP，不进行推送，公告Id：[{}]", originalProclamat.getProclamatId());
            return;
        }

        log.info("开始推送系统公告，公告Id：[{}]，公告标题：[{}]", originalProclamat.getProclamatId(), originalProclamat.getTitle());
        long id = 0L;
        try {
            if (Objects.equals(NotificationScopeEnum.ALL_USERS.getType(), originalProclamat.getNotificationScope())) {
                for (; ; ) {
                    List<AppPush> appPushList = remoteAppPushService.getBatchByStartId(id).getData();
                    if (CollectionUtils.isEmpty(appPushList)) {
                        break;
                    }
                    for (AppPush appPush : appPushList) {
                        msgPushHelper.sendApp(buildAppPushMsg(originalProclamat, appPush));
                    }
                    id = appPushList.get(appPushList.size() - 1).getId();
                }
            } else {
                List<ProclamatRecipients> proclamatRecipients = proclamatRecipientsService.selectByProclamationId(originalProclamat.getProclamatId());
                if (CollectionUtils.isEmpty(proclamatRecipients)) {
                    return;
                }
                for (ProclamatRecipients proclamatRecipient : proclamatRecipients) {
                    List<Employee> employees = employeeService.getByEntId(proclamatRecipient.getRecipientId());
                    List<AppPush> appPushList = remoteAppPushService.getByFkIdDtos(buildFkIdResDtosByEmp(employees)).getData();
                    if (CollectionUtils.isNotEmpty(appPushList)) {
                        appPushList.forEach(v -> msgPushHelper.sendApp(buildAppPushMsg(originalProclamat, v)));
                    }
                }
            }
            log.info("系统公告推送完毕，公告Id：[{}]，公告标题：[{}]", originalProclamat.getProclamatId(), originalProclamat.getTitle());
        } catch (Exception e) {
            log.error("系统公告推送异常，公告：[{}]，id：[{}], caused by", originalProclamat, id, e);
        }
    }

    private List<RemoteFkIdResDto> buildFkIdResDtosByEmp(List<Employee> batch) {
        return batch.stream().map(v -> new RemoteFkIdResDto(FkIdType.EMPLOYEE, v.getEmployeeId())).collect(Collectors.toList());
    }

    private List<RemoteFkIdResDto> buildFkIdResDtos(List<ActivityRelation> batch) {
        return batch.stream().map(v -> new RemoteFkIdResDto(v.getFkIdType(), v.getFkId())).collect(Collectors.toList());
    }

    private AppPushMsgDto buildAppPushMsg(Proclamat proclamat, AppPush appPush) {
        UserPushInfo userPushInfo = userPushInfoService.getPushInfo(appPush.getFkIdType(), appPush.getFkId());
        String trans = msgPushHelper.getTrans(appPush.getLang(), MsgPushTransConstant.CODE_101017);

        JSONObject param = new JSONObject();
        param.put(MsgPushParamConstant.MSG, MsgPushTypeConstant.SYSTEM_ANNOUNCEMENT_MESSAGE_PUSH_RETRY);
        // 透传公告id
        param.put(MsgPushParamConstant.PARAM_A, proclamat.getProclamatId());

        return AppPushMsgDto.builder()
                .clientType(appPush.getClientType())
                .registrationId(appPush.getClientId())
                .msgTitle(trans)
                .msgContent(proclamat.getTitle())
                .alertContent(proclamat.getTitle())
                .extrasParams(param.toJSONString())
                .extrasParamMap(param)
                .ring(userPushInfo.getRing())
                .disturb(userPushInfo.getDisturb())
                .pushType(appPush.getPushType())
                .build();
    }

    private AppPushMsgDto buildAppPushMsg(Activity activity, AppPush appPush) {
        UserPushInfo userPushInfo = userPushInfoService.getPushInfo(appPush.getFkIdType(), appPush.getFkId());
        String trans = msgPushHelper.getTrans(appPush.getLang(), MsgPushTransConstant.CODE_101018);

        JSONObject param = new JSONObject();
        param.put(MsgPushParamConstant.MSG, MsgPushTypeConstant.EVENT_ANNOUNCEMENT_MESSAGE_PUSH_RETRY);
        // 透传公告id
        param.put(MsgPushParamConstant.PARAM_A, activity.getActivityId());

        return AppPushMsgDto.builder()
                .clientType(appPush.getClientType())
                .registrationId(appPush.getClientId())
                .msgTitle(trans)
                .msgContent(activity.getTitle())
                .alertContent(activity.getTitle())
                .extrasParams(param.toJSONString())
                .extrasParamMap(param)
                .ring(userPushInfo.getRing())
                .disturb(userPushInfo.getDisturb())
                .pushType(appPush.getPushType())
                .build();
    }

}
