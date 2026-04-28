package com.swd.ljdw.function.pack.entity.pojo.userCarBound;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

@Data
public class ClientUserCarBoundRelationVo{
    @ApiModelProperty(value = "id")
    private Long id;
    @ApiModelProperty(value = "亚马逊订单号")
    private String amazonOrder;
    @ApiModelProperty(value = "carId")
    private Long carId;
    @ApiModelProperty(value = "imei号")
    private String imei;
    @ApiModelProperty(value = "创建时间")
    private String createTime;
    @ApiModelProperty(value = "更新时间")
    private String updateTime;
    @ApiModelProperty(value = "是否删除")
    private String deleted;
    @ApiModelProperty(value = "imei号列表")
    private List<String> imeiList;
}
