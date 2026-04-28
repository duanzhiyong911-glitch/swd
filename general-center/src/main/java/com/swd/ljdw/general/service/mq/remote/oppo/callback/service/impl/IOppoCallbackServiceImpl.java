package com.swd.ljdw.general.service.mq.remote.oppo.callback.service.impl;

import cn.hutool.core.date.DatePattern;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.StrUtil;
import com.swd.ljdw.api.feign.alarm.RemoteAppPushService;
import com.swd.ljdw.commons.enums.PushArriveEnum;
import com.swd.ljdw.general.service.mq.remote.oppo.callback.dto.OppoCallbackPushMessageDTO;
import com.swd.ljdw.general.service.mq.remote.oppo.callback.enums.OppoPushCallbackCodeEnum;
import com.swd.ljdw.general.service.mq.remote.oppo.callback.service.IOppoCallbackService;
import com.swd.ljdw.general.service.mq.remote.service.impl.BaseCallbackServiceImpl;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;

/**
 * OPPO回调服务实现类
 */
@Service
@Slf4j
public class IOppoCallbackServiceImpl extends BaseCallbackServiceImpl implements IOppoCallbackService {

    @Resource
    private RemoteAppPushService apppushService;

    @Override
    public void dealCallback(List<OppoCallbackPushMessageDTO> messages) {
        for (OppoCallbackPushMessageDTO callbackPushMessageDTO : messages) {

            String messageId = callbackPushMessageDTO.getMessageId();
            String appid = callbackPushMessageDTO.getAppId();
            String registrationIds = callbackPushMessageDTO.getRegistrationIds(); //这里是多个clientId逗号拼接，按理来说一个message中只有一个，因为自定义参数param不同
            String eventTime = callbackPushMessageDTO.getEventTime();
            String param = callbackPushMessageDTO.getParam();
            String eventType = callbackPushMessageDTO.getEventType();

            //暂时不校验appid
//            if (!Objects.equals(appid, oppoConfig.getAppId())) {
//                log.warn("OPPO 推送回调 appid 不匹配！请检查推送请求传参");
//                continue;
//            }

            if (StrUtil.isBlank(param)) {
                log.warn("OPPO 推送回调 biTag 为空！请检查推送请求传参");
                return;
            }

            if (!StrUtil.isNumeric(param)) {
                log.warn("OPPO 推送回调 biTag 非数字类型！请检查推送请求传参");
                return;
            }

            Long id = Long.parseLong(param);
            String cbDateTime = DateUtil.date(Long.parseLong(eventTime)).toString(DatePattern.NORM_DATETIME_FORMAT);

            // 推送回调错误码
            OppoPushCallbackCodeEnum pushCbCodeEnum = OppoPushCallbackCodeEnum.getByCode(eventType);
            String cbErrMsg = "";
            if (pushCbCodeEnum == null) {
                log.warn("OPPO 推送回调 cbCode 枚举不存在！未知错误");
                cbErrMsg = "未知错误，请看错误码文档";
            } else {
                cbErrMsg = pushCbCodeEnum.getDesc();
            }

            // 推送到达状态
            int arrive;
            if (pushCbCodeEnum == OppoPushCallbackCodeEnum.PUSH_ARRIVE) {
                arrive = PushArriveEnum.DELIVERED.getCode();
            } else {
                arrive = PushArriveEnum.UNDELIVERED.getCode();
            }

            // 减少无效推送
            boolean delDevice = OppoPushCallbackCodeEnum.INVALID_PUSH_SET.contains(pushCbCodeEnum);

            this.handlePushCallback(id, eventType, cbErrMsg, arrive, cbDateTime, registrationIds, delDevice);
            log.info("OPPO 推送回调处理成功, msgId:{}, biTag:{}, clientId:{}", messageId, param, registrationIds);
        }
    }

    // OPPO 传入的 clientId 可能是多个，因此独立处理
    @Override
    public void handlePushCallback(Long id, String cbErrCode, String cbErrMsg, Integer arrive, String arriveTime, String registrationIds, boolean delDevice) {
        if (delDevice) {
            for (String registrationId : registrationIds.split(",")) {
                apppushService.invalidBound(registrationId);
            }
        }
    }
}
