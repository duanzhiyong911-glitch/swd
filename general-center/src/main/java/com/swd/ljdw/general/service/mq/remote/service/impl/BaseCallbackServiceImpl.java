package com.swd.ljdw.general.service.mq.remote.service.impl;


import com.swd.ljdw.api.feign.alarm.RemoteAppPushService;

import javax.annotation.Resource;

public abstract class BaseCallbackServiceImpl {

    @Resource
    private RemoteAppPushService apppushService;

    /**
     * 处理推送回调
     * @param id
     * @param cbErrCode
     * @param cbErrMsg
     * @param arrive
     * @param arriveTime
     * @param delDevice 是否删除设备，根据回调结果决定，来过滤无效推送
     */
    public void handlePushCallback(Long id, String cbErrCode, String cbErrMsg, Integer arrive, String arriveTime, String clientId, boolean delDevice) {
        if (delDevice) {
            apppushService.invalidBound(clientId);
        }
    }
}
