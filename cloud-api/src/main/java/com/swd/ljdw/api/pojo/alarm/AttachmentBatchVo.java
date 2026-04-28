package com.swd.ljdw.api.pojo.alarm;

import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.Date;
import java.util.List;

/**
 * @author LSY
 * @since 2023/8/18
 */
@Data
@Schema(name = "AttachmentBatchVo", description = "附件批次VO")
public class AttachmentBatchVo {
    /**
     * 主键id
     */
    @Schema(description = "主键", example = "1", type = "String")
    private String id;
    /**
     * 车辆ID
     */
    @Schema(description = "车辆Id", example = "1", type = "Long")
    private Long carId;
    /**
     * imei
     */
    @Schema(description = "imei", example = "1", type = "String")
    private String imei;
    /**
     * 设备名称
     */
    @Schema(description = "设备名称", example = "1", type = "String")
    private String machineName;
    /**
     * 备注
     */
    @Schema(description = "备注", example = "1", type = "String")
    private String remark;
    /**
     * 更新时间
     */
    @Schema(description = "更新时间", example = "2024-01-01 00:00:00", type = "Date", format = "yyyy-MM-dd HH:mm:ss")
    private Date updateTime;
    /**
     * 创建时间
     */
    @Schema(description = "创建时间", example = "2024-01-01 00:00:00", type = "Date", format = "yyyy-MM-dd HH:mm:ss")
    private Date createTime;

    /**
     * 图片数量
     */
    @Schema(description = "图片数量", example = "1", type = "Integer")
    private Integer imgSum;

    /**
     * 视频数量
     */
    @Schema(description = "视频数量", example = "1", type = "Integer")
    private Integer videoSum;
    /**
     * 附件
     */
    @ArraySchema(schema = @Schema(implementation = AttachmentVo.class, name = "List<AttachmentVo>", description = "附件列表"))
    private List<AttachmentVo> attachmentList;
}
