package com.swd.ljdw.device.service.dataclean;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class SpeedingDetailsRecordJobHandler {

    // 创建任务类的实例
    private final SpeedDetailsAreArchivedTaskCreator taskCreator;
    // 执行任务类的实例
    private final SpeedDetailsAreArchivedTaskExecutor taskExecutor;
    // 创建数据清洗任务类的实例
    private final SpeedDetailsAreArchivedDataCleansingCreator cleansingCreator;
    // 执行数据清洗任务类的实例
    private final SpeedDetailsAreArchivedDataCleansingTaskExecutor cleansingTaskExecutor;
    /**
     * 执行超速详情归档任务
     */
    public void createSpeedDetailsAreArchivedJob() {
        // 创建任务
        taskCreator.createSpeedDetailsAreArchiveTask();
    }

    /**
     * 创建指定归档任务
     *
     * @param task
     */
    public void createCustomizeSpeedDetailsAreArchiveTask(SpeedDetailsAreArchivedTask task) {
        // 创建任务
        taskCreator.createCustomizeSpeedDetailsAreArchiveTask(task);
    }

    /**
     * 处理超速详情归档任务
     *
     * @param task 超速详情归档任务
     */
    public void doSpeedDetailsAreArchived(SpeedDetailsAreArchivedTask task) {
        taskExecutor.doSpeedDetailsAreArchived(task);
    }


    /**
     * 数据清洗
     * @param startTime
     * @param endTime
     */
    public void dataCleansing(String startTime,String endTime) {
        cleansingCreator.dataCleansingInThePastMonth(startTime,endTime);
    }

    /**
     * 数据清洗任务执行
     */
    public void doDataCleansing(SpeedDetailsAreArchivedTask task) {
        cleansingTaskExecutor.doSpeedDetailsAreArchived(task);
    }
}