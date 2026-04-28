package com.swd.ljdw.device.service.dataclean;


import com.swd.ljdw.commons.constant.UserConstant;
import com.swd.ljdw.commons.util.QueryPageUtil;
import com.swd.ljdw.device.service.CarService;
import com.swd.ljdw.device.service.mq.MQProducer;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * 超速详情归档任务创建者
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class SpeedDetailsAreArchivedTaskCreator {

    private final CarService carService;
    private final MQProducer mqProducer;

    /**
     * 创建超速详情归档任务
     */
    public void createSpeedDetailsAreArchiveTask() {
        SpeedDetailsAreArchivedTask task = getSpeedDetailsAreArchivedTask();
        createSpeedDetailsAreArchiveTask(task);
    }

    /**
     * 创建超速详情归档任务
     *
     * @param task 超速详情归档任务
     */
    public void createSpeedDetailsAreArchiveTask(SpeedDetailsAreArchivedTask task) {
        Integer count = carService.getActiveImeisCount();
        if (count == null || count <= 0) {
            log.info("[超速报警详单归档任务]没有需要处理的设备IMEI列表");
            return;
        }

        if (count < UserConstant.MAX_COUNT) {
            List<String> activeImeiByPage = carService.getActiveImeisByPage(QueryPageUtil.getQueryPage(1, count));
            task.setImeis(activeImeiByPage);
            mqProducer.sendOverSpeedDetailsTask(task);
        } else {
            int times = ceilByCondition(count, UserConstant.MAX_COUNT);
            for (int i = 1; i <= times; i++) {
                List<String> activeImeiByPage = carService.getActiveImeisByPage(QueryPageUtil.getQueryPage(i, UserConstant.MAX_COUNT));
                task.setImeis(activeImeiByPage);
                mqProducer.sendOverSpeedDetailsTask(task);
            }
        }
    }

    /**
     * 创建自定义超速详情归档任务
     *
     * @param task
     */
    public void createCustomizeSpeedDetailsAreArchiveTask(SpeedDetailsAreArchivedTask task) {
        if (Objects.isNull(task.getImeis()) || task.getImeis().size() <= 0) {
            log.info("[超速报警详单归档任务]没有需要处理的设备IMEI列表");
            return;
        }
        List<String> imeis = task.getImeis();
        // 按500个设备一批切割
        List<List<String>> batches = splitIntoBatches(imeis, 500);
        for (List<String> batch : batches) {
            task.setImeis(batch);
            mqProducer.sendOverSpeedDetailsTask(task);
        }
    }


    /**
     * 获取超速详情归档任务
     */
    private SpeedDetailsAreArchivedTask getSpeedDetailsAreArchivedTask() {
        LocalDateTime startTime = getSpecifiedTime(-1, 0, 0, 0);
        LocalDateTime endTime = getSpecifiedTime(-1, 23, 59, 59);

        String strStartTime = formatLocalDateTime(startTime);
        String strEndTime = formatLocalDateTime(endTime);

        return SpeedDetailsAreArchivedTask.builder()
                .startTime(strStartTime)
                .endTime(strEndTime)
                .build();
    }

    /**
     * 获取指定时间
     */
    private LocalDateTime getSpecifiedTime(int offset, int hour, int minute, int second) {
        return LocalDateTime.now()
                .plusDays(offset)
                .withHour(hour)
                .withMinute(minute)
                .withSecond(second);
    }

    /**
     * 格式化 LocalDateTime 为字符串
     */
    private String formatLocalDateTime(LocalDateTime dateTime) {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        return dateTime.format(formatter);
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

    /**
     * 切割集合
     *
     * @param imeis
     * @param batchSize
     * @return
     */
    private List<List<String>> splitIntoBatches(List<String> imeis, int batchSize) {
        List<List<String>> batches = new ArrayList<>();
        int totalSize = imeis.size();

        for (int i = 0; i < totalSize; i += batchSize) {
            int end = Math.min(i + batchSize, totalSize);
            List<String> batch = imeis.subList(i, end);
            batches.add(new ArrayList<>(batch));
        }

        return batches;
    }
}
