package com.swd.ljdw.multimedia.elasticjob;

import com.swd.ljdw.multimedia.mapper.core.VoiceDownloadTaskDao;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.time.ZoneOffset;

/**
 * @author LSY
 * @since 2023/7/3
 */
@Slf4j
@Component
public class VoiceDownloadTaskJobHandler {
    @Autowired
    private VoiceDownloadTaskDao voiceDownloadTaskDao;

    /** 任务记录30天过期，录音文件通过OSS生命周期配置31天过期，避免出现任务没下载文件的问题 */
    private static final int VALID_DAYS = 30;

    public void deleteVoiceDownloadTask() {
        log.info("开始删除过期录音下载任务");
        voiceDownloadTaskDao.deleteBefore(LocalDateTime.now(ZoneOffset.UTC).minusDays(VALID_DAYS));
        log.info("删除过期录音下载任务完毕");
    }
}
