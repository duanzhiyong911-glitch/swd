package com.swd.ljdw.user.entity.pojo;

import lombok.Data;

/**
 * @ClassName : CarStatusLocationInfo
 * @Description :
 * @Author : huangzhaokun
 * @Date: 2023/11/20  15:05
 */
@Data
public class CarStatusLocationInfo {


    /**
     * 距离中心点距离
     */
    public double distance = 0 ;

    /**
     * 点位显示状态：0.不显示 1.显示
     */
    public String show = "0";

    /** 经度 */
    public Double lon;
    /** 纬度 */
    public Double lat;
}
