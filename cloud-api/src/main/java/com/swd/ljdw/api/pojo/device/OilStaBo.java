package com.swd.ljdw.api.pojo.device;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/***
 * 油量统计
 */
@Data
@NoArgsConstructor
public class OilStaBo implements Serializable {

    private static final long serialVersionUID = 8822570521566018280L;
    @JsonSerialize(using = ToStringSerializer.class)
    private Long carId;
    /** imei */
    private String imei;
    private String machineName;
    private String userName;
//    /**加油次数*/
//    private Integer refuelCount;
    /**加油总量*/
    private Double totalRefuel;
    /**油耗*/
    private Double oilConsumption;
    /**平均油耗L/100km*/
    private Double fuelAvg;
    /**总里程*/
    private Double mileage;
    /**均速 km/h*/
    private Double speedAvg;
    /**加油次数*/
    private Integer refuelCount;
    /**
     * 偷油次数
     */
    private Integer stealCount;
    /**
     * 偷油总量
     */
    private Double totalSteal;

    /**是否存在ACC*/
    private Boolean haveAcc;

   /**加油总时间*/
    private Long totalRefuelTimes;

    /**
     * 油量分析图地址
     */
    private String url;

    /**
     * 导出时间
     */
    private String exportTime;

    /**
     * 加油次数、耗油等初始化为0
     * @author saiuna
     * @Date: 2021/3/8  17:47
     */
    public OilStaBo(Long carId, String imei) {
        this.carId = carId;
        this.imei = imei;
//        this.refuelCount = 0;
        this.totalRefuel = 0D;
        this.oilConsumption = 0D;
        this.fuelAvg = 0D;
        this.mileage = 0D;
        this.speedAvg = 0D;
    }
}
