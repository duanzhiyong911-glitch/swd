package com.swd.ljdw.location.entity.po;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

import java.io.Serializable;

/**
 * @Description OilVolumeAnalysis
 * @Author wangyi
 * @Date 2024-11-02
 */
@Accessors(chain = true)
@TableName("t_oil_volume_analysis")
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(exclude = {"id"})
@Data
public class OilVolumeAnalysis implements Serializable {
    
    private static final long serialVersionUID = 1L;
    
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;
    
    @TableField("carId")
    private Long carId;
    
    /**
     * imei
     */
    @TableField("imei")
    private String imei;
    
    /**
     * acc状态 0关 1 开
     */
    @TableField("acc_status")
    private Integer accStatus;
    
    /**
     * 主油箱
     */
    @TableField("oil")
    private Double oil;
    
    /**
     * 副油箱
     */
    @TableField("oil1")
    private Double oil1;
    
    /**
     * 定位时间
     */
    @TableField("pointDt")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private String pointDt;
    
    /**
     * 速度
     */
    @TableField("speed")
    private Integer speed;
    
    /**
     * 加减油状态 0 加油 1减油
     */
    @TableField("type")
    private Integer type;
    
    /**
     * 原始经度
     */
    @TableField("lon")
    private Double lon;
    /**
     * 原始纬度
     */
    @TableField("lat")
    private Double lat;
    /**
     * 校准后的经度
     */
    @TableField("lonc")
    private Double lonc;
    
    /**
     * 校准后的纬度
     */
    @TableField("latc")
    private Double latc;
    
    /**
     * pointDt的时间戳
     */
    @TableField("refuleTimeStamp")
    private Long refuleTimeStamp;
    
    /**
     * 油箱类型
     */
    @TableField("fuelTankType")
    private Integer fuelTankType;
    
    /**
     * 副油箱开关状态
     */
    @TableField("auxSwitch")
    private Integer auxSwitch;
    
    public OilVolumeAnalysis(Long carId, String imei, Integer accStatus, Double oil, Double oil1, String pointDt, Integer speed, Integer type) {
        this.carId = carId;
        this.imei = imei;
        this.accStatus = accStatus;
        this.oil = oil;
        this.oil1 = oil1;
        this.pointDt = pointDt;
        this.speed = speed;
        this.type = type;
    }
    
    public OilVolumeAnalysis(Long carId, String imei, Integer accStatus, Double oil, Double oil1, String pointDt, Integer speed, Integer type, Double lon, Double lat, Double lonc, Double latc, Long refuleTimeStamp) {
        this.carId = carId;
        this.imei = imei;
        this.accStatus = accStatus;
        this.oil = oil;
        this.oil1 = oil1;
        this.pointDt = pointDt;
        this.speed = speed;
        this.type = type;
        this.lon = lon;
        this.lat = lat;
        this.lonc = lonc;
        this.latc = latc;
        this.refuleTimeStamp = refuleTimeStamp;
    }
}
