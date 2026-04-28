package com.swd.ljdw.multimedia.constant;

import com.swd.ljdw.commons.constant.TranslationTypeEnum;
import lombok.Getter;

import java.util.Collections;
import java.util.LinkedList;
import java.util.List;

@Getter
public enum MachineChannelTransCodeConstant {

    /**
     * 车前
     */
    PLANTAGO("Front", 200),

    /**
     * 车内
     */
    INSIDE_THE_CAR("Inside the car", 201),

    /**
     * 驾驶员
     */
    DRIVER("driver", 202),

    /**
     * 车厢
     */
    COMPARTMENT("compartment", 203),
    
    /** 车辆左侧 */
    LEFT_SIDE("left side of vehicle", 367),
    
    /** 车辆右侧 */
    RIGHT_SIDE("right side of vehicle", 366);
    

    private final String desc;
    public static final TranslationTypeEnum TRANS_TYPE = TranslationTypeEnum.OTHER;

    private final Integer transCode;

    MachineChannelTransCodeConstant(String desc, Integer transCode) {
        this.desc = desc;
        this.transCode = transCode;
    }


    public static final List<Integer> TRANS_CODE_LIST;

    static {
        java.util.List<Integer> temp = new LinkedList<>();
        for (MachineChannelTransCodeConstant value : MachineChannelTransCodeConstant.values()) {
            temp.add(value.getTransCode());
        }
        TRANS_CODE_LIST = Collections.unmodifiableList(temp);
    }


    public static Integer getChannelName(String channelName){
        for (MachineChannelTransCodeConstant value : MachineChannelTransCodeConstant.values()) {
            if(value.desc.equals(channelName)){
                return value.transCode;
            }
        }
        return null;
    }
}
