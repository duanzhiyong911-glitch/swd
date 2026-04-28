package com.swd.ljdw.location.entity.vo;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.util.Objects;

/**
 * <p>
 *
 * </p>
 *
 * @author ch
 * @since 2024-03-13
 */
@Getter
@Setter
@Accessors(chain = true)
@NoArgsConstructor
@AllArgsConstructor
public class OilVolumeAnalysisVO implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long carId;

    /**
     * imei
     */
    private String imei;

    /**
     * acc状态 0关 1 开
     */
    private Integer accStatus;

    /**
     * 主油箱
     */
    private Double oil;

    /**
     * 定位时间
     */
    private String pointDt;

    /**
     * 速度
     */
    private Integer speed;

    /**
     * 加减油状态 0 加油 1减油
     */
    private Integer type;

    /**
     * 原始经度
     */
    private Double lon;
    /**
     * 原始纬度
     */
    private Double lat;
    /**
     * 校准后的经度
     */
    private Double lonc;

    /**
     * 校准后的纬度
     */
    private Double latc;

    /**
     * pointDt的时间戳
     */
    private Long refuleTimeStamp;

    /**
     * 油箱类型
     */
    private Integer fuelTankType;
    /**
     * 副油箱开关状态
     */
    private Integer auxSwitch;

    public OilVolumeAnalysisVO(Long carId, String imei, Integer accStatus, Double oil, Double oil1, String pointDt, Integer speed, Integer type) {
        this.carId = carId;
        this.imei = imei;
        this.accStatus = accStatus;
        this.oil = oil;
        this.pointDt = pointDt;
        this.speed = speed;
        this.type = type;
    }

    public OilVolumeAnalysisVO(Long carId, String imei, Integer accStatus, Double oil, String pointDt, Integer speed, Integer type, Double lon, Double lat, Double lonc, Double latc, Long refuleTimeStamp) {
        this.carId = carId;
        this.imei = imei;
        this.accStatus = accStatus;
        this.oil = oil;
        this.pointDt = pointDt;
        this.speed = speed;
        this.type = type;
        this.lon = lon;
        this.lat = lat;
        this.lonc = lonc;
        this.latc = latc;
        this.refuleTimeStamp = refuleTimeStamp;
    }

    @Override
    public boolean equals(Object o) {
        if (!(o instanceof OilVolumeAnalysisVO)) return false;
        OilVolumeAnalysisVO that = (OilVolumeAnalysisVO) o;
        return Objects.equals(carId, that.carId) && Objects.equals(pointDt, that.pointDt) && Objects.equals(type, that.type) && Objects.equals(lon, that.lon) && Objects.equals(lat, that.lat);
    }

    @Override
    public int hashCode() {
        return Objects.hash(carId, pointDt, type, lon, lat);
    }
}
