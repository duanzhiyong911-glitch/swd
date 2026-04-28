package com.swd.ljdw.protocol.protoLK.common;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

public enum PacketCmdEnum {
    FUEL_CUT_OFF("RELAY,1#", "S20,095517,1,1"),
    FUEL_RESTORE("RELAY,0#", "S20,095517,1,0"),
    ARM("CONTROL,SF", "SCF,072453,0,0"),
    DISARM("CONTROL,CF", "SCF,072659,1,1"),
    REBOOT("RESET#", "R1,212439"),
    REBOOT_FACTORY_SETTINGS("FACTORY#", "S71,085902,13,format"),
    DELETE_CENTER_NUMBER("CENTER,D#", "S71,085902,01,"),

    //需要带参数，controlName是前缀，不是完整的指令
    ADD_CENTER_NUMBER("CENTER,A,", "S71,085902,01,"),
    VIBRATION_SENSITIVITY_SETTING("SZCS,VIBL=", "S71,014231,30,"),
    TIMEZONE("TIMEZONE,", "S71,014345,15,"),
    UPLOAD_INTERVAL("TIMER,", "S71,085902,22,"),
    ;

    public static final Set<PacketCmdEnum> controlWithParams = new HashSet<>(Arrays.asList(ADD_CENTER_NUMBER, VIBRATION_SENSITIVITY_SETTING, TIMEZONE, UPLOAD_INTERVAL));

    private String controlName;
    private String controlParam;

    public String getControlName() {
        return controlName;
    }

    public void setControlName(String controlName) {
        this.controlName = controlName;
    }

    public String getControlParam() {
        return controlParam;
    }

    public void setControlParam(String controlParam) {
        this.controlParam = controlParam;
    }


    PacketCmdEnum(String controlName, String controlParam) {
        this.controlName = controlName;
        this.controlParam = controlParam;
    }

    public static PacketCmdEnum getByControlName(String controlName) {
        for (PacketCmdEnum packetCmdEnum : PacketCmdEnum.values()) {

            if (controlName.contains(packetCmdEnum.controlName)) {
                return packetCmdEnum;
            }
        }
        return null;
    }
}
