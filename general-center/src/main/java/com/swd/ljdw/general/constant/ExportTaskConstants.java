package com.swd.ljdw.general.constant;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

public class ExportTaskConstants {

    /**
     * 需要合并数据的报表
     */
    public static final List<Integer> MERGE_LIST = Arrays.asList(1,3,5,8,9,14,23,15,16,17,19,20,21,22,23,25,
            ExportTaskConstant.ExportType.DOOR_EVENT_STAT);

    /**
     * 需要合并数据的报表，且报表统计需要从td中拿数据进行实时计算的，做限流
     */
    public static final List<Integer> MERGE_LIST_TD = Arrays.asList(ExportTaskConstant.ExportType.DISTANCE_STA,ExportTaskConstant.ExportType.MILEAGE_STA);

    /**
     * 需要合并数据的报表，无需从tdengine拿数据，走新的流式导出方式
     */
    public static final List<Integer> MERGE_LIST_NEW = Collections.emptyList();

}
