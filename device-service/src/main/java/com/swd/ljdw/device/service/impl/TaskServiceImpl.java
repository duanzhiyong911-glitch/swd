package com.swd.ljdw.device.service.impl;

import cn.hutool.core.date.DateUtil;
import cn.hutool.core.bean.BeanUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.swd.ljdw.api.feign.alarm.RemoteCarAlarmService;
import com.swd.ljdw.api.feign.alarm.RemoteMachineAlarmService;
import com.swd.ljdw.api.feign.location.RemotePositionService;
import com.swd.ljdw.api.pojo.alarm.AlarmDrivingStaVo;
import com.swd.ljdw.api.pojo.location.mileage.StatusStaOverview;
import com.swd.ljdw.api.feign.user.RemoteUserService;
import com.swd.ljdw.api.pojo.location.position.ExDataDTO;
import com.swd.ljdw.api.pojo.location.position.PositionDto;
import com.swd.ljdw.api.pojo.location.position.RemoteHistoryTraceReq;
import com.swd.ljdw.api.pojo.location.position.RemoteHistoryTraceResult;
import com.swd.ljdw.api.pojo.user.enterprise.RemoteEnterpriseDto;
import com.swd.ljdw.api.pojo.user.userdto.RemoteUserResDto;
import com.swd.ljdw.base.core.exception.BaseException;
import com.google.common.collect.Lists;
import com.swd.ljdw.commons.constant.*;
import com.swd.ljdw.commons.enums.DetailedErrorType;
import com.swd.ljdw.commons.enums.ErrorTranslateCode;
import com.swd.ljdw.commons.pojo.CommonBaseReq;
import com.swd.ljdw.commons.pojo.MileageConvertDTO;
import com.swd.ljdw.commons.pojo.SpeedConvertDTO;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.pojo.business.TimeRangePageDto;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.commons.util.DateTimeUtil;
import com.swd.ljdw.commons.util.ExportExcelUtils;
import com.swd.ljdw.device.constant.*;
import com.swd.ljdw.device.constant.translate.CarStatusTranslate;
import com.swd.ljdw.device.constant.translate.PositionStatusTableHeaders;
import com.swd.ljdw.device.entity.dto.CarGroupDto;
import com.swd.ljdw.device.entity.dto.CarStatusDto;
import com.swd.ljdw.device.entity.dto.EnterpriseDto;
import com.swd.ljdw.api.pojo.device.OilStaReq;
import com.swd.ljdw.device.entity.pojo.MqMsg;
import com.swd.ljdw.device.entity.pojo.Task;
import com.swd.ljdw.device.entity.pojo.carTask.AssembleExcleVo;
import com.swd.ljdw.device.entity.pojo.carTask.AssembleLocationExcleVo;
import com.swd.ljdw.device.entity.pojo.carTask.CarTaskDto;
import com.swd.ljdw.device.entity.pojo.carTask.IotCardsVo;
import com.swd.ljdw.api.pojo.device.OilStaBo;
import com.swd.ljdw.device.entity.pojo.statussta.GroupByCarSta;
import com.swd.ljdw.device.feign.EnterpriseService;
import com.swd.ljdw.device.mapper.core.TaskDao;
import com.swd.ljdw.device.service.*;
import com.swd.ljdw.device.service.mq.MQProducer;
import com.swd.ljdw.device.util.*;
import org.apache.commons.collections.CollectionUtils;
import org.jetbrains.annotations.NotNull;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.io.*;
import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service("taskService")
public class TaskServiceImpl implements TaskService {

    @Autowired
    private TaskDao taskDao;
    @Autowired
    private MQProducer mQProducer;
    @Autowired
    private CarService carService;
    @Autowired
    private MachineTypeService machineTypeService;
    @Autowired
    private CarGroupService carGroupService;
    @Autowired
    private CarStatusService carStatusService;
    @Autowired
    private RemotePositionService remotePositionService;
    @Autowired
    private RemoteMachineAlarmService machineAlarmService;
    @Autowired
    private PositionService positionService;
    @Autowired
    private MileageConvertService mileageConvertService;
    @Autowired
    private RemoteCarAlarmService carAlarmService;
    @Resource
    private ThreadPoolTaskExecutor exportCustomThreadPool;
    @Autowired
    private MapService mapService;

    @Autowired
    private LanguageTransService languageTransService;
    @Autowired
    private EnterpriseService enterpriseService;
    @Autowired
    private RemoteUserService remoteUserService;
    @Value("${iot.url:http://prerelease.simcards.cn/OpenApi/getCardsByIccIds}")
    private String iotUrl;
    @Value("${spring.profiles.active}")
    private String proFilesActive;

    @Value("${exportLimitation.staOilBaseUrl}")
    private String staOilBaseUrl;

//    @Value("${download.max.size: 2000}")
    /** 限制天数后，不需要分批处理，暂时保留 */
    private Integer downloadMaxSize = Integer.MAX_VALUE;

    private static final String DEFAULT_GROUP_NAME = "默认";

    //本机自定义任务excel临时保存路径
    private static final String TMP_SAVE_CUSTOM_PATH = "/tmp/customTask/";

    private static final String TMP_SAVE_LOCATION_CUSTOM_PATH = "/tmp/locationCustomTask/";

    private static final String TMP_SAVE_POSITION_PATH = "/tmp/positionTask/";

    @Override
    public List<Task> getList(CommonBaseReq req) {
        Map<String, Object> params = JSONObject.parseObject(JSONObject.toJSONString(req), HashMap.class);
        return taskDao.getList(params);
    }

    @Override
    public Integer getListCount(CommonBaseReq req) {
        Map<String, Object> params = JSONObject.parseObject(JSONObject.toJSONString(req), HashMap.class);
        return taskDao.getListCount(params);
    }

    @Override
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void update(Task task) {
        task.setUpdateTime(DateTimeUtil.getUTCNowTime());
        taskDao.update(task);
    }

    @Override
    public Task selectById(Long taskId) {
        return taskDao.selectById(taskId);
    }

    @Override
    public void insert(Task task) {
        if (StringUtil.isBlank(task.getBaseParams())) {
            task.setBaseParams("");
        }
        if (StringUtil.isBlank(task.getRemark())) {
            task.setRemark("");
        }
        if (StringUtil.isBlank(task.getExportField())) {
            task.setExportField("");
        }
        task.setUrl("");
        String nowTime = DateTimeUtil.getNowTime();
        task.setUpdateTime(nowTime);
        task.setCreateTime(nowTime);
        task.setPercents(0);
        task.setDownload(Boolean.FALSE);
        task.setState(1);
        taskDao.insert(task);
    }


    @Override
    public void removeByIds(List<Long> taskIds, Long entId) {
        if (CollectionUtils.isEmpty(taskIds)) {
            return;
        }
        Map<String, Object> params = new HashMap<>();
        params.put("ids", taskIds);
        params.put("entId", entId);
        taskDao.removeByIds(taskIds);
    }

    @Override
    public void deleteBatch(String ids, Long entId) {
        if (StringUtil.isBlank(ids)) {
            return;
        }
        List<Long> list = ListUtils.getNonRepeatLongList(ids);
        if (CollectionUtils.isEmpty(list)) {
            return;
        }
        if (list.size() > 200) {
            throw new BaseException(DetailedErrorType.PARAM_COUNT_ERROR);
        }
        Map<String, Object> params = new HashMap<>();
        params.put("ids", list);
        params.put("entId", entId);

        List<Task> tasks = taskDao.getByTaskIds(params);
        if (tasks.isEmpty()) {
            return;
        }
        List<String> keys = new ArrayList<>();

        //替换阿里云oss，兼容处理
        List<String> aliKeys = new ArrayList<>();
        for (Task task : tasks) {
            if (StringUtil.isNotBlank(task.getUrl())) {
//                String bucketName = task.getUrl().split(String.format("/%s/", MinIoUtils.PUBLIC_BUCKET))[1];
//                keys.add(bucketName);
                String[] split = task.getUrl().split(String.format("/%s/", MinIoUtils.PUBLIC_BUCKET));
                if (split.length > 1){
                    String bucketName = split[1];
                    keys.add(bucketName);
                }else {
                    String[] AliOssSplit = task.getUrl().split("/task/");
                    String s = "task/" + AliOssSplit[1] ;
                    aliKeys.add(s);
                }

            }
        }
        if (keys.size() > 0) {
            MinIoUtils.removeObjects(MinIoUtils.PUBLIC_BUCKET, keys);
        }else if (aliKeys.size() > 0){
            AliOSSUtil.deleteFiles(aliKeys);
        }
        taskDao.deleteBatch(params);
    }

    @Override
    public void deleteAll(Long entId) {
        Map<String, Object> params = new HashMap<>();
//        if (readFlag != null) {
//            params.put("readFlag", readFlag);
//        }
        params.put("entId", entId);
        taskDao.deleteAll(params);
    }

    @Override
    public void handleTask(Task task) {
        this.insert(task);
//        System.out.println(task.toString());
        Integer businessType = task.getBusinessType();
        MqMsg mqMsg = new MqMsg();
        Integer msgId = 0;
        if (businessType == 1) {
            msgId = MqMsgIdConstant.MQ_MSG_ID_CUSTOM;
        } else if (businessType == 2) {
            msgId = MqMsgIdConstant.MQ_MSG_ID_PUNCH_STA;
        } else if (businessType == 3) {
            msgId = MqMsgIdConstant.MQ_MSG_ID_HISTORY_TRACE;
        }
        mqMsg.setMsgId(msgId);
        mqMsg.setData(task);
        mQProducer.sendCarTask(RocketMQConstant.TOPIC_CAR_TASK, JSONObject.toJSONString(mqMsg));
    }

    /***
     * 异步处理自定义任务
     */
    @Override
    public void asyncHandleCustomTask(Task task) {
        if (Objects.isNull(task.getExportDataType())
                || task.getExportDataType().equals(ExportTypeEnum.Base_Export.getType())
                || task.getExportDataType().equals(ExportTypeEnum.STA_Export.getType())
        ){
            asyncHandleCustomTask2(task);
        } else if(task.getExportDataType().equals(ExportTypeEnum.REAL_TIME_Export.getType())){
            asyncHandleCustomLocationTask(task);
        }
    }

    /***
     * 异步处理自定义位置任务 分批导入
     */
    private void asyncHandleCustomLocationTask(Task task) {
        if (task == null) {
            return;
        }
        LogUtil.info("导出任务开始：{}",task);
        // 检查文件夹
        File p = checkFolder(task);
        try {
            task.setState(2);
            task.setBeginTime(DateTimeUtil.getUTCNowTime());
            this.update(task);
            EnterpriseDto targetEnterprise = enterpriseService.getEnterpriseById(task.getTargetEntId());
            Map<String, Object> params = getQueryParams(task, targetEnterprise);

            AssembleLocationExcleVo assembleExcleVo = new AssembleLocationExcleVo();
            List<Long> baseParamIds = ListUtils.getNonRepeatLongList(task.getBaseParams());
            List<Long> stateParamIds = ListUtils.getNonRepeatLongList(task.getStateParams());
            assembleExcleVo.setBaseParamIds(baseParamIds);
            assembleExcleVo.setBaseFieldNames(CarBusinessUtil.getTaskBaseInfoParams());

            List<Integer> baseTitleSet = CarBusinessUtil.getTaskBaseInfoTitleV2(baseParamIds).stream().map(Integer::valueOf).collect(Collectors.toList());
            Map<Integer, String> translateBaseTitleMap = languageTransService.translate(TranslationTypeEnum.EXPORT, baseTitleSet, task.getLang());
            List<String> translateBaseTitleSet = baseTitleSet.stream().map(translateBaseTitleMap::get).collect(Collectors.toList());
            assembleExcleVo.setTranslateBaseInfoParams(translateBaseTitleSet);

            List<String> titleSet = CarBusinessUtil.getTaskRealTimeTitle(stateParamIds);
            assembleExcleVo.setExtendTitleSet(titleSet);
            // 翻译表头
            List<Integer> transCodeList = titleSet.stream().map(Integer::valueOf).collect(Collectors.toList());
            Map<Integer, String> translate = languageTransService.translate(TranslationTypeEnum.EXPORT, transCodeList, task.getLang());
            // 今日里程增加单位
            String todayMileageTranscode = ExportRealTimeParamEnum.TODAY_S_MILEAGE.getTranscode();
            if (titleSet.contains(todayMileageTranscode)) {
                Integer key = Integer.valueOf(todayMileageTranscode);
                translate.put(key, translate.get(key) + "(" + task.getMileagePerfence() + ")");
            }
            List<String> translateTitleSet = transCodeList.stream().map(translate::get).collect(Collectors.toList());
            assembleExcleVo.setTranslateExtendTitleSet(translateTitleSet);

            String timeyyyyMMdd = DateTimeUtil.getNowTimeyyyyMMdd();

            int pageSize = 1000;
            Integer totalCount = carService.getCountByMap(params);
            int page = (int) Math.ceil(totalCount * 1D / pageSize);
            CountDownLatch countDownLatch = new CountDownLatch(page);
            for (int j = 1; j <= page; j++) {
                TimeRangePageDto pageDto = new TimeRangePageDto(pageSize, j);
                List<CarTaskDto> carByPage = carService.getTaskCarByPage(params, pageDto);
                exportCustomThreadPool.execute(()->{
                    try {
                        for (int i = 0; i < carByPage.size(); i++) {
                            CarTaskDto dto = carByPage.get(i);
                            try {
                                // 文件名
                                String fileName = dto.getMachineName() + String.format("(%s~%s).xlsx",
                                        task.getStartTime(),task.getEndTime());
                                // 使用正则表达式替换不允许的字符
                                fileName = fileName.replaceAll("[<>:\"/\\\\|?*]", "_");

                                String tableHeader = generateTableHeader(assembleExcleVo, dto);
                                // 数据组装
                                List<List<String>> data = getExcelData(dto, task, assembleExcleVo, targetEnterprise);
                                // 创建excel文件
                                createExcelDocument(data, task, fileName, tableHeader);
                                LogUtil.info("导出文件生成成功:{} ", JSONObject.toJSONString(dto));
                            } catch (Exception e) {
                                LogUtil.error("导出文件生成失败:{},原因：{}",JSONObject.toJSONString(dto),e);
                                LogUtil.error("导出文件生成失败:" + e);
                            }
                        }
                    } catch (Exception e) {
                        LogUtil.error("导出文件任务执行失败:{}",e);
                        LogUtil.error("导出文件生成失败:" + e);
                    } finally {
                        countDownLatch.countDown();
                    }
                });
            }
            countDownLatch.await();
            String url = compressedUpload(task, timeyyyyMMdd);
            //last 100%
            task.setState(4);
            task.setPercents(100);
            task.setUrl(url);
            this.update(task);
            LogUtil.info("导出任务执行成功：{} ", JSONObject.toJSONString(task));
        } catch (Exception e) {
            LogUtil.error("自定以任务获取数据库数据异常 ", e);
            task.setState(3);
            this.update(task);
        } finally {
            FileUtils.deleteRecursionFile(p);
        }
    }

    private String compressedUpload(Task task,String timeyyyyMMdd ) {
        File fileDir = checkFolder(task);
        File file = new File(String.format("%s/%s(%s~%s)_%s.zip", fileDir.getAbsolutePath(),task.getEntName(),task.getStartTime(),task.getEndTime(),System.currentTimeMillis()));
        try (FileOutputStream fileOutputStream = new FileOutputStream(file);){
            // 生成zip
            long s2 = System.currentTimeMillis();
            //排除zip自身
            List<File> fileList = Arrays.stream(fileDir.listFiles()).filter(f -> !f.getName().endsWith(".zip")).collect(Collectors.toList());
            ZipUtil.toZip(fileList, fileOutputStream);
            FileUtils.close(fileOutputStream);
            LogUtil.info("zip生成完成，耗时：{}ms", System.currentTimeMillis() - s2);

            FileInputStream fileInputStream = new FileInputStream(file);
            StringJoiner objectName = new StringJoiner("/")
                    .add("task/custom")
                    .add(timeyyyyMMdd)
                    .add(String.format("%s(%s~%s)_%s.zip",task.getEntName(),task.getStartTime(),task.getEndTime(),System.currentTimeMillis()));
            long s3 = System.currentTimeMillis();
//                String url = MinIoUtils.putObject(MinIoUtils.PUBLIC_BUCKET, objectName.toString(), fileInputStream, MinIoUtils.CONTENT_TYPE_ZIP);
            String url = AliOSSUtil.upload(fileInputStream,objectName.toString());
            FileUtils.close(fileInputStream);
            LogUtil.info("上传MinIO 成功，耗时：{}", System.currentTimeMillis() - s3);
            return url;
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * 数据组装
     * @param dto
     * @param task
     * @param assembleExcleVo
     * @return
     */
    private List<List<String>> getExcelData(CarTaskDto dto, Task task, AssembleLocationExcleVo assembleExcleVo, EnterpriseDto targetEnterprise) {
        List<List<String>> data = new ArrayList<>();
        data.add(new ArrayList<>(11));
        data.add(new ArrayList<>(assembleExcleVo.getTranslateExtendTitleSet()));

        String startTime = task.getStartTime();
        String endTime = task.getEndTime();
        if (StringUtil.isEmpty(startTime) || StringUtil.isEmpty(endTime)){
            startTime = DateUtil.today();
            endTime = DateUtil.now();
        }
        Integer totalCount = positionService.getByImeiAndTimeCount(dto.getImei(), startTime, endTime, MapConstant.MAP_BAIDU);
        if (totalCount == 0){
            List<String> posRowDefaultData = new ArrayList<>();
            assembleExcleVo.getTranslateExtendTitleSet().forEach(item->{
                posRowDefaultData.add("--");
            });
            data.add(posRowDefaultData);
            return data;
        }
        Integer pageSize = 10000;
        int page = (int) Math.ceil(totalCount * 1D / pageSize);
        for (int i = 1; i <= page; i++) {
            Integer curIndex = (i - 1) * pageSize;
            // 获取所有点
            List<PositionDto> positionLists  = positionService.getSeqPageByImeiAndTime(dto.getImei(), startTime, endTime, MapConstant.MAP_BAIDU,curIndex,pageSize);
            List<String> titleSet = assembleExcleVo.getExtendTitleSet();
            for (PositionDto pos : positionLists) {
                // 复制rowData
                List<String> posRowData = new ArrayList<>();
                //"","定位状态","定位方式","信号强弱","速度(km/h)","报警类型","ACC状态","今日里程(km)","经度","维度","地址"
                if (titleSet.contains(ExportRealTimeParamEnum.UPLOAD_TIME.getTranscode())) {
                    posRowData.add(DateTimeUtil.convertUtc0ToLocalTime(pos.getPointDt(), task.getTimeZoneSecond(), task.getTimeScale()));
                }
                if (titleSet.contains(ExportRealTimeParamEnum.LOCATION_STATE.getTranscode())) {
                    // 翻译定位类型
                    String str = pos.getPointType().equals(0) ? "Invalid position" : "Valid locate";
                    Integer posTypeTranscode = pos.getPointType().equals(0)
                            ? PositionStatusTableHeaders.INVALID_POSITION.getTransCode()
                            : PositionStatusTableHeaders.VALID_POSITION.getTransCode();
                    StringJoiner joiner = new StringJoiner(".");
                    Map<Integer, String> translate = languageTransService.translate(TranslationTypeEnum.EXPORT, PositionStatusTableHeaders.TRANS_CODE_LIST, task.getLang());
                    String strVal = translate.get(posTypeTranscode);
                    joiner.add(StringUtil.isEmpty(strVal) ? str : strVal);

                    String terminalChargingStatus = ExDataUtil.getKeyValue(pos.getExData(), "terminalChargingStatus");
                    // 翻译外接电源
                    if (StringUtil.isNotEmpty(terminalChargingStatus) && terminalChargingStatus.equals("1")){
                        String powerSupplyKey = "External power supply";
                        String powerSupplyVal = translate.get(PositionStatusTableHeaders.EXTERNAL_POWER_SUPPLY.getTransCode());
                        joiner.add(StringUtil.isEmpty(powerSupplyVal) ? powerSupplyKey : powerSupplyVal);
                    }
                    posRowData.add(joiner.toString());
                }
                if (titleSet.contains(ExportRealTimeParamEnum.LOCATE_MODE.getTranscode())) {
                    String pointTypeStr = getPointTypeStr(pos.getPointType());
                    posRowData.add(pointTypeStr);
                }
                if (titleSet.contains(ExportRealTimeParamEnum.SIGNAL_STRENGTH.getTranscode())) {
                    String wirelessNetworkStrength = ExDataUtil.getKeyValue(pos.getExData(), "wirelessNetworkStrength");
                    posRowData.add(StringUtil.isEmpty(wirelessNetworkStrength) ? "0" : wirelessNetworkStrength);
                }
                if (titleSet.contains(ExportRealTimeParamEnum.SPEED.getTranscode())) {
                    BigDecimal speed = BigDecimal.valueOf(pos.getSpeed());
                    // 如果用户里程设置是英里，速度单位从km/h转换成mph
                    if (MileageConstant.MILE.equals(task.getMileagePerfence())){
                        SpeedConvertDTO speedConvertDTO = mileageConvertService.kmh2Mph(speed);
                        speed = speedConvertDTO.getSpeed();
                    }
                    posRowData.add(speed + "");
                }
                if (titleSet.contains(ExportRealTimeParamEnum.ALARM_TYPE.getTranscode())) {
                    String transAlarmType = carAlarmService.transAlarmTypeFeign(pos.getAlarm(), task.getLang()).getData();
                    posRowData.add(StringUtil.isEmpty(transAlarmType) ? "--" : transAlarmType);
                }
                if (titleSet.contains(ExportRealTimeParamEnum.ACC_STATUS.getTranscode())) {
                    if(task.getLang().contains("CN")){ //国内
                        posRowData.add(ACCUtil.getAccStatus(pos.getStatus())?"开":"关");
                    }else{
                        posRowData.add(ACCUtil.getAccStatus(pos.getStatus())?"ON":"OFF");
                    }
                }
                if (titleSet.contains(ExportRealTimeParamEnum.TODAY_S_MILEAGE.getTranscode())) {
                    Integer signalMile = pos.getSignalMile();
                    // 如果用户里程设置是英里，速度单位从km/h转换成mph
                    if (MileageConstant.MILE.equals(task.getMileagePerfence())){
                        MileageConvertDTO mileageConvertDTO = mileageConvertService.km2Mi(new BigDecimal(signalMile));
                        signalMile = mileageConvertDTO.getMileage().intValue();
                    }
                    posRowData.add(String.valueOf(signalMile));
                }
                if (titleSet.contains(ExportRealTimeParamEnum.TEMPERATURE.getTranscode())) {
                    String exData = pos.getExData();
                    String keyValue = ExDataUtil.getKeyValue(exData, "t");
                    posRowData.add(StringUtil.isNotEmpty(keyValue) ? keyValue : "--");
                }
                if (titleSet.contains(ExportRealTimeParamEnum.LONGITUDE.getTranscode())) {
                    posRowData.add(String.valueOf(pos.getLonc()));
                }
                if (titleSet.contains(ExportRealTimeParamEnum.LATITUDE.getTranscode())) {
                    posRowData.add(String.valueOf(pos.getLatc()));
                }
                if (titleSet.contains(ExportRealTimeParamEnum.LOCATION.getTranscode())) {
                    String address = mapService.getAddressForApi(pos.getLon(), pos.getLat());
                    // todo 待Geokey功能迁移后完善
//                    if (StringUtil.isBlank(address)) {
//                        GeoKey customGeoKey = getGeoKeyPriority(dto.getUserId());
//                        if (Objects.nonNull(customGeoKey)) {
//                            AddressParser addressParser = AddressParserHandler.getAddressParser(customGeoKey.getAddressParsePlatform());
//                            address = addressParser.getAddressByPlatform(pos.getLon(), pos.getLat(), customGeoKey.getGeoKey());
//                        }
//                    }
                    if (StringUtil.isBlank(address)) {
                        address = PlatformConstant.foreignURL + pos.getLat() + "," + pos.getLon();
                        // 国内
                        if (task.getLang().contains("CN") || task.getLang().contains("cn")) {
                            address = PlatformConstant.interiorURL + PlatformConstant.latStr + pos.getLat() + "&" + PlatformConstant.lngStr + pos.getLon();
                        }
                    }
                    posRowData.add(address);
                }
                data.add(posRowData);
            }
        }
        return data;
    }

    private static String getPointTypeStr(Integer pointType) {
        String pointTypeDesc = "";
        if (PointTypeConstant.POINT_TYPE_GPS.equals(pointType)) {
            pointTypeDesc = "GPS";
        }
        if (PointTypeConstant.POINT_TYPE_EBIDOU.equals(pointType)) {
            pointTypeDesc = "北斗";
        }
        if (PointTypeConstant.POINT_TYPE_CELL.equals(pointType)) {
            pointTypeDesc = "基站";
        }
        if (PointTypeConstant.POINT_TYPE_WIFI.equals(pointType)) {
            pointTypeDesc = "WIFI";
        }
        return pointTypeDesc;
    }

    private String generateTableHeader(AssembleLocationExcleVo assembleExcleVo, CarTaskDto dto) {
        //设置表头
        StringBuilder tableHeaders = new StringBuilder();
        List<String> translateBaseInfoParams = assembleExcleVo.getTranslateBaseInfoParams();
        List<Long> baseParamIds = assembleExcleVo.getBaseParamIds();
        List<String> baseFieldNames = assembleExcleVo.getBaseFieldNames();
        int fileCount = 0;
        int column = 0;
        for (int i = 0; i <baseParamIds.size(); i++) {
            String value = RefectUtils.getMethondValue(dto, baseFieldNames.get(baseParamIds.get(i).intValue()), "--");
            String translateFileName = translateBaseInfoParams.get(i);
            tableHeaders.append(translateFileName).append("：").append(StringUtil.isEmpty(value)? "--": value).append("|").append(column++).append(",0#");
            if (++fileCount > 5){
                tableHeaders.append(";");
                column = 0;
                fileCount = 0;
            }
        }
        return tableHeaders.toString();
    }

    /**
     * 检查文件夹
     */
    private File checkFolder(Task task) {
        String parentPath = TMP_SAVE_LOCATION_CUSTOM_PATH + File.separator + task.getEntId() + File.separator + task.getTaskId();
        File p = new File(parentPath);
        // 创建存放本次excel文件夹
        if (!p.exists()) {
            p.mkdirs();
        }
        return p;
    }

    /**
     * 处理卡状态
     */
    private void handleIccidStae(Map<String, Integer> iccidMap, List<CarTaskDto> taskDtos) {
        if (iccidMap.size() == 0) {
            return;
        }
        List<String> keys = iccidMap.keySet().stream().collect(Collectors.toList());
        List<List<String>> subList = ListUtils.subList(keys, 5000);
        List<IotCardsVo> iotIccidDatas = new ArrayList<>(iccidMap.size());
        try {
            for (List<String> subs : subList) {
                TimeUnit.SECONDS.sleep(1);
                List<IotCardsVo> iccidDatas = CarBusinessUtil.getIotIccidData(subs, iotUrl);
                if (CollectionUtils.isNotEmpty(iccidDatas)) {
                    iotIccidDatas.addAll(iccidDatas);
                }
            }
        } catch (InterruptedException e) {
            LogUtil.error("自定义任务获取 iccid卡状态异常----", e);
            return;
        }
        for (IotCardsVo cardsVo : iotIccidDatas) {
            if (iccidMap.containsKey(cardsVo.getIccid())) {
                taskDtos.get(iccidMap.get(cardsVo.getIccid())).setIotCardsVo(cardsVo);
            }else if (iccidMap.containsKey(cardsVo.getCardNo())) {
                taskDtos.get(iccidMap.get(cardsVo.getCardNo())).setIotCardsVo(cardsVo);
            }
        }
    }


    private void handleCarStatus(List<Map<Long, String>> mapList, List<CarTaskDto> taskDtos) {
        if (mapList.isEmpty() || CollectionUtils.isEmpty(taskDtos)) {
            return;
        }

        //一次处理5000 个
        List<CarStatusDto> carStatuses = new ArrayList<>(((mapList.size() - 1) * 5000) + mapList.get(mapList.size() - 1).size() + 1);
        try {
            for (Map<Long, String> carIdImeiMap : mapList) {
                TimeUnit.SECONDS.sleep(1);
                carStatuses.addAll(carStatusService.getStatusByMap(carIdImeiMap, 1));
            }
        } catch (InterruptedException e) {
            LogUtil.error("自定义任务获取车辆状态异常----", e);
            return;
        }
        Map<Long, CarStatusDto> carStatusMap = carStatuses.stream().collect(Collectors.toMap(a -> a.getCarId(), a -> a, (k1, k2) -> k1));

        for (CarTaskDto taskDto : taskDtos) {
            if (carStatusMap.containsKey(taskDto.getCarId())) {
                taskDto.setCarStatus(carStatusMap.get(taskDto.getCarId()));
                //最近一次定位时间
                //最近信号时间
                //在线状态
                //保持状态时间（秒）
            }
        }
    }

    /**
     * 处理分组名称
     */
    private void handleCarGroupName(Set<Long> groupIdSet, List<CarTaskDto> taskDtos) {
        if (CollectionUtils.isEmpty(groupIdSet) || CollectionUtils.isEmpty(taskDtos)) {
            return;
        }
        List<Long> groupIds = groupIdSet.stream().collect(Collectors.toList());
        List<CarGroupDto> carGroups = new ArrayList<>(groupIdSet.size());
        List<List<Long>> lists = ListUtils.subList(groupIds, 1900);
        for (List<Long> subList : lists) {
            carGroups.addAll(carGroupService.getByCarGroupIdBatch(subList));
        }
        Map<Long, String> groupNameMap = carGroups.stream().collect(Collectors.toMap(a -> a.getCarGroupId(), a -> a.getName(), (k1, k2) -> k1));
        for (CarTaskDto dto : taskDtos) {
            if (dto.getCarGroupId() == null || dto.getCarGroupId() == 0) {
                continue;
            }
            dto.setGroupName(groupNameMap.getOrDefault(dto.getCarGroupId(), "--"));
        }
    }


    @Override
    public void asyncHandleHistoryTraceTask(Task task) {
        if (task == null) {
            return;
        }
        task.setState(2);
        task.setBeginTime(DateTimeUtil.getNowTime());
        this.update(task);
        String strParams = task.getBaseParams();
        if (StringUtil.isBlank(strParams)) {
            LogUtil.warn("历史轨迹回放参数为空, task = {} ", task.toString());
            return;
        }
        long s = System.currentTimeMillis();
        RemoteHistoryTraceReq req = JSONObject.parseObject(strParams, RemoteHistoryTraceReq.class);
        String timeyyyyMMdd = DateTimeUtil.getNowTimeyyyyMMdd();

        //获取数据
        req.setUser(task.getUserToken());
        req.setNeedAddress(false);
        String lang= task.getUserToken().getLang().toUpperCase();
        RemoteHistoryTraceResult result = remotePositionService.queryHistoryData(req).getData();

         // 地址解析
        String tableHeads = result.getTableHeads();
        List<String[]> data = result.getResult();
        if (CollectionUtils.isNotEmpty(data)){
            for (String[] datum : data) {
                datum[datum.length-1] = mapService.getAddress(Double.valueOf(datum[2]), Double.valueOf(datum[3]),lang, exportNeedAddress(task.getUserToken()));
            }
        }
        LogUtil.info("查询轨迹耗时：{}， result：{}, task:{}, timeyyyyMMdd:{}",
                System.currentTimeMillis() - s, JSON.toJSONString(result), JSON.toJSONString(task), timeyyyyMMdd);

        if (data.size() <= downloadMaxSize) {
            downLoadPositionHistory(tableHeads, data, task, timeyyyyMMdd);
        } else {
            batchDownLoadPositionHistory(tableHeads, data, task, timeyyyyMMdd, req.getImei());
        }
        LogUtil.info("本次历史轨迹[{}]导出耗时:{}", task.getTaskId(), System.currentTimeMillis() - s);

    }

    public Boolean exportNeedAddress(TokenUser userDtoToken){
        return remoteUserService.customUserCheck(BeanUtil.copyProperties(userDtoToken,RemoteUserResDto.class)).getData();
    }

    @Override
    public Map<String, Object> getQueryParams(Task task, EnterpriseDto targetEnt) {
        //分批获取车辆
        Map<String, Object> params = new HashMap<>(8);
        if (task.getSubflag()) {
            //获取父级的层级索引字段
            params.put(QueryConstant.PARENT_LINK, targetEnt.getParentLink());
        } else {
            params.put(QueryConstant.ENT_ID, targetEnt.getEntId());
        }
        params.put(QueryConstant.ACTIVE, task.getActive());
        return params;
    }

    @Override
    public void reExecute(TokenUser user, Long taskId) {
        Long entId = user.getEntId();
        Task task = selectById(entId, taskId);
        if (task == null) {
            throw new BaseException(DetailedErrorType.DATA_NOT_EXISTS);
        }
        //执行中
        if (task.getState().equals(2)) {
            throw new BaseException(DetailedErrorType.NOT_MEETING_OPERATING_CONDITIONS);
        }
        task.setDownload(Boolean.FALSE);
        task.setPercents(0);
        if (StringUtil.isNotBlank(task.getUrl())) {
            //删除源文件
            //替换阿里云oss，兼容处理
            try {
                if (task.getUrl().contains(MinIoUtils.PUBLIC_URL)){
                    String objectName = task.getUrl().split(String.format("/%s/", MinIoUtils.PUBLIC_BUCKET))[1];
                    MinIoUtils.removeObject(objectName);
                }else {
                    String objectName = "task/" + task.getUrl().split("/task/")[1];
                    AliOSSUtil.deleteFile(objectName);
                }
                task.setUrl("");
            } catch (Exception e) {
                LogUtil.error("重新执行任务，删除源文件失败, url = " + task.getUrl(), e);
            }
        }
        update(task);
        Integer businessType = task.getBusinessType();
        task.setTimeZoneSecond(user.getTimeZone());
        task.setTimeScale(user.getTimeScale());
        MqMsg mqMsg = new MqMsg();
        Integer msgId = 0;
        if (businessType == 1) {
            msgId = MqMsgIdConstant.MQ_MSG_ID_CUSTOM;
        } else if (businessType == 2) {
            msgId = MqMsgIdConstant.MQ_MSG_ID_PUNCH_STA;
        }
        mqMsg.setMsgId(msgId);
        mqMsg.setData(task);
        mQProducer.sendCarTask(RocketMQConstant.TOPIC_CAR_TASK, JSONObject.toJSONString(mqMsg));
    }

    private Task selectById(Long entId, Long taskId) {
        Map<String, Object> map = new HashMap<>();
        map.put("entId", entId);
        map.put("taskId", taskId);
        return taskDao.selectByUser(map);
    }

    /***
     * 异步处理自定义任务 分批导入
     */
    private void asyncHandleCustomTask2(Task task) {
        if (task == null) {
            return;
        }
        task.setState(2);
        task.setBeginTime(DateTimeUtil.getUTCNowTime());
        this.update(task);
        EnterpriseDto targetEnt = enterpriseService.getEnterpriseById(task.getTargetEntId());
        Map<String, Object> params = getQueryParams(task, targetEnt);
        AssembleExcleVo assembleExcleVo = buildAssembleExcleVo(task);
        String timeyyyyMMdd = DateTimeUtil.getNowTimeyyyyMMdd();
        /**
         * 当totalCount <= pageSize时，生成一个excel
         * 否则每pageSize条数据生成一个excel，最终生成zip
         * @author zzc
         * @Date: 2021/9/27  16:42
         */
        int pageSize = 10000;
        Integer totalCount = carService.getCountByMap(params);
        if (totalCount <= pageSize) {
            try (ByteArrayOutputStream bos = new ByteArrayOutputStream()) {
                TimeRangePageDto pageDto = new TimeRangePageDto(pageSize, 1);
                List<CarTaskDto> carByPage = carService.getTaskCarByPage(params, pageDto);
                buildExcelToOSByEasyExcel(bos, carByPage, assembleExcleVo, task);

                long startTimes = System.currentTimeMillis();
                LogUtil.info("<<<开始写流 ----线程={}， 日期={} ----->>>", Thread.currentThread().getName(), DateTimeUtil.getNowTime());
                ByteArrayInputStream inputStream = new ByteArrayInputStream(bos.toByteArray());
                LogUtil.info("<<<写流成功---------线程={}， 耗时 = {}，  日期={} ----->>>", Thread.currentThread().getName(),
                        (System.currentTimeMillis() - startTimes) / 1000, DateTimeUtil.getNowTime());

                LogUtil.info("<<<开始上传MinIO ----线程={}， 日期={} ----->>>", Thread.currentThread().getName(), DateTimeUtil.getNowTime());
                StringJoiner objectName = new StringJoiner("/")
                        .add("task/custom")
                        .add(timeyyyyMMdd)
                        .add(String.format("carData_%s_%s.xlsx", timeyyyyMMdd, System.currentTimeMillis() + ""));
//                String url = MinIoUtils.putObject(MinIoUtils.PUBLIC_BUCKET, objectName.toString(), inputStream, MinIoUtils.CONTENT_TYPE_EXCEL);
                String url = AliOSSUtil.upload(inputStream,objectName.toString());
                LogUtil.info("<<<上传MinIO 成功---------线程={}， 日期={} ----->>>", Thread.currentThread().getName(), DateTimeUtil.getNowTime());
                if (inputStream != null) {
                    inputStream.close();
                }

                //last 100%
                task.setState(4);
                task.setPercents(100);
                task.setUrl(url);
                this.update(task);
            } catch (Exception e) {
                LogUtil.error("自定以任务获取数据库数据异常 ", e);
                task.setState(3);
                this.update(task);
            }
        } else {

            String parentPath = TMP_SAVE_CUSTOM_PATH + UUID.randomUUID();
            File p = new File(parentPath);
            try {
                // 创建存放本次excel文件夹
                if (!p.exists()) {
                    p.mkdirs();
                }

                int page = (int) Math.ceil(totalCount * 1D / pageSize); //分批次查询
                CountDownLatch latch = new CountDownLatch(page);
                AtomicInteger pageIndex = new AtomicInteger(1);

                long s1 = System.currentTimeMillis();
                LogUtil.info("开始分{}批生成excel，数据量：{}", page, totalCount);

                AtomicBoolean ocuError = new AtomicBoolean(false);
                for (int i = 0; i < page; i++) {
                    exportCustomThreadPool.execute(() -> {
                        int curPageIndex = pageIndex.getAndIncrement();
                        TimeRangePageDto pageDto = new TimeRangePageDto(pageSize, curPageIndex);

                        //TODO 每个线程单独一份，避免多线程并发问题
                        HashMap localParams = new HashMap<>(params);
                        File file = new File(String.format("%s/carData_%d_%d.xlsx", parentPath, ((curPageIndex - 1) * pageSize) + 1, curPageIndex * pageSize));
                        try (FileOutputStream fos = new FileOutputStream(file)) {
                            List<CarTaskDto> carByPage = carService.getTaskCarByPage(localParams, pageDto);

                            buildExcelToOSByEasyExcel(fos, carByPage, assembleExcleVo, task);
                        } catch (Exception e) {
                            ocuError.set(true);
                            LogUtil.error("自定义导出任务【bulidExcelToOS】异常 ", e);
                        } finally {
                            latch.countDown();
                        }
                    });
                }
                latch.await();
                if (ocuError.get()) {
                    task.setState(3);
                    this.update(task);
                    return;
                }
                LogUtil.info("excel导出完成，耗时：{}ms", System.currentTimeMillis() - s1);

                // 生成zip
                long s2 = System.currentTimeMillis();
                File file = new File(String.format("%s/carData.zip", parentPath));
                FileOutputStream fileOutputStream = new FileOutputStream(file);
                //排除zip自身
                List<File> fileList = Arrays.stream(p.listFiles()).filter(f -> !f.getName().endsWith(".zip")).collect(Collectors.toList());
                ZipUtil.toZip(fileList, fileOutputStream);
                FileUtils.close(fileOutputStream);
                LogUtil.info("zip生成完成，耗时：{}ms", System.currentTimeMillis() - s2);

                FileInputStream fileInputStream = new FileInputStream(file);
                StringJoiner objectName = new StringJoiner("/")
                        .add("task/custom")
                        .add(timeyyyyMMdd)
                        .add(String.format("carData_%s_%s.zip", timeyyyyMMdd, System.currentTimeMillis() + ""));
                long s3 = System.currentTimeMillis();
//                String url = MinIoUtils.putObject(MinIoUtils.PUBLIC_BUCKET, objectName.toString(), fileInputStream, MinIoUtils.CONTENT_TYPE_ZIP);
                String url = AliOSSUtil.upload(fileInputStream,objectName.toString());
                FileUtils.close(fileInputStream);
                LogUtil.info("上传MinIO 成功，耗时：{}", System.currentTimeMillis() - s3);
                LogUtil.info("自定义任务共耗时{}", System.currentTimeMillis() - s1);

                task.setState(4);
                task.setPercents(100);
                task.setUrl(url);
                this.update(task);

            } catch (Exception e) {
                LogUtil.error("自定以任务获取数据库数据异常 ", e);
                task.setState(3);
                this.update(task);
                return;
            } finally {
                FileUtils.deleteRecursionFile(p);
            }
        }

    }

    /**
     * 生成excel并且将excel流写入os中
     */
    private void buildExcelToOSByEasyExcel(OutputStream os, List<CarTaskDto> carByPage, AssembleExcleVo assembleExcleVo, Task task) throws Exception {
        try {
            if (CollectionUtils.isEmpty(carByPage)) {
                return;
            }
            List<List<String>> result = getExcelResultList(carByPage, assembleExcleVo, task);
            if (result.isEmpty()) {
                return;
            }
            // 表头国际化
            String tableHeaders = getHeads(task, result);
            // 导出到OS
            ExportExcelUtils.exportExcelByList(os, tableHeaders, result, "data");

        } catch (Exception e) {
            // 交给调用者处理异常
            throw e;
        }
    }

    private List<List<String>> getExcelResultList(List<CarTaskDto> carByPage, AssembleExcleVo assembleExcleVo, Task task) {
        Set<Long> groupIdSet = new HashSet<>();
        Map<Long, String> carIdImeiMap = new HashMap<>();
        List<Map<Long, String>> mapList = new ArrayList<>();
        Map<String, Integer> iccidOrSimNoMap = new HashMap<>();

        // 是否需要查询企业名称
        boolean containsEntName = assembleExcleVo.getBaseParamIds().contains(Long.valueOf(ExportBaseParamEnum.OWNING_ACCOUNT.getIndex()));
        Map<Long, String> entNameMap = new HashMap<>();
        if (containsEntName) {
            List<Long> entId = carByPage.stream().map(CarTaskDto::getEntId).collect(Collectors.toList());
            List<RemoteEnterpriseDto> enterpriseByEntIdList = enterpriseService.getEnterpriseByEntIdList(entId);
            entNameMap = enterpriseByEntIdList.stream().collect(Collectors.toMap(RemoteEnterpriseDto::getEntId, RemoteEnterpriseDto::getEntName));
        }

        for (int i = 0; i < carByPage.size(); i++) {
            CarTaskDto dto = carByPage.get(i);
            Long groupId = dto.getCarGroupId();
            if (containsEntName) {
                dto.setEntName(entNameMap.get(dto.getEntId()));
            }
            if (groupId == null || groupId == 0) {
                String defaultGroup = languageTransService.translate(TranslationTypeEnum.EXPORT, CarStatusTranslate.DEFAULT_GROUP.getTransCode(), task.getLang());
                dto.setGroupName(StringUtil.isEmpty(defaultGroup) ? "Default Group" : defaultGroup);
            } else if (assembleExcleVo.isGroupName() && !groupIdSet.contains(groupId)) {
                groupIdSet.add(groupId);
            }

            if (assembleExcleVo.isCarState() && StringUtil.isNotBlank(dto.getActiveTime())) {
                carIdImeiMap.put(dto.getCarId(), dto.getImei());
                //5000 at a time
                if (carIdImeiMap.size() == 5000) {
                    mapList.add(carIdImeiMap);
                    carIdImeiMap = new HashMap<>();
                }
            }
            if (assembleExcleVo.isIccidState()) {
                if(StringUtil.isNotBlank(dto.getIccid())){
                    iccidOrSimNoMap.put(dto.getIccid(), i);
                }else if(StringUtil.isNotBlank(dto.getSimNO())) {
                    iccidOrSimNoMap.put(dto.getSimNO(), i);
                }
            }
            if (assembleExcleVo.isMachineType() && assembleExcleVo.getMachineTypeMap() != null) {
                dto.setMachineTypeName(assembleExcleVo.getMachineTypeMap().getOrDefault(dto.getMachineType(), "--"));
            }
        }

        if (assembleExcleVo.isCarState() && carIdImeiMap.size() > 0) {
            mapList.add(carIdImeiMap);
        }

        if (assembleExcleVo.isGroupName() && groupIdSet.size() > 0) {
            handleCarGroupName(groupIdSet, carByPage);
        }

        if (assembleExcleVo.isCarState()) {
            //处理车辆状态
            handleCarStatus(mapList, carByPage);
        }

        if (assembleExcleVo.isIccidState()) {
            handleIccidStae(iccidOrSimNoMap, carByPage);
        }

        if (assembleExcleVo.isStaOverview()) {
            handleCarOverviewSta(carByPage, task);
        }

        if (assembleExcleVo.isStaFuel()) {
            handleFuelSta(carByPage, task);
        }

        if (assembleExcleVo.isStaDriving()) {
            handleDriverSta(carByPage, task.getStartTime(), task.getEndTime());
        }

        List<List<String>> result = new ArrayList<>();
        result.add(new ArrayList<>(assembleExcleVo.getTitleSet()));
        getRowData(result, carByPage, assembleExcleVo.getBaseInfoParams(),
                assembleExcleVo.getBaseParamIds(), assembleExcleVo.isGroupName(), assembleExcleVo.isCarState(), assembleExcleVo.getTitleSet(), task);
        return result;
    }

    // 驾驶行为
    private void handleDriverSta(List<CarTaskDto> carByPage, String startTime, String endTime) {
        // /alarmSta/getDriveOverView.do
        for (CarTaskDto car : carByPage) {
            // 未激活设备直接跳过
            if (car.getActiveTime() == null) {
                continue;
            }
            AlarmDrivingStaVo sta = machineAlarmService.handleDriveOverViewFeign(startTime, endTime, car.getCarId()).getData();
            car.setDrivingSta(sta);
        }
    }

    // 油量统计
    private void handleFuelSta(List<CarTaskDto> carByPage, Task task) {
        // /position/getStaOil.do
        for (CarTaskDto car : carByPage) {
            // 未激活设备直接跳过
            if (car.getActiveTime() == null) {
                continue;
            }
            // 无油量的设备跳过
            if (MachineTypeID.supportOilStatisticMachineType.contains(car.getMachineType())) {
                OilStaReq req = new OilStaReq();
                req.setStartTime(task.getStartTime());
                req.setEndTime(task.getEndTime());
                req.setCarId(car.getCarId());
                req.setFilterRepeat(false);
                OilStaBo oilStaBo = remotePositionService.getStaOilFeign(req, task.getTimeZoneSecond()).getData();
                car.setOilStaBo(oilStaBo);
            }
        }
    }

    // 运行总览
    private void handleCarOverviewSta(List<CarTaskDto> carByPage, Task task) {
        // 获取已激活的车辆id结合
        Map<Long, CarTaskDto> imeiMap = carByPage.stream().filter(car -> car.getActiveTime() != null)
                .peek(car -> car.setStatusStaOverview(new StatusStaOverview(car.getCarId(), car.getMachineName(), 0, 0, 0, 0D)))
                .collect(Collectors.toMap(CarTaskDto::getCarId, car -> car));
        List<Long> carIds = new ArrayList<>(imeiMap.keySet());
        List<List<Long>> allCars = ListUtils.subList(carIds, 60);
        String startTime = task.getStartTime();
        String endTime = task.getEndTime();

        for (List<Long> allCar : allCars) {
            //开始日期是否大大于归档日期
            String archiveDate = DateTimeUtil.addAndInitLastTime(DateTimeUtil.getUTCNowTime(), -1, Calendar.DATE);
            Boolean isGreaterArchiveDate = DateTimeUtil.compare_date(archiveDate, DateTimeUtil.getUTCTimeByTimeZone(-8 * 3600, startTime));
            // 走数据查询
            List<String> imeis = allCar.stream().map(car -> imeiMap.get(car).getImei()).collect(Collectors.toList());
            if (!isGreaterArchiveDate) {
                // 走tPositionArchive归档数据
                positionService.getArchiveOverviewData(allCar, imeiMap, imeis, startTime, endTime);
                return;
            }

            Map<String, Object> params = new HashMap<>();
            params.put("imeis", StringUtil.getArrayListString(imeis));
            params.put("startTime", startTime);
            params.put("endTime", endTime);
            List<PositionDto> positionsDB;
            try {
                positionsDB = getByMapWithTimeOut5(params);
            } catch (Exception e) {
                LogUtil.info("数据导出任务getStaOverviewData------接口超时5s, 错误信息：{}", e);
                throw new BaseException(ErrorTranslateCode.REQUEST_TIMEOUT);
            }
            if (CollectionUtils.isNotEmpty(positionsDB)) {

                /**里程、停车统计*/
                List<GroupByCarSta> mileageGroupByCarStas = positionService.mileageImeiSta(positionsDB);
                Map<String, Integer> imeiMileageMap = new HashMap<>();
                Map<String, Integer> imeiStopMap = new HashMap<>();
                for (GroupByCarSta groupByCarSta : mileageGroupByCarStas) {
                    imeiMileageMap.put(groupByCarSta.getImei(), groupByCarSta.getMileage());
                    imeiStopMap.put(groupByCarSta.getImei(), groupByCarSta.getStopCount());
                }

                /**超速统计*/
                List<GroupByCarSta> overSpeedGroupByCarStas = positionService.getOverSpeedGroupByImei(imeis, startTime, endTime);
                Map<String, Integer> imeiOverSpeedMap = new HashMap<>();
                for (GroupByCarSta groupByCarSta : overSpeedGroupByCarStas) {
                    imeiOverSpeedMap.put(groupByCarSta.getImei(), groupByCarSta.getOverSpeedCount());
                }

                /**组装数据*/
                for (Long carId : allCar) {
                    StatusStaOverview statusStaOverview = imeiMap.get(carId).getStatusStaOverview();
                    String imei = imeiMap.get(carId).getImei();
                    if (imei == null) {
                        continue;
                    }
                    Integer mileageCount = imeiMileageMap.get(imei);
                    Integer stopCount = imeiStopMap.get(imei);
                    Integer overSpeedCount = imeiOverSpeedMap.get(imei);

                    if (mileageCount != null) {
                        statusStaOverview.setMileage(mileageCount);
                    }
                    if (stopCount != null) {
                        statusStaOverview.setStopCount(stopCount);
                    }
                    if (overSpeedCount != null) {
                        statusStaOverview.setOverSpeedCount(overSpeedCount);
                    }
                }
            }
        }
    }

    private List<PositionDto> getByMapWithTimeOut5(Map<String, Object> params) {
        JsonResult<List<PositionDto>> result = remotePositionService.getByMapWithTimeOut5Feign(params);
        return Optional.ofNullable(result)
                .map(JsonResult::getData)
                .orElse(Collections.emptyList());
    }

    private String getHeads(Task task, List<List<String>> result) {
        List<String> headList = getResultHeadsList(result.get(0), task.getLang());
        result.remove(0);
        return String.join("#", headList);
    }

    @NotNull
    private List<String> getResultHeadsList(List<String> headList, String lang) {
        List<Integer> transCodeList = headList.stream().map(Integer::valueOf).collect(Collectors.toList());
        Map<Integer, String> translate = languageTransService.translate(TranslationTypeEnum.EXPORT, transCodeList, lang);

        List<String> resultHeads = new ArrayList<>();
        transCodeList.forEach(item -> {
            if (StringUtil.isNotEmpty(translate.get(item))) {
                resultHeads.add(translate.get(item));
            } else {
                LogUtil.info("翻译失败：code={}", item);
                resultHeads.add("null");
            }
        });
        return resultHeads;
    }

    /**
     * 处理列数据
     */
    private void getRowData(List<List<String>> result, List<CarTaskDto> taskDtos,List<String> baseInfoParams, List<Long> baseParamIds,
                            boolean isGroupName, boolean isCarState, List<String> titleSet, Task task) {
        SimpleDateFormat sdf = new SimpleDateFormat(DateTimeUtil.GENERAL_FORMAT);
        for (CarTaskDto dto : taskDtos) {
            // 非位置数据组装
            List<String> rowData = nonLocationDataAssemble(baseInfoParams, baseParamIds, isGroupName, isCarState, titleSet, sdf, dto, task);
            result.add(rowData);
        }
    }

    private List<String> nonLocationDataAssemble(List<String> baseInfoParams, List<Long> baseParamIds, boolean isGroupName, boolean isCarState, List<String> titleSet, SimpleDateFormat sdf, CarTaskDto dto, Task task) {
        List<String> rowData = new ArrayList<>(titleSet.size());
        //base data
        for (Long baseParamId : baseParamIds) {
            String paramValue = baseInfoParams.get(baseParamId.intValue());
            String value = RefectUtils.getMethondValue(dto, paramValue, "--");
            if (
                    CarBusinessFieldConstant.ACTIVE_TIME.equals(paramValue) ||
                            CarBusinessFieldConstant.CARD_EXPIRY_TIME.equals(paramValue) ||
                            CarBusinessFieldConstant.UPLOAD_TIME.equals(paramValue) ||
                            CarBusinessFieldConstant.SALE_TIME.equals(paramValue) ||
                            CarBusinessFieldConstant.PLATFORM_TIME.equals(paramValue) ||
                            CarBusinessFieldConstant.SERVICE_TIME.equals(paramValue)
            ) {
                if (!"--".equals(value)) {
                    value = DateTimeUtil.convertUtc0ToLocalTime(value, task.getTimeZoneSecond(), task.getTimeScale());
                }
            }
            rowData.add(value);
        }
        if (isGroupName) {
            rowData.add(dto.getGroupName());
        }

        //status data
        if (isCarState) {
            CarStatusDto carStatus = dto.getCarStatus();
            boolean isNullStatus = carStatus == null;
            ExDataDTO exDataDTO = new ExDataDTO();
            if (!isNullStatus && StringUtil.isNotBlank(carStatus.getExData())) {
                exDataDTO = ExDataUtil.autoParseExData(carStatus.getExData());
                if (exDataDTO == null) {
                    exDataDTO = new ExDataDTO();
                }
            }
            if (titleSet.contains(ExportStateParamEnum.LAST_POSITIONING_TIME.getTranscode())) {
                rowData.add(isNullStatus ? "--" : DateTimeUtil.convertUtc0ToLocalTime(DateTimeUtil.timestampToStDate(sdf, carStatus.getPointTime()), task.getTimeZoneSecond(), task.getTimeScale()));
            }
            if (titleSet.contains(ExportStateParamEnum.NEAREST_SIGNAL_TIME.getTranscode())) {
                rowData.add(isNullStatus ? "--" : DateTimeUtil.convertUtc0ToLocalTime(DateTimeUtil.timestampToStDate(sdf, carStatus.getHeartTime()), task.getTimeZoneSecond(), task.getTimeScale()));
            }
            if (titleSet.contains(ExportStateParamEnum.ELECTRICAL_INFORMATION.getTranscode())) {
                rowData.add(isNullStatus ? "--" : (exDataDTO.getPower() == null ? "--" : exDataDTO.getPower() + "%"));
            }
            if (titleSet.contains(ExportStateParamEnum.VOLTAGE_INFORMATION.getTranscode())) {
                rowData.add(isNullStatus ? "--" : (exDataDTO.getVoltage() == null ? "--" : exDataDTO.getVoltage() / 1000d + "v"));
            }
            if (titleSet.contains(ExportStateParamEnum.VEHICLE_STATE.getTranscode())) {
                if (!isNullStatus) {
                    Integer online = dto.getCarStatus().getOnline();
                    Integer transcode = online != null && online == 1 ? CarStatusTranslate.ONLINE.getTransCode() : CarStatusTranslate.OFFLINE.getTransCode();
                    String translate = languageTransService.translate(TranslationTypeEnum.EXPORT, transcode, task.getLang());
                    rowData.add(StringUtil.isEmpty(translate)  ? "--" : translate);
                    //离线 需计算离线时长
                    if (titleSet.contains(ExportStateParamEnum.STATUS_VALUE.getTranscode())) {
                        if (transcode.equals(CarStatusTranslate.OFFLINE.getTransCode())) {
                            Long sa = (System.currentTimeMillis() - new Date(carStatus.getHeartTime()).getTime()) / 1000;
                            rowData.add(languageTransService.getDateTimeString(sa.intValue(), task.getLang()));
                        } else {
                            rowData.add("--");
                        }
                    }
                } else {
                    Integer transcode = (dto.getServiceState() == 1 || dto.getServiceState() == 2)
                            ? CarStatusTranslate.EXPIRED.getTransCode()
                            : CarStatusTranslate.NORMAL.getTransCode();
                    String translate = languageTransService.translate(TranslationTypeEnum.EXPORT, transcode, task.getLang());
                    rowData.add(StringUtil.isEmpty(translate)  ? "not activated" : translate);
                    if (titleSet.contains(ExportStateParamEnum.STATUS_VALUE.getTranscode())) {
                        rowData.add("--");
                    }
                }
            }
        } else {
            if (titleSet.contains(ExportStateParamEnum.LAST_POSITIONING_TIME.getTranscode())) {
                rowData.add("--");
            }
            if (titleSet.contains(ExportStateParamEnum.NEAREST_SIGNAL_TIME.getTranscode())) {
                rowData.add("--");
            }
            if (titleSet.contains(ExportStateParamEnum.ELECTRICAL_INFORMATION.getTranscode())) {
                rowData.add("--");
            }
            if (titleSet.contains(ExportStateParamEnum.VOLTAGE_INFORMATION.getTranscode())) {
                rowData.add("--");
            }
        }
        if (titleSet.contains(ExportStateParamEnum.CARD_EXPIRATION_TIME.getTranscode())) {
            rowData.add(dto.getIotCardsVo() == null || StringUtil.isBlank(dto.getIotCardsVo().getExpireTime()) ? "--" : dto.getIotCardsVo().getExpireTime());
        }
        this.buildStaParamData(titleSet, dto, rowData, task);

        return rowData;
    }

    /**
     * 构建统计参数结果集
     *
     * @param titleSet
     * @param dto
     * @param rowData
     * @param task
     */
    private void buildStaParamData(List<String> titleSet, CarTaskDto dto, List<String> rowData, Task task) {
        // 运行总览
        StatusStaOverview statusStaOverview = dto.getStatusStaOverview();
        if (statusStaOverview != null) {
            statusStaOverview.setKilometre(statusStaOverview.getMileage() / 1000);
        }
        this.fillInRow(rowData, titleSet, StatusStaOverview::getKilometre, statusStaOverview, ExportStaParamEnum.TOTAL_MILEAGE);
        this.fillInRow(rowData, titleSet, StatusStaOverview::getOverSpeedCount, statusStaOverview, ExportStaParamEnum.TOTAL_OVERSPEED);
        this.fillInRow(rowData, titleSet, StatusStaOverview::getStopCount, statusStaOverview, ExportStaParamEnum.TOTAL_STOP);

        // 油量统计
        OilStaBo oilStaBo = dto.getOilStaBo();
        if (oilStaBo != null) {
            String mileagePerfence = Objects.equals(MileageConstant.KILOMETRE, task.getMileagePerfence()) ? Preference.Mileage.KM : Preference.Mileage.MI;
            String urlOrigin = "?carId=" + dto.getCarId() + "&taskId=" + task.getTaskId() + "&startTime=" + task.getStartTime() + "&endTime=" + task.getEndTime() + "&timeFormat=" + task.getTimeScale() + "&mileageUnit=" + mileagePerfence;
            String urlLink = staOilBaseUrl + urlOrigin.replaceAll(" ", "%20").replaceAll(":", "%3A");
            oilStaBo.setUrl(urlLink);
        }
        this.fillInRow(rowData, titleSet, OilStaBo::getOilConsumption, oilStaBo, ExportStaParamEnum.FUEL_CONSUMPTION);
        this.fillInRow(rowData, titleSet, OilStaBo::getFuelAvg, oilStaBo, ExportStaParamEnum.AVERAGE_FUEL_CONSUMPTION);
        this.fillInRow(rowData, titleSet, OilStaBo::getRefuelCount, oilStaBo, ExportStaParamEnum.FUEL_TIMES);
        this.fillInRow(rowData, titleSet, OilStaBo::getTotalRefuel, oilStaBo, ExportStaParamEnum.FUEL_TOTAL);
        this.fillInRow(rowData, titleSet, OilStaBo::getStealCount, oilStaBo, ExportStaParamEnum.FUEL_THEFT_TIMES);
        this.fillInRow(rowData, titleSet, OilStaBo::getTotalSteal, oilStaBo, ExportStaParamEnum.THEFT_FUEL_TOTAL);
        this.fillInRow(rowData, titleSet, OilStaBo::getUrl, oilStaBo, ExportStaParamEnum.FUEL_OVERVIEW);

        // 驾驶行为
        AlarmDrivingStaVo drivingSta = dto.getDrivingSta();
        this.fillInRow(rowData, titleSet, AlarmDrivingStaVo::getSharpturnCount, drivingSta, ExportStaParamEnum.SHARP_TURN);
        this.fillInRow(rowData, titleSet, AlarmDrivingStaVo::getAccelerationCount, drivingSta, ExportStaParamEnum.RAPID_ACCELERATION);
        this.fillInRow(rowData, titleSet, AlarmDrivingStaVo::getAccelerationCount, drivingSta, ExportStaParamEnum.RAPID_DECELERATION);
    }

    private <Q, K> void fillInRow(List<String> rowData, List<String> titleSet, Function<Q, K> getValue, Q dto, ExportStaParamEnum exportStaParamEnum) {
        if (!titleSet.contains(exportStaParamEnum.getTranscode())) {
            return;
        }
        if (dto == null) {
            rowData.add("--");
            return;
        }
        K value = getValue.apply(dto);
        rowData.add(Objects.isNull(value) ? "--" : String.valueOf(value));
    }

    /***
     * 获取标题
     * @param task
     * @param baseParamIds
     * @param stateParamIds
     * @param assembleExcleVo
     * @return
     */
    private List<String> getCustomTaskTitle(Task task, List<Long> baseParamIds, List<Long> stateParamIds, AssembleExcleVo assembleExcleVo) {
        List<String> baseInfoParams = CarBusinessUtil.getTaskBaseInfoParams();
        List<String> stateParams = CarBusinessUtil.getTaskCarStateParams();
        if (task.getExportType() == 1) {
            //导出全部字段
//            Lists.newArrayList(0, 1, 2, 3, 4, 5, 6, 7, 8, 9, 10);
            for (int i = 0; i < baseInfoParams.size(); i++) {
                baseParamIds.add((long) i);
            }
            for (int i = 0; i < stateParams.size(); i++) {
                stateParamIds.add((long) i);
            }
        } else {
            baseParamIds.addAll(ListUtils.getNonRepeatLongList(task.getBaseParams()));
            Collections.sort(baseParamIds);
            stateParamIds.addAll(ListUtils.getNonRepeatLongList(task.getStateParams()));
        }
        List<String> titles = new ArrayList<>(baseParamIds.size() + stateParamIds.size());
        List<String> baseTitle = CarBusinessUtil.getTaskBaseInfoTitleV2(baseParamIds);
        titles.addAll(baseTitle);
        if (CollectionUtils.isNotEmpty(stateParamIds)) {
            Collections.sort(stateParamIds);
            titles.addAll(CarBusinessUtil.getTaskStateTitleV3(stateParamIds, task.getExportDataType(), assembleExcleVo));
        }
        return titles;
    }

    private AssembleExcleVo buildAssembleExcleVo(Task task) {
        AssembleExcleVo assembleExcleVo = new AssembleExcleVo();

        List<Long> baseParamIds = new ArrayList<>();
        List<Long> stateParamIds = new ArrayList<>();

        List<String> titles = getCustomTaskTitle(task, baseParamIds, stateParamIds, assembleExcleVo);
        assembleExcleVo.setBaseParamIds(baseParamIds);
        List<String> titleSet = titles.stream().distinct().collect(Collectors.toList());
        assembleExcleVo.setTitleSet(titleSet);
        assembleExcleVo.setIccidState(titleSet.contains(ExportBaseParamEnum.SIM_CARD_STATUS.getTranscode()) || titleSet.contains("卡状态") || titleSet.contains(ExportStateParamEnum.CARD_EXPIRATION_TIME.getTranscode()));

        List<String> baseInfoParams = CarBusinessUtil.getTaskBaseInfoParams();
        assembleExcleVo.setBaseInfoParams(baseInfoParams);

        if (titleSet.contains(ExportBaseParamEnum.DEVICE_TYPE.getTranscode())) {
            assembleExcleVo.setMachineType(true);
            assembleExcleVo.setMachineTypeMap(machineTypeService.getMachineTypeMapWithName());
        }
        return assembleExcleVo;
    }

    private void downLoadPositionHistory(String tableHeads, List<String[]> data, Task task, String timeyyyyMMdd) {
        List<List<String>> rows = new ArrayList<>();
        for (String[] item : data) {
            rows.add(Arrays.asList(item));
        }
        try (InputStream streamByList = ExportExcelUtils.getExcelStreamByList(tableHeads, rows)) {
            StringJoiner objectName = new StringJoiner("/")
                    .add("task/punch")
                    .add(timeyyyyMMdd)
                    .add(String.format("historyTrace_%s_%s.xlsx", timeyyyyMMdd, System.currentTimeMillis() + ""));
            if (streamByList != null) {
//                String url = MinIoUtils.putObject(MinIoUtils.PUBLIC_BUCKET, objectName.toString(), streamByList, MinIoUtils.CONTENT_TYPE_EXCEL);
                String url = AliOSSUtil.upload(streamByList,objectName.toString());
                //last 100%
                task.setState(4);
                task.setPercents(100);
                task.setUrl(url);
                this.update(task);
            }
        } catch (Exception e) {
            LogUtil.error("异步历史轨迹回放导出失败 ", e);
            task.setState(3);
            this.update(task);
        }
    }

    public static void main(String[] args) {
        List<String[]> data = Lists.newArrayList();
        String[] da = new String[]{"1","2025-02-14 04:26:53","113.434153","23.168661","0.00","北","开","凝彩路, 科学城, 联和街道, 黄埔区, 广州市, 广东省, 510663, 中国"};
        data.add(da);
        String tableHeads = "跟踪详细信息统计|0,7;车牌号: V6-127024|0,1#总里程: 0.00M|2,2#总次数: 49:0:0|5,2;统计时间: 2025-02-13 12:53:01~2025-02-15 13:53:01|0,2#行驶时长: 0:0:0|3,3#制表时间: 2025-02-26 13:54:56|7,0;序号|0,0#定位时间|1,0#经度|2,0#纬度|3,0#速度km/h|4,0#定位时间|5,0#ACC统计|6,0#地址|7,0#";
        String timeyyyyMMdd = DateTimeUtil.getNowTimeyyyyMMdd();
        List<List<String>> rows = new ArrayList<>();
        for (String[] item : data) {
            rows.add(Arrays.asList(item));
        }
        System.err.println(JSON.toJSONString(rows));
        try (InputStream streamByList = ExportExcelUtils.getExcelStreamByList(tableHeads, rows)) {
            StringJoiner objectName = new StringJoiner("/")
                    .add("task/punch")
                    .add(timeyyyyMMdd)
                    .add(String.format("historyTrace_%s_%s.xlsx", timeyyyyMMdd, System.currentTimeMillis() + ""));
            if (streamByList != null) {
//                String url = MinIoUtils.putObject(MinIoUtils.PUBLIC_BUCKET, objectName.toString(), streamByList, MinIoUtils.CONTENT_TYPE_EXCEL);
//                String url = AliOSSUtil.upload(streamByList,objectName.toString());
                //last 100%

            }
        } catch (Exception e) {
            LogUtil.error("异步历史轨迹回放导出失败 ", e);
        }
        System.err.println();
    }

    /**
     * 分批下载
     */
    private void batchDownLoadPositionHistory(String tableHeads, List<String[]> rows, Task task, String timeyyyyMMdd, String imei) {
        String parentPath = TMP_SAVE_POSITION_PATH + UUID.randomUUID();
        File p = new File(parentPath);
        try {
            // 创建存放本次excel文件夹
            if (!p.exists()) {
                p.mkdirs();
            }

            int totalCount = rows.size();
            List<List<String[]>> subList = ListUtils.subList(rows, downloadMaxSize);

            LogUtil.info("开始分{}批生成excel，数据量：{}", subList.size(), totalCount);
            long s1 = System.currentTimeMillis();
            String filePath = "%s/%s_%d_%d.xlsx";
            List<String[]> batchList;
            for (int i = 0; i < subList.size(); i++) {
                batchList = subList.get(i);
                int end = (i != subList.size() - 1) ? (i+1) * downloadMaxSize : rows.size();
                ExportExcelUtils.exportPosHisToExcel(String.format(filePath, parentPath,imei, i * downloadMaxSize + 1 , end),
                        tableHeads,
                        batchList);
            }
            LogUtil.info("excel导出完成，耗时：{}ms", System.currentTimeMillis() - s1);

            // 生成zip
            long s2 = System.currentTimeMillis();
            File file = new File(String.format("%s/%s_position.zip", parentPath, imei));
            FileOutputStream fileOutputStream = new FileOutputStream(file);
            //排除zip自身
            List<File> fileList = Arrays.stream(p.listFiles()).filter(f -> !f.getName().endsWith(".zip")).collect(Collectors.toList());
            ZipUtil.toZip(fileList, fileOutputStream);
            FileUtils.close(fileOutputStream);
            LogUtil.info("zip生成完成，耗时：{}ms", System.currentTimeMillis() - s2);

            FileInputStream fileInputStream = new FileInputStream(file);
            StringJoiner objectName = new StringJoiner("/")
                    .add("task/custom")
                    .add(timeyyyyMMdd)
                    .add(String.format("queryHistory_%s_%s.zip", timeyyyyMMdd, System.currentTimeMillis() + ""));
            long s3 = System.currentTimeMillis();
//            String url = MinIoUtils.putObject(MinIoUtils.PUBLIC_BUCKET, objectName.toString(), fileInputStream, MinIoUtils.CONTENT_TYPE_ZIP);
            String url = AliOSSUtil.upload(fileInputStream,objectName.toString());

            FileUtils.close(fileInputStream);
            LogUtil.info("上传MinIO 成功，耗时：{}", System.currentTimeMillis() - s3);
            task.setState(4);
            task.setPercents(100);
            task.setUrl(url);
            this.update(task);

        } catch (Exception e) {
            LogUtil.error("自定以任务获取数据库数据异常 ", e);
            task.setState(3);
            this.update(task);
            return;
        } finally {
            FileUtils.deleteRecursionFile(p);
        }
    }

    /**
     * 创建Excel
     */
    private void createExcelDocument(List<List<String>> result,Task task,String fileName,String tableHeaders){
        String parentPath = TMP_SAVE_LOCATION_CUSTOM_PATH + File.separator + task.getEntId() + File.separator + task.getTaskId() + File.separator + fileName;
        ExportExcelUtils.getExcelFileByEasyExcelList(tableHeaders,result,parentPath);
    }
}