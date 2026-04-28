package com.swd.ljdw.function.pack.entity.pojo.message;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

@Data
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class ToClientUpdateRingDto {


    @ApiModelProperty(value = "铃声")
    private Integer ring;
}
