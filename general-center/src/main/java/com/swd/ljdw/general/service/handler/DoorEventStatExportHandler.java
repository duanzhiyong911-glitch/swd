package com.swd.ljdw.general.service.handler;

import com.google.common.collect.Lists;
import com.swd.ljdw.api.feign.alarm.RemoteDoorContactService;
import com.swd.ljdw.api.pojo.alarm.RemoteDoorEventStatRes;
import com.swd.ljdw.commons.constant.BatchLimitConstant;
import com.swd.ljdw.commons.constant.PlatformConstant;
import com.swd.ljdw.commons.constant.TranslationTypeEnum;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.pojo.translate.DoorEventStatTableHeaders;
import com.swd.ljdw.commons.util.DateTimeUtil;
import com.swd.ljdw.general.constant.ExportTaskConstant;
import com.swd.ljdw.general.entity.pojo.ExportTask;
import com.swd.ljdw.general.entity.pojo.ExportTaskCar;
import com.swd.ljdw.general.service.CalibrateService;
import com.swd.ljdw.general.service.LanguageTransService;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;

/**
 * @author lrk
 * @date 2025/11/26
 */
@Service
public class DoorEventStatExportHandler implements ExportHandler {

    @Autowired
    private LanguageTransService languageTransService;
    @Autowired
    private RemoteDoorContactService remoteDoorContactService;

    @Override
    public int handleExportType() {
        return ExportTaskConstant.ExportType.DOOR_EVENT_STAT;
    }

    @Override
    public ExportHandleResult handleExportTableHeadersAndData(ExportTask exportTask, ExportTaskCar exportTaskCar,
                                                              TokenUser user, List<ExportTaskCar> exportTaskCarList) {
        String startTime = DateTimeUtil.dateTimeToString(exportTask.getExportStartTime());
        String endTime = DateTimeUtil.dateTimeToString(exportTask.getExportEndTime());
        AtomicInteger no = new AtomicInteger(1);
        List<List<String>> resultList = Lists.newArrayList();
        String doorContactTrans = languageTransService.translate(TranslationTypeEnum.OTHER, DoorEventStatTableHeaders.DOOR_CONTACT.getTransCode(), user.getLang());
        for (List<ExportTaskCar> batch : Lists.partition(exportTaskCarList, BatchLimitConstant.MAX_COUNT_500)) {
            List<Long> carIds = batch.stream().map(ExportTaskCar::getCarId).collect(Collectors.toList());
            List<RemoteDoorEventStatRes> remoteDoorEventStatResList = remoteDoorContactService.listDoorEventStat(carIds, startTime, endTime);
            resultList.addAll(convert2String(remoteDoorEventStatResList, user, no, doorContactTrans));
        }
        return new ExportHandleResult(getExcelHeader(user.getLang()), resultList);
    }

    private List<List<String>> convert2String(List<RemoteDoorEventStatRes> remoteDoorEventStatResList, TokenUser user,
                                              AtomicInteger no, String doorContactTrans) {
        if (CollectionUtils.isEmpty(remoteDoorEventStatResList)) {
            return Collections.emptyList();
        }

        return remoteDoorEventStatResList.stream()
                .map(v -> {
                    String doorOpenTime = DateTimeUtil.convertUtc0ToLocalTime(v.getDoorOpenTime(), user.getTimeZone());
                    String doorCloseTime = Objects.nonNull(v.getDoorCloseTime()) ? DateTimeUtil.convertUtc0ToLocalTime(v.getDoorCloseTime(), user.getTimeZone()) : "-";
                    String doorOpenDuration = Objects.nonNull(v.getDoorOpenDuration()) ? languageTransService.getDateTimeString(Math.toIntExact(v.getDoorOpenDuration()), user.getLang()) : "-";
                    String address = null;
                    if (user.getLang().contains("CN")) {
                        address = PlatformConstant.interiorURL + PlatformConstant.latStr + v.getLat() + "&" + PlatformConstant.lngStr + v.getLon();
                    } else {
                        address = PlatformConstant.foreignURL + v.getLat() + "," + v.getLon();
                    }
                    return Lists.newArrayList(
                            String.valueOf(no.getAndIncrement()),
                            v.getMachineName(),
                            doorContactTrans + v.getDoorContactNumber(),
                            v.getDoorName(),
                            doorOpenTime,
                            doorCloseTime,
                            doorOpenDuration,
                            address
                    );
                }).collect(Collectors.toList());
    }

    private String getExcelHeader(String lang) {
        Map<Integer, String> translateMap = languageTransService.translate(TranslationTypeEnum.EXPORT, DoorEventStatTableHeaders.CONTENT_HEADER_TRANS_CODE_LIST, lang);
        return DoorEventStatTableHeaders.CONTENT_HEADER_TRANS_CODE_LIST.stream()
                .map(translateMap::get)
                .collect(Collectors.joining("#"));
    }

}
