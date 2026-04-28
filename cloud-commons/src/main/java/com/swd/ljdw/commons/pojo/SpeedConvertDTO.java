package com.swd.ljdw.commons.pojo;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.math.BigDecimal;

/**
 * @author ZhangQin
 * @description 速度换算DTO
 * @date 2023/9/26
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@ToString
public class SpeedConvertDTO {

    @ApiModelProperty(value = "速度")
    private BigDecimal speed;

    @ApiModelProperty(value = "单位")
    private String unit;

    @ApiModelProperty(value = "速度字符串(速度和单位拼接)")
    private String speedStr;

    public void setSpeedStr(){
        if (speed != null) {
            this.speedStr = String.format("%.2f", speed) + unit;
            return;
        }
        this.speedStr = "-" + unit;
    }

    public String getSpeedStr(){
        return speed != null ? String.format("%.2f", speed) + unit : "-" + unit;
    }
    
    public String getSpeed2String(){
        return speed != null ? String.format("%.2f", speed) : "-";
    }
    
    public SpeedConvertDTO(BigDecimal speed, String unit) {
        this.speed = speed;
        this.unit = unit;
        this.setSpeedStr();
    }
}
