package com.swd.ljdw.user.service;

import com.swd.ljdw.user.entity.pojo.Activity;
import com.swd.ljdw.user.entity.pojo.Proclamat;

/**
 * 活动公告、系统公告推送服务
 *
 * @author lrk
 * @date 2025/10/24
 */
public interface ProclamatPushService {

    /**
     * 推送系统公告
     */
    void schedulePushProclamat2App(Proclamat proclamat);

    /**
     * 推送活动公告
     */
    void pushActivity2App(Activity activity);

}
