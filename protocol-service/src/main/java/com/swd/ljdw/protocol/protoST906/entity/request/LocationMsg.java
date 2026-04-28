package com.swd.ljdw.protocol.protoST906.entity.request;

import com.swd.ljdw.protocol.pojo.Location;
import com.swd.ljdw.protocol.protoST906.entity.PackageData;
import lombok.Data;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

@Data
public class LocationMsg extends Location {

    /**
     * true-有效，false-无效
     */
    private boolean validDataFlag;

    ////////======GPS信息
    /**
     * 日期
     */
    private Long dateTime;
    /**
     * 卫星数量
     */
    private Integer gpsCnt;
    /**
     * 纬度
     */
    private Double lat;
    /**
     * 经度
     */
    private Double lon;
    /**
     * 速度 值范围是：0x00~0xFF 表示范围 0~255 km/h
     */
    private Integer speed;
    /**
     * 方向
     */
    private Integer direction;
    /**
     * 定位状态
     */
    private Boolean pointed;
    ////////======GPS信息

    ////////======终端信息内容
    private byte[] terInfo;
    /**
     * 电压等级（0-6）
     */
    private Integer power;
    /**
     * gsm信号强度  0：无信号1：信号极弱2：信号较弱3：信号良好4：信号强
     */
    private Integer gsmLevel;
    /**
     * 流水号
     */
    private String serNo;
    /**
     * imei
     */
    private String imei;
    /**
     * 终端报警信息
     */
    private Set<Integer> alarmTypes = new HashSet<>();
    /**
     * 额外字段
     */
    private Map<String, String> exData = new HashMap<>();
    /**
     * 状态字段
     */
    private Set<Integer> statuSet;
    /**
     * acc状态
     */
    private Boolean accState;
    /**
     * 电阻值
     */
    private Integer resistance;

    private PackageData packageData;
    private int machineTypdId;
    ////////======终端信息内容



}
