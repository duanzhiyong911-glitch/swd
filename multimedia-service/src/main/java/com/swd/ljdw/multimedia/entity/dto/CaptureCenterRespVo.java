package com.swd.ljdw.multimedia.entity.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.util.Date;

@Data
public class CaptureCenterRespVo {
    /**
     * 附件id
     */
    private String attachmentId;
    /**
     * imei
     */
    private String imei;
    /**
     * 设备名称
     */
    private String machineName;
    /**
     * 图片名称
     */
    private String pictureName;
    /**
     * 经度
     */
    private Double lon;
    /**
     * 纬度
     */
    private Double lat;
    /**
     * 经度
     */
    private Double lonc;
    /**
     * 纬度
     */
    private Double latc;
    /**
     * 创建时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date createTime;
    /**
     * 图片地址
     */
    private String url;

}
