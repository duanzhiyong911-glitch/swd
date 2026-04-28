package com.swd.ljdw.alarm.service.impl;

import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.google.common.collect.Lists;
import com.swd.ljdw.alarm.config.RiskLevelConfig;
import com.swd.ljdw.alarm.constant.AlarmDetailExportConstant;
import com.swd.ljdw.alarm.entity.dto.mid.AlarmDetailExportTaskEntity;
import com.swd.ljdw.alarm.entity.dto.mid.Point;
import com.swd.ljdw.alarm.entity.dto.req.*;
import com.swd.ljdw.alarm.entity.dto.res.*;
import com.swd.ljdw.alarm.entity.po.UserCarAlarmSwitch;
import com.swd.ljdw.alarm.entity.po.VideoAlarmToast;
import com.swd.ljdw.alarm.entity.po.VideoMachineAlarm;
import com.swd.ljdw.alarm.entity.po.VideoMachineAlarmLog;
import com.swd.ljdw.alarm.enums.AlarmEventHandleLogTypeEnum;
import com.swd.ljdw.alarm.enums.AlarmEventHandleStatusEnum;
import com.swd.ljdw.alarm.enums.RiskLevelEnum;
import com.swd.ljdw.alarm.feign.EnterpriseService;
import com.swd.ljdw.alarm.mapper.core.AlarmDetailExportTaskDao;
import com.swd.ljdw.alarm.mapper.sharding.VideoMachineAlarmDao;
import com.swd.ljdw.alarm.mapper.sharding.VideoMachineAlarmLogDao;
import com.swd.ljdw.alarm.service.*;
import com.swd.ljdw.alarm.util.AliOSSUtil;
import com.swd.ljdw.alarm.util.AttachmentUtils;
import com.swd.ljdw.alarm.util.BeanUtil;
import com.swd.ljdw.alarm.util.StringUtil;
import com.swd.ljdw.api.feign.device.RemoteCarFunctionService;
import com.swd.ljdw.api.feign.device.RemoteCarService;
import com.swd.ljdw.api.feign.device.RemoteMachineTypeService;
import com.swd.ljdw.api.feign.device.RemoteStructureService;
import com.swd.ljdw.api.feign.general.RemoteLanguageTransService;
import com.swd.ljdw.api.feign.general.RemoteMinioServiceFeign;
import com.swd.ljdw.api.feign.multimedia.RemoteAttachmentService;
import com.swd.ljdw.api.feign.user.RemoteEnterpriseService;
import com.swd.ljdw.api.feign.user.RemoteUserPerfenceService;
import com.swd.ljdw.api.pojo.alarm.RemoteAlarmCountStatDto;
import com.swd.ljdw.api.pojo.alarm.RemoteAlarmInfoDto;
import com.swd.ljdw.api.pojo.alarm.RemoteEventHandleStatDto;
import com.swd.ljdw.api.pojo.alarm.RemoteVideoMachineAlarmReq;
import com.swd.ljdw.api.pojo.device.*;
import com.swd.ljdw.api.pojo.general.LanguageTransVo;
import com.swd.ljdw.api.pojo.general.RemoteGetLanguageByCodeReqDto;
import com.swd.ljdw.api.pojo.multimedia.RemoteAttachmentDto;
import com.swd.ljdw.api.pojo.multimedia.RemoteAttachmentReqDto;
import com.swd.ljdw.api.pojo.multimedia.RemoteAttachmentResDto;
import com.swd.ljdw.api.pojo.multimedia.RemoteEventCenterToastConfigReq;
import com.swd.ljdw.api.pojo.user.enterprise.GetEnterpriseByEntIdListReqDto;
import com.swd.ljdw.api.pojo.user.enterprise.RemoteEnterprise;
import com.swd.ljdw.api.pojo.user.enterprise.RemoteEnterpriseBriefInfoDto;
import com.swd.ljdw.api.pojo.user.userdto.RemoteUserperfenceDto;
import com.swd.ljdw.base.core.exception.BaseException;
import com.swd.ljdw.base.core.util.Assert;
import com.swd.ljdw.commons.constant.*;
import com.swd.ljdw.commons.enums.DetailedErrorType;
import com.swd.ljdw.commons.enums.ErrorTranslateCode;
import com.swd.ljdw.commons.enums.VideoAlarmLogTypeEnum;
import com.swd.ljdw.commons.enums.VideoAlarmTypeEnum;
import com.swd.ljdw.commons.pojo.CommonBaseReq;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.commons.util.*;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang.BooleanUtils;
import org.apache.commons.lang.time.DateFormatUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.BeansException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.ApplicationContext;
import org.springframework.context.ApplicationContextAware;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.servlet.http.HttpServletResponse;
import java.io.File;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * @author LJY
 */
@Slf4j
@Service
public class EventCenterServiceImpl implements EventCenterService, ApplicationContextAware {

    private static final String LIST_EXPORT_SUFFIX = "_alarm";

    @Value("${place.url}")
    private String placeUrl;

    private ApplicationContext applicationContext;

    @Autowired
    private AlarmDetailExportTaskDao alarmDetailExportTaskDao;
    @Autowired
    private VideoMachineAlarmDao videoMachineAlarmDao;
    @Autowired
    private VideoMachineAlarmLogDao videoMachineAlarmLogDao;
    @Autowired
    private VideoAlarmToastService videoAlarmToastService;

    @Autowired
    private VersionService versionService;
    @Autowired
    private CalibrateService calibrateService;
    @Autowired
    private UserCarAlarmSwitchService userCarAlarmSwitchService;
    @Autowired
    private RedisService redisService;

    @Autowired
    private RemoteEnterpriseService remoteEnterpriseService;
    @Autowired
    private EnterpriseService enterpriseService;
    @Autowired
    private RemoteCarFunctionService remoteCarFunctionService;
    @Autowired
    private RemoteCarService remoteCarService;
    @Autowired
    private RemoteMachineTypeService remoteMachineTypeService;
    @Autowired
    private RemoteUserPerfenceService remoteUserPerfenceService;
    @Autowired
    private RemoteAttachmentService remoteAttachmentService;
    @Autowired
    private RemoteLanguageTransService remoteLanguageTransService;
    @Autowired
    private RemoteMinioServiceFeign remoteMinioService;
    @Autowired
    private RemoteStructureService remoteStructureService;

    @Autowired
    private RiskLevelConfig riskLevelConfig;

    @Autowired
    @Qualifier("exportThreadPoolExecutor")
    private ThreadPoolExecutor exportThreadPoolExecutor;

    @Override
    public void setApplicationContext(ApplicationContext applicationContext) throws BeansException {
        this.applicationContext = applicationContext;
    }

    @Override
    public EventCenterStatVo stat(Boolean includeSub, TokenUser user) {
        int machineCount = 0;
        int onlineMachineCount = 0;

        // 单设备用户，总数一定是1，通过redis online字段来判断是否在线
        if (UserUtils.singleDevice(user)) {
            machineCount = 1;
            RemoteCarResDto singleDevice = remoteCarService.getByCarIdFeign(user.getUserId()).getData();
            String onlineStr = redisService.get(RedisUtil.getTerHashId(singleDevice.getImei()), RedisConstant.REDIS_TER_ONLINE);
            onlineMachineCount = StringUtils.equals(onlineStr, "1") ? 1 : 0;
        } else {
            RemoteMonitorCarGroupDto carGroupDto = new RemoteMonitorCarGroupDto();
            carGroupDto.setDeviceType(1);
            carGroupDto.setEntId(user.getEntId());
            carGroupDto.setSubFlag(BooleanUtils.isTrue(includeSub) ? 1 : 0);
            JsonResult<List<RemoteMonitorCarGroupVo>> monitorCarGroupsFeign = remoteStructureService.getMonitorCarGroupsFeign(carGroupDto);
            if (CollectionUtils.isNotEmpty(monitorCarGroupsFeign.getData())) {
                machineCount = monitorCarGroupsFeign.getData().stream().mapToInt(RemoteMonitorCarGroupVo::getAllCount).sum();
                onlineMachineCount = monitorCarGroupsFeign.getData().stream().mapToInt(RemoteMonitorCarGroupVo::getOnlineCount).sum();
            }
        }

        List<RemoteCarResDto> carResDtos = new ArrayList<>();
        if (UserUtils.singleDevice(user)) {
            carResDtos.add(remoteCarService.getByCarIdFeign(user.getUserId()).getData());
        } else {
            carResDtos = remoteCarService.getAllVideoCars(buildRemoteCarsByUserReqDto(includeSub, user.getEntId())).getData();
        }
        Map<Integer, Integer> riskLevel2Count = countByRiskLevel(carResDtos, user.getTimeZone());

        return EventCenterStatVo.builder()
                .machineCount(machineCount)
                .onlineMachineCount(onlineMachineCount)
                .offlineMachineCount(machineCount - onlineMachineCount)
                .todayLowRiskEventCount(riskLevel2Count.getOrDefault(RiskLevelEnum.LOW_RISK.getType(), 0))
                .todayMediumRiskEventCount(riskLevel2Count.getOrDefault(RiskLevelEnum.MEDIUM_RISK.getType(), 0))
                .todayHighRiskEventCount(riskLevel2Count.getOrDefault(RiskLevelEnum.HIGH_RISK.getType(), 0))
                .build();
    }

    @Override
    public JsonResult<List<EventCenterListVo>> pageListJsonResult(TokenUser user, EventCenterQueryReq req, boolean needImage) {
        EventCenterParamDto paramDto = formatReq(user, req);
        paramDto.setNeedImage(needImage);
        if (CollectionUtils.isEmpty(paramDto.getCarIds())) {
            return JsonResponseUtil.succ(Collections.emptyList(), 0, paramDto);
        }
        if (CollectionUtils.isEmpty(paramDto.getAlarmTypes()) && CollectionUtils.isNotEmpty(paramDto.getRiskLevels())) {
            return JsonResponseUtil.succ(Collections.emptyList(), 0, paramDto);
        }

        Page<VideoMachineAlarm> alarmPage = getPage(paramDto);
        if (alarmPage.getTotal() == 0) {
            return JsonResponseUtil.succ(Collections.emptyList(), 0, paramDto);
        }

        List<EventCenterListVo> eventCenterListVos = buildVoAndFillImageUrl(alarmPage.getRecords(), paramDto);
        fillBaseInfoAndSort(eventCenterListVos, paramDto);
        return JsonResponseUtil.succ(eventCenterListVos, (int) alarmPage.getTotal(), paramDto);
    }

    @Override
    public EventCenterDetailVo detail(TokenUser user, EventCenterQueryReq req) {
        VideoMachineAlarm alarmEntity = videoMachineAlarmDao.getByCarIdAndAlarmId(req);
        VideoMachineAlarmLog alarmLogEntity = videoMachineAlarmLogDao.getLastHandleByCarIdAndAlarmId(req.getCarId(), req.getAlarmId());
        JsonResult<RemoteAttachmentResDto> attachmentFeign = remoteAttachmentService.getByAttachBatchId(
                RemoteAttachmentReqDto.builder().attachmentBatchId(alarmEntity.getAttachmentBatchId()).build()
        );
        List<RemoteAttachmentDto> attachmentDtos = Objects.nonNull(attachmentFeign) ? attachmentFeign.getData().getRemoteAttachmentDto() : Collections.emptyList();
        JsonResult<RemoteCarResDto> carFeignDto = remoteCarService.getByCarIdFeign(req.getCarId());
        JsonResult<RemoteMachineTypeResDto> machineTypeFeignDto = remoteMachineTypeService.getByIdWithoutBuzType(carFeignDto.getData().getMachineType());
        JsonResult<CarStatusDto> carStatusFeignDto = remoteCarService.getCarStatusByImei(carFeignDto.getData().getImei(), req.getMapType());
        return buildEventCenterDetailVo(carFeignDto.getData(), alarmEntity, attachmentDtos, machineTypeFeignDto.getData(), req, alarmLogEntity, carStatusFeignDto.getData());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void handle(TokenUser user, EventCenterHandleReq req) {
        if (BooleanUtils.isTrue(videoMachineAlarmDao.isAnyResolved(req))) {
            throw new BaseException(DetailedErrorType.PARAM_VALUE_ERROR, "已解决事件无法继续处理");
        }

        List<EventCenterHandleReq.AlarmItem> needUpdateHandleTime = req.getAlarmItems().stream()
                .filter(item -> StringUtils.isBlank(item.getHandleTime()))
                .peek(item -> item.setHandleTime(DateTimeUtil.getUTCNowTime()))
                .collect(Collectors.toList());
        // 更新 handleTime（仅处理时间为空的）
        if (!needUpdateHandleTime.isEmpty()) {
            videoMachineAlarmDao.updateHandleTime(needUpdateHandleTime, needUpdateHandleTime.get(0));
        }
        videoMachineAlarmDao.updateEvent(req);
        videoMachineAlarmLogDao.batchInsert(buildHandleLogs(user.getUserName(), req));
    }

    @Override
    public EventCenterToastConfigVo queryToastConfig(TokenUser user) {
        List<UserCarAlarmSwitch> carAlarmSwitchDtos = getEventCenterAlarmSwitchDtos(user);
        return buildEventCenterToastConfigVo(carAlarmSwitchDtos);
    }

    @Override
    public void updateToastConfig(TokenUser user, RemoteEventCenterToastConfigReq req) {
        userCarAlarmSwitchService.updateEventCenterToastConfig(user, req);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public List<EventCenterListVo> queryAlarm(TokenUser user, EventCenterToastReq req) {
        EventCenterParamDto paramDto = new EventCenterParamDto();
        BeanUtils.copyProperties(req, paramDto);
        // 把开始时间往前1分钟，容忍告警处理延迟的问题
        paramDto.setStartTime(DateTimeUtil.addMinutes(paramDto.getStartTime(), -1));

        List<RemoteEnterprise> enterpriseList = enterpriseService.queryChildrenByEntId(user.getEntId(), paramDto.getIncludeSub());

        List<Long> entIds = new ArrayList<>();
        Map<Long, String> entIdToNameMap = new HashMap<>();
        for (RemoteEnterprise enterprise : enterpriseList) {
            Long entId = enterprise.getEntId();
            entIds.add(entId);
            entIdToNameMap.put(entId, enterprise.getEntName());
        }

        paramDto.setEntIds(entIds);
        paramDto.setAlarmTypes(getUserOpenEventCenterAlarmTypes(user));

        // 单设备用户
        if (UserUtils.singleDevice(user)) {
            paramDto.setCarId(user.getUserId());
        }

        if (CollectionUtils.isEmpty(paramDto.getEntIds()) || CollectionUtils.isEmpty(paramDto.getAlarmTypes())) {
            return Collections.emptyList();
        }

        List<VideoAlarmToast> unToastAlarms = videoAlarmToastService.getUnToastAlarms(paramDto);
        if (CollectionUtils.isEmpty(unToastAlarms)) {
            return Collections.emptyList();
        }
        // 更新为已弹框状态
        videoAlarmToastService.updateIsToast(unToastAlarms);

        Map<Integer, String> machineTypeId2MachineTypeName = remoteMachineTypeService.getAll().getData()
                .stream()
                .collect(Collectors.toMap(RemoteMachineTypeResDto::getMachineTypeId, RemoteMachineTypeResDto::getMachineTypeName, (a, b) -> a));
        List<EventCenterListVo> eventCenterListVos = unToastAlarms.stream()
                .map(v -> {
                    EventCenterListVo eventCenterListVo = BeanUtil.copyToEntity(v, EventCenterListVo.class);
                    eventCenterListVo.setAlarmTime( DateTimeUtil.formatDate2String(v.getAlarmTime(), DateTimeUtil.GENERAL_FORMAT));
                    eventCenterListVo.setMachineTypeName(machineTypeId2MachineTypeName.get(v.getMachineType()));
                    eventCenterListVo.setUserName(entIdToNameMap.get(v.getEntId()));
                    return eventCenterListVo;
                })
                .collect(Collectors.toList());
        return eventCenterListVos;
    }

    @Override
    public void exportPageList(HttpServletResponse response, String lang, TokenUser user, EventCenterQueryReq req) {
        EventCenterParamDto paramDto = formatReq(user, req);
        paramDto.setNeedImage(true);
        String fileName = DateTimeUtil.getLocalNowTime(user.getTimeZone()) + LIST_EXPORT_SUFFIX;
        if (CollectionUtils.isEmpty(paramDto.getCarIds())) {
            ExportExcelUtils.exportExcelByList(response, getExportPageListExcelHead(lang), fileName, Collections.emptyList());
            return;
        }
        if (CollectionUtils.isEmpty(paramDto.getAlarmTypes()) && CollectionUtils.isNotEmpty(paramDto.getRiskLevels())) {
            ExportExcelUtils.exportExcelByList(response, getExportPageListExcelHead(lang), fileName, Collections.emptyList());
            return;
        }
        List<EventCenterListExportVo> list = exportList(paramDto, user, lang);
        if (CollectionUtils.isEmpty(list)) {
            ExportExcelUtils.exportExcelByList(response, getExportPageListExcelHead(lang), fileName, Collections.emptyList());
            return;
        }

        ExportExcelUtils.exportExcelByList(response, getExportPageListExcelHead(lang), fileName,
                list.stream().map(EventCenterListExportVo::convert2ExcelResult).collect(Collectors.toList()));
    }

    @Override
    public void exportDetail(String lang, TokenUser user, EventCenterQueryReq req) {
        AlarmDetailExportTaskEntity alarmDetailExportTaskEntity = buildAlarmDetailExportTaskEntity(user, req);
        alarmDetailExportTaskDao.insert(alarmDetailExportTaskEntity);
        exportThreadPoolExecutor.submit(new AlarmDetailExportTask(lang, user, alarmDetailExportTaskEntity, req));
    }

    @Override
    public void deleteExportDetailTask(Long id, TokenUser user) {
        alarmDetailExportTaskDao.deleteById(id, user.getUserId());
    }

    @Override
    public JsonResult<List<AlarmDetailExportTaskVo>> pageListExportTask(TokenUser user, CommonBaseReq req) {
        // 先更新超过7天的任务的状态
        String sevenDayAgo = DateTimeUtil.addDays(DateTimeUtil.getUTCNowTime(), -7);
        alarmDetailExportTaskDao.updateExpired(sevenDayAgo);
        int count = countPageListExportTask(user);
        if (count == 0) {
            return JsonResponseUtil.succ(Collections.emptyList(), count, req.getPageIndex(), req.getPageSize());
        }
        return JsonResponseUtil.succ(alarmDetailExportTaskDao.pageList(user.getUserId(), req), count, req.getPageIndex(), req.getPageSize());
    }

    @Override
    public RemoteEventHandleStatDto getHandleStat(TokenUser user, EventStatQueryDto queryDto) {
        List<Long> carIds = getCarIdsJoin(queryDto.getIncludeSub(), user);
        if (CollectionUtils.isEmpty(carIds)) {
            return new RemoteEventHandleStatDto();
        }
        EventCenterParamDto paramDto = new EventCenterParamDto();
        BeanUtils.copyProperties(queryDto, paramDto);
        paramDto.setCarIds(carIds);
        return videoMachineAlarmDao.getHandleStat(paramDto);
    }

    @Override
    public List<AlarmTypeVo> getAlarmType(String lang) {
        List<LanguageTransVo> languageTransVos = remoteLanguageTransService.getLanguageByCodes(
                        RemoteGetLanguageByCodeReqDto.builder()
                                .lang(lang)
                                .codes(VideoAlarmTypeEnum.getVideoAlarmTransCodes())
                                .build())
                .getData();
        Map<Integer, String> code2Trans = languageTransVos.stream()
                .collect(Collectors.toMap(LanguageTransVo::getCode, LanguageTransVo::getTrans, (a, b) -> a));
        return VideoAlarmTypeEnum.getVideoAlarmTypeEnums().stream()
                .collect(Collectors.groupingBy(VideoAlarmTypeEnum::getType))
                .entrySet()
                .stream()
                .map(v -> AlarmTypeVo.builder()
                        .name(v.getKey())
                        .alarmTypes(v.getValue().stream()
                                .map(w -> w.getAlarmTypeTranslate().getType())
                                .collect(Collectors.toList()))
                        .alarmTypeNames(v.getValue().stream()
                                .map(w -> code2Trans.getOrDefault(w.getAlarmTypeTranslate().getTransCode(), w.getAlarmEn()))
                                .collect(Collectors.toList()))
                        .build())
                .collect(Collectors.toList());
    }

    @Override
    public void delByAlarmTime() {
        videoAlarmToastService.delByAlarmTime();
    }

    @Override
    public AlarmStatVo getAlarmStat(TokenUser user, EventStatQueryDto queryDto) {
        List<Long> carIds = getCarIdsJoin(queryDto.getIncludeSub(), user);
        if (CollectionUtils.isEmpty(carIds)) {
            return new AlarmStatVo();
        }

        EventCenterParamDto paramDto = new EventCenterParamDto();
        BeanUtils.copyProperties(queryDto, paramDto);
        paramDto.setCarIds(carIds);
        List<RemoteAlarmInfoDto> alarmTypeCount = videoMachineAlarmDao.getAlarmTypeCount(paramDto);
        alarmTypeCount = alarmTypeCount.stream()
                .sorted(Comparator.comparing(RemoteAlarmInfoDto::getCount).reversed())
                .collect(Collectors.toList());

        int dsmCount = 0, bsdCount = 0, adasCount = 0;
        for (RemoteAlarmInfoDto alarmInfo : alarmTypeCount) {
            int alarmType = alarmInfo.getAlarmType();
            VideoAlarmTypeEnum alarmEnum = VideoAlarmTypeEnum.convert(alarmType);
            alarmInfo.setRiskLevel(riskLevelConfig.getRiskLevelByAlarmType(alarmType));

            if (alarmEnum.isDsmAlarm()) {
                dsmCount += alarmInfo.getCount();
            } else if (alarmEnum.isBsdAlarm()) {
                bsdCount += alarmInfo.getCount();
            } else if (alarmEnum.isAdasAlarm()) {
                adasCount += alarmInfo.getCount();
            }
        }

        AlarmStatVo statVO = new AlarmStatVo();
        statVO.setDsmCount(dsmCount);
        statVO.setBsdCount(bsdCount);
        statVO.setAdasCount(adasCount);
        statVO.setAlarmTypeCount(alarmTypeCount);
        return statVO;
    }

    @Override
    public Page<UnsolvedAlarmVo> getUnsolvedAlarmPageList(TokenUser user, EventStatQueryDto queryDTO) {
        List<Long> carIds = getCarIdsJoin(queryDTO.getIncludeSub(), user);
        if (CollectionUtils.isEmpty(carIds)) {
            return new Page<>();
        }

        Integer total = videoMachineAlarmDao.getUnsolvedAlarmCount(carIds, queryDTO);
        if (total <= 0) {
            return new Page<>();
        }

        List<VideoMachineAlarm> alarmEntities = videoMachineAlarmDao.getUnsolvedAlarmPageList(carIds, queryDTO);
        if (CollectionUtils.isEmpty(alarmEntities)) {
            return new Page<>();
        }

        List<String> attachmentBatchIds = alarmEntities.stream()
                .map(VideoMachineAlarm::getAttachmentBatchId)
                .distinct()
                .filter(Objects::nonNull)
                .collect(Collectors.toList());
        List<RemoteAttachmentDto> attachmentDtos = remoteAttachmentService.getByAttachBatchIds(RemoteAttachmentReqDto.builder().attachmentBatchIds(attachmentBatchIds).build())
                .getData().getRemoteAttachmentDto();
        Map<String, List<String>> attachmentMap = attachmentDtos.stream()
                .filter(v -> StringUtils.endsWithIgnoreCase(v.getPictureName(), AttachmentConstant.FORMAT_JPEG)
                        || StringUtils.endsWithIgnoreCase(v.getPictureName(), AttachmentConstant.FORMAT_JPG))
                .filter(v -> StringUtils.isNotBlank(v.getUrl()))
                .collect(Collectors.groupingBy(RemoteAttachmentDto::getAttachmentBatchId, Collectors.mapping(RemoteAttachmentDto::getUrl, Collectors.toList())));

        List<UnsolvedAlarmVo> unsolvedAlarmVOList = alarmEntities.stream()
                .map(alarmDto -> {
                    UnsolvedAlarmVo unsolvedAlarmVO = new UnsolvedAlarmVo();
                    unsolvedAlarmVO.setAlarmId(alarmDto.getAlarmId());
                    unsolvedAlarmVO.setAlarmType(alarmDto.getAlarmType());
                    unsolvedAlarmVO.setAlarmTime(DateTimeUtil.DateTimeToString(alarmDto.getAlarmTime()));
                    unsolvedAlarmVO.setHandleTime(alarmDto.getHandleTime() == null ? "" : DateTimeUtil.DateTimeToString(alarmDto.getHandleTime()));
                    unsolvedAlarmVO.setRiskLevel(riskLevelConfig.getRiskLevelByAlarmType(unsolvedAlarmVO.getAlarmType()));
                    unsolvedAlarmVO.setImageUrls(attachmentMap.getOrDefault(alarmDto.getAttachmentBatchId(), Collections.emptyList()));
                    return unsolvedAlarmVO;
                })
                .collect(Collectors.toList());

        Page<UnsolvedAlarmVo> retPage = new Page<>(queryDTO.getPageIndex(), queryDTO.getPageSize(), total);
        retPage.setRecords(unsolvedAlarmVOList);
        return retPage;
    }

    public Page<VideoMachineAlarm> getPage(EventCenterParamDto queryReq) {
        int total = Lists.partition(queryReq.getCarIds(), 100).stream()
                .map(v -> videoMachineAlarmDao.count(v, queryReq))
                .filter(Objects::nonNull)
                .mapToInt(Integer::intValue)
                .sum();
        Page<VideoMachineAlarm> page = new Page<>();
        if (total <= 0) {
            return page;
        }
        List<VideoMachineAlarm> videoMachineAlarmEntities = videoMachineAlarmDao.pageList(queryReq);
        page.setTotal(total);
        page.setRecords(videoMachineAlarmEntities);
        return page;
    }

    private List<VideoMachineAlarmLog> buildHandleLogs(String userName, EventCenterHandleReq alarmReq) {
        VideoMachineAlarmHandleLogTypeVo videoMachineAlarmHandleLogTypeVo = VideoMachineAlarmHandleLogTypeVo.builder()
                .userName(userName)
                .handleResult(alarmReq.getHandleResult())
                .handleType(alarmReq.getHandleType())
                .handleRemark(alarmReq.getHandleRemark())
                .build();

        String utcNowTime = DateTimeUtil.getUTCNowTime();
        long millisTime = DateTimeUtil.getMillisTime(new SimpleDateFormat(DateTimeUtil.GENERAL_FORMAT), utcNowTime);
        Date date = new Date(millisTime);
        return alarmReq.getAlarmItems().stream()
                .map(v -> VideoMachineAlarmLog.builder()
                        .alarmId(v.getAlarmId())
                        .carId(v.getCarId())
                        .logType(VideoAlarmLogTypeEnum.HANDLE_EVENT.getCode())
                        .operator(userName)
                        .createTime(date)
                        .content(JSONUtil.toJsonStr(videoMachineAlarmHandleLogTypeVo))
                        .build())
                .collect(Collectors.toList());
    }

    private List<UserCarAlarmSwitch> getEventCenterAlarmSwitchDtos(TokenUser user) {
        List<UserCarAlarmSwitch> switchDtos = userCarAlarmSwitchService.getVideoByUser(FkIdType.fromUserType(user.getUserType()), user.getUserId());
        List<Integer> videoAlarmTypes = VideoAlarmTypeEnum.getVideoAlarmTypes();
        switchDtos.removeIf(v -> !videoAlarmTypes.contains(v.getType()));
        switchDtos.forEach(v -> {
            // 处理存量数据为Null的情况
            if (Objects.isNull(v.getIsToastOpen())) {
                v.setIsToastOpen(true);
                v.setIsAlarmOpen(true);
                v.setIsVoiceOpen(true);
                v.setIsToastVoiceOpen(true);
            }
        });
        List<Integer> existVideoAlarmTypes = switchDtos.stream().map(UserCarAlarmSwitch::getType).collect(Collectors.toList());
        List<UserCarAlarmSwitch> notExistSwitchDtos = videoAlarmTypes.stream()
                .filter(v -> !existVideoAlarmTypes.contains(v))
                .map(UserCarAlarmSwitch::buildDefaultEventCenterAlarmSwitchDto)
                .collect(Collectors.toList());
        switchDtos.addAll(notExistSwitchDtos);
        return switchDtos;
    }

    private RemoteCarsByUserReqDto buildRemoteCarsByUserReqDto(Boolean includeSub, Long entId) {
        RemoteCarsByUserReqDto reqDto = new RemoteCarsByUserReqDto();
        reqDto.setSubFlag(includeSub);
        reqDto.setEntId(entId);
        return reqDto;
    }

    private int countPageListExportTask(TokenUser user) {
        return alarmDetailExportTaskDao.count(user.getUserId());
    }

    private List<Integer> getUserOpenEventCenterAlarmTypes(TokenUser user) {
        List<UserCarAlarmSwitch> switchDtos = getEventCenterAlarmSwitchDtos(user);
        return switchDtos.stream()
                .filter(v -> BooleanUtils.isTrue(v.getIsAlarmOpen()))
                .map(UserCarAlarmSwitch::getType)
                .collect(Collectors.toList());
    }

    private AlarmDetailExportTaskEntity buildAlarmDetailExportTaskEntity(TokenUser user, EventCenterQueryReq req) {
        RemoteCarResDto car = remoteCarService.getByCarIdFeign(req.getCarId()).getData();
        VideoMachineAlarm alarmEntity = videoMachineAlarmDao.getByCarIdAndAlarmId(req);
        return AlarmDetailExportTaskEntity.builder()
                .userId(user.getUserId())
                .carId(req.getCarId())
                .alarmId(req.getAlarmId())
                .exportTime(DateTimeUtil.getUTCNowTime())
                .machineName(car.getMachineName())
                .imei(car.getImei())
                .alarmType(alarmEntity.getAlarmType())
                .build();
    }

    private EventCenterParamDto formatReq(TokenUser user, EventCenterQueryReq req) {
        EventCenterParamDto paramDto = new EventCenterParamDto();
        BeanUtils.copyProperties(req, paramDto);
        fillCars(paramDto, user);
        // 当传入了具体设备时，取交集
        if (Objects.nonNull(paramDto.getCarId())) {
            if (CollectionUtils.isNotEmpty(paramDto.getCarIds()) && paramDto.getCarIds().contains(paramDto.getCarId())) {
                paramDto.setCarIds(Lists.newArrayList(paramDto.getCarId()));
                paramDto.setCars(Lists.newArrayList(paramDto.getCars().stream().filter(v -> Objects.equals(v.getCarId(), req.getCarId())).findFirst().get()));
            } else {
                paramDto.setCarIds(Collections.emptyList());
                paramDto.setCars(Collections.emptyList());
            }
        }

        // 入参有风险等级，转换成事件类型并做交并集
        if (CollectionUtils.isNotEmpty(paramDto.getRiskLevels())) {
            Set<Integer> alarmTypesFromRiskLevel = paramDto.getRiskLevels().stream()
                    .flatMap(v -> riskLevelConfig.getAlarmTypesByRiskLevel(v).stream())
                    .collect(Collectors.toSet());
            // 入参有事件，取交集
            if (CollectionUtils.isEmpty(paramDto.getAlarmTypes())) {
                paramDto.setAlarmTypes(Lists.newArrayList(alarmTypesFromRiskLevel));
            } else {
                // 入参无事件，填充事件
                paramDto.setAlarmTypes(paramDto.getAlarmTypes().stream()
                        .filter(alarmTypesFromRiskLevel::contains)
                        .collect(Collectors.toList()));
            }
        } else {
            // 入参无风险等级且无事件类型
            if (CollectionUtils.isEmpty(paramDto.getAlarmTypes())) {
                // t_video_machine_alarm 有非事件中心的事件类型
                paramDto.setAlarmTypes(VideoAlarmTypeEnum.getVideoAlarmTypes());
            }
        }

        return paramDto;
    }

    private void fillCars(EventCenterParamDto paramDto, TokenUser user) {
        List<RemoteCarResDto> cars = getCars(paramDto, user);
        paramDto.setCars(cars);
        paramDto.setCarIds(cars.stream().map(RemoteCarResDto::getCarId).collect(Collectors.toList()));
    }

    private List<RemoteCarResDto> getCars(EventCenterParamDto paramDto, TokenUser user) {
        if (UserUtils.singleDevice(user)) {
            return Lists.newArrayList(remoteCarService.getByCarIdFeign(user.getUserId()).getData());
        } else if (Objects.nonNull(paramDto.getTargetUserId())) {
            JsonResult<RemoteEnterprise> enterpriseFeign = remoteEnterpriseService.getEnterpriseByEntId(paramDto.getTargetUserId());
            if (Objects.nonNull(enterpriseFeign.getData())) {
                return remoteCarService.getAllVideoCars(
                        buildRemoteCarsByUserReqDto(paramDto.getIncludeSub(), enterpriseFeign.getData().getEntId())
                ).getData();
            } else {
                return Collections.emptyList();
            }
        }
        return remoteCarService.getAllVideoCars(
                buildRemoteCarsByUserReqDto(paramDto.getIncludeSub(), user.getEntId())
        ).getData();
    }


    private Map<Long, String> getCarId2EntName(List<RemoteCarResDto> cars, List<EventCenterListVo> vos) {
        Set<Long> existCarIds = vos.stream().map(EventCenterListVo::getCarId).collect(Collectors.toSet());
        List<Long> entIds = cars.stream().filter(v -> existCarIds.contains(v.getCarId())).map(RemoteCarResDto::getEntId).distinct().collect(Collectors.toList());
        Map<Long, String> entId2EntName = remoteEnterpriseService.getEnterpriseByEntIdList(new GetEnterpriseByEntIdListReqDto(entIds))
                .getData()
                .stream()
                .collect(Collectors.toMap(RemoteEnterpriseBriefInfoDto::getEntId, RemoteEnterpriseBriefInfoDto::getEntName, (a, b) -> a));
        Map<Long, Long> carId2EntId = cars.stream().collect(Collectors.toMap(RemoteCarResDto::getCarId, RemoteCarResDto::getEntId, (a, b) -> a));
        return carId2EntId.entrySet().stream()
                .filter(v -> existCarIds.contains(v.getKey()))
                .collect(Collectors.toMap(Map.Entry::getKey, v -> entId2EntName.get(v.getValue()), (a, b) -> a));
    }

    private EventCenterToastConfigVo buildEventCenterToastConfigVo(List<UserCarAlarmSwitch> userCarAlarmSwitchDtos) {
        List<EventCenterToastConfigVo.AlarmConfig> alarmConfigs = userCarAlarmSwitchDtos.stream()
                .map(v -> new EventCenterToastConfigVo.AlarmConfig(v.getType(), v.getIsAlarmOpen(), v.getIsVoiceOpen()))
                .collect(Collectors.toList());
        UserCarAlarmSwitch first = userCarAlarmSwitchDtos.stream().findFirst().get();
        return EventCenterToastConfigVo.builder()
                .isToastOpen(first.getIsToastOpen())
                .isToastVoiceOpen(first.getIsToastVoiceOpen())
                .alarmConfigs(alarmConfigs)
                .build();
    }

    private EventCenterDetailVo buildEventCenterDetailVo(RemoteCarResDto car,
                                                         VideoMachineAlarm alarmEntity,
                                                         List<RemoteAttachmentDto> attachmentPos,
                                                         RemoteMachineTypeResDto machineTypeDto,
                                                         EventCenterQueryReq centerQueryReq,
                                                         VideoMachineAlarmLog alarmLogEntity,
                                                         CarStatusDto carStatusDto) {
        EventCenterDetailVo eventCenterDetailVo = EventCenterDetailVo.builder()
                .carId(alarmEntity.getCarId())
                .alarmId(alarmEntity.getAlarmId())
                .alarmType(alarmEntity.getAlarmType())
                .alarmTime(DateFormatUtils.format(alarmEntity.getAlarmTime(), DateTimeUtil.GENERAL_FORMAT))
                .handleStatus(alarmEntity.getHandleStatus())
                .machineName(car.getMachineName())
                .machineNameType(machineTypeDto.getMachineTypeName())
                .lat(alarmEntity.getLat().toString())
                .lon(alarmEntity.getLon().toString())
                .imei(car.getImei())
                .speed(alarmEntity.getSpeed().toString())
                .userId(car.getUserId())
                .carStatus(carStatusDto)
                .riskLevel(riskLevelConfig.getRiskLevelByAlarmType(alarmEntity.getAlarmType()))
                .entId(car.getEntId())
                .build();

        String entName = remoteEnterpriseService.getBaseEntById(car.getEntId()).getData().getEntName();
        eventCenterDetailVo.setUserName(entName);

        Point point = calibrateService.calibrateOffSet(alarmEntity.getLon(), alarmEntity.getLat(), centerQueryReq.getMapType());
        eventCenterDetailVo.setLonc(point.getX().toString());
        eventCenterDetailVo.setLatc(point.getY().toString());

        if (Objects.equals(AlarmEventHandleStatusEnum.RESOLVED.getType(), alarmEntity.getHandleStatus())) {
            eventCenterDetailVo.setHandleLog(HandleLogTypeVo.convert(alarmLogEntity));
        }

        if (CollectionUtils.isNotEmpty(attachmentPos)) {
            Optional<RemoteAttachmentDto> firstVideo = attachmentPos.stream()
                    .filter(v -> StringUtils.endsWithIgnoreCase(v.getPictureName(), AttachmentConstant.FORMAT_MP4))
                    .findFirst();
            List<String> imageUrls = attachmentPos.stream()
                    .filter(v -> StringUtils.endsWithIgnoreCase(v.getPictureName(), AttachmentConstant.FORMAT_JPEG)
                            || StringUtils.endsWithIgnoreCase(v.getPictureName(), AttachmentConstant.FORMAT_JPG))
                    .map(RemoteAttachmentDto::getUrl)
                    .filter(StringUtils::isNotBlank)
                    .collect(Collectors.toList());
            firstVideo.ifPresent(v -> eventCenterDetailVo.setVideoUrl(v.getUrl()));
            eventCenterDetailVo.setImageUrls(imageUrls);
        }

        return eventCenterDetailVo;
    }

    private List<EventCenterListExportVo> exportList(EventCenterParamDto paramDto, TokenUser user, String lang) {
        List<VideoMachineAlarm> alarmEntities = videoMachineAlarmDao.getAlarms(paramDto);
        if (CollectionUtils.isEmpty(alarmEntities)) {
            return Collections.emptyList();
        }

        List<EventCenterListVo> eventCenterListVos = buildVoAndFillImageUrl(alarmEntities, paramDto);
        fillBaseInfoAndSort(eventCenterListVos, paramDto);
        return convert2ExportVo(lang, user, eventCenterListVos, paramDto);
    }

    private Map<String, Optional<RemoteAttachmentDto>> buildVideoMap(List<RemoteAttachmentDto> attachmentDtos) {
        return attachmentDtos.stream()
                .filter(w -> StringUtils.endsWithIgnoreCase(w.getPictureName(), AttachmentConstant.FORMAT_MP4))
                .filter(w -> StringUtils.isNotBlank(w.getUrl()))
                .collect(Collectors.toMap(RemoteAttachmentDto::getAttachmentBatchId, Optional::of, (a, b) -> a));
    }

    private Map<String, List<RemoteAttachmentDto>> buildPicturesMap(List<RemoteAttachmentDto> attachmentDtos) {
        return attachmentDtos.stream()
                .filter(w -> StringUtils.endsWithIgnoreCase(w.getPictureName(), AttachmentConstant.FORMAT_JPEG)
                        || StringUtils.endsWithIgnoreCase(w.getPictureName(), AttachmentConstant.FORMAT_JPG))
                .filter(w -> StringUtils.isNotBlank(w.getUrl()))
                .collect(Collectors.groupingBy(RemoteAttachmentDto::getAttachmentBatchId));
    }

    private List<EventCenterListExportVo> convert2ExportVo(String lang, TokenUser user, List<EventCenterListVo> eventCenterListVos, EventCenterParamDto paramDto) {
        Map<Integer, String> translationMap = getTranslationMap(lang, eventCenterListVos);
        String timeScale = queryUserTimeScale(user);
        return eventCenterListVos.stream()
                .map(v -> {
                    Point point = calibrateService.calibrateOffSet(Double.parseDouble(v.getLon()), Double.parseDouble(v.getLat()), paramDto.getMapType());
                    return EventCenterListExportVo.builder()
                            .alarmTypeName(translationMap.get(VideoAlarmTypeEnum.getTransCodeByAlarmType(v.getAlarmType())))
                            .machineName(v.getMachineName())
                            .handleStatus(translationMap.get(AlarmEventHandleStatusEnum.getTransCodeByHandleStatus(v.getHandleStatus())))
                            .riskLevel(translationMap.get(RiskLevelEnum.getTransCodeByConfigLevel(v.getRiskLevel())))
                            .location(buildLocation(point.getY().toString(), point.getX().toString()))
                            .alarmTime(formatTimeByTimeScale(user.getTimeZone(), v.getAlarmTime(),timeScale))
                            .userName(v.getUserName())
                            .imageUrls(v.getImageUrls())
                            .videoUrl(v.getVideoUrl())
                            .build();
                })
                .collect(Collectors.toList());
    }

    private String queryUserTimeScale(TokenUser user) {
        JsonResult<List<RemoteUserperfenceDto>> userPerfenceDtoFeign = remoteUserPerfenceService.getByUserIdFeign(user.getUserId(), FkIdType.fromUserType(user.getUserType()));
        if (CollectionUtils.isEmpty(userPerfenceDtoFeign.getData())) {
            return Preference.TIME_FORMAT.THE_24HOUR_CLOCK;
        };
        Optional<RemoteUserperfenceDto> firstOpt = userPerfenceDtoFeign.getData().stream()
                .filter(v -> Preference.TIME_FORMAT.ID.equals(v.getPerfenceId()))
                .findFirst();
        if (!firstOpt.isPresent()) {
            return Preference.TIME_FORMAT.THE_24HOUR_CLOCK;
        }
        return firstOpt.get().getPerfenceString();
    }

    private String formatTimeByTimeScale(Integer timeZone, String sourceTime, String timeScale) {
        String general = DateTimeUtil.converUtC0ToLoaclTime(sourceTime, timeZone);
        if (StringUtils.equals(Preference.TIME_FORMAT.THE_12HOUR_CLOCK, timeScale)) {
            return DateTimeUtil.convertLocalTimeTo12Scale(general, timeScale);
        } else {
            return general;
        }
    }

    private Map<Integer, String> getTranslationMap(String lang, List<EventCenterListVo> eventCenterListVos) {
        List<Integer> alarmTypeTransCodes = eventCenterListVos.stream().map(v -> VideoAlarmTypeEnum.getTransCodeByAlarmType(v.getAlarmType())).distinct().collect(Collectors.toList());
        List<Integer> riskLevelTransCodes = eventCenterListVos.stream().map(v -> RiskLevelEnum.getTransCodeByConfigLevel(v.getRiskLevel())).distinct().collect(Collectors.toList());
        List<Integer> handleStatusTransCodes = eventCenterListVos.stream().map(v -> AlarmEventHandleStatusEnum.getTransCodeByHandleStatus(v.getHandleStatus())).distinct().collect(Collectors.toList());
        List<Integer> transCodes = new ArrayList<>();
        transCodes.addAll(alarmTypeTransCodes);
        transCodes.addAll(riskLevelTransCodes);
        transCodes.addAll(handleStatusTransCodes);
        RemoteGetLanguageByCodeReqDto transReqDto = RemoteGetLanguageByCodeReqDto.builder().lang(lang).codes(transCodes).build();
        return remoteLanguageTransService.getLanguageByCodes(transReqDto).getData()
                .stream()
                .collect(Collectors.toMap(LanguageTransVo::getCode, LanguageTransVo::getTrans, (a, b) -> a));
    }

    private String buildLocation(String lat, String lon) {
        if (placeUrl.contains("google")) {
            return placeUrl + "q=" + lat + "," + lon;
        } else {
            return placeUrl + "lat=" + lat + "&lng=" + lon;
        }
    }

    private List<EventCenterListVo> buildVoAndFillImageUrl(List<VideoMachineAlarm> alarmEntities, EventCenterParamDto paramDto) {
        List<EventCenterListVo> eventCenterListVos = alarmEntities.stream().map(this::convert).collect(Collectors.toList());
        if (CollectionUtils.isNotEmpty(eventCenterListVos) && BooleanUtils.isTrue(paramDto.getNeedImage())) {
            List<String> attachmentBatchIds = alarmEntities.stream().map(VideoMachineAlarm::getAttachmentBatchId).distinct().collect(Collectors.toList());
            List<RemoteAttachmentDto> attachmentDtos = remoteAttachmentService.getByAttachBatchIds(
                            RemoteAttachmentReqDto.builder().attachmentBatchIds(attachmentBatchIds).build())
                    .getData().getRemoteAttachmentDto();
            if (CollectionUtils.isNotEmpty(attachmentDtos)) {
                Map<String, List<RemoteAttachmentDto>> attachmentBatchId2Pictures = buildPicturesMap(attachmentDtos);
                Map<String, Optional<RemoteAttachmentDto>> attachmentBatchId2Video = buildVideoMap(attachmentDtos);
                Map<String, String> alarmId2AttachmentBatchId = alarmEntities.stream()
                        .filter(v -> Objects.nonNull(v.getAttachmentBatchId()))
                        .collect(Collectors.toMap(VideoMachineAlarm::getAlarmId, VideoMachineAlarm::getAttachmentBatchId, (a, b) -> a));
                eventCenterListVos.forEach(v -> {
                    String attachmentBatchId = alarmId2AttachmentBatchId.get(v.getAlarmId());
                    List<RemoteAttachmentDto> pictures = attachmentBatchId2Pictures.get(attachmentBatchId);
                    if (CollectionUtils.isNotEmpty(pictures)) {
                        v.setImageUrl(pictures.get(0).getUrl());
                        v.setImageUrls(pictures.stream().map(RemoteAttachmentDto::getUrl).collect(Collectors.joining(";")));
                    }
                    Optional<RemoteAttachmentDto> video = attachmentBatchId2Video.get(attachmentBatchId);
                    if (Objects.nonNull(video)) {
                        video.ifPresent(w -> v.setVideoUrl(w.getUrl()));
                    }
                });
            }
        }
        return eventCenterListVos;
    }

    private EventCenterListVo convert(VideoMachineAlarm entity) {
        EventCenterListVo eventCenterListVo = new EventCenterListVo();
        BeanUtils.copyProperties(entity, eventCenterListVo);
        eventCenterListVo.setAlarmTime(DateFormatUtils.format(entity.getAlarmTime(), DateTimeUtil.GENERAL_FORMAT));
        eventCenterListVo.setLon(entity.getLon().toString());
        eventCenterListVo.setLat(entity.getLat().toString());
        eventCenterListVo.setHandleTime(entity.getHandleTime() == null ? "" : DateFormatUtils.format(entity.getHandleTime(), DateTimeUtil.GENERAL_FORMAT));
        return eventCenterListVo;
    }

    private void fillBaseInfoAndSort(List<EventCenterListVo> eventCenterListVos, EventCenterParamDto paramDto) {
        Map<Long, String> carId2EntName = getCarId2EntName(paramDto.getCars(), eventCenterListVos);
        Map<Long, RemoteCarResDto> carId2Car = paramDto.getCars().stream().collect(Collectors.toMap(RemoteCarResDto::getCarId, Function.identity()));
        eventCenterListVos.forEach(v -> {
            v.setUserName(carId2EntName.get(v.getCarId()));
            v.setRiskLevel(riskLevelConfig.getRiskLevelByAlarmType(v.getAlarmType()));
            v.setMachineName(carId2Car.get(v.getCarId()).getMachineName());
            v.setImei(carId2Car.get(v.getCarId()).getImei());
            Point point = calibrateService.calibrateOffSet(Double.parseDouble(v.getLon()), Double.parseDouble(v.getLat()), paramDto.getMapType());
            v.setLonc(point.getX().toString());
            v.setLatc(point.getY().toString());
        });
        eventCenterListVos.sort((o1, o2) -> o2.getAlarmTime().compareTo(o1.getAlarmTime()));
    }

    private Map<Integer, Integer> countByRiskLevel(List<RemoteCarResDto> cars, Integer timeZoneSecond) {
        if (CollectionUtils.isEmpty(cars)) {
            return Collections.emptyMap();
        }

        // 获取用户当前时间
        String nowLocalTime = DateTimeUtil.getLocalNowTime(timeZoneSecond);
        // 获取用户当天开始时间、结束时间
        String nowLocalDate = nowLocalTime.substring(0, 10);
        String beginLocalTime = nowLocalDate + " 00:00:00";
        String endLocalTime = nowLocalDate + " 23:59:59";
        // 转换到UTC0
        String beginUtc0Time = DateTimeUtil.convertLocalTimeToUTC0(beginLocalTime, timeZoneSecond);
        String endUtc0Time = DateTimeUtil.convertLocalTimeToUTC0(endLocalTime, timeZoneSecond);

        List<Long> carIds = cars.stream().map(RemoteCarResDto::getCarId).collect(Collectors.toList());
        RemoteVideoMachineAlarmReq queryReq = new RemoteVideoMachineAlarmReq();
        queryReq.setCarIds(carIds);
        queryReq.setStartTime(beginUtc0Time);
        queryReq.setEndTime(endUtc0Time);
        Map<Integer, Integer> alarmType2Count = videoMachineAlarmDao.countGroupByAlarmType(carIds, beginUtc0Time, endUtc0Time).stream()
                .collect(Collectors.toMap(RemoteAlarmCountStatDto::getAlarmType, RemoteAlarmCountStatDto::getCount));

        // convert to riskLevel2Count
        return alarmType2Count.entrySet().stream()
                .collect(Collectors.groupingBy(
                        v -> riskLevelConfig.getRiskLevelByAlarmType(v.getKey()), Collectors.summingInt(Map.Entry::getValue)
                ));
    }

    private String getCarIds(EventCenterReqDto reqDto, TokenUser user) {
        List<Long> allCarIds = new ArrayList<>();
        if (user.getUserType().equals(UserConstant.USER_TYPE_CAR)) {
            allCarIds.add(user.getUserId());
        }

        //是否是具体的设备
        if (StringUtils.isNotEmpty(reqDto.getCarId())) {
            allCarIds.addAll(StringUtil.getList(reqDto.getCarId(), ",", Long.class));
        }

        // 版本检查
        if (!remoteCarFunctionService.checkEntVersionCar(SaasFunctionIdConstant.SAAS_FUNCTION_EVENT_CENTER,
                reqDto.getTargetObjectId(),
                reqDto.getSubFlag() != null && reqDto.getSubFlag() ? 1 : 0, null).getData()) {
            throw new BaseException(ErrorTranslateCode.VERSION_NOT_SUPPORT);
        }

        // 补充版本标记
        List<Long> versionIds = versionService.getVersionIdListByFunctionId(SaasFunctionIdConstant.SAAS_FUNCTION_EVENT_CENTER);
        if (CollectionUtils.isEmpty(versionIds)) {
            throw new BaseException(ErrorTranslateCode.VERSION_NOT_SUPPORT);
        }
        reqDto.setVersionIds(versionIds);
        if (reqDto.getObjectType().equals(ObjectTypeEnum.ORGANIZATION.getType())) {
            // 组织用户，需要查询parentLink
            RemoteEnterprise enterprise = remoteEnterpriseService.getEnterpriseByEntId(reqDto.getTargetObjectId()).getData();
            Assert.notNull(enterprise, DetailedErrorType.DATA_NOT_EXISTS);
            reqDto.setEntId(enterprise.getEntId());
            reqDto.setParentLink(enterprise.getParentLink());
        }

        String collectToString = StringUtil.getCollectToString(allCarIds);
        reqDto.setCarIds(collectToString);
        return collectToString;
    }

    private List<Long> getCarIdsJoin(Boolean includeSub, TokenUser user) {
        List<RemoteCarResDto> carsFeign = new ArrayList<>();
        if (UserUtils.singleDevice(user)) {
            carsFeign.add(remoteCarService.getByCarIdFeign(user.getUserId()).getData());
        } else {
            carsFeign = remoteCarService.getAllVideoCars(buildRemoteCarsByUserReqDto(includeSub, user.getEntId())).getData();
        }
        if (CollectionUtils.isEmpty(carsFeign)) {
            return Collections.emptyList();
        }
        return carsFeign.stream().map(RemoteCarResDto::getCarId).collect(Collectors.toList());
    }

    private String getExportPageListExcelHead(String lang) {
        List<Integer> transCodes = Lists.newArrayList(
                TabelHeadersTranscodeConstant.EVENT_NAME,
                TabelHeadersTranscodeConstant.DEVICE_NAME,
                TabelHeadersTranscodeConstant.STATE,
                TabelHeadersTranscodeConstant.RISK_LEVEL,
                TabelHeadersTranscodeConstant.ENT_NAME,
                TabelHeadersTranscodeConstant.PICTURE,
                TabelHeadersTranscodeConstant.VIDEO,
                TabelHeadersTranscodeConstant.LOCATION,
                TabelHeadersTranscodeConstant.TIME
        );
        RemoteGetLanguageByCodeReqDto transReq = RemoteGetLanguageByCodeReqDto.builder().lang(lang).codes(transCodes).build();
        Map<Integer, String> transMap = remoteLanguageTransService.getLanguageByCodes(transReq).getData()
                .stream()
                .collect(Collectors.toMap(LanguageTransVo::getCode, LanguageTransVo::getTrans, (a, b) -> a));
        return transCodes.stream()
                .map(transMap::get)
                .collect(Collectors.joining("#"));
    }

    @AllArgsConstructor
    private class AlarmDetailExportTask implements Runnable {

        private String lang;
        private TokenUser user;
        private AlarmDetailExportTaskEntity taskEntity;
        private EventCenterQueryReq req;

        @Override
        public void run() {
            try {
                RemoteVideoMachineAlarmReq remoteAlarmReq = new RemoteVideoMachineAlarmReq();
                BeanUtils.copyProperties(req, remoteAlarmReq);
                VideoMachineAlarm alarmEntity = videoMachineAlarmDao.getByCarIdAndAlarmId(req);
                EventCenterDetailExportVo exportVo = buildEventCenterDetailExportVo(lang, user, taskEntity, alarmEntity, req);

                long currentTimeMillis = System.currentTimeMillis();
                String localFilePath = AlarmDetailExportConstant.LOCAL_FILE_PATH_PREFIX + currentTimeMillis + "/" + alarmEntity.getAlarmId() + "/";
                File excel = new File(localFilePath + AlarmDetailExportConstant.EXCEL);

                if (!excel.exists()) {
                    excel.getParentFile().mkdirs();
                    excel.createNewFile();
                }

                // 写Excel
                Map<Integer, String> transMap = getTransMap(lang, TabelHeadersTranscodeConstant.OVERVIEW, TabelHeadersTranscodeConstant.LOG_RECORD);
                String speedUnit = remoteUserPerfenceService.getUserSpeedUnit(user.getUserId(), FkIdType.fromUserType(user.getUserType())).getData();
                ExportExcelUtils.exportMultiSheetExcelByList(Files.newOutputStream(excel.toPath()),
                        Lists.newArrayList(exportVo.getExcelHead(), getLogRecordingExcelHead(lang) ),
                        Lists.newArrayList(getOverviewExcelData(exportVo, lang, speedUnit), exportVo.getLogRecordingExcelData()),
                        Lists.newArrayList(transMap.get(TabelHeadersTranscodeConstant.OVERVIEW), transMap.get(TabelHeadersTranscodeConstant.LOG_RECORD))
                );

                // 下载附件
                List<RemoteAttachmentDto> attachmentDtos = remoteAttachmentService.getByAttachBatchId(
                        RemoteAttachmentReqDto.builder().attachmentBatchId(alarmEntity.getAttachmentBatchId()).build()
                ).getData().getRemoteAttachmentDto();
                downloadFile2Local(attachmentDtos, localFilePath);

                // 创建压缩包
                LanguageTransVo languageTransVo = remoteLanguageTransService.getLanguageByCode(
                        RemoteGetLanguageByCodeReqDto.builder().lang(lang).codes(Lists.newArrayList(VideoAlarmTypeEnum.getTransCodeByAlarmType(alarmEntity.getAlarmType()))).build()
                ).getData();
                String resultZipFileName = languageTransVo.getTrans()
                        + taskEntity.getMachineName() + "-" + currentTimeMillis
                        + AlarmDetailExportConstant.ZIP_SUFFIX;
                File resultFile = new File(localFilePath + resultZipFileName);
                ZipUtils.toZip(Lists.newArrayList(new File(localFilePath).listFiles()), Files.newOutputStream(resultFile.toPath()));

                // 上传压缩包
                String downloadUrl = AliOSSUtil.upload(Files.newInputStream(resultFile.toPath()),
                        AlarmDetailExportConstant.ALI_FILE_PATH_PREFIX + resultZipFileName);

                // 更新任务结果
                taskEntity.setDownloadUrl(downloadUrl);
                alarmDetailExportTaskDao.updateSuccess(taskEntity);
            } catch (Exception e) {
                alarmDetailExportTaskDao.updateFailed(taskEntity);
                log.error("AlarmDetailExportTask failed, taskEntity: {}, caused by", taskEntity, e);
            }
        }

        /**
         * 下载附件到本地（分阿里云OSS和MINIO）
         */
        private void downloadFile2Local(List<RemoteAttachmentDto> attachmentDtos, String localFilePath) {
            List<String> aliAttachmentUrls = AttachmentUtils.getAliPictureAndVideoPath(attachmentDtos);
            if (CollectionUtils.isNotEmpty(aliAttachmentUrls)) {
                aliAttachmentUrls.forEach(v -> {
                    String attachmentFileName = StringUtils.substring(v, StringUtils.lastIndexOf(v, "/") + 1);
                    AliOSSUtil.downloadFile(v, localFilePath + attachmentFileName);
                });
            }
            List<String> minioAttachmentUrls = AttachmentUtils.getMinioPictureAndVideoPath(attachmentDtos);
            if (CollectionUtils.isNotEmpty(minioAttachmentUrls)) {
                minioAttachmentUrls.forEach(v -> {
                    int index = StringUtils.indexOf(v, "/");
                    String bucketName = StringUtils.substring(v, 0, index);
                    String fileName = StringUtils.substring(v, index + 1);
                    String localFileName = StringUtils.substring(v, StringUtils.lastIndexOf(v, "/") + 1);
                    int byteLength = 0;
                    try {
                        byte[] attachmentData = remoteMinioService.getObjectByte(fileName, bucketName).getData();
                        byteLength = attachmentData.length;
                        FileUtil.byteToFile(attachmentData, localFilePath + localFileName);
                    } catch (Exception e) {
                        log.error("从MINIO下载文件到本地失败，fileName：{}，bucketName：{}, byteLength：{}, caused by ", fileName, bucketName, byteLength, e);
                    }
                });
            }
        }

        private Map<Integer, String> getTransMap(String lang, Integer... transCodes) {
            return remoteLanguageTransService.getLanguageByCodes(RemoteGetLanguageByCodeReqDto.builder()
                            .lang(lang)
                            .codes(Lists.newArrayList(transCodes))
                            .build())
                    .getData()
                    .stream()
                    .collect(Collectors.toMap(LanguageTransVo::getCode, LanguageTransVo::getTrans, (a, b) -> a));
        }

        private String getLogRecordingExcelHead(String lang) {
            List<Integer> transCodes = Lists.newArrayList(
                    TabelHeadersTranscodeConstant.TIME,
                    TabelHeadersTranscodeConstant.NODE,
                    TabelHeadersTranscodeConstant.CONTENT
            );
            RemoteGetLanguageByCodeReqDto transReq = RemoteGetLanguageByCodeReqDto.builder().lang(lang).codes(transCodes).build();
            Map<Integer, String> transMap = remoteLanguageTransService.getLanguageByCodes(transReq).getData()
                    .stream()
                    .collect(Collectors.toMap(LanguageTransVo::getCode, LanguageTransVo::getTrans, (a, b) -> a));
            return transCodes.stream()
                    .map(transMap::get)
                    .collect(Collectors.joining("#"));
        }

        private List<List<String>> getOverviewExcelData(EventCenterDetailExportVo exportVo, String lang, String speedUnit) {
            List<Integer> transCodes = Lists.newArrayList(
                    TabelHeadersTranscodeConstant.STATE,
                    TabelHeadersTranscodeConstant.DEVICE_NAME,
                    TabelHeadersTranscodeConstant.MACHINE_TYPE,
                    TabelHeadersTranscodeConstant.SPEED,
                    TabelHeadersTranscodeConstant.TIME,
                    TabelHeadersTranscodeConstant.LOCATION
            );
            RemoteGetLanguageByCodeReqDto transReq = RemoteGetLanguageByCodeReqDto.builder().lang(lang).codes(transCodes).build();
            Map<Integer, String> transMap = remoteLanguageTransService.getLanguageByCodes(transReq).getData()
                    .stream()
                    .collect(Collectors.toMap(LanguageTransVo::getCode, LanguageTransVo::getTrans, (a, b) -> a));

            return (List) Lists.newArrayList(
                    Lists.newArrayList(transMap.get(TabelHeadersTranscodeConstant.STATE), exportVo.getHandleStatus()),
                    Lists.newArrayList(transMap.get(TabelHeadersTranscodeConstant.DEVICE_NAME), exportVo.getMachineName()),
                    Lists.newArrayList(transMap.get(TabelHeadersTranscodeConstant.MACHINE_TYPE), exportVo.getMachineTypeName()),
                    Lists.newArrayList(transMap.get(TabelHeadersTranscodeConstant.SPEED) + "(" + speedUnit + ")", exportVo.getSpeed().toString()),
                    Lists.newArrayList(transMap.get(TabelHeadersTranscodeConstant.TIME), exportVo.getAlarmTime()),
                    Lists.newArrayList(transMap.get(TabelHeadersTranscodeConstant.LOCATION), exportVo.getLocation())
            );
        }

        private EventCenterDetailExportVo buildEventCenterDetailExportVo(String lang,
                                                                         TokenUser user,
                                                                         AlarmDetailExportTaskEntity taskEntity,
                                                                         VideoMachineAlarm alarmEntity,
                                                                         EventCenterQueryReq req) {
            JsonResult<RemoteCarResDto> carFeign = remoteCarService.getByCarIdFeign(alarmEntity.getCarId());
            JsonResult<RemoteMachineTypeResDto> machineTypeDtoFeign = remoteMachineTypeService.getByIdWithoutBuzType(carFeign.getData().getMachineType());
            List<VideoMachineAlarmLog> logEntities = videoMachineAlarmLogDao.getByCarIdAndAlarmId(req.getCarId(), req.getAlarmId());
            Point point = calibrateService.calibrateOffSet(alarmEntity.getLon(), alarmEntity.getLat(), req.getMapType());
            String speedUnit = remoteUserPerfenceService.getUserSpeedUnit(user.getUserId(), FkIdType.fromUserType(user.getUserType())).getData();
            String speed = getSpeed(alarmEntity);
            Map<Integer, String> transMap = getTransMap(lang, alarmEntity, logEntities);

            return EventCenterDetailExportVo.builder()
                    .title(transMap.get(VideoAlarmTypeEnum.getTransCodeByAlarmType(alarmEntity.getAlarmType()))
                            + "-" + taskEntity.getMachineName()
                            + "-" + org.apache.commons.lang.StringUtils.replaceEach(
                            DateTimeUtil.converUtC0ToLoaclTime(taskEntity.getExportTime(), user.getTimeZone()),
                            new String[]{":", "-", " "},
                            new String[]{"", "", ""}))
                    .handleStatus(transMap.get(AlarmEventHandleStatusEnum.getTransCodeByHandleStatus(alarmEntity.getHandleStatus())))
                    .machineName(taskEntity.getMachineName())
                    .machineTypeName(machineTypeDtoFeign.getData().getMachineTypeName())
                    .speed(speed)
                    .alarmTime(DateTimeUtil.converUtC0ToLoaclTime(
                            DateFormatUtils.format(alarmEntity.getAlarmTime(), DateTimeUtil.GENERAL_FORMAT),
                            user.getTimeZone())
                    )
                    .location(buildLocation(point.getY().toString(), point.getX().toString()))
                    .logs(logEntities.stream()
                            .map(v -> EventCenterDetailExportVo.EventCenterDetailLogExportVo
                                    .builder()
                                    .time(DateTimeUtil.converUtC0ToLoaclTime(
                                            DateFormatUtils.format(v.getCreateTime(), DateTimeUtil.GENERAL_FORMAT),
                                            user.getTimeZone())
                                    )
                                    .logTypeName(transMap.get(AlarmEventHandleLogTypeEnum.getTransCodeByType(v.getLogType())))
                                    .content(getContent(lang, v, buildParamMap(speedUnit, speed)))
                                    .build())
                            .collect(Collectors.toList()))
                    .build();
        }

        private Map<Integer, String> getTransMap(String lang, VideoMachineAlarm alarmEntity, List<VideoMachineAlarmLog> logEntities) {
            List<Integer> transCodes = Lists.newArrayList(
                    VideoAlarmTypeEnum.getTransCodeByAlarmType(alarmEntity.getAlarmType()),
                    AlarmEventHandleStatusEnum.getTransCodeByHandleStatus(alarmEntity.getHandleStatus())
            );
            List<Integer> logTypeTransCodes = logEntities.stream().map(v -> AlarmEventHandleLogTypeEnum.getTransCodeByType(v.getLogType())).collect(Collectors.toList());
            transCodes.addAll(logTypeTransCodes);
            return remoteLanguageTransService.getLanguageByCodes(RemoteGetLanguageByCodeReqDto.builder().lang(lang).codes(transCodes).build()).getData()
                    .stream()
                    .collect(Collectors.toMap(LanguageTransVo::getCode, LanguageTransVo::getTrans, (a, b) -> a));
        }

        private Map<String, String> buildParamMap(String speedUnit, String speed) {
            Map<String, String> param = new HashMap<>();
            param.put(GenerateEventLogConvertServiceImpl.SPEED_UNIT, speedUnit);
            param.put(GenerateEventLogConvertServiceImpl.SPEED, speed);
            return param;
        }

        private String getSpeed(VideoMachineAlarm alarmDto) {
            String speed = alarmDto.getSpeed().toString();
            String speedUnit = remoteUserPerfenceService.getUserSpeedUnit(user.getUserId(), FkIdType.fromUserType(user.getUserType())).getData();
            if (MileageConstant.MILE_PER_HOUR.equals(speedUnit)) {
                speed = MileageConvertUtils.kmh2Mph(new BigDecimal(alarmDto.getSpeed())).getSpeed().toString();
            }
            return speed;
        }

        /**
         * 策略模式获取日志详情
         */
        private String getContent(String lang, VideoMachineAlarmLog logDto, Map<String, String> paramMap) {
            String convertServiceName = AlarmEventHandleLogTypeEnum.getConvertServiceByType(logDto.getLogType());
            if (StringUtils.isBlank(convertServiceName)) {
                return StringUtils.EMPTY;
            }
            AbstractEventHandleLogConvertService convertService = (AbstractEventHandleLogConvertService) applicationContext.getBean(convertServiceName);
            return convertService.convert(lang, paramMap, logDto.getContent());
        }
    }

}