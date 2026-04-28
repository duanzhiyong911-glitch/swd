package com.swd.ljdw.alarm.service.posLogWash;

import java.util.List;

/**
 * POS日志清洗服务接口
 *
 * @author AI Assistant
 */
public interface IPosLogWashService {

    /**
     * 处理日志文件
     *
     * @param imeis IMEI列表
     */
    void processLogFiles(List<String> imeis);

    /**
     * 处理待清洗的POS日志记录
     */
    void processPendingPosLogWash(Integer batchNum, Integer batchSize);
}
