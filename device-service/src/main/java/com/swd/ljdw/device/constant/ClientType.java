package com.swd.ljdw.device.constant;

import lombok.Getter;
import org.apache.commons.lang3.StringUtils;

import java.util.LinkedList;
import java.util.List;
import java.util.Locale;

/**
 * @author LSY
 * @since 2023/11/27
 */
@Getter
public enum ClientType {
    /** PC端 */
    PC(0),
    /** 安卓端 */
    ANDROID(1),
    /** IOS端 */
    IOS(2);

    private final int bit;
    private final int mask;

    ClientType(int bit) {
        this.bit = bit;
        this.mask = 1 << bit;
    }

    public static List<String> getClientTypeList(Integer display) {
        List<String> clientTypeList = new LinkedList<>();
        for (ClientType clientType : values()) {
            if (clientType.isDisplay(display)) {
                clientTypeList.add(clientType.name());
            }
        }
        return clientTypeList;
    }

    public static String getClientTypes(Integer display) {
        List<String> clientTypeList = getClientTypeList(display);
        return StringUtils.join(clientTypeList, ",");
    }

    public static Integer getDisplay(List<String> displayList) {
        int mask = 0;
        for (String dis : displayList) {
            ClientType clientType = ClientType.valueOf(dis.toUpperCase(Locale.ROOT));
            mask = mask | clientType.getMask();
        }
        return mask;
    }

    public boolean isDisplay(Integer display) {
        int mask = getMask();
        return (display & mask) == mask;
    }
}