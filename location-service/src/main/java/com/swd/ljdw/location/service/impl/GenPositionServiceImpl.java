package com.swd.ljdw.location.service.impl;

import cn.hutool.core.date.DateUtil;
import cn.hutool.core.text.CharSequenceUtil;
import com.alibaba.fastjson.JSONObject;
import com.google.common.base.Splitter;
import com.swd.ljdw.api.pojo.location.business.OverViewMileageReqDto;
import com.swd.ljdw.commons.constant.MqMsgIdConstant;
import com.swd.ljdw.commons.constant.RocketMQConstant;
import com.swd.ljdw.commons.util.DateTimeUtil;
import com.swd.ljdw.location.elasticjob.handler.GenPostitionHandler;
import com.swd.ljdw.location.entity.dto.comsumer.GwPosition;
import com.swd.ljdw.location.entity.dto.comsumer.Terminal;
import com.swd.ljdw.location.entity.po.GenPosition;
import com.swd.ljdw.location.entity.po.Position;
import com.swd.ljdw.location.feign.dto.MqMsg;
import com.swd.ljdw.location.mapper.loc.GenJcwlPositionDao;
import com.swd.ljdw.location.mapper.loc.GenPositionDao;
import com.swd.ljdw.location.mapper.tdengine.PositionTdengineDao;
import com.swd.ljdw.location.service.GenPositionService;
import com.swd.ljdw.location.service.mq.MQProducer;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

/**
 * @Description GenPositionServiceImpl
 * @Author wangyi
 * @Date 2024-12-12
 */
@Service
@Slf4j
public class GenPositionServiceImpl implements GenPositionService {

    @Autowired
    private GenPositionDao genPositionDao;
    @Autowired
    private PositionTdengineDao positionTdengineDao;
    @Autowired
    private GenJcwlPositionDao genJcwlPositionDao;
    
    @Autowired
    private MQProducer mqProducer;

    // 开始的时间，统一按2024-01-01
    private static final String BEGIN_TIME = "2024-01-01";
    private static final String NEXT_TIME = "2024-01-02";
    private static final String BASE_IMEI = "969330009396002";
    
    @Override
    public List<GenPosition> getByTime(String time) {
        return genPositionDao.getByTime(time);
    }
    
    @Override
    public String getBeginTime() {
        return BEGIN_TIME;
    }
    
    @Override
    public String getNextTime() {
        return NEXT_TIME;
    }
    
    /**
     * 批量插入模拟点位数据
     *
     * @param reqDto 入参
     */
    @Override
    public void createPosition(OverViewMileageReqDto reqDto) {
        List<GenPosition> baseList = genPositionDao.getByBaseList(BASE_IMEI);
        List<String> imeis = reqDto.getImeis();
        String startTime = reqDto.getStartTime();
        String endTime = reqDto.getEndTime();
        imeis.forEach(imei -> new Thread(() -> {
            long start = System.currentTimeMillis();
            List<GwPosition> gwPositionList = new ArrayList<>();
            Date startDateTime = DateUtil.parseDateTime(startTime);
            Date endDateTime = DateUtil.parseDateTime(endTime);
            int i = 0;
            while (i < baseList.size()) {
                GenPosition genPosition = baseList.get(i);
                Date utcDate = startDateTime;
                // 构造数据
                genPosition.setImei(imei);
                gwPositionList.add(toMqPos(genPosition, utcDate));
                
                if (gwPositionList.size() >= 1000) {
                    // 发送MQ
                    MqMsg<List<GwPosition>> mqMsg = new MqMsg<>();
                    mqMsg.setMsgId(MqMsgIdConstant.QUEUE_BATCH_POSITION_MSG_ID);
                    mqMsg.setData(gwPositionList);
                    mqProducer.sendOrder(RocketMQConstant.TOPIC_GATEWAY_POSITION, JSONObject.toJSONString(mqMsg), imei);
                    log.info("IMEI={}, 发送生成点位的MQ消息, 消息内容时间{}, 消息数量{}", imei, DateUtil.formatDateTime(utcDate), gwPositionList.size());
                    gwPositionList.clear();
                }
                // 进入下次循环数据
                startDateTime = DateUtil.offsetSecond(startDateTime, 10).toJdkDate();
                if (startDateTime.after(endDateTime)) {
                    break;
                }
                if (i == baseList.size() - 1) {
                    // 从头循环
                    i = 0;
                } else {
                    i++;
                }
            }
            // 补充发送
            if (!gwPositionList.isEmpty()) {
                // 发送MQ
                MqMsg<List<GwPosition>> mqMsg = new MqMsg<>();
                mqMsg.setMsgId(MqMsgIdConstant.QUEUE_BATCH_POSITION_MSG_ID);
                mqMsg.setData(gwPositionList);
                mqProducer.send(RocketMQConstant.TOPIC_GATEWAY_POSITION, JSONObject.toJSONString(mqMsg));
                log.info("IMEI={}, 发送生成点位的MQ消息, 消息内容时间{}, 消息数量{}", imei, DateUtil.formatDateTime(startDateTime), gwPositionList.size());
                gwPositionList.clear();
            }
            long end = System.currentTimeMillis();
            log.info("IMEI={}, 生成点位结束, 总耗时{}ms", imei, end - start);
        }).start());
        
    }
    
    @Override
    public GwPosition toMqPos(GenPosition genPosition, Date utcDate) {
        GwPosition position = new GwPosition();
        String imei = genPosition.getImei();
        String alarm = genPosition.getAlarm();
        Set<Integer> integers = alarmParse(alarm);
        position.setAlarmSet(integers);
        position.setAltitude(position.getAltitude());
        position.setImei(imei);
        Map<String, String> stringStringMap = exDataParse(genPosition.getExData());
        position.setExDataMap(stringStringMap);
        position.setLat(genPosition.getLat());
        position.setLon(genPosition.getLon());
        long nowTimeLong = System.currentTimeMillis();
        position.setLongTime(nowTimeLong); // 防止被过滤
        // 兼容V7pro、V8pro自适应时区字段，别的型号暂时没用到
        position.setOriginalTime(DateTimeUtil.getNowTime(nowTimeLong)); // 防止非空判断异常
        position.setPointDt(DateUtil.formatDateTime(utcDate));
        position.setSpeed(genPosition.getSpeed());
        position.setDir(genPosition.getDir());
        position.setPointType(genPosition.getPointType());
        position.setStatus(genPosition.getStatus());
        return position;
    }

    @Override
    public void insertJcwlGenPosition(String imes) {
        for (String imei : Splitter.on(",").trimResults().omitEmptyStrings().split(imes)) {
            Map<String, Object> param = new HashMap<>();
            param.put("imei", imei);
            // 截至2025-10-17 23:59:59
            String time = "2025-09-30 00:00:00";
            for (int i = 1; i <= 18; i++) {
                param.put("startTime", param.getOrDefault("endTime", "2025-09-30 00:00:00"));
                param.put("endTime", DateTimeUtil.addDays(time, i));
                List<Position> positions = positionTdengineDao.getExDataByImeiAndTime(param);
                if (CollectionUtils.isEmpty(positions)) {
                    log.warn("该imei没有jcwl点位数据，imei：[{}]", imei);
                    continue;
                }

                positions.forEach(v -> {
                    v.setImei(imei);
                    if (Objects.isNull(v.getStatFlag())) {
                        v.setStatFlag("0");
                    }
                });

                Map<String, Object> list = new HashMap<>();
                list.put("list", positions);
                genJcwlPositionDao.insertJcwlBatch(list);
            }
            log.info("插入t_jcwl_gen_position成功，imei：[{}]", imei);
        }
    }

    @Override
    public List<GenPosition> getByStartTimeAndEndTime(String startTime, String endTime) {
        return genJcwlPositionDao.getByStartTimeAndEndTime(startTime, endTime);
    }

    @Override
    public void active(int startOffset, int endOffset) {
        // {"data":{"activeTime":"2025-04-17 10:58:13","imei":"969330009840801"},"msgId":2006,"sendTime":1744858693867}
        for (int i = startOffset; i <= endOffset; i++) {
            Terminal terminal = new Terminal();
            terminal.setImei(String.valueOf(GenPostitionHandler.START_IMEI + i));
            terminal.setActiveTime(DateTimeUtil.getNowTime());
            MqMsg<Terminal> mqMsg = new MqMsg<>();
            mqMsg.setMsgId(2006);
            mqMsg.setData(terminal);
            String msg = JSONObject.toJSONString(mqMsg);
            mqProducer.send(RocketMQConstant.TOPIC_TERMINAL_MSG, msg);
        }
    }

    private Set<Integer> alarmParse(String alarm) {
        Set<Integer> result = new HashSet<>();
        if (CharSequenceUtil.isNotEmpty(alarm)) {
            String[] split = alarm.split(":");
            for (String s : split) {
                if (CharSequenceUtil.isNotEmpty(s)) {
                    String[] split1 = s.split(",");
                    if (CharSequenceUtil.isNotEmpty(split1[0])) {
                        result.add(Integer.parseInt(split1[0]));
                    }
                }
            }
        }
        return result;
    }
    
    private Map<String, String> exDataParse(String exDataStr) {
        if (exDataStr == null) {
            return new HashMap<>();
        }
        
        String[] dataArray = exDataStr.split(";");
        
        Map<String, String> dataMap = new HashMap<>(16);
        for (String kv : dataArray) {
            String[] kvArray = kv.split("=");
            if (kvArray.length == 2) {
                dataMap.put(kvArray[0], kvArray[1]);
            }
        }
        return dataMap;
    }
}
