package com.swd.ljdw.function.pack.enums;

/**
 * @author Jaffer
 */

public enum FriendListEnum {
    /**
     * list状态 0：自己, 1：好友, 2:设备
     */
    MYSELF(0),
    FRIEND(1),
    DEVICE(2);
    private final Integer type;

    FriendListEnum(Integer type) {
        this.type = type;
    }

    public Integer getType(){
        return this.type;
    }
}
