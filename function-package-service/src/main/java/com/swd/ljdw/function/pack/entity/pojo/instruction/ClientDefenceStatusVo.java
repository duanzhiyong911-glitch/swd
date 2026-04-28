package com.swd.ljdw.function.pack.entity.pojo.instruction;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @Description 设防状态VO
 * @Author ZCone
 * @Since 2023/4/14 17:32
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ClientDefenceStatusVo {

    @ApiModelProperty("设防状态：0.撤防 1.设防")
    private String defenceStatus;

}
