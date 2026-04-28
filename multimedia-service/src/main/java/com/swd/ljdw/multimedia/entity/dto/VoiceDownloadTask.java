package com.swd.ljdw.multimedia.entity.dto;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * @author LSY
 * @since 2023/6/28
 */
@Data
public class VoiceDownloadTask {
    private Long id;
    private Long carId;
    private String taskName;
    private LocalDateTime voiceStartTime;
    private LocalDateTime voiceEndTime;
    private Integer taskStatus;
    private String ossObjectName;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
