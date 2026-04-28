package com.swd.ljdw.function.pack.entity.pojo.position;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.List;

@Data
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class ToClientPositionDay {

    @ApiModelProperty(value = "有轨迹的日期")
    private List<String> days;
}
