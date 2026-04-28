//package com.swd.ljdw.location.service.impl;
//
//import com.alibaba.fastjson.JSON;
//import com.alibaba.fastjson.JSONObject;
//import com.swd.ljdw.commons.constant.MqMsgIdConstant;
//import com.swd.ljdw.location.entity.dto.position.PoisitionArchiveDto;
//import com.swd.ljdw.location.entity.po.PositionArchive;
//import com.swd.ljdw.location.service.PositionArchiveService;
//import com.swd.ljdw.location.service.PositionJobService;
//import lombok.extern.slf4j.Slf4j;
//import org.springframework.amqp.core.Message;
//import org.springframework.amqp.core.MessageListener;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.stereotype.Service;
//
//import java.util.List;
//
///**
// * 处理归档数据
// *
// * @author: saiuna
// * @Date: 2021/1/18  10:50
// */
//@Service(QueueListenterPositionArchive.BEAN_NAME)
//@Slf4j
//public class QueueListenterPositionArchive implements MessageListener {
//
//    public static final String BEAN_NAME = "queueListenerPositionArchive";
////
////    @Autowired
////    private ExpireService expireService;
//
//    @Autowired
//    private PositionArchiveService positionArchiveService;
//    @Autowired
//    private PositionJobService positionJobService;
//
//
//    @Override
//    public void onMessage(Message msg) {
//        String respMsg = "";
//        try {
//            respMsg = new String(msg.getBody(), "UTF-8");
//            JSONObject object = JSON.parseObject(respMsg);
//            int msgId = object.getIntValue("msgId");
//            if (MqMsgIdConstant.ID_HANDLE_CAR_ARCHIVE_DATA == msgId) {
//                PoisitionArchiveDto poisitionArchiveDto = JSONObject.parseObject(object.getString("data"), PoisitionArchiveDto.class);
//                log.info("{}, 处理设备-archive数据,imei={},日期 = {}", Thread.currentThread().getName(), poisitionArchiveDto.getImei(), poisitionArchiveDto.getYesterday());
//                positionJobService.queryCalcPosition(poisitionArchiveDto);
//                return;
//            }
//            if (MqMsgIdConstant.ID_INSERT_BATCH_ARCHIVE_DATA == msgId) {
//                log.info(" 批量插入归档数据, List<PositionArchive> ==> {}", respMsg);
//                List<PositionArchive> positionArchives = JSONObject.parseArray(object.getString("data"), PositionArchive.class);
//                positionArchiveService.insertBatch(positionArchives);
//                log.info("队列处理激活消息1条 == > 批量插入归档数据");
//                return;
//            }
//            // 补充缺漏的里程归档数据，仅用于修复使用
//            if (MqMsgIdConstant.ID_FIX_CAR_ARCHIVE_DATA == msgId) {
//                PoisitionArchiveDto poisitionArchiveDto = JSONObject.parseObject(object.getString("data"), PoisitionArchiveDto.class);
//                log.info("{},修复设备里程归档数据,imei={},日期={}", Thread.currentThread().getName(), poisitionArchiveDto.getImei(), poisitionArchiveDto.getYesterday());
//                positionJobService.fixCalcPositionArchive(poisitionArchiveDto);
//                return;
//            }
//        } catch (Exception e) {
//            log.error("poisition_archive_overview队列MQ消费异常，消息内容：" + respMsg, e);
//        }
//    }
//
//
//}