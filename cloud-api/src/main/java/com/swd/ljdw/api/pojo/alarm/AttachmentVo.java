package com.swd.ljdw.api.pojo.alarm;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.Date;

/**
 * @author LSY
 * @since 2023/8/18
 */
@Data
@Schema(name = "AttachmentVo", description = "附件信息VO")
public class AttachmentVo {
    /**
     * 主键id
     */
    @Schema(description = "附件主键",example = "1",type = "String")
    private String id;
    /**
     * 附件批次id
     */
    @Schema(description = "附件批次id",example = "1",type = "String")
    private String attachmentBatchId;
    /**
     * 图片名称
     */
    @Schema(description = "图片名称",example = "1",type = "String")
    private String pictureName;
    /**
     * 经度
     */
    @Schema(description = "经度",example = "1",type = "String")
    private Double lon;
    /**
     * 纬度
     */
    @Schema(description = "纬度",example = "1",type = "String")
    private Double lat;
    /**
     * 图片地址
     */
    @Schema(description = "图片地址",example = "1",type = "String")
    private String url;
    /**
     * 备注
     */
    @Schema(description = "备注",example = "1",type = "String")
    private String remark;
    /**
     * 更新时间
     */
    @Schema(description = "更新时间",example = "1",type = "Date",format = "yyyy-MM-dd HH:mm:ss")
    private Date updateTime;
    /**
     * 创建时间
     */
    @Schema(description = "创建时间",example = "1",type = "Date",format = "yyyy-MM-dd HH:mm:ss")
    private Date createTime;

}

