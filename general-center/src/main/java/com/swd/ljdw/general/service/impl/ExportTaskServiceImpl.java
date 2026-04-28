package com.swd.ljdw.general.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.collection.ListUtil;
import cn.hutool.core.date.*;
import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.google.common.annotations.VisibleForTesting;
import com.google.common.collect.Lists;
import com.swd.ljdw.api.feign.user.RemoteEmployeeService;
import com.swd.ljdw.api.feign.user.RemoteEnterpriseService;
import com.swd.ljdw.api.feign.user.RemoteUserPerfenceService;
import com.swd.ljdw.api.pojo.user.employee.RemoteEmployeeBriefInfoDto;
import com.swd.ljdw.api.pojo.user.enterprise.RemoteEnterprise;
import com.swd.ljdw.api.pojo.user.userdto.RemoteUserperfenceDto;
import com.swd.ljdw.base.core.exception.BaseException;
import com.swd.ljdw.base.core.util.Assert;
import com.swd.ljdw.base.core.util.UserContextHolder;
import com.swd.ljdw.commons.constant.*;
import com.swd.ljdw.commons.enums.DetailedErrorType;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.commons.util.DateTimeUtil;
import com.swd.ljdw.commons.util.ExportExcelUtils;
import com.swd.ljdw.commons.util.ExportTaskTimeHandleUtil;
import com.swd.ljdw.commons.util.JsonResponseUtil;
import com.swd.ljdw.general.config.FunctionConfig;
import com.swd.ljdw.general.constant.ExportTaskConstant;
import com.swd.ljdw.general.constant.ExportTaskConstants;
import com.swd.ljdw.general.constant.translate.ExportTaskEmailMsgLineTranslation;
import com.swd.ljdw.general.entity.dto.mq.EmailPushDto;
import com.swd.ljdw.general.entity.pojo.*;
import com.swd.ljdw.general.enums.ExportConcurrencyConfig;
import com.swd.ljdw.general.feign.DepartmentService;
import com.swd.ljdw.general.mapper.core.ExportTaskMapper;
import com.swd.ljdw.general.oss.AliOSSUtil;
import com.swd.ljdw.general.service.*;
import com.swd.ljdw.general.service.handler.ExportHandleResult;
import com.swd.ljdw.general.service.handler.ExportHandler;
import com.swd.ljdw.general.service.handler.ExportHandlerFactory;
import com.swd.ljdw.general.service.helper.ExportTaskHelper;
import com.swd.ljdw.general.service.mq.MQProducer;
import com.swd.ljdw.general.util.AliFunctionUtil;
import com.swd.ljdw.general.util.BeanUtil;
import com.swd.ljdw.general.util.ExportPDFUtils;
import com.swd.ljdw.general.util.StringUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.nio.file.Files;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;

/**
 * @Description
 * @Author ZCone
 * @Since 2023/7/1 15:41
 */
@Slf4j
@Service
public class ExportTaskServiceImpl extends ServiceImpl<ExportTaskMapper, ExportTask> implements ExportTaskService {

    @Autowired
    private ExportTaskCarService exportTaskCarService;
    @Autowired
    private ExportTaskTriggerLogService exportTaskTriggerLogService;
    @Autowired
    private ExportTaskCarLogService exportTaskCarLogService;
    @Autowired
    private ThreadPoolTaskExecutor exportCustomThreadPool;
    @Autowired
    private FunctionConfig zipOssFunctionConfig;
    @Autowired
    private MQProducer mqProducer;
    @Autowired
    private RemoteEnterpriseService enterpriseService;
    @Autowired
    private DepartmentService departmentService;
    @Autowired
    private LanguageTransService languageTransService;
    @Autowired
    private RemoteUserPerfenceService userPerfenceService;
    @Autowired
    private RemoteEmployeeService employeeService;
    @Autowired
    private RedisService redisService;
    @Autowired
    private ExportTaskHelper exportTaskHelper;

    @Value("${spring.profiles.active}")
    private String env;


    private static final Semaphore MERGE_TD_CONCURRENCY_LIMIT = new Semaphore(6);

    private static final int EXPORT_PDF_MAX_ROWS = 10_000;



    @Override
    public JsonResult<List<ExportTaskVO>> getExportTaskList(ExportTaskDTO exportTaskDTO) {
        Integer pageIndex = exportTaskDTO.getPageIndex();
        Integer pageSize = exportTaskDTO.getPageSize();
        Page<ExportTask> page = new Page<>(pageIndex, pageSize);
        LambdaQueryWrapper<ExportTask> wrapper = new LambdaQueryWrapper<>();
//        wrapper.eq(ExportTask::getDeptId, exportTaskDTO.getDeptId());
        wrapper.eq(ExportTask::getEntId, exportTaskDTO.getEntId());
        wrapper.orderByDesc(ExportTask::getCreateTime);
        Page<ExportTask> exportTaskPage = baseMapper.selectPage(page, wrapper);
        List<ExportTaskVO> exportTaskVos = BeanUtil.copyToList(exportTaskPage.getRecords(), ExportTaskVO.class);
        for (ExportTaskVO exportTaskVO : exportTaskVos) {
            Integer exportTaskCarCount = exportTaskCarService.getCountByTaskId(exportTaskVO.getId());
            exportTaskVO.setExportTaskCarCount(exportTaskCarCount);
        }
        return JsonResponseUtil.succ(exportTaskVos, (int) exportTaskPage.getTotal(), pageIndex, pageSize);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ExportTask addExportTask(ExportTaskDTO exportTaskDTO, TokenUser user) {
        validParameter(exportTaskDTO, user.getLang());
        exportTaskDTO.setDeptId(Optional.ofNullable(exportTaskDTO.getDeptId()).orElse(user.getDeptId()));
        exportTaskDTO.setEntId(Optional.ofNullable(exportTaskDTO.getEntId()).orElse(user.getEntId()));
        Date utcDate = DateTimeUtil.getUTCDate();
        ExportTask exportTask = BeanUtil.copyToEntity(exportTaskDTO, ExportTask.class);
        if (CollectionUtils.isNotEmpty(exportTaskDTO.getParameterValue())){
            exportTask.setParameterValue(JSON.toJSONString(exportTaskDTO.getParameterValue()));
        }
        exportTask.setTaskStatus(ExportTaskConstant.TaskStatus.WAITING_PROCESS);
        exportTask.setCreateTime(utcDate);
        exportTask.setUpdateTime(utcDate);
        exportTask.setJsonUser(JSON.toJSONString(user));
        baseMapper.insert(exportTask);
        // 添加导出任务关联设备
        addExportTaskCar(exportTaskDTO.getExportTaskCarDTOList(), exportTask.getId(), utcDate);
        return exportTask;
    }

    @Override
    public ExportTaskVO processVo(ExportTaskDTO exportTaskDTO, ExportTask exportTask, TokenUser user) {
        ExportTaskVO exportTaskVO = BeanUtil.copyToEntity(exportTask, ExportTaskVO.class);
        if (Objects.equals(exportTaskDTO.getExportMethod(), ExportTaskConstant.ExportMethod.MANUAL_EXPORT)) {
            ExportTaskMq data = new ExportTaskMq();
            data.setExportTask(exportTask);
            data.setUser(user);
            MqMsg<ExportTaskMq> mqMsg = new MqMsg<>();
            mqMsg.setMsgId(MqMsgIdConstant.MQ_MSG_ID_EXPORT_TASK_MANUAL);
            mqMsg.setData(data);
            mqProducer.sendExportTaskQueue(RocketMQConstant.TOPIC_EXPORT_TASK, JSONObject.toJSONString(mqMsg));
        }
        return exportTaskVO;
    }

    private void processTask(ExportTask exportTask, List<ExportTaskCar> exportTaskCarList, TokenUser user) {
        try {
            // 弥补数据迁移的数据缺失
            user = user == null ? this.getUser(exportTask) : user;
            RemoteUserperfenceDto timeFormatPerfence = userPerfenceService.queryByUserIdAndPerfenceId(user.getUserId(), Preference.TIME_FORMAT.ID).getData();
            user.setTimeScale(Objects.isNull(timeFormatPerfence) ? Preference.TIME_FORMAT.DEFAULT_VALUE : timeFormatPerfence.getPerfenceString());
            RemoteUserperfenceDto mileagePerfence = userPerfenceService.queryByUserIdAndPerfenceId(user.getUserId(), Preference.Mileage.ID).getData();
            user.setMileageUnit(Objects.isNull(mileagePerfence) ? Preference.Mileage.DEFAULT_VALUE : mileagePerfence.getPerfenceString());
            
            doProcessTask(exportTask, exportTaskCarList, user);
        } catch (Exception e) {
            log.error("执行导出任务异常,任务id：" + exportTask.getId(), e);
            exportTask.setTaskStatus(ExportTaskConstant.TaskStatus.FAIL);
        }
        exportTask.setUpdateTime(DateTimeUtil.getUTCDate());
        baseMapper.updateById(exportTask);
    }
    
    private TokenUser getUser(ExportTask exportTask) {
        Long entId = exportTask.getEntId();
        // 数据迁移的没有jsonUser，所以entId也是employeeId
        RemoteEmployeeBriefInfoDto employeeBriefInfoDto = employeeService.getEmployee(entId).getData();
        if (Objects.isNull(employeeBriefInfoDto)) {
            // 如果为空，说明数据不是迁移的，直接报错
            log.error("导出任务数据异常,非数据迁移且没有jsonUser，taskId：" + exportTask.getId());
            throw new BaseException(DetailedErrorType.BUSINESS_DATA_INCONSISTENT, "导出任务数据异常");
        }
        RemoteEnterprise enterprise = enterpriseService.getEnterpriseByEntId(entId).getData();
        TokenUser user = new TokenUser();
        user.setUserId(employeeBriefInfoDto.getEmployeeId());
        user.setUserName(employeeBriefInfoDto.getUserName());
        user.setEntId(entId);
        user.setEntType(enterprise == null ? EnterpriseEnum.DISTRIBUTOR.getEntType() : enterprise.getEntType());
        user.setDeptId(exportTask.getDeptId());
        user.setBuzType(enterprise != null && enterprise.getEntType().equals(EnterpriseEnum.SERVICE_PROVIDER.getEntType()) ? UserConstant.USER_BUZ_TOC : UserConstant.USER_BUZ_TOB);
        user.setUserType(UserConstant.USER_TYPE_SAAS);
        user.setTimeZone(employeeBriefInfoDto.getTimeZone());
        // 从redis获取语言
        String userStr = redisService.get(RedisConstant.REDIS_TOKEN_USER + employeeBriefInfoDto.getEmployeeId());
        user.setLang(StringUtil.isBlank(userStr) ? "zh_CN" : JSON.parseObject(userStr).getString("lang"));
        return user;
    }
    
    private void doProcessTask(ExportTask exportTask, List<ExportTaskCar> exportTaskCarList, TokenUser user) throws InterruptedException {
        // 先记录执行日志
        ExportTaskTriggerLog exportTaskTriggerLog = recordTriggerLog(exportTask);

        String date = DateTimeUtil.getNowTimeyyyyMMdd();
        String hour = DateTimeUtil.getNowTimeHour();

        long s1 = System.currentTimeMillis();
        AtomicBoolean occupy = new AtomicBoolean(false);
        if (ExportTaskConstants.MERGE_LIST.contains(exportTask.getExportType())
                || ExportTaskConstants.MERGE_LIST_NEW.contains(exportTask.getExportType())
        || ExportTaskConstants.MERGE_LIST_TD.contains(exportTask.getExportType())){
            try {
                processDataAndFile(exportTask, exportTaskTriggerLog, exportTaskCarList, user, date, hour);
            } catch (Exception e) {
                occupy.set(true);
                log.info("任务id{}导出任务异常,异常信息：", exportTask.getId(),e);
            }
        }else {
            int pageSize = 50;
            int totalCount = exportTaskCarList.size();
            // 分批次查询
            int pageIndex = (int) Math.ceil(totalCount * 1D / pageSize);

            CountDownLatch latch = new CountDownLatch(pageIndex);

            for (int i = 1; i <= pageIndex; i++) {
                int startIndex = (i - 1) * pageSize;
                int endIndex = Math.min(startIndex + pageSize, totalCount);
                List<ExportTaskCar> subList = ListUtil.sub(exportTaskCarList, startIndex, endIndex);
                log.info("分批生成文件，现在执行第{}批，总数据量：{}", i, totalCount);
                exportCustomThreadPool.execute(() -> {
                    try {
                        processDataAndFile(exportTask, exportTaskTriggerLog, subList, user, date, hour);
                    } catch (Exception e) {
                        occupy.set(true);
                        log.info("第{}批导出任务异常,异常信息：", pageIndex, e);
                    } finally {
                        latch.countDown();
                    }
                });
            }
            latch.await();
        }
        if (occupy.get()) {
            exportTaskTriggerLog.setTaskStatus(ExportTaskConstant.TaskStatus.FAIL);
            exportTaskTriggerLog.setUpdateTime(DateTimeUtil.getUTCDate());
            exportTaskTriggerLogService.updateById(exportTaskTriggerLog);
            exportTask.setTaskStatus(ExportTaskConstant.TaskStatus.FAIL);
            return;
        }
        log.info("任务导出完成，耗时：{}ms", System.currentTimeMillis() - s1);
        // 更新任务状态：手动任务更新为完成，定时任务更新为执行中
        exportTask.setTaskStatus(Objects.equals(exportTask.getExportMethod(), ExportTaskConstant.ExportMethod.MANUAL_EXPORT) ?
                ExportTaskConstant.TaskStatus.FINISH : ExportTaskConstant.TaskStatus.TIMED_RUNNING);
        // 更新文件url
        List<String> exportTaskCarFileList = exportTaskCarLogService.getExportTaskCarFileList(exportTaskTriggerLog.getId());
        // 合并的文件只需要上传一个
        if (ExportTaskConstants.MERGE_LIST.contains(exportTask.getExportType())
                || ExportTaskConstants.MERGE_LIST_NEW.contains(exportTask.getExportType())
                || ExportTaskConstants.MERGE_LIST_TD.contains(exportTask.getExportType())){
            exportTaskCarFileList = Lists.newArrayList(exportTaskCarFileList.get(0));
        }
        String zipObjectName = AliOSSUtil.createObjectName(AliOSSUtil.TASK, AliFunctionUtil.EXPORT_ZIP_DIR, date, hour, Objects.toString(exportTask.getId()), exportTask.getTaskName() + AliFunctionUtil.ZIP_FILE_EXT);
        zipObjectName = AliFunctionUtil.zipOss(exportTaskCarFileList, zipObjectName, zipOssFunctionConfig);
        String exportTaskOssUrl = AliOSSUtil.getUrl(zipObjectName);
        exportTaskTriggerLog.setOssObjectName(zipObjectName);
        exportTaskTriggerLog.setOssUrl(exportTaskOssUrl);
        exportTaskTriggerLog.setTaskStatus(ExportTaskConstant.TaskStatus.FINISH);
        exportTaskTriggerLog.setUpdateTime(DateTimeUtil.getUTCDate());
        exportTaskTriggerLogService.updateById(exportTaskTriggerLog);
        // 发送文件下载链接至邮箱
        if (Objects.equals(exportTask.getEmailPush(), 1) && StrUtil.isNotBlank(exportTask.getEmail())) {
            sendOssUrlToEmail(exportTask, exportTaskTriggerLog, user);
        }
    }

    private ExportTaskTriggerLog recordTriggerLog(ExportTask exportTask) {
        Date utcDate = DateTimeUtil.getUTCDate();
        // 更新执行中状态
        exportTask.setTaskStatus(ExportTaskConstant.TaskStatus.PROCESSING);
        exportTask.setBeginTime(utcDate);
        exportTask.setUpdateTime(utcDate);
        baseMapper.updateById(exportTask);
        // 添加执行日志
        ExportTaskTriggerLog exportTaskTriggerLog = BeanUtil.copyToEntity(exportTask, ExportTaskTriggerLog.class);
        exportTaskTriggerLog.setId(IdUtil.getSnowflakeNextId());
        exportTaskTriggerLog.setTaskId(exportTask.getId());
        exportTaskTriggerLog.setCreateTime(utcDate);
        exportTaskTriggerLog.setUpdateTime(utcDate);
        exportTaskTriggerLogService.save(exportTaskTriggerLog);
        return exportTaskTriggerLog;
    }

    private void processDataAndFile(ExportTask exportTask, ExportTaskTriggerLog exportTaskTriggerLog, List<ExportTaskCar> exportTaskCarList, TokenUser user, String date, String hour) {
        Long taskId = exportTask.getId();
        String exportFormat = Objects.equals(exportTask.getExportFormat(), ExportTaskConstant.ExportFormat.EXCEL) ? ".xlsx" : ".pdf";
        // 处理不同导出类型的任务
        ExportHandler exportHandler = ExportHandlerFactory.getExportHandler(exportTask.getExportType());
        List<ExportTaskCarLog> exportTaskCarLogs = new ArrayList<>();

        if (ExportTaskConstants.MERGE_LIST.contains(exportTask.getExportType())){
            HandlerExportTaskHeaderDto handlerExportTaskHeaderDto = handleExportTableHeadersAndData(exportTask,
                    user, date, hour, taskId, exportFormat,
                    exportHandler, null, exportTask.getTaskName(),exportTaskCarList);

            for (ExportTaskCar exportTaskCar : exportTaskCarList) {
                handlerExportTaskCarLog(exportTaskTriggerLog, exportTaskCarLogs, exportTaskCar,
                        handlerExportTaskHeaderDto.getSingleCarObjectName(), handlerExportTaskHeaderDto.getSingleCarOssUrl());
            }
        }else if (ExportTaskConstants.MERGE_LIST_TD.contains(exportTask.getExportType())) {
            ExportConcurrencyConfig config = ExportConcurrencyConfig.getByExportType(exportTask.getExportType());
            try {
                config.getSemaphore().acquire();
                // 过滤数据,只获取有点位的任务列表，减少请求td的次数
                List<ExportTaskCar> validTaskList=exportTaskCarList;
                if (exportTask.getExportType().equals(ExportTaskConstant.ExportType.DISTANCE_STA)){
                     validTaskList = exportTaskHelper.getValidTaskList(exportTaskCarList, exportTask);
                }
                HandlerExportTaskHeaderDto handlerExportTaskHeaderDto = handleBatchExportTableHeadersAndData(
                        exportTask, user, date, hour, taskId, exportFormat,
                        exportHandler, null, exportTask.getTaskName(), validTaskList);

                for (ExportTaskCar exportTaskCar : exportTaskCarList) {
                    handlerExportTaskCarLog(exportTaskTriggerLog, exportTaskCarLogs, exportTaskCar,
                            handlerExportTaskHeaderDto.getSingleCarObjectName(),
                            handlerExportTaskHeaderDto.getSingleCarOssUrl());
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                log.error("任务被中断", e);
//                throw new RuntimeException("任务被中断", e);
            } finally {
                config.getSemaphore().release();
            }
        }else if(ExportTaskConstants.MERGE_LIST_NEW.contains(exportTask.getExportType())){
            HandlerExportTaskHeaderDto handlerExportTaskHeaderDto = handleBatchExportTableHeadersAndData(
                    exportTask, user, date, hour, taskId, exportFormat,
                    exportHandler, null, exportTask.getTaskName(), exportTaskCarList);

            for (ExportTaskCar exportTaskCar : exportTaskCarList) {
                handlerExportTaskCarLog(exportTaskTriggerLog, exportTaskCarLogs, exportTaskCar,
                        handlerExportTaskHeaderDto.getSingleCarObjectName(),
                        handlerExportTaskHeaderDto.getSingleCarOssUrl());
            }
        } else {
            for (ExportTaskCar exportTaskCar : exportTaskCarList) {
                HandlerExportTaskHeaderDto handlerExportTaskHeaderDto = handleExportTableHeadersAndData(exportTask,
                        user, date, hour, taskId, exportFormat,
                        exportHandler, exportTaskCar, exportTaskCar.getMachineName(),exportTaskCarList);

                handlerExportTaskCarLog(exportTaskTriggerLog, exportTaskCarLogs, exportTaskCar,
                        handlerExportTaskHeaderDto.getSingleCarObjectName(), handlerExportTaskHeaderDto.getSingleCarOssUrl());

            }
        }
        exportTaskCarLogService.saveBatch(exportTaskCarLogs);
    }

    private HandlerExportTaskHeaderDto handleExportTableHeadersAndData(ExportTask exportTask,
                                                                       TokenUser user, String date, String hour, Long taskId, String exportFormat,
                                                                       ExportHandler exportHandler,
                                                                       ExportTaskCar exportTaskCar,String fileName,List<ExportTaskCar> exportTaskCarList) {
        ExportHandleResult exportHandleResult = exportHandler.handleExportTableHeadersAndData(exportTask, exportTaskCar, user, exportTaskCarList);
        String exportTableHeaders = exportHandleResult.getTableHeaders();
        List<List<String>> result = exportHandleResult.getDataList();
        InputStream fileInputStream = null;
        if (Objects.equals(exportTask.getExportFormat(), ExportTaskConstant.ExportFormat.EXCEL)) {
            fileInputStream = ExportExcelUtils.getExcelStreamByList(exportTableHeaders, result);
        } else if (Objects.equals(exportTask.getExportFormat(), ExportTaskConstant.ExportFormat.PDF)) {
            fileInputStream = ExportPDFUtils.getPDFStreamByList(exportTableHeaders, result, exportTask.getExportType());
        }
        String singleCarObjectName = AliOSSUtil.createObjectName(AliOSSUtil.TASK, AliOSSUtil.EXPORT + "_" + date + "_" + hour, taskId + "_" + fileName + exportFormat);
        // 上传文件
        String singleCarOssUrl = AliOSSUtil.upload(fileInputStream, singleCarObjectName, false);

        HandlerExportTaskHeaderDto handlerExportTaskHeaderDto = new HandlerExportTaskHeaderDto();
        handlerExportTaskHeaderDto.setSingleCarObjectName(singleCarObjectName);
        handlerExportTaskHeaderDto.setSingleCarOssUrl(singleCarOssUrl);

        return handlerExportTaskHeaderDto;
    }

    private HandlerExportTaskHeaderDto handleBatchExportTableHeadersAndData(ExportTask exportTask,
                                                                       TokenUser user, String date, String hour, Long taskId, String exportFormat,
                                                                       ExportHandler exportHandler,
                                                                       ExportTaskCar exportTaskCar,String fileName,List<ExportTaskCar> exportTaskCarList) {
        // 按设备分批查询并流式写入
        ExportHandleResult headerResult;
        // 先获取表头
        if (CollectionUtils.isNotEmpty(exportTaskCarList)) {
            ExportTaskCar first = exportTaskCarList.get(0);
            headerResult = exportHandler.handleExportTableHeadersAndData(exportTask, first, user, null);
        } else {
            headerResult = exportHandler.handleExportTableHeadersAndData(exportTask, null, user, null);
        }
        String exportTableHeaders = headerResult.getTableHeaders();
        InputStream fileInputStream = null;
        if (Objects.equals(exportTask.getExportFormat(), ExportTaskConstant.ExportFormat.EXCEL)) {
            // 通过生产者回调逐批写入每台设备的数据
            //EXCEL限制100万
            final int MAX_ROWS = 1_000_000;
            final AtomicInteger writtenRowCount = new AtomicInteger(0);
            fileInputStream = ExportExcelUtils.getExcelInputStreamByProducer(exportTableHeaders, "data", sink -> {
//                for (ExportTaskCar etc : exportTaskCarList) {
//                    // 检查是否已达上限
//                    if (writtenRowCount.get() >= MAX_ROWS) {
//                        log.debug("Excel 导出数据已达 {} 行上限，任务 ID: {}", MAX_ROWS, exportTask.getId());
//                        break;
//                    }
//                    ExportHandleResult piece = exportHandler.handleExportTableHeadersAndData(exportTask, etc, user, null);
//                    List<List<String>> rows = piece.getDataList();
//                    if (CollectionUtils.isNotEmpty(rows)) {
//                        // 计算本次最多能写多少行
//                        int currentCount = writtenRowCount.get();
//                        int remaining = MAX_ROWS - currentCount;
//                        if (rows.size() <= remaining) {
//                            // 全部写入
//                            sink.accept(rows);
//                            writtenRowCount.addAndGet(rows.size());
//                        } else {
//                            // 截断并写入剩余部分
//                            List<List<String>> truncated = rows.subList(0, remaining);
//                            sink.accept(truncated);
//                            writtenRowCount.addAndGet(truncated.size());
//                            log.warn("Excel 导出数据截断：已达到 {} 行上限，任务 ID: {}", MAX_ROWS, exportTask.getId());
//                            break; // 不再处理后续设备
//                        }
//                    }
//                }
                int batchSize = 20;
                List<List<ExportTaskCar>> batches = Lists.partition(exportTaskCarList, batchSize);
                log.info("批次数量：{}",batches.size());
                for (List<ExportTaskCar> batch : batches) {
                    if (writtenRowCount.get() >= MAX_ROWS) {
                        log.debug("Excel 导出数据已达 {} 行上限，任务 ID: {}", MAX_ROWS, exportTask.getId());
                        break;
                    }
//                    System.out.println("处理新批次，批次大小: " + batch.size());
//                    log.info("批次开始，批次大小: " + batch.size());
                    long start = System.currentTimeMillis();

                    // 提交异步任务
                    List<CompletableFuture<ExportHandleResult>> futures = batch.stream()
                            .map(etc -> CompletableFuture.supplyAsync(() -> {
                                        try {
                                            return exportHandler.handleExportTableHeadersAndData(exportTask, etc, user, null);
                                        } catch (Exception e) {
                                            log.error("处理设备 {} 失败", etc.getId(), e);
                                            return null;
                                        }
                                    }, exportCustomThreadPool)
                                    .exceptionally(ex -> {
                                        log.error("任务被线程池拒绝或执行异常，设备: {}", etc.getId(), ex);
                                        return null;
                                    }))
                            .collect(Collectors.toList());

                    try {
                        CompletableFuture.allOf(futures.toArray(new CompletableFuture[0]))
                                .get(600, TimeUnit.SECONDS);
                    } catch (TimeoutException e) {
                        log.warn("批次处理超时（600秒），部分设备可能未完成，任务ID: {}", exportTask.getId());
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                        log.warn("批次处理被中断", e);
                        break;
                    } catch (ExecutionException e) {
                        log.error("批次中某个任务执行异常", e);
                    }

                    List<ExportHandleResult> results = futures.stream()
                            .filter(CompletableFuture::isDone)
                            .map(f -> {
                                try {
                                    return f.getNow(null);
                                } catch (Exception ex) {
                                    log.warn("获取已完成任务结果时出错", ex);
                                    return null;
                                }
                            })
                            .filter(Objects::nonNull)
                            .collect(Collectors.toList());

                    long elapsed = System.currentTimeMillis() - start;
//                    log.info("处理批次耗时: {} ms, 成功处理设备数: {}, 批次设备数: {}", elapsed, results.size(), batch.size());
//                    System.out.println("处理批次耗时: " + elapsed + " ms, 成功处理设备数: " + results.size() + ", 批次设备数: " + batch.size());

                    // 按顺序写入结果（保持批次内顺序）
                    for (ExportHandleResult piece : results) {
                        if (writtenRowCount.get() >= MAX_ROWS) {
                            log.debug("Excel 导出数据已达 {} 行上限，任务 ID: {}", MAX_ROWS, exportTask.getId());
                            break;
                        }

                        List<List<String>> rows = piece.getDataList();
                        if (CollectionUtils.isNotEmpty(rows)) {
                            int currentCount = writtenRowCount.get();
                            int remaining = MAX_ROWS - currentCount;

                            if (rows.size() <= remaining) {
                                sink.accept(rows);
                                writtenRowCount.addAndGet(rows.size());
                            } else {
                                List<List<String>> truncated = rows.subList(0, remaining);
                                sink.accept(truncated);
                                writtenRowCount.addAndGet(truncated.size());
                                log.warn("Excel 导出数据截断：已达到 {} 行上限，任务 ID: {}", MAX_ROWS, exportTask.getId());
                                break;
                            }
                        }
                    }
                }

            });
        } else if (Objects.equals(exportTask.getExportFormat(), ExportTaskConstant.ExportFormat.PDF)) {
            // 合并全部数据（按设备逐台收集）
            // 数据满1w，直接截断
            List<List<String>> all = new ArrayList<>();
            for (ExportTaskCar etc : exportTaskCarList) {
                if (all.size() >= EXPORT_PDF_MAX_ROWS) {
                    log.debug("导出数据已达 {} 行上限，任务 ID: {}", EXPORT_PDF_MAX_ROWS, exportTask.getId());
                    break;
                }
                ExportHandleResult piece = exportHandler.handleExportTableHeadersAndData(exportTask, etc, user, null);
                if (CollectionUtils.isNotEmpty(piece.getDataList())) {
                    int remaining = EXPORT_PDF_MAX_ROWS - all.size();
                    List<List<String>> toAdd = piece.getDataList();
                    if (toAdd.size() > remaining) {
                        all.addAll(toAdd.subList(0, remaining));
                        log.debug("单次数据超限，已截断。任务 ID: {}", exportTask.getId());
                        break;
                    } else {
                        all.addAll(toAdd);
                    }
                }
            }
            fileInputStream = ExportPDFUtils.getPDFStreamByList(exportTableHeaders, all, exportTask.getExportType());
        }
        String singleCarObjectName = AliOSSUtil.createObjectName(AliOSSUtil.TASK, AliOSSUtil.EXPORT + "_" + date + "_" + hour, taskId + "_" + fileName + exportFormat);
        String singleCarOssUrl ="";
        if (ExportTaskConstants.MERGE_LIST_TD.contains(exportTask.getExportType())){
            //可能长耗时的任务走临时文件上传
            singleCarOssUrl=AliOSSUtil.uploadByTmp(fileInputStream, singleCarObjectName, false);
        }else {
            // 上传文件 存在问题（当上面处理流的耗时超过15分钟，文件会上传失败）如：putObject() 在读取 inputStream 时，才会 sink.accept(...) 回调，回调内部耗时长，导致超过oss规定的15分钟
            singleCarOssUrl = AliOSSUtil.upload(fileInputStream, singleCarObjectName, false);
        }

        HandlerExportTaskHeaderDto handlerExportTaskHeaderDto = new HandlerExportTaskHeaderDto();
        handlerExportTaskHeaderDto.setSingleCarObjectName(singleCarObjectName);
        handlerExportTaskHeaderDto.setSingleCarOssUrl(singleCarOssUrl);

        return handlerExportTaskHeaderDto;
    }

    private void handlerExportTaskCarLog(ExportTaskTriggerLog exportTaskTriggerLog, List<ExportTaskCarLog> exportTaskCarLogs,
                                         ExportTaskCar exportTaskCar, String singleCarObjectName, String singleCarOssUrl) {
        // 记录执行的关联设备日志
        ExportTaskCarLog exportTaskCarLog = BeanUtil.copyToEntity(exportTaskCar, ExportTaskCarLog.class);
        exportTaskCarLog.setId(IdUtil.getSnowflakeNextId());
        exportTaskCarLog.setTaskTriggerLogId(exportTaskTriggerLog.getId());
        exportTaskCarLog.setOssObjectName(singleCarObjectName);
        exportTaskCarLog.setOssUrl(singleCarOssUrl);
        exportTaskCarLogs.add(exportTaskCarLog);
    }

    /**
     * 发送报表导出文件链接到邮箱
     */
    private void sendOssUrlToEmail(ExportTask exportTask, ExportTaskTriggerLog exportTaskTriggerLog, TokenUser user) {
        ExportTaskPush exportTaskPush = new ExportTaskPush();
        exportTaskPush.setTaskName(exportTaskTriggerLog.getTaskName());
        exportTaskPush.setDeptId(user.getDeptId());
        exportTaskPush.setExportType(exportTaskTriggerLog.getExportType());
        exportTaskPush.setExportStartTime(exportTaskTriggerLog.getExportStartTime());
        exportTaskPush.setExportEndTime(exportTaskTriggerLog.getExportEndTime());
        exportTaskPush.setEmail(exportTaskTriggerLog.getEmail());
        exportTaskPush.setOssUrl(exportTaskTriggerLog.getOssUrl());
        List<ExportTaskCar> listByTaskId = exportTaskCarService.getListByTaskId(exportTask.getId());
//        Integer exportTaskCarCount = exportTaskCarLogService.getCountByTaskTriggerLogId(exportTaskTriggerLog.getId());
        exportTaskPush.setExportTaskCarCount(listByTaskId.size());
        exportTaskPush.setCreateTime(exportTaskTriggerLog.getCreateTime());
        Long deptId = Optional.ofNullable(exportTask.getDeptId()).orElse(user.getDeptId());
        Department department = departmentService.getByDeptId(deptId);
        exportTaskPush.setName(Objects.nonNull(department) ? department.getDeptName() : "");
        exportTaskPush.setLang(StrUtil.isNotBlank(user.getLang()) ? user.getLang() : "en");
        //发送报表导出文件链接到邮箱
        handleEmailExportTask(exportTaskPush, user);
    }

    private void handleEmailExportTask(ExportTaskPush exportTaskPush, TokenUser user) {
        if (Objects.isNull(exportTaskPush)) {
            return;
        }
        String lang = getLang(exportTaskPush.getLang());
        String title = exportTaskPush.getTaskName() + "(" + DateTimeUtil.getyyyyMMdd(exportTaskPush.getExportStartTime()) +
                "-" + DateTimeUtil.getyyyyMMdd(exportTaskPush.getExportEndTime()) + ")";
        List<Integer> transCodeList = ExportTaskEmailMsgLineTranslation.TRANS_CODE_LIST;
        Integer exportTypeTran = ExportTaskConstant.getExportTypeTran(exportTaskPush.getExportType());

        List<Integer> newTransCodeList = Lists.newArrayList();
        newTransCodeList.addAll(transCodeList);
        newTransCodeList.add(exportTypeTran);
        transCodeList = newTransCodeList;
        Map<Integer, String> translate = languageTransService.translate(ExportTaskEmailMsgLineTranslation.TRANS_TYPE, transCodeList, lang);
        String line1 = translate.get(ExportTaskEmailMsgLineTranslation.REPORT_TYPE.getTransCode()) + ":" + translate.get(exportTypeTran);
        String line2 = translate.get(ExportTaskEmailMsgLineTranslation.START_TIME.getTransCode()) + ":" + DateTimeUtil.convertUtc0ToLocalTime(DateTimeUtil.dateTimeToString(exportTaskPush.getExportStartTime()), user.getTimeZone());
        String line3 = translate.get(ExportTaskEmailMsgLineTranslation.END_TIME.getTransCode()) + ":" + DateTimeUtil.convertUtc0ToLocalTime(DateTimeUtil.dateTimeToString(exportTaskPush.getExportEndTime()), user.getTimeZone());
        String line4 = translate.get(ExportTaskEmailMsgLineTranslation.CREATE_TIME.getTransCode()) + ":" + DateTimeUtil.convertUtc0ToLocalTime(DateTimeUtil.dateTimeToString(exportTaskPush.getCreateTime()), user.getTimeZone());
        String line5 = translate.get(ExportTaskEmailMsgLineTranslation.DEVICE_COUNT.getTransCode()) + ":" + exportTaskPush.getExportTaskCarCount();
        String line6 = translate.get(ExportTaskEmailMsgLineTranslation.DOWNLOAD_LINK.getTransCode()) + ":" + exportTaskPush.getOssUrl();
        String context = line1 + "<br> " + line2 + "<br> " + line3 + "<br> " + line4 + "<br> " + line5 + "<br> " + line6;

        String recipients = exportTaskPush.getEmail();
        for (String recipient : recipients.split(";")) {
            EmailPushDto emailPushDto = new EmailPushDto(title, context, recipient, EmailChannelConstant.BUSINESS);
            mqProducer.send(RocketMQConstant.TOPIC_EMAIL_PUSH, JSON.toJSONString(emailPushDto));
        }
    }


    private String getLang(String lang) {
        String defaultLang;
        if ("internal".equals(env)) {
            defaultLang = "cn";
        } else {
            defaultLang = "en";
        }
        return LangConstant.getLanCode(lang, defaultLang);
    }


    private List<ExportTaskCar> addExportTaskCar(List<ExportTaskCarDTO> exportTaskCarDTOList, Long taskId, Date utcDate) {
        List<ExportTaskCar> exportTaskCarList = new ArrayList<>();
        for (ExportTaskCarDTO exportTaskCarDTO : exportTaskCarDTOList) {
            ExportTaskCar exportTaskCar = BeanUtil.copyToEntity(exportTaskCarDTO, ExportTaskCar.class);
            exportTaskCar.setTaskId(taskId);
            exportTaskCar.setCreateTime(utcDate);
            exportTaskCar.setUpdateTime(utcDate);
            exportTaskCarList.add(exportTaskCar);
        }
        exportTaskCarService.saveBatch(exportTaskCarList);
        return exportTaskCarList;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ExportTaskVO updateExportTask(ExportTaskDTO exportTaskDTO) {
        TokenUser tokenUser = UserContextHolder.getCurrentUser().get();
        Assert.notNull(exportTaskDTO.getId(), DetailedErrorType.PARAM_IS_NULL);
        validParameter(exportTaskDTO, tokenUser.getLang());
        Date utcDate = DateTimeUtil.getUTCDate();
        Long taskId = exportTaskDTO.getId();
        ExportTask dbExportTask = baseMapper.selectById(taskId);
        if (!Objects.equals(exportTaskDTO.getExportMethod(), dbExportTask.getExportMethod())) {
            throw new BaseException(DetailedErrorType.PARAM_VALUE_ERROR);
        }
        Integer taskStatus = dbExportTask.getTaskStatus();
        if (Objects.equals(taskStatus, ExportTaskConstant.TaskStatus.PROCESSING)
                || Objects.equals(taskStatus, ExportTaskConstant.TaskStatus.FINISH)
                || Objects.equals(taskStatus, ExportTaskConstant.TaskStatus.FAIL)) {
            throw new BaseException(DetailedErrorType.REPEAT_REQUEST);
        }
        dbExportTask.setTaskName(exportTaskDTO.getTaskName());
        dbExportTask.setExportStartTime(exportTaskDTO.getExportStartTime());
        dbExportTask.setExportEndTime(exportTaskDTO.getExportEndTime());
        dbExportTask.setExportFormat(exportTaskDTO.getExportFormat());
        if (Objects.nonNull(exportTaskDTO.getEmailPush())) {
            dbExportTask.setEmailPush(exportTaskDTO.getEmailPush());
        }
        if (StrUtil.isNotBlank(exportTaskDTO.getEmail())) {
            dbExportTask.setEmail(exportTaskDTO.getEmail());
        }
        if (CollectionUtils.isNotEmpty(exportTaskDTO.getParameterValue())){
            dbExportTask.setParameterValue(JSON.toJSONString(exportTaskDTO.getParameterValue()));
        }
        dbExportTask.setUpdateTime(utcDate);
        dbExportTask.setJsonUser(JSON.toJSONString(tokenUser));
        baseMapper.updateById(dbExportTask);
        ExportTaskVO exportTaskVO = BeanUtil.copyToEntity(dbExportTask, ExportTaskVO.class);
        // 导入imei
        List<ExportTaskCarDTO> exportTaskCarDTOList = exportTaskDTO.getExportTaskCarDTOList();
        List<String> inputImeiList = exportTaskCarDTOList.stream().map(ExportTaskCarDTO::getImei).collect(Collectors.toList());
        // 库里imei
        List<ExportTaskCar> exportTaskCarVos = exportTaskCarService.getListByTaskId(taskId);
        List<String> dbImeiList = exportTaskCarVos.stream().map(ExportTaskCar::getImei).collect(Collectors.toList());
        // 数据库中存在但入参中不存在的数据
        List<String> needDeleteImeiList = dbImeiList.stream().filter(val -> !inputImeiList.contains(val)).collect(Collectors.toList());
        if (CollUtil.isNotEmpty(needDeleteImeiList)) {
            exportTaskCarService.deleteByTaskIdAndImeiList(taskId, needDeleteImeiList);
        }
        // 获取数据库中存在但入参中不存在的数据
        List<ExportTaskCarDTO> needAddCarList = exportTaskCarDTOList.stream().filter(val -> !dbImeiList.contains(val.getImei())).collect(Collectors.toList());
        if (CollUtil.isNotEmpty(needAddCarList)) {
            addExportTaskCar(needAddCarList, taskId, utcDate);
        }
        return exportTaskVO;
    }

    /**
     * 校验参数
     * @param exportTaskDTO 导出任务DTO
     * @param lang 语言
     */
    private void validParameter(ExportTaskDTO exportTaskDTO, String lang) {
        // 校验任务名称
        Assert.isNotBank(exportTaskDTO.getTaskName(), DetailedErrorType.PARAM_IS_NULL);
        if (exportTaskDTO.getTaskName().contains(AliOSSUtil.SLASH)) {
            throw new BaseException(DetailedErrorType.PARAM_VALUE_ERROR);
        }
        // 校验手动导出
        Assert.notNull(exportTaskDTO.getExportMethod(), DetailedErrorType.PARAM_IS_NULL);
        if (Objects.equals(exportTaskDTO.getExportMethod(), ExportTaskConstant.ExportMethod.MANUAL_EXPORT)) {
            Date exportStartTime = exportTaskDTO.getExportStartTime();
            Date exportEndTime = exportTaskDTO.getExportEndTime();
            Assert.notNull(exportStartTime, DetailedErrorType.PARAM_IS_NULL);
            Assert.notNull(exportEndTime, DetailedErrorType.PARAM_IS_NULL);
            if (exportStartTime.after(exportEndTime)) {
                throw new BaseException(DetailedErrorType.PARAM_VALUE_ERROR);
            }
            long diffDays = DateUtil.between(exportStartTime, exportEndTime, DateUnit.DAY);
            if (diffDays < 0 || diffDays > 31) {
                throw new BaseException(DetailedErrorType.PARAM_VALUE_ERROR);
            }
        }
        // 校验定时导出
        if (Objects.equals(exportTaskDTO.getExportMethod(), ExportTaskConstant.ExportMethod.TIMED_TASK_EXPORT)) {
            Assert.isNotBank(exportTaskDTO.getExportFrequency(), DetailedErrorType.PARAM_IS_NULL);
        }
        // 校验任务关联设备
        Assert.notEmptyCollect(exportTaskDTO.getExportTaskCarDTOList(), DetailedErrorType.PARAM_IS_NULL);
        if (exportTaskDTO.getExportTaskCarDTOList().size() > BatchLimitConstant.MAX_COUNT_3000) {
            throw new BaseException(DetailedErrorType.PARAM_VALUE_ERROR);
        }
    }

    @Override
    public ExportTaskVO getExportTaskById(Long taskId) {
        ExportTaskVO exportTaskVO = BeanUtil.copyToEntity(baseMapper.selectById(taskId), ExportTaskVO.class);
        if (Objects.nonNull(exportTaskVO)) {
            List<ExportTaskCar> exportTaskCars = exportTaskCarService.getListByTaskId(taskId);
            exportTaskVO.setExportTaskCarVOList(BeanUtil.copyToList(exportTaskCars, ExportTaskCarVO.class));
            exportTaskVO.setExportTaskCarCount(exportTaskCars.size());
        }
        return exportTaskVO;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteExportTask(Long taskId) {
        ExportTask exportTask = baseMapper.selectById(taskId);
        if (Objects.isNull(exportTask)) {
            return;
        }
        int i = baseMapper.deleteById(taskId);
        if (i > 0) {
            // 删除导出任务关联设备
            exportTaskCarService.deleteByTaskId(taskId);
        }
    }

    @Override
    public void handleManualExportTask(ExportTaskMq exportTaskMq) {
        ExportTask exportTask = exportTaskMq.getExportTask();
        if (!Objects.equals(exportTask.getExportMethod(), ExportTaskConstant.ExportMethod.MANUAL_EXPORT)) {
            log.error("报表导出任务不是手动的，不做处理");
            return;
        }
        List<ExportTaskCar> exportTaskCarList = exportTaskCarService.getListByTaskId(exportTask.getId());
        // 处理导出任务
        processTask(exportTask, exportTaskCarList, exportTaskMq.getUser());
    }

    @Override
    public void handleTimedExportTask(ExportTaskMq exportTaskMq, String exportFrequency) {
        ExportTask exportTask = exportTaskMq.getExportTask();
        if (!Objects.equals(exportTask.getExportMethod(), ExportTaskConstant.ExportMethod.TIMED_TASK_EXPORT)) {
            log.error("报表导出任务不是定时的，不做处理");
            return;
        }
        ExportTask dbExportTask = baseMapper.selectById(exportTask.getId());
        // 处理定时导出任务的时间
        handleTimeSpan(dbExportTask, exportFrequency);
        List<ExportTaskCar> exportTaskCarList = exportTaskCarService.getListByTaskId(dbExportTask.getId());
        // 处理导出任务
        processTask(dbExportTask, exportTaskCarList, exportTaskMq.getUser());
    }

    private void handleTimeSpan(ExportTask exportTask, String exportFrequency) {
        TokenUser user = JSONObject.parseObject(exportTask.getJsonUser(), TokenUser.class);
        Date utcDate = DateTimeUtil.getUTCDate();
        Map<String, String> timeSpanMap = ExportTaskConstant.parseParamValue(exportTask.getExportTimeSpan());
        Date handleStartTime;
        Date handleEndTime;
        if (Objects.equals(exportFrequency, ExportTaskConstant.ExportFrequency.DAILY)) {
            // 昨天
            try {
                ExportTaskTimeHandleUtil.TimeRangeResult timeRangeResult = ExportTaskTimeHandleUtil.utcConfigToLocalTime(exportTask.getExportTimeSpan(), user.getTimeZone());
                handleStartTime = DateTimeUtil.StringToDateTime(timeRangeResult.getUtcStart());
                handleEndTime = DateTimeUtil.StringToDateTime(timeRangeResult.getUtcEnd());
            } catch (Exception e) {
                log.error("报表定时任务时间配置转换异常");
                throw new RuntimeException(e);
            }
        } else if (Objects.equals(exportFrequency, ExportTaskConstant.ExportFrequency.WEEKLY)) {
            // 上一个自然周
            DateTime offsetWeek = DateUtil.offsetWeek(utcDate, -1);
            String timeSpanWeek = timeSpanMap.get(ExportTaskConstant.ExportFrequency.WEEK);
            String[] splitWeeks = timeSpanWeek.split(SeparatorConstant.SEMICOLON);

            String[] splitLeftDateTime = splitWeeks[0].split(SeparatorConstant.VERTICAL);
            String leftOffset = splitLeftDateTime[0];
            String startWeekStr = DateUtil.offset(DateUtil.beginOfWeek(offsetWeek), DateField.DAY_OF_WEEK, Integer.parseInt(leftOffset) - 1)
                    .toString(DatePattern.NORM_DATETIME_PATTERN);
            handleStartTime = DateTimeUtil.stringToDateTime(startWeekStr.replace(startWeekStr.substring(11, 16), splitLeftDateTime[1]));

            String[] splitRightDateTime = splitWeeks[1].split(SeparatorConstant.VERTICAL);
            String rightOffset = splitRightDateTime[0];
            String endWeekStr = DateUtil.offset(DateUtil.endOfWeek(offsetWeek), DateField.DAY_OF_WEEK, - (7 - Integer.parseInt(rightOffset)))
                    .toString(DatePattern.NORM_DATETIME_PATTERN);
            handleEndTime = DateTimeUtil.stringToDateTime(endWeekStr.replace(endWeekStr.substring(11, 16), splitRightDateTime[1]));
        } else {
            // 上一个自然月
            DateTime offsetMonth = DateUtil.offsetMonth(utcDate, -1);
            handleStartTime = DateUtil.beginOfMonth(offsetMonth);
            handleEndTime = DateUtil.endOfMonth(offsetMonth);
        }
        exportTask.setExportStartTime(handleStartTime);
        exportTask.setExportEndTime(handleEndTime);
    }

    public static void main(String[] args) {
        String param = "[{\"week\":\"2|08:30;4|10:30\"}]";
        Map<String, String> timeSpanMap = ExportTaskConstant.parseParamValue(param);
//        String timeSpanWeek = timeSpanMap.get(ExportTaskConstant.ExportFrequency.WEEK);
//        System.out.println(timeSpanWeek);
        DateTime offsetWeek = DateUtil.offsetWeek(DateUtil.date(), -1);
        String timeSpanWeek = timeSpanMap.get(ExportTaskConstant.ExportFrequency.WEEK);
        String[] splitWeeks = timeSpanWeek.split(SeparatorConstant.SEMICOLON);
        String[] splitLeftDateTime = splitWeeks[0].split(SeparatorConstant.VERTICAL);
        String leftOffset = splitLeftDateTime[0];
        String startWeekStr = DateUtil.offset(DateUtil.beginOfWeek(offsetWeek), DateField.DAY_OF_WEEK, Integer.parseInt(leftOffset) - 1)
                .toString(DatePattern.NORM_DATETIME_PATTERN);

        Date handleStartTime = DateTimeUtil.stringToDateTime(startWeekStr.replace(startWeekStr.substring(11, 16), splitLeftDateTime[1]));
        String[] splitRightDateTime = splitWeeks[1].split(SeparatorConstant.VERTICAL);
        String rightOffset = splitRightDateTime[0];
        String endWeekStr = DateUtil.offset(DateUtil.endOfWeek(offsetWeek), DateField.DAY_OF_WEEK, - (7 - Integer.parseInt(rightOffset)))
                .toString(DatePattern.NORM_DATETIME_PATTERN);
        Date handleEndTime = DateTimeUtil.stringToDateTime(endWeekStr.replace(endWeekStr.substring(11, 16), splitRightDateTime[1]));

        System.out.println("startTime：" + DateTimeUtil.dateTimeToString(handleStartTime));
        System.out.println("endTime：" + DateTimeUtil.dateTimeToString(handleEndTime));

//        DateTime offsetMonth = DateUtil.offsetMonth(DateUtil.date(), -1);
//        DateTime dateTime = DateUtil.beginOfMonth(offsetMonth);
//        String s = dateTime.toString();
//        System.out.println("monthAgo：" + s);
//
//        String normal = "2023-07-11 19:05:00";
//        String substring = normal.substring(11, 16);
//        System.out.println("subString：" + substring);
//
//        DateTime offsetWeek = DateUtil.offsetWeek(DateUtil.date(), -1);
//        DateTime beginOfWeek = DateUtil.beginOfWeek(offsetWeek);
//        DateTime endOfWeek = DateUtil.endOfWeek(offsetWeek);
//        String beginOfWeekStr = beginOfWeek.toString(DatePattern.NORM_DATETIME_PATTERN);
//        String endOfWeekStr = endOfWeek.toString(DatePattern.NORM_DATETIME_PATTERN);
//        System.out.println("weekAgo1：" + beginOfWeekStr);
//        System.out.println("weekAgo2：" + endOfWeekStr);
    }

}
