package com.swd.ljdw.user.entity.dto.req;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author LSY
 * @since 2024/4/1
 */
@Data
@ApiModel("添加轨迹分享（指定有效时长）请求实体")
public class AddHistoryShareReqDto {
    @ApiModelProperty(value = "分享名称",example = "分享轨迹")
    private String name;
    @ApiModelProperty(value = "车辆id",example = "456")
    private Long carId;
    @ApiModelProperty(value = "有效期（小时）",example = "24")
    private Integer hours;
    @ApiModelProperty(value = "备注", example = "分享的轨迹信息")
    private String remark;
    @ApiModelProperty(value = "语言",example = "zh_CN")
    private String lang;
    @ApiModelProperty(value = "时区",example = "8")
    private Integer timeZone;
    @ApiModelProperty(value = "分享url", example = "url")
    private String shareUrl;
    @ApiModelProperty(value = "分享类型 1.设备轨迹分享 2.历史行程轨迹分享", example = "1")
    private Integer shareType;
}
