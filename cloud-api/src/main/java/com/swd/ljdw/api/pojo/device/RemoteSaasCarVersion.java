package com.swd.ljdw.api.pojo.device;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * @author zcone
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class RemoteSaasCarVersion {
    @ApiModelProperty(value = "主键id")
    private Long id;
    @ApiModelProperty(value = "车辆id")
    private Long carId;
    @ApiModelProperty(value = "imei号")
    private String imei;
    @ApiModelProperty(value = "版本id")
    private Long versionId;
    @ApiModelProperty(value = "逻辑删除：1.是 0.否")
    private Integer deleted;
    @ApiModelProperty(value = "创建时间")
    private Date createTime;
    @ApiModelProperty(value = "更新时间")
    private Date updateTime;
}
