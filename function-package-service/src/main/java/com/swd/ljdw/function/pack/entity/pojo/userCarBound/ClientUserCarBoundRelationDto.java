package com.swd.ljdw.function.pack.entity.pojo.userCarBound;

import com.swd.ljdw.commons.pojo.business.TimeRangePageDto;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

@Data
@ApiModel("亚马逊单号管理请求参数")
public class ClientUserCarBoundRelationDto extends TimeRangePageDto {
    @ApiModelProperty(value = "id")
    private Long id;
    @ApiModelProperty(value = "亚马逊订单号")
    private String amazonOrder;
    @ApiModelProperty(value = "修改后的亚马逊订单号")
    private String amazonOrderAfter;
    @ApiModelProperty(value = "carId")
    private Long carId;
    @ApiModelProperty(value = "imei号")
    private String imei;
    @ApiModelProperty(value = "创建时间")
    private String createTime;
    @ApiModelProperty(value = "更新时间")
    private String updateTime;
    @ApiModelProperty(value = "是否删除")
    private Integer deleted;
    @ApiModelProperty(value = "批量订单号")
    private List<String> amazonOrderList;

    public ClientUserCarBoundRelationDto(){

    }

    public ClientUserCarBoundRelationDto(Long id,String amazonOrder,String createTime,String updateTime,Integer deleted){
        this.id = id;
        this.amazonOrder = amazonOrder;
        this.createTime = createTime;
        this.updateTime = updateTime;
        this.deleted = deleted;
    }
}
