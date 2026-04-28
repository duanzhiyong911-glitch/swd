package com.swd.ljdw.user.entity.dto.req;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author LSY
 * @since 2024/4/1
 */
@Data
@ApiModel("添加轨迹分享（指定起始时间）接口请求实体")
public class AddNewsHistoryShareReqDto {
    @ApiModelProperty(value = "分享名称",example = "分享轨迹")
    private String name;
    @ApiModelProperty(value = "车辆id",example = "456")
    private Long carId;
    @ApiModelProperty(value = "开始时间",example = "2023-04-13 10:00:00")
    private String startTime;
    @ApiModelProperty(value = "结束时间",example = "2023-04-14 10:00:00")
    private String endTime;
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
