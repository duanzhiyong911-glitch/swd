package com.swd.ljdw.location.entity.dto.business;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/***
 * 油量统计
 */
@Data
@NoArgsConstructor
public class OilStaBo implements Serializable {

    private static final long serialVersionUID = 8822570521566018280L;
    @ApiModelProperty(value = "车辆id")
    @JsonSerialize(using = ToStringSerializer.class)
    private Long carId;
    @ApiModelProperty(value = "imei")
    private String imei;
    @ApiModelProperty(value = "设备名称")
    private String machineName;
    @ApiModelProperty(value = "用户姓名")
    private String userName;
    @ApiModelProperty(value = "加油次数")
    private Integer refuelCount;
    @ApiModelProperty(value = "加油总量")
    private Double totalRefuel;
    @ApiModelProperty(value = "偷油次数")
    private Integer stealCount;
    @ApiModelProperty(value = "偷油总量")
    private Double totalSteal;
    @ApiModelProperty(value = "油耗")
    private Double oilConsumption;
    @ApiModelProperty(value = "平均油耗L/100km")
    private Double fuelAvg;
    @ApiModelProperty(value = "总里程")
    private Double mileage;
    @ApiModelProperty(value = "总里程 米")
    private Integer mileageMeter;
    @ApiModelProperty(value = "均速 km/h")
    private Double speedAvg;
    @ApiModelProperty(value = "是否存在ACC")
    private Boolean haveAcc;
    @ApiModelProperty(value = "油量变化")
    private List<OilSta> oilStas;
    @ApiModelProperty(value = "加油区间 两两一组")
    private List<RefuelSta> refuelIntervals;
    @ApiModelProperty(value = "偷油区间 两两一组") // 废弃
    private List<RefuelSta> stealIntervals;
    @ApiModelProperty(value = "副油箱1 加油区间 两两一组")
    private List<RefuelSta> oil1RefuelIntervals;
    @ApiModelProperty(value = "副油箱1  偷油区间 两两一组") // 废弃
    private List<RefuelSta> oil1StealIntervals;
    @ApiModelProperty(value = "加油总时间")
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
        this.refuelCount = 0;
        this.totalRefuel = 0D;
        this.totalSteal = 0D;
        this.oilConsumption = 0D;
        this.fuelAvg = 0D;
        this.mileage = 0D;
        this.mileageMeter = 0;
        this.speedAvg = 0D;
        this.stealCount = 0;
        this.totalRefuelTimes = 0L;
        this.oil1RefuelIntervals = new ArrayList<>();
        this.oil1StealIntervals = new ArrayList<>();
    }
}
