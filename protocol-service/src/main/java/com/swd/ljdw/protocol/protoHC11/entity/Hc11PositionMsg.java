package com.swd.ljdw.protocol.protoHC11.entity;

import com.swd.ljdw.protocol.pojo.LbsInfo;
import com.swd.ljdw.protocol.pojo.WifiInfo;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

import java.util.*;

@Data
@Builder
@AllArgsConstructor
public class Hc11PositionMsg {
    /**
     * imei
     */
    private String imei;
    /**
     * 日期
     */
    private String date;
    /**
     * 时间
     */
    private String time;
    /**
     * 是否定位  A:定位V:未定位
     */
    private Boolean pointed;
    /**
     * 纬度
     */
    private Double lat;
    /**
     * 维度标识
     */
    private String latIdentifying;
    /**
     * 经度
     */
    private Double lon;
    /**
     * 经度标识
     */
    private String lonIdentifying;
    /**
     * 速度
     */
    private String speed;
    /**
     * 方向
     */
    private Integer dir;
    /**
     * 海拔高度
     */
    private Integer altitude;

    /**
     * 卫星数量
     */
    private Integer gpsCnt;
    /**
     * gsm信号强度 表示当前GSM信号强度(0-100)
     */
    private Integer gsmLevel;
    /**
     * 电量
     */
    private Integer power;

    /**
     * 计步数
     */
    private String stepCount;
    /**
     * 翻滚次数
     */
    private String rollCount;

    /**
     * 终端状态
     */
    private String status;
    /**
     * 基站数量
     */
    private Integer lbsCount;
    /**
     * LBS信息
     */
    private LbsInfo lbsInfo;
    /** 定位方式 */
    private Integer pointType;

    private List<WifiInfo> wifiInfoList;

    private Set<Integer> alarmSet;

    private Map<String, String> exDataMap;

    private Set<Integer> statusSet;
    public Hc11PositionMsg() {
        statusSet = new HashSet<Integer>();
        exDataMap = new HashMap<String, String>();
        alarmSet = new HashSet<Integer>();
    }

}
