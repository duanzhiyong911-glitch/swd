package com.swd.ljdw.protocol.protoGT06.common;

import java.util.HashMap;
import java.util.Map;

public class PacketPower {
    //key:解析出来的字节，value:电量值
    public static Map<Integer, Integer> powerS309Map = new HashMap<>();
    public static Map<Integer, Integer> powerS309LMap = new HashMap<>();

    static {
        powerS309Map.put(0, 1);
        powerS309Map.put(1, 15);
        powerS309Map.put(2, 30);
        powerS309Map.put(3, 45);
        powerS309Map.put(4, 60);
        powerS309Map.put(5, 75);
        powerS309Map.put(6, 99);

        powerS309LMap.put(0, 1);
        powerS309LMap.put(1, 15);
        powerS309LMap.put(2, 30);
        powerS309LMap.put(3, 45);
        powerS309LMap.put(4, 60);
        powerS309LMap.put(5, 75);
        powerS309LMap.put(6, 99);
    }
}
