package com.swd.ljdw.device.entity.pojo;

import lombok.Data;

/**
 * 用户过期树
 */
@Data
public class TreeExpireUser implements Comparable<TreeExpireUser>{
    /** 用户id */
    private Long userId;
    /** 父id */
    private Long parentId;
    /** 用户类型 */
    private Integer userType;
    /** 用户显示名称 */
    private String name;
    /** 是否有子用户 */
    private Boolean hasChild = true;
    /** 直属设备数量 */
    private Integer underNum = 0;
    /** 所有设备数量 */
    private Integer totalNum = 0;

    /**
     * 直属设备-用户过期时间-已过期数量
     * */
    private Integer underServiceTimeExpireNum = 0;
    /**
     * 所有设备-用户过期时间-已过期数量
     * */
    private Integer totalServiceTimeExpireNum = 0;

    /**
     * 直属设备-用户过期时间-7天后过期数量
     * */
    private Integer underServiceTime7ExpireNum = 0;
    /**
     * 所有设备-用户过期时间-7天后过期数量
     * */
    private Integer totalServiceTime7ExpireNum = 0;

    /**
     * 直属设备-用户过期时间-30天后过期数量
     * */
    private Integer underServiceTime30ExpireNum = 0;
    /**
     * 所有设备-用户过期时间-30天后过期数量
     * */
    private Integer totalServiceTime30ExpireNum = 0;


    /**
     * 直属设备-平台过期时间-已过期数量
     * */
    private Integer underPlatformTimeExpireNum = 0;
    /**
     * 所有设备-平台过期时间-已过期数量
     * */
    private Integer totalPlatformTimeExpireNum = 0;

    /**
     * 直属设备-平台过期时间-7天后过期数量
     * */
    private Integer underPlatformTime7ExpireNum = 0;
    /**
     * 所有设备-平台过期时间-7天后过期数量
     * */
    private Integer totalPlatformTime7ExpireNum = 0;

    /**
     * 直属设备-平台过期时间-30天后过期数量
     * */
    private Integer underPlatformTime30ExpireNum = 0;
    /**
     * 所有设备-平台过期时间-30天后过期数量
     * */
    private Integer totalPlatformTime30ExpireNum = 0;


    /**
     * 直属服务-服务-已过期数量
     * */
    private Integer underServerTimeExpireNum = 0;
    /**
     * 所有服务-服务-已过期数量
     * */
    private Integer totalServerTimeExpireNum = 0;

    /**
     * 直属服务-服务-7天后过期数量
     * */
    private Integer underServerTime7ExpireNum = 0;
    /**
     * 所有服务-服务-7天后过期数量
     * */
    private Integer totalServerTime7ExpireNum = 0;

    /**
     * 直属服务-服务-30天后过期数量
     * */
    private Integer underServerTime30ExpireNum = 0;
    /**
     * 所有服务-服务-30天后过期数量
     * */
    private Integer totalServerTime30ExpireNum = 0;


    @Override
    public int compareTo(TreeExpireUser tu) {
        return this.getName().compareTo(tu.getName());
    }


}
