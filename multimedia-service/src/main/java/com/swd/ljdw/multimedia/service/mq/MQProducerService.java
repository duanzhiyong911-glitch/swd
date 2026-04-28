package com.swd.ljdw.multimedia.service.mq;

import com.alibaba.fastjson.JSONObject;
import com.swd.ljdw.multimedia.entity.dto.Voice;
import com.swd.ljdw.multimedia.entity.po.MergeVoiceTaskEntity;

/**
 * App推送service
 *
 * @author Leon
 * 2017年2月24日 下午4:09:17
 */
public interface MQProducerService {
    /**
     * 发送普通录音消息
     *
     * @param voice 录音
     */
    void sendVoiceMsg(Voice voice);
    /**
     * 发送高清录音消息
     *
     * @param voice 录音
     */
    void sendHDVoiceMsg(Voice voice);

    void sendCmdReplyMsg(JSONObject data, String serNo);

    void sendMergeVoiceTask(MergeVoiceTaskEntity mergeVoiceTask);

    void sendMergeVoiceEvent(Voice voice);
}