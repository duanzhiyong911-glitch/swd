package com.swd.ljdw.function.pack.entity.pojo.userCarBound;

import io.swagger.annotations.ApiModelProperty;
import lombok.*;

/**
 * @Description C端用户绑定设备
 * @Author ZCone
 * @Since 2023/1/18 9:29
 */
@Data
@ToString
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserCarBoundForNickNameDto {

    @ApiModelProperty(value = "车辆id")
    private Long carId;

    @ApiModelProperty(value = "昵称")
    private String nickName;

}
