package com.swd.ljdw.multimedia.entity.po;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * @author zcone
 */
@Data
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class VoiceCache {

    /** 语音id */
    private String voiceId;
    /** imei */
    private String imei;
    /** 接收时间 */
    private String recTime;
    /** 状态 */
    private Integer state;

    /** 录音文件oss存储的链接 */
    private String url;

    /** 录音时长(单位：毫秒) */
    private Long duration;

    /**
     * 声音标识，0是空包，1是声音包
     */
    private Integer voiceIdentification;

    /**
     * 文件类型,0p普通录音，1高清录音
     */
    private Integer voiceQuality;

    /** 逻辑删除：1.是 0.否 */
    private Integer deleted;

}
