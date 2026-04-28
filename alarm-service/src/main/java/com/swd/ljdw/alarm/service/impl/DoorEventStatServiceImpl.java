package com.swd.ljdw.alarm.service.impl;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.plugins.pagination.PageDTO;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.google.common.collect.Lists;
import com.swd.ljdw.alarm.entity.DoorEventStat;
import com.swd.ljdw.alarm.entity.dto.mid.Point;
import com.swd.ljdw.alarm.entity.dto.mq.PositionDto;
import com.swd.ljdw.alarm.entity.dto.req.DoorEventStatReq;
import com.swd.ljdw.alarm.entity.dto.res.CarVo;
import com.swd.ljdw.alarm.entity.dto.res.DoorEventStatRes;
import com.swd.ljdw.alarm.feign.CarService;
import com.swd.ljdw.alarm.mapper.core.DoorEventStatMapper;
import com.swd.ljdw.alarm.service.CalibrateService;
import com.swd.ljdw.alarm.service.DoorEventStatService;
import com.swd.ljdw.alarm.service.LanguageTransService;
import com.swd.ljdw.alarm.service.MapService;
import com.swd.ljdw.api.feign.device.RemoteCarBluetoothService;
import com.swd.ljdw.base.core.exception.BaseException;
import com.swd.ljdw.commons.constant.BatchLimitConstant;
import com.swd.ljdw.commons.constant.PlatformConstant;
import com.swd.ljdw.commons.constant.TranslationTypeEnum;
import com.swd.ljdw.commons.enums.BluetoothBizType;
import com.swd.ljdw.commons.enums.ErrorTranslateCode;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.pojo.translate.DoorEventStatTableHeaders;
import com.swd.ljdw.commons.util.DateTimeUtil;
import com.swd.ljdw.commons.util.ExportExcelUtils;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.servlet.http.HttpServletResponse;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;

/**
 * @author lrk
 * @date 2025/11/24
 */
@Service
public class DoorEventStatServiceImpl extends ServiceImpl<DoorEventStatMapper, DoorEventStat> implements DoorEventStatService {

    @Autowired
    private DoorEventStatMapper doorEventStatMapper;

    @Autowired
    private CarService carService;
    @Autowired
    private MapService mapService;
    @Autowired
    private CalibrateService calibrateService;
    @Autowired
    private LanguageTransService languageTransService;
    @Autowired
    private RemoteCarBluetoothService remoteCarBluetoothService;

    @Override
    public void save(PositionDto positionDto, BluetoothBizType bluetoothBizType, Long carId) {
        DoorEventStat doorEventStat = new DoorEventStat();
        doorEventStat.setCarId(carId);
        doorEventStat.setLat(positionDto.getLat());
        doorEventStat.setLon(positionDto.getLon());
        doorEventStat.setDoorOpenTime(DateTimeUtil.StringToDateTime(positionDto.getPointDt()));
        doorEventStat.setDoorContactNumber(BluetoothBizType.DOOR_CONTACT_1.equals(bluetoothBizType) ? 1 : 2);
        String doorName = remoteCarBluetoothService.getNameByCarIdAndBizType(carId, bluetoothBizType);
        doorEventStat.setDoorName(doorName);
        doorEventStatMapper.insert(doorEventStat);
    }

    @Override
    public void updateLastRecord(PositionDto position, BluetoothBizType bluetoothBizType, Long carId) {
        DoorEventStat lastOpenRecord = doorEventStatMapper.selectLastRecord(carId,
                Objects.equals(BluetoothBizType.DOOR_CONTACT_1, bluetoothBizType) ? 1 : 2);
        if (Objects.nonNull(lastOpenRecord)) {
            long diffSeconds = DateTimeUtil.diffSeconds(position.getPointDt(), DateTimeUtil.DateTimeToString(lastOpenRecord.getDoorOpenTime()));
            doorEventStatMapper.updateLastOpenRecord(lastOpenRecord.getId(), diffSeconds, position.getPointDt());
        }
    }

    @Override
    public Page<DoorEventStatRes> pageList(DoorEventStatReq doorEventStatReq) {
        long count = doorEventStatMapper.count(doorEventStatReq);
        if (count <= 0) {
            return new PageDTO<>(doorEventStatReq.getPageIndex(), doorEventStatReq.getPageSize(), 0);
        }

        List<DoorEventStatRes> doorEventStatResList = getDoorEventStatRes(doorEventStatReq);
        return new PageDTO<DoorEventStatRes>(doorEventStatReq.getPageIndex(), doorEventStatReq.getPageSize(), count).setRecords(doorEventStatResList);
    }

    @Override
    public void exportStat(HttpServletResponse response, String lang, DoorEventStatReq doorEventStatReq, TokenUser tokenUser) {
        long count = doorEventStatMapper.count(doorEventStatReq);
        if (count > BatchLimitConstant.MAX_COUNT_10000) {
            throw new BaseException(ErrorTranslateCode.EXPORT_LIMIT_10000);
        }

        List<DoorEventStatRes> doorEventStatResList = listDoorEventStatForExport(doorEventStatReq);
        ExportExcelUtils.exportExcelByList(response, getExcelHeader(lang), getFileName(lang, tokenUser.getTimeZone()),
                getExcelContent(doorEventStatResList, lang, tokenUser.getTimeZone()));
    }

    @Override
    public List<DoorEventStatRes> listDoorEventStat(List<Long> carIds, String startTime, String endTime) {
        DoorEventStatReq doorEventStatReq = new DoorEventStatReq(startTime, endTime, carIds);
        return listDoorEventStatForExport(doorEventStatReq);
    }

    private List<DoorEventStatRes> listDoorEventStatForExport(DoorEventStatReq doorEventStatReq) {
        doorEventStatReq.setPageSize(null);
        doorEventStatReq.setPageIndex(null);
        return getDoorEventStatRes(doorEventStatReq);
    }

    private List<DoorEventStatRes> getDoorEventStatRes(DoorEventStatReq doorEventStatReq) {
        List<DoorEventStat> doorEventStats = doorEventStatMapper.pageList(doorEventStatReq);
        if (CollectionUtils.isEmpty(doorEventStats)) {
            return Collections.emptyList();
        }

        List<Long> carIds = doorEventStats.stream().map(DoorEventStat::getCarId).distinct().collect(Collectors.toList());
        List<CarVo> carVos = carService.getByCarIds(carIds);
        Map<Long, String> carId2MachineName = carVos.stream().collect(Collectors.toMap(CarVo::getCarId, CarVo::getMachineName));
        // 填充设备名称、latc、lonc等
        return doorEventStats.stream().map(v -> {
            DoorEventStatRes doorEventStatRes = new DoorEventStatRes();
            BeanUtils.copyProperties(v, doorEventStatRes);
            doorEventStatRes.setMachineName(carId2MachineName.get(v.getCarId()));
            if (Objects.nonNull(doorEventStatReq.getMapType())) {
                Point point = calibrateService.calibrateOffSet(v.getLon(), v.getLat(), doorEventStatReq.getMapType());
                doorEventStatRes.setLonc(point.getX());
                doorEventStatRes.setLatc(point.getY());
            }
            if (Objects.nonNull(v.getDoorOpenTime())) {
                doorEventStatRes.setDoorOpenTime(DateTimeUtil.dateTimeToString(v.getDoorOpenTime()));
            }
            if (Objects.nonNull(v.getDoorCloseTime())) {
                doorEventStatRes.setDoorCloseTime(DateTimeUtil.dateTimeToString(v.getDoorCloseTime()));
            }
            return doorEventStatRes;
        }).collect(Collectors.toList());
    }

    private List<List<String>> getExcelContent(List<DoorEventStatRes> doorEventStatRes, String lang, Integer timeZoneSecond) {
        AtomicInteger no = new AtomicInteger(1);
        String doorContactTrans = languageTransService.translate(TranslationTypeEnum.OTHER, DoorEventStatTableHeaders.DOOR_CONTACT.getTransCode(), lang);
        return doorEventStatRes.stream()
                .map(v -> {
                    String doorOpenTime = DateTimeUtil.convertUtc0ToLocalTime(v.getDoorOpenTime(), timeZoneSecond);
                    String doorCloseTime = Objects.nonNull(v.getDoorCloseTime()) ? DateTimeUtil.convertUtc0ToLocalTime(v.getDoorCloseTime(), timeZoneSecond) : "-";
                    String doorOpenDuration = Objects.nonNull(v.getDoorOpenDuration()) ? languageTransService.getDateTimeString(Math.toIntExact(v.getDoorOpenDuration()), lang) : "-";
                    String location;
                    if (lang.contains("CN")) {
                        location = PlatformConstant.interiorURL + PlatformConstant.latStr + v.getLat() + "&" + PlatformConstant.lngStr + v.getLon();
                    } else {
                        location = PlatformConstant.foreignURL + v.getLat() + "," + v.getLon();
                    }
                    return Lists.newArrayList(
                            String.valueOf(no.getAndIncrement()),
                            v.getMachineName(),
                            doorContactTrans + v.getDoorContactNumber(),
                            v.getDoorName(),
                            doorOpenTime,
                            doorCloseTime,
                            doorOpenDuration,
                            location
                    );
                }).collect(Collectors.toList());
    }

    private String getFileName(String lang, Integer timeZone) {
        return DateTimeUtil.getLocalNowTime(timeZone) + "_" +
                languageTransService.translate(TranslationTypeEnum.OTHER, DoorEventStatTableHeaders.DOOR_EVENT_STAT.getTransCode(), lang);
    }

    private String getExcelHeader(String lang) {
        Map<Integer, String> translateMap = languageTransService.translate(TranslationTypeEnum.EXPORT, DoorEventStatTableHeaders.CONTENT_HEADER_TRANS_CODE_LIST, lang);
        return DoorEventStatTableHeaders.CONTENT_HEADER_TRANS_CODE_LIST.stream()
                .map(translateMap::get)
                .collect(Collectors.joining("#"));
    }
}
