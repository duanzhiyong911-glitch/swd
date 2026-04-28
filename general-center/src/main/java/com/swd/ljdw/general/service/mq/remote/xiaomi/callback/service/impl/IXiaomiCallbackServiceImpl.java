package com.swd.ljdw.general.service.mq.remote.xiaomi.callback.service.impl;

import cn.hutool.core.date.DatePattern;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSONObject;
import com.swd.ljdw.commons.enums.PushArriveEnum;
import com.swd.ljdw.general.service.mq.remote.service.impl.BaseCallbackServiceImpl;
import com.swd.ljdw.general.service.mq.remote.xiaomi.callback.enums.XiaomiPushCallbackCodeEnum;
import com.swd.ljdw.general.service.mq.remote.xiaomi.callback.service.IXiaomiCallbackService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Set;

/**
 * 小米回调服务实现类
 */
@Service
@Slf4j
public class IXiaomiCallbackServiceImpl extends BaseCallbackServiceImpl implements IXiaomiCallbackService {

    @Override
    public void dealCallback(String message) {
        JSONObject jsonObject = JSONObject.parseObject(message);
        Set<String> keySet = jsonObject.keySet();

        for (String msgId : keySet) {
            JSONObject params = jsonObject.getJSONObject(msgId);
            String biTag = params.getString("param"); //自定义的ID
            String barStatus = params.getString("barStatus"); //通知栏状态
            Integer type = params.getInteger("type");//消息状态
            String clientId = params.getString("targets");
            Long timestamp = params.getLong("timestamp");//到达时间戳

            if (StrUtil.isBlank(biTag)) {
                log.warn("XIAOMI 推送回调 biTag 为空！请检查推送请求传参");
                return;
            }

            if (!StrUtil.isNumeric(biTag)) {
                log.warn("XIAOMI 推送回调 biTag 非数字类型！请检查推送请求传参");
                return;
            }

            Long id = Long.parseLong(biTag);
            String cbDateTime = DateUtil.date(timestamp).toString(DatePattern.NORM_DATETIME_FORMAT);

            // 推送回调错误码
            XiaomiPushCallbackCodeEnum pushCbCodeEnum = XiaomiPushCallbackCodeEnum.getByCode(type);
            String cbErrMsg = "";
            if (pushCbCodeEnum == null) {
                log.warn("XIAOMI 推送回调 cbCode 枚举不存在！未知错误");
                cbErrMsg = "未知错误，请看错误码文档";
            } else {
                cbErrMsg = pushCbCodeEnum.getDesc();
            }

            // 推送到达状态
            int arrive;
            if (pushCbCodeEnum == XiaomiPushCallbackCodeEnum.DELIVERED || pushCbCodeEnum == XiaomiPushCallbackCodeEnum.CLICKED) {
                arrive = PushArriveEnum.DELIVERED.getCode();
            } else {
                arrive = PushArriveEnum.UNDELIVERED.getCode();
            }

            // 减少无效推送
            boolean delDevice = XiaomiPushCallbackCodeEnum.INVALID_PUSH_SET.contains(pushCbCodeEnum);

            this.handlePushCallback(id, String.valueOf(type), cbErrMsg, arrive, cbDateTime, clientId, delDevice);
            log.info("XIAOMI 推送回调处理成功, msgId:{}, biTag:{}, clientId:{}", msgId, biTag, clientId);
        }
    }
}
