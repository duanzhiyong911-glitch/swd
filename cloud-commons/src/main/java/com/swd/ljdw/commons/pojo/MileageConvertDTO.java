package com.swd.ljdw.commons.pojo;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.math.BigDecimal;

/**
 * @author ZhangQin
 * @description 里程换算DTO
 * @date 2023/9/26
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@ToString
public class MileageConvertDTO {

    @ApiModelProperty(value = "里程")
    private BigDecimal mileage;

    @ApiModelProperty(value = "单位")
    private String unit;

    @ApiModelProperty(value = "里程字符串(里程和单位拼接)")
    private String mileageStr;

    public void setMileageStr(){
        if (mileage != null) {
            this.mileageStr = String.format("%.2f", mileage) + unit;
            return;
        }
        this.mileageStr = "-" + unit;
    }

    public String getMileageStr(){
        return mileage != null ? String.format("%.2f", mileage) + unit : "-" + unit;
    }
    
    public String getMileage2String(){
        return mileage != null ? String.format("%.2f", mileage) : "-";
    }
    
    public MileageConvertDTO(BigDecimal mileage, String unit) {
        this.mileage = mileage;
        this.unit = unit;
        this.setMileageStr();
    }
}
