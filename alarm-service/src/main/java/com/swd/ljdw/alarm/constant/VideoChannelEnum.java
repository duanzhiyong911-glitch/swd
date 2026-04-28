package com.swd.ljdw.alarm.constant;

/**
 * @author admin
 */

public enum VideoChannelEnum {
    /**
     * 驾驶员
     */
    CHANNEL1(0,"驾驶员"),
    CHANNEL2(1,"车辆正前方"),
    CHANNEL3(2,"车前门"),
    CHANNEL4(3,"车厢前部"),
    CHANNEL5(4,"车厢后部"),
    CHANNEL6(5,"车后门"),
    CHANNEL7(6,"行李舱"),
    CHANNEL8(7,"车辆左侧"),
    CHANNEL9(8,"车辆右侧"),
    CHANNEL10(9,"车辆正后方"),
    CHANNEL11(10,"车厢中部"),
    CHANNEL12(11,"车中门"),
    CHANNEL13(12,"驾驶席车门"),
    CHANNEL33(32,"驾驶员"),
    CHANNEL36(35,"车厢前部"),
    CHANNEL37(36,"车厢后部"),
    ;
    /**
     * 通道id
     */
    private Integer channelId;
    /**
     * 通道名称
     */
    private String channelName;

    VideoChannelEnum(Integer channelId, String channelName) {
        this.channelId = channelId;
        this.channelName = channelName;
    }

    public static String getChannelName(Integer channelId){
        for (VideoChannelEnum value : VideoChannelEnum.values()) {
            if(value.channelId.equals(channelId)){
                return value.channelName;
            }
        }
        return "";
    }
}
