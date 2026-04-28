package com.swd.ljdw.function.pack.entity.pojo.Package.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author yanzu
 * @description 免费体验参数
 * @create 2023-08-11 16:33
 **/
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FreeExperienceDTO {

    @ApiModelProperty(value = "车辆编号")
    private Long carId;
}
