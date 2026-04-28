package com.swd.ljdw.multimedia.entity.po;

import lombok.Data;

/**
 * @author LSY
 * @since 2023/6/28
 */
@Data
public class VoiceDownloadTaskPo {
    private Long id;
    private Long carId;
    private String taskName;
    private String voiceStartTime;
    private String voiceEndTime;
    private Integer taskStatus;
    private String ossObjectName;
    private String createTime;
    private String updateTime;
}
