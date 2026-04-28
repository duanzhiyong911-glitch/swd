package com.swd.ljdw.alarm.entity.dto.mid;

import com.swd.ljdw.alarm.entity.po.CarAlarm;

/**
 * @author LSY
 * @since 2022/6/7
 */
public class CarAlarmDto extends CarAlarm {
    /** imei号*/
    private String imei;
    /**
     * 告警通道号.
     */
    private String channelId;

    public String getImei() {
        return imei;
    }

    public void setImei(String imei) {
        this.imei = imei;
    }

    public String getChannelId() {
        return channelId;
    }

    public void setChannelId(String channelId) {
        this.channelId = channelId;
    }

    @Override
    public String toString() {
        return "CarAlarmDto{" +
                "imei='" + imei + '\'' +
                ", channelId='" + channelId + '\'' +
                '}';
    }
}
