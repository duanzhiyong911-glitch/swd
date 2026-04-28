package com.swd.ljdw.multimedia.elasticjob;

import cn.hutool.core.text.CharSequenceUtil;
import com.swd.ljdw.multimedia.service.VoiceMessageService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * @author LSY
 * @since 2023/7/3
 */
@Slf4j
@Component
public class AutoDealVoiceMessageResultJobHandler {
    @Autowired
    private VoiceMessageService voiceMessageService;


    public void dealVoiceMessageResult() {
        long start = System.currentTimeMillis();
        voiceMessageService.dealSuccessfulManualRecord();
        voiceMessageService.dealDelayedManualRecord();
        long end = System.currentTimeMillis();
        log.info(CharSequenceUtil.format("定时任务001-录音消息结果执行成功！耗时：{}毫秒",(end-start)));
    }
}
