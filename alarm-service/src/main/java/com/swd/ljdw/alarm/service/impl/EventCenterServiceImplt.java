//package com.swd.ljdw.alarm.service.impl;
//
//import cn.hutool.json.JSONUtil;
//import com.swd.ljdw.alarm.entity.VideoMachineAlarmLogEntity;
//import com.swd.ljdw.alarm.entity.dto.res.VideoMachineAlarmHandleLogTypeVo;
//import com.swd.ljdw.alarm.mapper.sharding.VideoMachineAlarmDao;
//import com.swd.ljdw.alarm.mapper.sharding.VideoMachineAlarmLogDao;
//import com.swd.ljdw.api.pojo.alarm.RemoteVideoMachineAlarmReq;
//import com.swd.ljdw.commons.enums.VideoAlarmLogTypeEnum;
//import com.swd.ljdw.commons.util.DateTimeUtil;
//import org.apache.commons.lang3.StringUtils;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.stereotype.Service;
//import org.springframework.transaction.annotation.Transactional;
//
//import java.text.SimpleDateFormat;
//import java.util.Date;
//import java.util.List;
//import java.util.stream.Collectors;
//
///**
// * @author lrk
// * @date 2025/5/23
// */
//@Service
//public class EventCenterServiceImplt implements EventCenterServiceTmp {
//
//    @Autowired
//    private VideoMachineAlarmDao videoMachineAlarmDao;
//    @Autowired
//    private VideoMachineAlarmLogDao videoMachineAlarmLogDao;
//
//    @Override
//    @Transactional(rollbackFor = Exception.class)
//    public void handleEvent(RemoteVideoMachineAlarmReq alarmReq) {
//        List<RemoteVideoMachineAlarmReq.AlarmItem> needUpdateHandleTime = alarmReq.getAlarmItems().stream()
//                .filter(item -> StringUtils.isBlank(item.getHandleTime()))
//                .peek(item -> item.setHandleTime(DateTimeUtil.getUTCNowTime()))
//                .collect(Collectors.toList());
//        // 更新 handleTime（仅处理时间为空的）
//        if (!needUpdateHandleTime.isEmpty()) {
//            videoMachineAlarmDao.updateHandleTime(needUpdateHandleTime, needUpdateHandleTime.get(0));
//        }
//        videoMachineAlarmDao.updateEvent(alarmReq);
//        videoMachineAlarmLogDao.batchInsert(buildHandleLogs(alarmReq.getUserName(), alarmReq));
//    }
//
//    private List<VideoMachineAlarmLogEntity> buildHandleLogs(String userName, RemoteVideoMachineAlarmReq alarmReq) {
//        VideoMachineAlarmHandleLogTypeVo videoMachineAlarmHandleLogTypeVo = VideoMachineAlarmHandleLogTypeVo.builder()
//                .userName(userName)
//                .handleResult(alarmReq.getHandleResult())
//                .handleType(alarmReq.getHandleType())
//                .handleRemark(alarmReq.getHandleRemark())
//                .build();
//
//        String utcNowTime = DateTimeUtil.getUTCNowTime();
//        long millisTime = DateTimeUtil.getMillisTime(new SimpleDateFormat(DateTimeUtil.GENERAL_FORMAT), utcNowTime);
//        Date date = new Date(millisTime);
//        return alarmReq.getAlarmItems().stream()
//                .map(v -> VideoMachineAlarmLogEntity.builder()
//                        .alarmId(v.getAlarmId())
//                        .carId(v.getCarId())
//                        .logType(VideoAlarmLogTypeEnum.HANDLE_EVENT.getCode())
//                        .operator(userName)
//                        .createTime(date)
//                        .content(JSONUtil.toJsonStr(videoMachineAlarmHandleLogTypeVo))
//                        .build())
//                .collect(Collectors.toList());
//    }
//
//}
