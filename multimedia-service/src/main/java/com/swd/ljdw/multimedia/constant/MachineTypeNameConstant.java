package com.swd.ljdw.multimedia.constant;

import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class MachineTypeNameConstant {

    //V5设备
    public static final Integer V5_MACHINE_TYPE = 200;

    //V6设备
    public static final Integer V6_MACHINE_TYPE = 201;

    //V6S设备
    public static final Integer V6S_MACHINE_TYPE = 202;

    //V6PRO设备
    public static final Integer V6Pro_MACHINE_TYPE = 267;

    //V7设备
    public static final Integer V7_MACHINE_TYPE = 203;

    //V7Pro设备
    public static final Integer V7Pro_MACHINE_TYPE = 265;

    //V8设备
    public static final Integer V8_MACHINE_TYPE = 256;

    //V8Pro设备
    public static final Integer V8PRO_MACHINE_TYPE = 266;

    public static final Integer  CVA1 = 355;

    public static final Integer  CVA2 = 385;

    public static final Integer  V5Pro_MACHINE_TYPE = 393;

    /**
     * 多通道设备列表
     */
    public static final List<Integer> MULTI_CHANNEL_DEVICE = new ArrayList<>(Arrays.asList(V6_MACHINE_TYPE, V6S_MACHINE_TYPE, V6Pro_MACHINE_TYPE, V7_MACHINE_TYPE, V7Pro_MACHINE_TYPE));

    /**
     * 支持终端读播设备
     */
    public static final Set<Integer> TERMINAL_READ_AND_BROADCAST_DEVICES = Collections.unmodifiableSet(
            Stream.of(V8_MACHINE_TYPE, V8PRO_MACHINE_TYPE).collect(Collectors.toSet())
    );

    public static final Map<Integer, String> MACHINE_TYPE = new HashMap<>();

    static {
        MACHINE_TYPE.put(V5_MACHINE_TYPE, "v5");
        MACHINE_TYPE.put(V6_MACHINE_TYPE, "v6");
//        MACHINE_TYPE.put(V6S_MACHINE_TYPE, "v6-s");
//        MACHINE_TYPE.put(V6Pro_MACHINE_TYPE, "v6-pro");
        MACHINE_TYPE.put(V7_MACHINE_TYPE, "v7");
        MACHINE_TYPE.put(V7Pro_MACHINE_TYPE, "v7-pro");
//        MACHINE_TYPE.put(V5Pro_MACHINE_TYPE, "v5-pro");

    }
}
