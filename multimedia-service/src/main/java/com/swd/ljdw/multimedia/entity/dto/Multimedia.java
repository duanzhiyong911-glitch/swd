package com.swd.ljdw.multimedia.entity.dto;


import lombok.Data;


/**
 * <p>Description: </p>
 *
 * @author xuejun
 * @date 2020年3月19日 下午2:31:48
 */
@Data
public class Multimedia {
    /**
     * 指令流水号
     */
    private String SerialNo;
    /**
     * 设备imei
     **/
    private String imei;
    /**
     * 多媒体Id >0
     */
    private Integer multimediaId;
    /**
     * 多媒体类型 0：图像；1：音频；2：视频；
     */
    private Short multimediaType;
    /**
     * 多媒体格式编码 0：JPEG；1：TIF；2：MP3；3：WAV；4：WMV；其他保留
     */
    private Short multimediaFormatEncoding;
    /**
     * 事件项编码 0：平台下发指令；1：定时动作；2：抢劫报警触发；3：碰撞侧翻报警触发；其他保留
     */
    private Short eventEncoding;
    /**
     * 通道ID 摄像头通道
     */
    private Short channelId;
    /**
     * 位置信息汇报
     */
    private Position position;
    /**
     * 多媒体数据包
     */
    private byte[] multimediaContent;
    /**
     * 多媒体数据包序号
     */
    private Integer serialNum;
    /**
     * 多媒体数据包总数
     */
    private Integer totalPackage;
    /**
     * 接收时间
     */
    private String recTime;
}
