package com.swd.ljdw.user.entity.pojo.business;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 统计 key-value
 * @author: saiuna
 * @Date: 2020/12/17  14:25
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ChartDto {

    @ApiModelProperty(value = "名称")
    private Object name;

    @ApiModelProperty(value = "值")
    private Object value;

    @Override
    public String toString() {
        final StringBuilder sb = new StringBuilder("ChartDto{");
        sb.append("name=").append(name.toString());
        sb.append(", value=").append(value.toString());
        sb.append('}');
        return sb.toString();
    }
}
