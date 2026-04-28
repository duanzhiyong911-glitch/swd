package com.swd.ljdw.general.service.mq.remote.huawei.callback.service.impl;

import cn.hutool.core.date.DatePattern;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.StrUtil;
import com.swd.ljdw.commons.enums.PushArriveEnum;
import com.swd.ljdw.general.service.mq.remote.huawei.callback.dto.HuaweiCallbackPushMessageDTO;
import com.swd.ljdw.general.service.mq.remote.huawei.callback.enums.PushCallbackCodeEnum;
import com.swd.ljdw.general.service.mq.remote.huawei.callback.service.IHuaweiCallbackService;
import com.swd.ljdw.general.service.mq.remote.service.impl.BaseCallbackServiceImpl;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 华为回调服务实现类
 */
@Service
@Slf4j
public class IHuaweiCallbackServiceImpl extends BaseCallbackServiceImpl implements IHuaweiCallbackService {

    @Override
    public void dealCallback(HuaweiCallbackPushMessageDTO message) {
        List<HuaweiCallbackPushMessageDTO.Statuses> statuses = message.getStatuses();
        for (HuaweiCallbackPushMessageDTO.Statuses messageDTO : statuses) {
            // 获取推送消息的唯一标识
            String biTag = messageDTO.getBiTag();
            if (StrUtil.isBlank(biTag)) {
                log.warn("HUAWEI 推送回调 biTag 为空！请检查推送请求传参");
                continue;
            }

            // 获取推送消息的送达状态
            HuaweiCallbackPushMessageDTO.DeliveryStatus deliveryStatus = messageDTO.getDeliveryStatus();
            if (deliveryStatus == null) {
                log.warn("HUAWEI 推送回调 deliveryStatus 为空！未知错误");
                continue;
            }

            // 判断biTag是否是数字类型
            if (!StrUtil.isNumeric(biTag)) {
                log.warn("HUAWEI 推送回调 biTag 非数字类型！请检查推送请求传参");
                continue;
            }
            Long id = Long.parseLong(biTag);
            String clientId = messageDTO.getToken();
            String requestId = messageDTO.getRequestId();
            int cbCode = deliveryStatus.getResult();
            long cbTimestamp = deliveryStatus.getTimestamp();
            String cbDateTime = DateUtil.date(cbTimestamp).toString(DatePattern.NORM_DATETIME_FORMAT);

            // 推送回调错误码
            PushCallbackCodeEnum pushCbCodeEnum = PushCallbackCodeEnum.getByCode(cbCode);
            String cbErrMsg = "";
            if (pushCbCodeEnum == null) {
                log.warn("HUAWEI 推送回调 cbCode 枚举不存在！未知错误");
                cbErrMsg = "未知错误，请看错误码文档";
            } else {
                cbErrMsg = pushCbCodeEnum.getDesc();
            }

            // 推送到达状态
            int arrive;
            if (pushCbCodeEnum == PushCallbackCodeEnum.SUCCESS) {
                arrive = PushArriveEnum.DELIVERED.getCode();
            } else {
                arrive = PushArriveEnum.UNDELIVERED.getCode();
            }

            // 减少无效推送
            boolean delDevice = PushCallbackCodeEnum.INVALID_PUSH_SET.contains(pushCbCodeEnum);

            this.handlePushCallback(id, String.valueOf(cbCode), cbErrMsg, arrive, cbDateTime, clientId, delDevice);
            log.info("HUAWEI 推送回调处理成功, requestId:{}, biTag:{}, clientId:{}", requestId, biTag, clientId);
        }
    }
}
