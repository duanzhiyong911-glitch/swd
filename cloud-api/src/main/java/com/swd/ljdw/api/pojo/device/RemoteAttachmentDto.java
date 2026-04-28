package com.swd.ljdw.api.pojo.device;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.io.Serializable;

/**
 * @Description
 * @Author ZCone
 * @Since 2023/8/30 20:13
 */
@Data
@ToString
@NoArgsConstructor
@AllArgsConstructor
@ApiModel("附件实体")
public class RemoteAttachmentDto implements Serializable {

    /** id */
    @ApiModelProperty("附件id")
    private String id;
    /** 车辆id */
    @ApiModelProperty("附件批次id")
    private String attachmentBatchId;
    /** 照片名称 */
    @ApiModelProperty("照片名称")
    private String pictureName;
    /** 经度 */
    @ApiModelProperty("经度")
    private Double lon;
    /** 纬度 */
    @ApiModelProperty("纬度")
    private Double lat;
    /**
     * 经度
     */
    @ApiModelProperty("经度（转换后）")
    private Double lonc;
    /**
     * 纬度
     */
    @ApiModelProperty("纬度（转换后）")
    private Double latc;
    /** 图片地址 */
    @ApiModelProperty("图片地址")
    private String url;
    /** 备注 */
    @ApiModelProperty("备注")
    private String remark;
    /** 更新时间 */
    @ApiModelProperty("更新时间")
    private String updateTime;
    /** 创建时间 */
    @ApiModelProperty("创建时间")
    private String createTime;

}
