package com.swd.ljdw.multimedia.entity.pojo;

import com.swd.ljdw.multimedia.entity.dto.Tr11VoiceAttachInfo;
import lombok.Builder;
import lombok.Data;

@Builder
@Data
public class MergeVoiceFileInfoParams {
    /**
     * imei
     */
    private String imei;
    /**
     * 年月日
     */
    private String date;
    /**
     * 小时
     */
    private String hour;
    /**
     * 输入文件路径
     */
    private String inputDir;
    /**
     * 输入文件格式
     */
    private String inputFormat;
    /**
     * 输出文件路径
     */
    private String outputDir;
    /**
     * 输出文件格式
     */
    private String outputFormat;

    /**
     * 输出文件名称
     */
    private String outputFileName;

    /**
     * 合并文件名称
     */
    private String mergeVoiceFileName;

    /**
     * 合并录音列表key
     */
    private String mergeVoiceListKey;

    /**
     *
     */
    private String mergeVoiceUuid;
    /**
     * 是否是合并事件
     */
    private Boolean isMergeEvent;
    /**
     * 是否是结束包
     */
    private Boolean isOverPackage;
    /**
     * 录音扩展信息
     */
    private Tr11VoiceAttachInfo voiceAttachInfo;
}
