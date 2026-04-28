package com.swd.ljdw.alarm.service.impl;

import cn.hutool.core.collection.CollUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.swd.ljdw.alarm.constant.traslate.TempHumidAlarmParamTranslate;
import com.swd.ljdw.alarm.convertor.TempHumidAlarmConvertor;
import com.swd.ljdw.alarm.entity.dto.mid.Coordinate;
import com.swd.ljdw.alarm.entity.dto.mq.LabelPointHistoryDto;
import com.swd.ljdw.alarm.entity.dto.mq.PositionDto;
import com.swd.ljdw.alarm.entity.dto.req.AlarmDetailDto;
import com.swd.ljdw.alarm.entity.dto.req.TempHumidAlarmDetailDto;
import com.swd.ljdw.alarm.entity.dto.req.TempHumidAlarmDto;
import com.swd.ljdw.alarm.entity.dto.res.*;
import com.swd.ljdw.alarm.entity.po.TemperatureHumidityAlarm;
import com.swd.ljdw.alarm.feign.CarService;
import com.swd.ljdw.alarm.feign.LabelService;
import com.swd.ljdw.alarm.mapper.core.TemperatureHumidityAlarmMapper;
import com.swd.ljdw.alarm.service.*;
import com.swd.ljdw.alarm.util.BeanUtil;
import com.swd.ljdw.api.feign.device.RemoteCarFunctionService;
import com.swd.ljdw.api.feign.user.RemoteEnterpriseService;
import com.swd.ljdw.api.pojo.location.third.CarDto;
import com.swd.ljdw.api.pojo.user.enterprise.RemoteEnterprise;
import com.swd.ljdw.api.pojo.user.userdto.InformationCard;
import com.swd.ljdw.base.core.util.UserContextHolder;
import com.swd.ljdw.commons.constant.*;
import com.swd.ljdw.commons.enums.ErrorTranslateCode;
import com.swd.ljdw.commons.util.ExportExcelUtils;
import com.swd.ljdw.alarm.util.MapUtils;
import com.swd.ljdw.api.pojo.device.CarGroup;
import com.swd.ljdw.api.pojo.device.RemoteLabelResDto;
import com.swd.ljdw.api.pojo.device.RemoteTemperatureHumidityAlarmDto;
import com.swd.ljdw.base.core.exception.BaseException;
import com.swd.ljdw.commons.enums.DetailedErrorType;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.pojo.translate.ParameterTranslate;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.commons.util.DateTimeUtil;
import com.swd.ljdw.commons.util.JsonResponseUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.servlet.http.HttpServletResponse;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;
import java.util.concurrent.atomic.AtomicReference;
import java.util.stream.Collectors;

/**
 * @author 74023
 * @description 针对表【temperature_humidity_alarm(温湿度报警记录)】的数据库操作Service实现
 * @createDate 2024-07-29 18:42:35
 */
@Slf4j
@Service
public class TemperatureHumidityAlarmServiceImpl extends ServiceImpl<TemperatureHumidityAlarmMapper, TemperatureHumidityAlarm>
        implements TemperatureHumidityAlarmService {

    @Autowired
    private TemperatureHumidityAlarmMapper temperatureHumidityAlarmMapper;

    @Autowired
    private RedisService redisService;

    @Autowired
    private LabelService labelService;
    
    @Autowired
    private CarService carService;
    
    @Autowired
    private ExcelHeaderBuilderService excelHeaderBuilderService;
    
    @Autowired
    private LanguageTransService languageTransService;
    
    @Autowired
    private CalibrateService calibrateService;
    
    @Autowired
    private VersionService versionService;

    @Autowired
    private RemoteCarFunctionService carFunctionService;
    @Autowired
    private RemoteEnterpriseService remoteEnterpriseService;
    
    
    
    /**
     * 保存开始报警
     *
     * @param imei              imei号
     * @param startPointDt      开始时间
     * @param labelPointHistory 子标签数据
     * @param alarmTypeId       报警类型
     * @return 数据库id
     */
    @Override
    public Long saveStartAlarm(String imei, String startPointDt, LabelPointHistoryDto labelPointHistory, int alarmTypeId) {
        // 获取车辆id
        String carId = redisService.get(RedisConstant.TERMINAL_IMEI_HEAD + imei, RedisConstant.REDIS_TER_ID);
        String tagId = labelPointHistory.getTagId();

        RemoteLabelResDto label = labelService.getLabelByTagId(tagId);
        if (label == null) {
            log.error("标签不存在, 子标签id:{}", tagId);
            return null;
        }
        
        // 储存至数据库
        TemperatureHumidityAlarm temperatureHumidityAlarm = TemperatureHumidityAlarm.builder()
                .carId(Long.parseLong(carId))
                .labelId(label.getLabelId())
                .alarmType(alarmTypeId)
                .startTime(startPointDt)
                .endTime(labelPointHistory.getPointDt())
                .duration(DateTimeUtil.diffSeconds(labelPointHistory.getPointDt(), startPointDt))
                .createTime(labelPointHistory.getPointDt())
                .lat(labelPointHistory.getLat())
                .lon(labelPointHistory.getLon())
                .build();
        temperatureHumidityAlarmMapper.insert(temperatureHumidityAlarm);
        return temperatureHumidityAlarm.getId();
    }
    
    /**
     * 保存开始报警
     *
     * @param imei        imei号
     * @param position    位置信息
     * @param alarmTypeId 报警类型
     * @return 数据库id
     */
    @Override
    public Long saveStartAlarm(String imei, PositionDto position, Integer alarmTypeId) {
        // 获取车辆id
        String carId = redisService.get(RedisConstant.TERMINAL_IMEI_HEAD + imei, RedisConstant.REDIS_TER_ID);
        
        // 储存至数据库
        TemperatureHumidityAlarm temperatureHumidityAlarm = TemperatureHumidityAlarm.builder()
                .carId(Long.parseLong(carId))
                .labelId(-1L)
                .alarmType(alarmTypeId)
                .startTime(position.getPointDt())
                .endTime(position.getPointDt())
                .duration(0L)
                .createTime(position.getPointDt())
                .lat(position.getLat())
                .lon(position.getLon())
                .build();
        temperatureHumidityAlarmMapper.insert(temperatureHumidityAlarm);
        return temperatureHumidityAlarm.getId();
    }
    
    /**
     * 保存结束报警
     *
     * @param id         报警表id
     * @param endPointDt 结束时间
     * @return
     */
    @Override
    public void saveEndAlarm(Long id, String endPointDt) {
        TemperatureHumidityAlarm temperatureHumidityAlarm = this.getById(id);
        if (temperatureHumidityAlarm == null) {
            log.error("报警表不存在, id:{}", id);
            return;
        }
        
        // 保存入库
        temperatureHumidityAlarm.setEndTime(endPointDt);
        temperatureHumidityAlarm.setDuration(DateTimeUtil.diffSeconds(endPointDt, temperatureHumidityAlarm.getStartTime()));
        this.updateById(temperatureHumidityAlarm);
    }
    
    /**
     * 获取温湿度报警记录
     *
     * @param tempHumidAlarmDto
     * @param carIds
     * @return
     */
    @Override
    public TempHumidAlarmVo queryTempAndHumidAlarm(TempHumidAlarmDto tempHumidAlarmDto, Long carId) {
        // 组织版本参数
        List<Long> versionIds = versionService.getVersionIdListByFunctionId(SaasFunctionIdConstant.SAAS_FUNCTION_TEMP_HUMID_STATISTICS);
        tempHumidAlarmDto.setVersionIds(versionIds);
        tempHumidAlarmDto.setUtcZero(DateTimeUtil.getUTCNowTime());
        tempHumidAlarmDto.setCarId(carId);
        Page<TemperatureHumidityAlarm> page = new Page<>(tempHumidAlarmDto.getPageIndex(), tempHumidAlarmDto.getPageSize());
        IPage<TemperatureHumidityAlarm> alarmListPage = temperatureHumidityAlarmMapper.selectListJoin(page, tempHumidAlarmDto);
        
        if (alarmListPage.getTotal() == 0) {
            return new TempHumidAlarmVo(0, 0, 0, 0, 0L, 0L, 0L, new ArrayList<>());
        }
        
        List<TemperatureHumidityAlarm> alarmList = alarmListPage.getRecords();
        List<Long> carIds = alarmList.stream().map(TemperatureHumidityAlarm::getCarId).distinct().collect(Collectors.toList());
        
        // 组织返参
        Map<Long, String> machineNameMap = carService.getByCarIds(carIds).stream().collect(Collectors.toMap(CarVo::getCarId, CarVo::getMachineName));
        
        AtomicReference<Integer> totalHighAlarm = new AtomicReference<>(0);
        AtomicReference<Integer> totalLowAlarm = new AtomicReference<>(0);
        AtomicReference<Long> totalHighDuration = new AtomicReference<>(0L);
        AtomicReference<Long> totalLowDuration = new AtomicReference<>(0L);
        
        Map<Long, CarTempHumidAlarm> alarmMap = new HashMap<>();
        Set<Long> labelIdSet = new HashSet<>();
        Set<Long> carIdSet = new HashSet<>();
        
        alarmList.stream().filter(alarm -> alarm.getDuration() != null).forEach(alarm -> {
            if (!alarmMap.containsKey(alarm.getCarId())) {
                alarmMap.put(alarm.getCarId(), new CarTempHumidAlarm(alarm.getCarId().toString(), machineNameMap.get(alarm.getCarId())));
            }
            CarTempHumidAlarm carTempHumidAlarm = alarmMap.get(alarm.getCarId());
            // 汇总数据
            Integer alarmType = alarm.getAlarmType();
            if (AlarmTypeConstant.LABEL_TEMPERATURE_HIGH.equals(alarmType) || AlarmTypeConstant.ALARM_TYPE_TEMPERATURE_HIGH.equals(alarmType)) {
                // 高温数据统计
                carTempHumidAlarm.setHighAlarmCount(carTempHumidAlarm.getHighAlarmCount() + 1);
                carTempHumidAlarm.setHighAlarmDuration(carTempHumidAlarm.getHighAlarmDuration() + alarm.getDuration());
                totalHighAlarm.set(totalHighAlarm.get() + 1);
                totalHighDuration.set(totalHighDuration.get() + alarm.getDuration());
            }
            
            if (AlarmTypeConstant.LABEL_TEMPERATURE_LOW.equals(alarmType) || AlarmTypeConstant.ALARM_TYPE_TEMPERATURE_LOW.equals(alarmType)) {
                // 低温数据统计
                carTempHumidAlarm.setLowAlarmCount(carTempHumidAlarm.getLowAlarmCount() + 1);
                carTempHumidAlarm.setLowAlarmDuration(carTempHumidAlarm.getLowAlarmDuration() + alarm.getDuration());
                totalLowAlarm.set(totalLowAlarm.get() + 1);
                totalLowDuration.set(totalLowDuration.get() + alarm.getDuration());
            }
            
            // 设备统计
            if (alarm.getLabelId() <= 0) {
                carIdSet.add(alarm.getCarId());
            } else {
                labelIdSet.add(alarm.getLabelId());
            }
        });
        
        // 组装数据
        List<CarTempHumidAlarm> carTempHumidAlarms = new ArrayList<>(alarmMap.values());
        // 按carId排序
        carTempHumidAlarms.sort(Comparator.comparing(CarTempHumidAlarm::getCarId));
        Integer pageNo = tempHumidAlarmDto.getPageIndex();
        Integer rowCount = tempHumidAlarmDto.getPageSize();
        if (pageNo != null && rowCount != null) {
            // 分页查询
            carTempHumidAlarms.subList(Math.min((pageNo - 1) * rowCount, carTempHumidAlarms.size()), Math.min(pageNo * rowCount - 1, carTempHumidAlarms.size()));
        }
        return TempHumidAlarmVo.builder()
                .totalMachine(carIdSet.size() + labelIdSet.size())
                .totalAlarm(alarmList.size())
                .totalHighAlarm(totalHighAlarm.get())
                .totalLowAlarm(totalLowAlarm.get())
                .totalAlarmDuration(totalHighDuration.get() + totalLowDuration.get())
                .totalHighDuration(totalHighDuration.get())
                .totalLowDuration(totalLowDuration.get())
                .alarmList(carTempHumidAlarms)
                .build();
    }
    
    /**
     * 导出温湿度报警汇总记录
     *
     * @param user
     * @param tempHumidAlarmDto
     * @param carIds
     * @param response
     */
    @Override
    public void queryTempAndHumidAlarmExport(TokenUser user, TempHumidAlarmDto tempHumidAlarmDto, Long carId, HttpServletResponse response) {
        tempHumidAlarmDto.setPageSize(Integer.MAX_VALUE);
        // 获取基础数据
        List<CarTempHumidAlarm> alarmList = this.queryTempAndHumidAlarm(tempHumidAlarmDto, carId).getAlarmList();
        
        // 获取表头
        String tableHeaders = excelHeaderBuilderService.getTempHumidAlarmHeaders(user, tempHumidAlarmDto.getStartTime(), tempHumidAlarmDto.getEndTime());
        CarGroupVo carGroup = carService.getCarGroupById(tempHumidAlarmDto.getGroupId());
        Map<Integer, String> translate = languageTransService.translate(TranslationTypeEnum.OTHER, ParameterTranslate.TRANS_CODE_LIST, user.getLang());
        String defaultGroupName = translate.get(ParameterTranslate.DEFAULT_GROUP.getTransCode());
        
        List<List<String>> result = new ArrayList<>();
        List<String> items;
        int count = 1;
        for (CarTempHumidAlarm alarm : alarmList) {
            items = new ArrayList<>();
            items.add(String.valueOf(count++));
            items.add(alarm.getMachineName());
            items.add(alarm.getHighAlarmCount().toString());
            items.add(alarm.getHighAlarmDuration() / 60 + "");
            items.add(alarm.getLowAlarmCount().toString());
            items.add(alarm.getLowAlarmDuration() / 60 + "");
            result.add(items);
        }
        if (CollectionUtils.isNotEmpty(result) && result.size() > BatchLimitConstant.MAX_COUNT_10000){
            throw new BaseException(ErrorTranslateCode.EXPORT_LIMIT_10000);
        }
        ExportExcelUtils.exportExcelByList(response, tableHeaders, DateTimeUtil.getNowTimeyyyyMMdd(), result);
    }
    
    /**
     * 获取报警详情
     *
     * @param alarmDetailDto
     * @param mapType
     * @return
     */
    @Override
    public JsonResult<List<CarTempHumidAlarmDetail>> queryAlarmDetail(TempHumidAlarmDetailDto alarmDetailDto, Integer mapType) {
        Integer deviceType = alarmDetailDto.getDeviceType();
        if (alarmDetailDto.getAlarmType() != null) {
            int alarmType = 1;
            if (alarmDetailDto.getDeviceType() == 0) {
                alarmType = alarmDetailDto.getAlarmType() == 1 ? 40 : 45;
            } else if (alarmDetailDto.getDeviceType() == 1) {
                alarmType = alarmDetailDto.getAlarmType() == 1 ? 116 : 117;
            }
            alarmDetailDto.setAlarmType(alarmType);
        }
        
        // 查询报警详情数据库
        LambdaQueryWrapper<TemperatureHumidityAlarm> wrapper = new LambdaQueryWrapper<>();
        wrapper.between(TemperatureHumidityAlarm::getCreateTime, alarmDetailDto.getStartTime(), alarmDetailDto.getEndTime());
        // 根据查询设备类型选择查询条件
        wrapper.eq(deviceType == null, TemperatureHumidityAlarm::getCarId, alarmDetailDto.getDeviceId());
        wrapper.eq(deviceType != null && deviceType == 0, TemperatureHumidityAlarm::getCarId, alarmDetailDto.getDeviceId());
        wrapper.eq(deviceType != null && deviceType == 0, TemperatureHumidityAlarm::getLabelId, -1);
        wrapper.eq(deviceType != null && deviceType == 1, TemperatureHumidityAlarm::getLabelId, alarmDetailDto.getDeviceId());
        wrapper.eq(alarmDetailDto.getAlarmType() != null, TemperatureHumidityAlarm::getAlarmType, alarmDetailDto.getAlarmType());
        wrapper.orderByDesc(TemperatureHumidityAlarm::getCreateTime);
        
        List<TemperatureHumidityAlarm> alarmList;
        Page<TemperatureHumidityAlarm> page = new Page<>(1, 20);
        
        // 校验是否是分页查询
        boolean isPage = alarmDetailDto.getPageIndex() != null && alarmDetailDto.getPageSize() != null;
        if (isPage) {
            page = new Page<>(alarmDetailDto.getPageIndex(), alarmDetailDto.getPageSize());
            Page<TemperatureHumidityAlarm> alarmPage = temperatureHumidityAlarmMapper.selectPage(page, wrapper);
            alarmList = alarmPage.getRecords();
        } else {
            alarmList = temperatureHumidityAlarmMapper.selectList(wrapper);
        }
        
        // 查询不到报警，则直接返回空集合
        if (alarmList.isEmpty()) {
            return JsonResponseUtil.succ(new ArrayList<>(), 0);
        }
        
        List<CarTempHumidAlarmDetail> carTempHumidAlarmDetails = alarmList.stream().map(alarmDetail -> {
            alarmDetail.setStartTime(alarmDetail.getStartTime().substring(0, 19));
            if (alarmDetail.getEndTime() != null) {
                alarmDetail.setEndTime(alarmDetail.getEndTime().substring(0, 19));
            }
            CarTempHumidAlarmDetail alarmDetailVo = BeanUtil.copyToEntity(alarmDetail, CarTempHumidAlarmDetail.class);
            // 检查平均温度
            checkTempAvg(alarmDetail, mapType);
            alarmDetailVo.setTempAvg(alarmDetail.getTemperatureAvg());
            
            // 坐标校准
            Coordinate coordinate = calibrateService.calCoordinate(alarmDetailVo.getLat(), alarmDetailVo.getLon(), mapType);
            alarmDetailVo.setLatc(coordinate.getLatc());
            alarmDetailVo.setLonc(coordinate.getLonc());
            
            // 规整报警类型
            alarmDetailVo.setAlarmType(alarmDetail.getAlarmType() == 116 || alarmDetail.getAlarmType() == 40 ? 1 : 2);
            return alarmDetailVo;
        }).collect(Collectors.toList());
        return JsonResponseUtil.succ(carTempHumidAlarmDetails, isPage ? (int) page.getTotal() : null);
    }

    /**
     * 获取报警详情
     *
     * @param alarmDetailDto
     * @param mapType
     * @return
     */
    @Override
    public JsonResult<List<CarTempHumidAlarmDetail>> checkVersionAndQueryAlarmDetail(TempHumidAlarmDetailDto alarmDetailDto, Integer mapType) {
        // 版本校验  0，主设备；1，子标签
        TokenUser user = UserContextHolder.getCurrentUser().get();
        if (alarmDetailDto.getDeviceType() == 0){
            Long deviceId = alarmDetailDto.getDeviceId();
            if (!carFunctionService.checkCarVersion(deviceId, SaasFunctionIdConstant.SAAS_FUNCTION_TEMP_HUMID_STATISTICS)){
                InformationCard informationCard = remoteEnterpriseService.getServiceInformation(
                        user.getEntId(),
                        ErrorTranslateCode.VERSION_CONTRL_NOT_OR_EXPIRED_APP.getTransCode(),
                        ErrorTranslateCode.VERSION_CONTRL_NOT_SUPPORT_PC.getTransCode()
                ).getData();
                throw new BaseException("10070", "40005", "版本管控", informationCard);
            }
        }
        return this.queryAlarmDetail(alarmDetailDto, mapType);
    }
    
    /**
     * 导出报警详情
     *
     * @param user
     * @param alarmDetailDto
     * @param mapType
     * @param response
     */
    @Override
    public void queryAlarmDetailExport(TokenUser user, TempHumidAlarmDetailDto alarmDetailDto, Integer mapType, HttpServletResponse response) {
        List<CarTempHumidAlarmDetail> alarmDetails = this.queryAlarmDetail(alarmDetailDto, mapType).getData();
        if (CollUtil.isEmpty(alarmDetails)) {
            throw new BaseException(DetailedErrorType.DATA_NOT_EXISTS);
        }
        String machineName = "";
        
        Long deviceId = alarmDetailDto.getDeviceId();
        if (alarmDetailDto.getDeviceType() == 0) {
            // 版本校验  0，主设备；1，子标签
            if (!carFunctionService.checkCarVersion(deviceId, SaasFunctionIdConstant.SAAS_FUNCTION_TEMP_HUMID_STATISTICS)){
                InformationCard informationCard = remoteEnterpriseService.getServiceInformation(
                        user.getEntId(),
                        ErrorTranslateCode.VERSION_CONTRL_NOT_OR_EXPIRED_APP.getTransCode(),
                        ErrorTranslateCode.VERSION_CONTRL_NOT_SUPPORT_PC.getTransCode()
                ).getData();
                throw new BaseException("10070", "40005", "版本管控", informationCard);
            }
            machineName = carService.getByCarId(deviceId).getMachineName();
        } else if (alarmDetailDto.getDeviceType() == 1) {
            machineName = labelService.getLabelById(deviceId).getTagName();
        }
        
        String tableHeaders = excelHeaderBuilderService.getTempHumidAlarmDetailHeaders(user, alarmDetailDto.getStartTime(), alarmDetailDto.getEndTime(), machineName);
        
        Map<Integer, String> translate = languageTransService
                .translate(TranslationTypeEnum.EXPORT, TempHumidAlarmParamTranslate.TRANS_CODE_LIST, user.getLang());
        
        List<List<String>> result = new ArrayList<>();
        List<String> items;
        int count = 1;
        for (CarTempHumidAlarmDetail alarmDetail : alarmDetails) {
            items = new ArrayList<>();
            items.add(String.valueOf(count++));
            items.add(alarmDetail.getTempAvg() == null ? "-" : integer2Divide100String(alarmDetail.getTempAvg()));
            items.add(alarmDetail.getAlarmType() == 1
                    ? translate.get(TempHumidAlarmParamTranslate.OVERTEMPERATURE.getTransCode())
                    : translate.get(TempHumidAlarmParamTranslate.UNDERTEMPERATURE.getTransCode()));
            items.add(alarmDetail.getDuration() == null ? "-" : Long.toString(alarmDetail.getDuration() / 60));
            items.add(DateTimeUtil.convertUtc0ToLocalTime(alarmDetail.getStartTime(), user.getTimeZone(), user.getTimeScale()));
            items.add(alarmDetail.getEndTime() == null ? "-" : DateTimeUtil.convertUtc0ToLocalTime(alarmDetail.getEndTime(), user.getTimeZone(), user.getTimeScale()));
            Coordinate coordinate = calibrateService.calCoordinate(alarmDetail.getLat(), alarmDetail.getLon(), mapType);
            items.add(MapUtils.getURL(user.getLang(), coordinate.getLonc(), coordinate.getLatc()));
            result.add(items);
        }
        
        ExportExcelUtils.exportExcelByList(response, tableHeaders, DateTimeUtil.getNowTimeyyyyMMdd(), result);
    }
    
    /**
     * 检查平均温度
     *
     * @param alarmDetail
     * @param mapType
     */
    private void checkTempAvg(TemperatureHumidityAlarm alarmDetail, Integer mapType) {
        if (alarmDetail.getTemperatureAvg() != null) {
            return;
        }
        if (alarmDetail.getEndTime() == null || alarmDetail.getEndTime().equals(alarmDetail.getStartTime())) {
            alarmDetail.setTemperatureAvg(null);
            return;
        }
        
        RemoteTemperatureHumidityAlarmDto remoteAlarmDetail = carService.checkTempAvg(TempHumidAlarmConvertor.INSTANCE.entityToRemoteDto(alarmDetail), mapType);
        if (remoteAlarmDetail != null) {
            temperatureHumidityAlarmMapper.updateById(TempHumidAlarmConvertor.INSTANCE.remoteDtoToEntity(remoteAlarmDetail));
        }
    }
    
    /**
     * 将int型数据除以100转换为String类型
     *
     * @param value
     * @return
     */
    private String integer2Divide100String(Integer value) {
        return new BigDecimal(value).divide(new BigDecimal(100), 2, RoundingMode.HALF_UP).toString();
    }
}




