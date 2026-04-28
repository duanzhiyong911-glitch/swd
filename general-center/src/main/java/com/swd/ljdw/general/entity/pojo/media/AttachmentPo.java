package com.swd.ljdw.general.entity.pojo.media;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Date;

/**
 * @author ljy
 */
@Data
public class AttachmentPo {
    /**
     * 主键id
     */
    @ApiModelProperty(value = "附件主键")
    private String id;
    /**
     * 附件批次id
     */
    @ApiModelProperty(value = "附件批次id")
    private String attachmentBatchId;
    /**
     * 图片名称
     */
    @ApiModelProperty(value = "图片名称")
    private String pictureName;
    /**
     * 经度
     */
    @ApiModelProperty(value = "经度")
    private Double lon;
    /**
     * 纬度
     */
    @ApiModelProperty(value = "纬度")
    private Double lat;
    /**
     * 图片地址
     */
    @ApiModelProperty(value = "图片地址")
    private String url;
    /**
     * 备注
     */
    @ApiModelProperty(value = "备注")
    private String remark;
    /**
     * 更新时间
     */
    @ApiModelProperty(value = "更新时间")
    private Date updateTime;
    /**
     * 创建时间
     */
    @ApiModelProperty(value = "创建时间")
    private Date createTime;

}
