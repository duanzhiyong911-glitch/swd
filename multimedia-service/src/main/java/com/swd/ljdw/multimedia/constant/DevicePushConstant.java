package com.swd.ljdw.multimedia.constant;

import cn.hutool.core.collection.CollUtil;

import java.util.List;

/**
 * 设备推流状态
 */
public class DevicePushConstant {


    //推流到了
    public static final String DEVICE_PUSHING = "0";


    //超时
    public static final String DEVICE_TIMEOUT = "1";


    //异常断流
    public static final String DEVICE_FAILED = "2";


    //无人观看
    public static final String NOT_USER_PULL = "3";


    //设备主动断连
    public static final String DEVICE_NOT_PUSH = "4";


    public static final List<String> DEVICE_PUSH_AND_TIMEOUT = CollUtil.newArrayList(DEVICE_PUSHING,DEVICE_TIMEOUT);


}
