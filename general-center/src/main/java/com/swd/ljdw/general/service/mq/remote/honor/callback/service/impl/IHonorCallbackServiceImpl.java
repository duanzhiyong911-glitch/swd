package com.swd.ljdw.general.service.mq.remote.honor.callback.service.impl;

import cn.hutool.core.date.DatePattern;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.StrUtil;
import com.swd.ljdw.commons.enums.PushArriveEnum;
import com.swd.ljdw.general.service.mq.remote.honor.callback.dto.HonorCallbackPushMessageDTO;
import com.swd.ljdw.general.service.mq.remote.honor.callback.enums.HonorPushCallbackCodeEnum;
import com.swd.ljdw.general.service.mq.remote.honor.callback.service.IHonorCallbackService;
import com.swd.ljdw.general.service.mq.remote.service.impl.BaseCallbackServiceImpl;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 荣耀回调服务实现类
 */
@Service
@Slf4j
public class IHonorCallbackServiceImpl extends BaseCallbackServiceImpl implements IHonorCallbackService {

    @Override
    public void dealCallback(HonorCallbackPushMessageDTO message) {
        List<HonorCallbackPushMessageDTO.Statuses> statuses = message.getStatuses();
        for (HonorCallbackPushMessageDTO.Statuses messageDTO : statuses) {
            // 获取推送消息的唯一标识
            String biTag = messageDTO.getBiTag();
            Long id = Long.parseLong(biTag);
            String clientId = messageDTO.getToken();
            String requestId = messageDTO.getRequestId();
            String appid = messageDTO.getAppid();
            Integer cbCode = messageDTO.getStatus();
            Long cbTimestamp = messageDTO.getTimestamp();
            String cbDateTime = DateUtil.date(cbTimestamp).toString(DatePattern.NORM_DATETIME_FORMAT);

            //暂时不验appid，因为需要通过参数传递
//            if (!Objects.equals(appid, honorConfig.getAppId())) {
//                log.warn("HONOR 推送回调 appid 不匹配！请检查推送请求传参");
//                continue;
//            }

            if (StrUtil.isBlank(biTag)) {
                log.warn("HONOR 推送回调 biTag 为空！请检查推送请求传参");
                continue;
            }

            if (!StrUtil.isNumeric(biTag)) {
                log.warn("HONOR 推送回调 biTag 非数字类型！请检查推送请求传参");
                continue;
            }

            // 推送回调错误码
            HonorPushCallbackCodeEnum pushCbCodeEnum = HonorPushCallbackCodeEnum.getByCode(cbCode);
            String cbErrMsg = "";
            if (pushCbCodeEnum == null) {
                log.warn("HONOR 推送回调 cbCode 枚举不存在！未知错误");
                cbErrMsg = "未知错误，请看错误码文档";
            } else {
                cbErrMsg = pushCbCodeEnum.getDesc();
            }

            // 推送到达状态
            int arrive;
            if (pushCbCodeEnum == HonorPushCallbackCodeEnum.NOTIFICATION_ARRIVED || pushCbCodeEnum == HonorPushCallbackCodeEnum.NOTIFICATION_CLICKED) {
                arrive = PushArriveEnum.DELIVERED.getCode();
            } else {
                arrive = PushArriveEnum.UNDELIVERED.getCode();
            }

            // 减少无效推送
            boolean delDevice = HonorPushCallbackCodeEnum.INVALID_PUSH_SET.contains(pushCbCodeEnum);

            this.handlePushCallback(id, String.valueOf(cbCode), cbErrMsg, arrive, cbDateTime, clientId, delDevice);
            log.info("HONOR 推送回调处理成功, requestId:{}, biTag:{}, clientId:{}", requestId, biTag, clientId);
        }
    }
}
