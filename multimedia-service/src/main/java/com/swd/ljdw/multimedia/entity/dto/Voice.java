package com.swd.ljdw.multimedia.entity.dto;

import lombok.Data;


/**
 * 语音
 *
 * @author Leon
 * 2018年5月23日 上午9:13:46
 */
@Data
public class Voice {
    /**
     * 语音id
     */
    private String voiceId;
    /**
     * imei
     */
    private String imei;
    /**
     * 接收时间
     */
    private String recTime;
    /**
     * 状态
     */
    private Integer state;
    /**
     * 语音内容
     */
    private byte[] voiceContent;

    private Integer voiceSeqId;
    /**
     * 总包数
     */
    private Integer packageCount;

    /**
     * 录音文件oss存储的链接
     */
    private String url;

    /**
     * 录音时长(单位：毫秒)
     */
    private Long duration;

    /**
     * 对象存储中，录音dat文件的url
     */
    private String ossUrl;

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

    private String oriFileName;

    /**
     * 录音开始时间
     */
    private String voiceStartTime;

    /**
     * 平台唯一id
     */
    private String requestId;

    /**
     * 录音扩展信息
     */
    private String voiceExtObj;

    /** 会话id**/
    private String sessionId;

}
