package com.swd.ljdw.device.service.dataclean;


import com.swd.ljdw.commons.constant.UserConstant;
import com.swd.ljdw.commons.util.QueryPageUtil;
import com.swd.ljdw.commons.util.TimeRangeCuttingUtils;
import com.swd.ljdw.device.service.CarService;
import com.swd.ljdw.device.service.mq.MQProducer;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * 超速报警详单归档数据清洗任务创建者
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class SpeedDetailsAreArchivedDataCleansingCreator {

    private final CarService carService;
    private final MQProducer mqProducer;


    public void dataCleansingInThePastMonth(String startTime, String endTime) {
        SpeedDetailsAreArchivedTask task = new SpeedDetailsAreArchivedTask();


        Integer count = carService.getActiveImeisCount();
        if (count == null || count <= 0) {
            log.info("[超速报警详单数据清洗归档任务]没有需要处理的设备IMEI列表");
            return;
        }

        List<TimeRangeCuttingUtils.TimeRange> timeRanges = TimeRangeCuttingUtils.splitTimeByDays(startTime, endTime, 5);
        if (count < UserConstant.MAX_COUNT) {
            List<String> imeis = carService.getActiveImeisByPage(QueryPageUtil.getQueryPage(1, count));
            timeRanges.forEach(item -> {
                task.setStartTime(item.getStart());
                task.setEndTime(item.getEnd());
                task.setImeis(imeis);
                mqProducer.sendOverSpeedDetailsDataCleanTask(task);
            });
        } else {
            int times = ceilByCondition(count, UserConstant.MAX_COUNT);
            for (int i = 1; i <= times; i++) {
                List<String> imeis = carService.getActiveImeisByPage(QueryPageUtil.getQueryPage(i, UserConstant.MAX_COUNT));
                timeRanges.forEach(item -> {
                    task.setStartTime(item.getStart());
                    task.setEndTime(item.getEnd());
                    task.setImeis(imeis);
                    mqProducer.sendOverSpeedDetailsDataCleanTask(task);
                });
            }
        }
    }


    /**
     * 使用条件判断法计算向上取整的分页次数
     */
    private int ceilByCondition(int count, int pageMaxCount) {
        if (pageMaxCount <= 0) {
            throw new IllegalArgumentException("pageMaxCount 必须大于 0");
        }
        if (count <= 0) {
            return 0;
        }
        return (count % pageMaxCount == 0) ? (count / pageMaxCount) : (count / pageMaxCount + 1);
    }
}
