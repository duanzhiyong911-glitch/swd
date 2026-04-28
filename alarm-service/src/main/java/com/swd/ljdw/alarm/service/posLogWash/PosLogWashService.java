package com.swd.ljdw.alarm.service.posLogWash;

import com.alibaba.fastjson.JSON;
import com.swd.ljdw.alarm.entity.po.PosLogWashLog;
import com.swd.ljdw.alarm.service.PosLogWashLogService;
import com.swd.ljdw.alarm.service.RedisService;
import com.swd.ljdw.alarm.util.LogFileReader;
import com.swd.ljdw.alarm.util.StringUtil;
import com.swd.ljdw.commons.constant.RedisConstant;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.context.config.annotation.RefreshScope;
import org.springframework.stereotype.Service;

import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

@Slf4j
@Service
@RefreshScope
public class PosLogWashService implements IPosLogWashService {
    // 最大批量处理数量
    @Value("${pos.log.batchSize:100}")
    private Integer maxBatchSize;
    @Value("${pos.log.basePath:/home/saas/logs/alarm/output/imei_details/}")
    private String basePath;

    private static final String FILE_SUFFIX = ".log";
    @Autowired
    private PosLogWashHandler logHandler;
    @Autowired
    private PosLogWashLogService posLogWashLogService;
    @Autowired
    private RedisService redisService;

    @Override
    public void processLogFiles(List<String> imeis) {
        List<Path> imeiFilePaths = imeis.stream()
                .map(imei -> basePath + imei + FILE_SUFFIX)
                .map(Paths::get)
                .collect(Collectors.toList());
        LogFileReader.readFiles(imeiFilePaths, logHandler::test);
    }

    @Override
    public void processPendingPosLogWash(Integer batchNum, Integer batchSize) {
        try {
            log.info("[POS_LOG_FILE_TASK] POS日志清洗任务开始 - 批次: {}, 批次大小: {}", batchNum, batchSize);
            long start = System.currentTimeMillis();

            // 根据批次号和批次大小查询待处理的记录
            List<PosLogWashLog> batchRecords = posLogWashLogService.getPendingRecordsByBatch(batchNum, batchSize);

            if (batchRecords.isEmpty()) {
                log.info("[POS_LOG_FILE_TASK] 批次 {} 无待处理记录", batchNum);
                return;
            }


            log.info("[POS_LOG_FILE_TASK] 处理批次 {} 的 {} 条记录 ", batchNum, batchRecords.size());
            // 处理这一批记录
            batchRecords.forEach(this::processSinglePosLogWashRecord);

            long end = System.currentTimeMillis();
            log.info("[POS_LOG_FILE_TASK] POS日志清洗批次 {} 处理完成，处理 {} 条记录，最小记录id:{}, 最大记录id:{}, 耗时: {}ms",
                    batchNum, batchRecords.size(), batchRecords.get(0).getId(), batchRecords.get(batchRecords.size() - 1).getId(), end - start);
        } catch (Exception e) {
            log.error("[POS_LOG_FILE_TASK] 处理POS日志清洗批次 {} 失败", batchNum, e);
        }
    }

//    /**
//     * 处理待清洗的POS日志记录
//     */
//    public void processPendingPosLogWash() {
//        try {
//            Long lastId = 0L; // 初始值为0
//            boolean hasMoreData = true;
//            int totalProcessed = 0;
//
//            log.info("[POS_LOG_FILE_TASK] POS日志清洗任务开始");
//            long start = System.currentTimeMillis();
//            while (hasMoreData) {
//                // 根据最后ID分页查询待处理的记录
//                List<PosLogWashLog> batchRecords = posLogWashLogService.getPendingRecordsAfterId(lastId, maxBatchSize);
//
//                if (batchRecords.isEmpty()) {
//                    break;
//                }
//                // 更新lastId为当前批次的最后一个ID
//                lastId = batchRecords.get(batchRecords.size() - 1).getId();
//
//                log.info("[POS_LOG_FILE_TASK] 处理记录ID从 {} 开始的 {} 条记录", batchRecords.get(0).getId(), batchRecords.size());
//                // 处理这一批记录
//                batchRecords.forEach(this::processSinglePosLogWashRecord);
//                totalProcessed += batchRecords.size();
//            }
//            long end = System.currentTimeMillis();
//            log.info("[POS_LOG_FILE_TASK] POS日志清洗记录处理完成，总共处理 {} 条记录,耗时:[{}]", totalProcessed, end - start);
//        } catch (Exception e) {
//            log.error("[POS_LOG_FILE_TASK] 处理POS日志清洗记录失败", e);
//        }
//    }

    /**
     * 处理单条POS日志清洗记录
     *
     * @param posLogWashLog 待处理的记录
     */
    private void processSinglePosLogWashRecord(PosLogWashLog posLogWashLog) {
        try {
            if (Objects.isNull(posLogWashLog.getStatus()) || posLogWashLog.getStatus() == 1) {
                log.warn("[POS_LOG_FILE_SERVICE] 初始状态不合法 imei={}, status={}", posLogWashLog.getImei(), posLogWashLog.getStatus());
                return;
            }
            log.info("[POS_LOG_FILE_SERVICE] 开始处理 POS日志清洗记录: imei={}, id={}", posLogWashLog.getImei(), posLogWashLog.getId());
            long start = System.currentTimeMillis();
            processLogFiles(Arrays.asList(posLogWashLog.getImei()));
            Map<String, String> all = redisService.getAll(RedisConstant.POS_LOG_INSERT_IMEI_KEY + posLogWashLog.getImei());
            String insertCountStr = all.get(PosLogWashHandler.insertCountField);
            Integer insertCount = 0;
            if (StringUtil.isNotBlank(insertCountStr)) {
                insertCount = Integer.parseInt(insertCountStr);
            }
            String lastPoint = all.get(PosLogWashHandler.lastPointDtField);

            redisService.del(RedisConstant.POS_LOG_INSERT_IMEI_KEY + posLogWashLog.getImei());

            PosLogWashLog saveObj = new PosLogWashLog();
            saveObj.setId(posLogWashLog.getId());
            saveObj.setStatus(1);
            saveObj.setInsertPosCount(insertCount);
            saveObj.setUpdateTime(lastPoint);
            saveObj.setLastPosPointdt(lastPoint);
            posLogWashLogService.updateStatus(saveObj);

            long end = System.currentTimeMillis();
            log.info("[POS_LOG_FILE_SERVICE] 处理POS日志清洗记录 完成: imei={}, saveObj={},耗时：{},", posLogWashLog.getImei(), JSON.toJSONString(saveObj), end - start);
        } catch (Exception e) {
            log.error("[POS_LOG_FILE_SERVICE] 处理POS日志清洗记录失败: imei={}, id={}", posLogWashLog.getImei(), posLogWashLog.getId(), e);
            throw e;
        }
    }
}
