package com.swd.ljdw.protocol.protoHC11.entity;

import lombok.Data;
import lombok.NoArgsConstructor;

import java.lang.reflect.Field;

@Data
@NoArgsConstructor
public class Hc11StatusSyncMsg {
    /**
     * imei
     */
    private String imei;
    /**
     * 定位设置:workPattern=时间(秒)
     */
    private String workPattern;
    /**
     * 设置:sos=电话号码 1|电话号码 2
     */
    private String sos;
    /**
     * 智能防盗录音开关: record=0/1/20:关闭，   1:声控开启，2:持续开启
     */
    private String record;
    /**
     * 震动提醒: 0 :关闭，1:开启
     */
    private String shake;
    /**
     * 持续录音设置:persistRecord=时间(秒）
     */
    private String persistRecord;
    /**
     * 飞行模式设置:airplaneMode=时间(分）
     */
    private String airplaneMode;
    /**
     * 录音时长设置:recordDuration=时间(秒)
     */
    private String recordDuration;
    /**
     * 拐点补传: inflectionPoint=0/1  0:关闭，1:开启
     */
    private String inflectionPoint;
    /**
     * 拆除报警: dismantle=0/1   0:关闭，1:开启
     */
    private String dismantle;
    /**
     * 远程开关机: onOff=0/1 0:关闭，1:开启
     */
    private String onOff;


    public static Hc11StatusSyncMsg parseSyncMsg(String input) throws Exception {
        String[] pairs = input.split(";");
        Hc11StatusSyncMsg msg = new Hc11StatusSyncMsg();
        for (String pair : pairs) {
            String[] keyValue = pair.split("=");
            String key = keyValue[0].trim();
            String value = keyValue[1].trim();

            Field field = Hc11StatusSyncMsg.class.getDeclaredField(key);
            field.setAccessible(true);
            field.set(msg, value);
        }
        return msg;
    }

}
