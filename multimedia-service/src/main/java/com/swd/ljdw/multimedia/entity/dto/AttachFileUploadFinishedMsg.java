package com.swd.ljdw.multimedia.entity.dto;

import lombok.Data;

/**
 * @author LSY
 * @since 2022/11/9
 */
@Data
public class AttachFileUploadFinishedMsg {
    private String fileName;
    /**
     * 0x00：图片
     * 0x01：音频
     * 0x02：视频
     * 0x03：文本
     * 0x04：其它
     */
    private short fileType;
    private String attachBatchId;

    private String serialNo;
}
