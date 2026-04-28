package com.swd.ljdw.multimedia.entity.dto;

import lombok.Data;

import java.io.Serializable;

/**
 * 抓拍中心
 *
 * @author ljy
 */
@Data
public class AttachmentBatch implements Serializable {
    /**
     * id
     */
    private String Id;
    /**
     * 车辆id
     */
    private Long carId;
    /**
     * imei
     */
    private String imei;
    /**
     * 设备名称
     */
    private String machineName;
    /**
     * 备注
     */
    private String remark;
    /**
     * 更新时间
     */
    private String updateTime;

    /**
     * 创建时间
     */
    private String createTime;

    private Integer imgSum;

    private Integer videoSum;

    /**
     * 附件类型
     */
    private Integer attachmentBatchType;

}
