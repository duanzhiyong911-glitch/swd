package com.swd.ljdw.device.entity.pojo.vo;

import com.swd.ljdw.device.entity.pojo.query.OldBaseReqVO;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class OfflineCarVo  extends OldBaseReqVO {
//    @ApiModelProperty(value = "token")
//    private String token;
    @ApiModelProperty(value = "组织id")
    private Long entId;
    @ApiModelProperty(value = "是否包含下级")
    private Boolean recursion = false;
    @ApiModelProperty(value = "设备id")
    private Long carId;
    private Integer count = 0;
    private String minInterval;
    private  String maxInterval;
}
