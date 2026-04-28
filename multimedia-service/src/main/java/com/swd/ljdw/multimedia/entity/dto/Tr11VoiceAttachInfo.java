package com.swd.ljdw.multimedia.entity.dto;


import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Tr11VoiceAttachInfo {
    /**
     * 录音模式
     **/
    private Integer voiceMode;
    /**
     * 会话id
     **/
    private String sessionId;
    /**
     * 会话包序号
     **/
    private String sessionPackSeqNumber;
    /**
     * 会话总包数
     **/
    private String sessionPackTotal;
    /**
     * 会话包属性
     **/
    private Integer sessionPackInfo;
    /**
     * 文件类型: 4 wav,5 ogg,6 mp3,7 amr
     */
    private Integer fileType;
    /**
     * 平台指令id
     */
    private Long platformId;
    /**
     * 录音开始时间
     */
    private String voiceStartTime;
}
