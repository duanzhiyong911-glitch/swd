package com.swd.ljdw.api.pojo.device;

import lombok.Data;

import java.io.Serializable;
import java.util.Objects;

/**
 *  轨迹计算-归档
 *
 * @author saiuna
 * @date 2021-01-11 11:08:09
 */
@Data
public class RemotePositionArchive implements Serializable {

    public RemotePositionArchive() {}
    public RemotePositionArchive(String imei, Long carId, String createTime) {
        this.imei = imei;
        this.carId = carId;
        this.stops = 0;
        this.speeds = 0;
        this.mileages = 0;
        this.createTime = createTime;
    }

    private static final long serialVersionUID = 1L;

    private String imei;

    private Long carId;
    /**
     * 停止次数
     */
    private Integer stops;
    /**
     * 超速次数
     */
    private Integer speeds;
    /**
     * 日里程
     */
    private Integer mileages;
    /**
     * 时区
     */
    private Integer timeZone;
    /**
     * 时间
     */
    private String createTime;


    @Override
    public String toString() {
        final StringBuilder sb = new StringBuilder("PositionArchive{");
        sb.append("imei='").append(imei).append('\'');
        sb.append(", carId=").append(carId);
        sb.append(", stops=").append(stops);
        sb.append(", speeds=").append(speeds);
        sb.append(", mileages=").append(mileages);
        sb.append(", timeZone=").append(timeZone);
        sb.append(", createTime='").append(createTime).append('\'');
        sb.append('}');
        return sb.toString();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        RemotePositionArchive that = (RemotePositionArchive) o;
        return Objects.equals(imei, that.imei) && Objects.equals(carId, that.carId) && Objects.equals(stops, that.stops) && Objects.equals(speeds, that.speeds) && Objects.equals(mileages, that.mileages) && Objects.equals(timeZone, that.timeZone) && Objects.equals(createTime, that.createTime);
    }

    @Override
    public int hashCode() {
        return Objects.hash(imei, carId, stops, speeds, mileages, timeZone, createTime);
    }
}
