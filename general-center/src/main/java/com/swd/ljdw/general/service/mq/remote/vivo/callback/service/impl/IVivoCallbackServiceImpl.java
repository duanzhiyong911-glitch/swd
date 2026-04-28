package com.swd.ljdw.general.service.mq.remote.vivo.callback.service.impl;

import cn.hutool.core.date.DatePattern;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSONObject;
import com.swd.ljdw.api.feign.alarm.RemoteAppPushService;
import com.swd.ljdw.commons.enums.PushArriveEnum;
import com.swd.ljdw.general.service.mq.remote.service.impl.BaseCallbackServiceImpl;
import com.swd.ljdw.general.service.mq.remote.vivo.callback.enums.VivoPushCallbackCodeEnum;
import com.swd.ljdw.general.service.mq.remote.vivo.callback.enums.VivoPushCallbackSubCodeEnum;
import com.swd.ljdw.general.service.mq.remote.vivo.callback.service.IVivoCallbackService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Set;

/**
 * VIVO回调服务实现类
 */
@Service
@Slf4j
public class IVivoCallbackServiceImpl extends BaseCallbackServiceImpl implements IVivoCallbackService {

    @Resource
    private RemoteAppPushService apppushService;

    @Override
    public void dealCallback(String message) {
        JSONObject jsonObject = JSONObject.parseObject(message);
        Set<String> keySet = jsonObject.keySet();

        for (String taskId : keySet) {
            JSONObject params = jsonObject.getJSONObject(taskId);
            String biTag = params.getString("param"); //自定义的ID
            String ackType = params.getString("ackType");//回执主类型，到达回执ackType为0或者空
            String subAckType = params.getString("subAckType");//消息状态
            String clientIds = params.getString("targets");
            Long timestamp = params.getLong("ackTime");//到达时间戳

            if (StrUtil.isBlank(biTag)) {
                log.warn("VIVO 推送回调 biTag 为空！请检查推送请求传参");
                return;
            }

            if (!StrUtil.isNumeric(biTag)) {
                log.warn("VIVO 推送回调 biTag 非数字类型！请检查推送请求传参");
                return;
            }

            Long id = Long.parseLong(biTag);
            String cbDateTime = DateUtil.date(timestamp).toString(DatePattern.NORM_DATETIME_FORMAT);

            String cbErrMsg = "";

            // 推送回调错误码
            VivoPushCallbackCodeEnum pushCbCodeEnum = VivoPushCallbackCodeEnum.getByCode(ackType);


            if (pushCbCodeEnum != null) {
                cbErrMsg = "主错误: " + pushCbCodeEnum.getDesc();
            }

            //错误码子类型
            VivoPushCallbackSubCodeEnum pushCbSubCodeEnum = VivoPushCallbackSubCodeEnum.getByCode(subAckType);

            if (pushCbSubCodeEnum != null) {
                cbErrMsg = cbErrMsg + " /子错误: " + pushCbSubCodeEnum.getDesc();
            }

            // 推送到达状态
            int arrive;
            if (pushCbCodeEnum == null || pushCbCodeEnum == VivoPushCallbackCodeEnum.ARRIVE) {
                arrive = PushArriveEnum.DELIVERED.getCode();
            } else {
                arrive = PushArriveEnum.UNDELIVERED.getCode();
            }

            // 减少无效推送
            boolean delDevice = VivoPushCallbackCodeEnum.INVALID_PUSH_SET.contains(pushCbCodeEnum) && VivoPushCallbackSubCodeEnum.INVALID_PUSH_SET.contains(pushCbSubCodeEnum);

            // 处理错误码
            String cbCode = "";
            if (arrive == PushArriveEnum.DELIVERED.getCode()) {
                cbCode = VivoPushCallbackCodeEnum.ARRIVE.getCode();
                cbErrMsg = VivoPushCallbackCodeEnum.ARRIVE.getDesc();
            } else {
                cbCode = ackType + "/" + subAckType;
            }

            this.handlePushCallback(id, cbCode, cbErrMsg, arrive, cbDateTime, clientIds, delDevice);
            log.info("VIVO 推送回调处理成功, msgId:{}, biTag:{}, clientId:{}", taskId, biTag, clientIds);
        }
    }

    // VIVO 传入的 clientId 可能是多个，因此独立处理
    @Override
    public void handlePushCallback(Long id, String cbErrCode, String cbErrMsg, Integer arrive, String arriveTime, String clientIds, boolean delDevice) {
        if (delDevice) {
            for (String registrationId : clientIds.split(",")) {
                apppushService.invalidBound(registrationId);
            }
        }
    }
}
