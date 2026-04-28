package com.swd.ljdw.user.entity.pojo.postionsta;

import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.List;

/***
 * 油量统计
 */
@Data
@NoArgsConstructor
public class OilStaBo implements Serializable {

    private static final long serialVersionUID = 8822570521566018280L;
    private Long carId;
    /** imei */
    private String imei;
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

    /**是否存在ACC*/
    private Boolean haveAcc;

    /**油量变化  */
    private List<OilSta> oilStas;
    /**加油区间 两两一组*/
    private List<RefuleSta> refuelIntervals;

    /**偷油区间 两两一组*/
    private List<RefuleSta> stealIntervals;

    /**副油箱1 加油区间 两两一组*/
    private List<RefuleSta> oil1RefuelIntervals;

    /**副油箱1  偷油区间 两两一组*/
    private List<RefuleSta> oil1StealIntervals;

   /**加油总时间*/
    private Long totalRefuelTimes;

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
