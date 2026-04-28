package com.swd.ljdw.location.entity.dto.third;

import lombok.NoArgsConstructor;

/**
 * 油量
 * @author: saiuna
 * @Date: 2020/10/15  12:28
 */
@NoArgsConstructor
public class OilDTO {

    /** 主油箱剩余油量; 默认返回0*/
    private Double oil;


    private Double oil1;


    /**
     * 主油箱剩余油量;
     * @return  Default:  0
     * */
    public Double getOil() {
        return oil == null ? 0D : oil;
    }

    public void setOil(Double oil) {
        this.oil = oil;
    }

    /**
     * 副油箱剩余油量ov1;
     * @return  Default:  0
     * */
    public Double getOil1() {
        return oil1 == null ? 0D : oil1;
    }

    public void setOil1(Double oil1) {
        this.oil1 = oil1;
    }

    public Double getTotalOil() {
        return getOil() + getOil1();
    }
    
    public OilDTO(Double oil, Double oil1) {
        this.oil = oil == null ? 0D : oil;
        this.oil1 = oil1 == null ? 0D : oil1;
    }
}
