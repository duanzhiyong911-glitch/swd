package com.swd.ljdw.multimedia.constant;

import cn.hutool.core.collection.CollUtil;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * @author admin
 */
public class DeviceTagConstant {


    /**
     * 实时视频
     */
    public static final String REAL_PUSH = "0";


    /**
     * 回放视频
     */
    public static final String BACK_PUSH = "1";


    /**
     * 双向对讲
     */
    public static final String TWO_WAY_PUSH = "2";


    /**
     * 监听
     */
    public static final String ONE_WAY_PUSH = "3";


    public static final List<String> DEVICE_TAG_LIST = CollUtil.newArrayList(REAL_PUSH,BACK_PUSH,TWO_WAY_PUSH,ONE_WAY_PUSH);

    /**
     * 实时流
     */
    public static final List<String> LIVE_STREAMING = new ArrayList<>(Arrays.asList(REAL_PUSH, TWO_WAY_PUSH, ONE_WAY_PUSH));

    /**
     * 体验账号
     */
    public static final List<String> DEMO_SUPPORT_LIST = new ArrayList<>(Arrays.asList(REAL_PUSH, BACK_PUSH));


}
