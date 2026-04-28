package com.swd.ljdw.device.entity.po;

import com.swd.ljdw.device.entity.dto.ToClientTreeCar;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.List;

/**
 * @Description 车辆分组
 * @Author ZCone
 * @Since 2023/1/17 15:56
 */
@Data
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class ToClientCarGroup {

    @ApiModelProperty(value = "用户id")
    private Long userId;

    @ApiModelProperty(value = "用户id")
    private List<ToClientTreeCar> cars;

    @ApiModelProperty(value = "总数")
    private Integer allCount = 0;

    @ApiModelProperty(value = "在线数量")
    private Integer onlineCount = 0;

    @ApiModelProperty(value = "离线数量")
    private Integer offlineCount = 0;

    @ApiModelProperty(value = "未激活数量")
    private Integer notActiveCount = 0;

}
