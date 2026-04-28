package com.swd.ljdw.device.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.swd.ljdw.api.pojo.device.RemoteLabelPointHistoryDto;
import com.swd.ljdw.api.pojo.location.position.PositionDto;
import com.swd.ljdw.base.core.exception.BaseException;
import com.swd.ljdw.commons.constant.BatchLimitConstant;
import com.swd.ljdw.commons.constant.PositionEumDef;
import com.swd.ljdw.commons.constant.RedisConstant;
import com.swd.ljdw.commons.enums.ErrorTranslateCode;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.util.DateTimeUtil;
import com.swd.ljdw.commons.constant.LabelConstant;
import com.swd.ljdw.commons.util.ExportExcelUtils;
import com.swd.ljdw.device.convertor.PositionConvertor;
import com.swd.ljdw.device.entity.dto.CarDto;
import com.swd.ljdw.device.entity.dto.CoordinateDto;
import com.swd.ljdw.device.entity.dto.req.TempHumidStatisticsDto;
import com.swd.ljdw.device.entity.pojo.MqMsg;
import com.swd.ljdw.device.entity.pojo.Position;
import com.swd.ljdw.device.entity.pojo.label.Label;
import com.swd.ljdw.device.entity.pojo.label.LabelPointHistory;
import com.swd.ljdw.device.entity.pojo.vo.label.LabelVo;
import com.swd.ljdw.device.entity.pojo.vo.label.TempHumidStatisticsVo;
import com.swd.ljdw.device.entity.pojo.vo.label.TempHumidVo;
import com.swd.ljdw.device.mapper.sharding.LabelPointHistoryMapper;
import com.swd.ljdw.device.service.*;
import com.swd.ljdw.device.service.mq.MQProducer;
import com.swd.ljdw.device.util.*;
import org.apache.commons.collections4.CollectionUtils;
import org.jetbrains.annotations.NotNull;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Service;

import javax.servlet.http.HttpServletResponse;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @author 74023
 * @description 针对表【label_point_history(标签温湿度历史记录)】的数据库操作Service实现
 * @createDate 2024-07-29 18:40:58
 */
@Service
public class LabelPointHistoryServiceImpl extends ServiceImpl<LabelPointHistoryMapper, LabelPointHistory> implements LabelPointHistoryService {

    @Autowired
    private RedisService redisService;
    @Autowired
    private MQProducer mqProducer;
    @Autowired
    private LabelPointHistoryMapper labelPointHistoryMapper;
    @Autowired
    private CarService carService;
    @Autowired
    private CalibrateService calibrateService;
    @Autowired
    private ExcelHeaderBuilderService excelHeaderBuilderService;

    @Autowired
    private ThreadPoolTaskExecutor monitorThreadPool;
    

    @Override
    public void saveOrUpdatePoints(String tagId, List<LabelPointHistory> labelPointHistoryList) {
        if (CollUtil.isEmpty(labelPointHistoryList)) {
            LogUtil.info("labelPointHistoryList is empty");
            return;
        }
        String redisKey = RedisConstant.LABEL_HEAD + tagId;
        String prePoint = redisService.get(redisKey, RedisConstant.LABEL_POINT);
        String prePointDt = prePoint == null ? null : JSON.parseObject(prePoint, LabelPointHistory.class).getPointDt();
        LabelPointHistory newPoint = labelPointHistoryList.get(labelPointHistoryList.size() - 1);
        // 储存最新点位至缓存
        for (LabelPointHistory labelPointHistory : labelPointHistoryList) {
            this.sendToInsertPoint(labelPointHistory);
            // 如果当前点位时间大于预点位时间，则更新预点位
            if (DateTimeUtil.getTime(newPoint.getPointDt(), labelPointHistory.getPointDt()) > 0) {
                newPoint = labelPointHistory;
            }
        }
        if (prePoint == null || DateTimeUtil.getTime(prePointDt, newPoint.getPointDt()) > 0) {
            // 如果是最新点位，则保存至redis
            redisService.set(redisKey, RedisConstant.LABEL_POINT, JSON.toJSONString(newPoint));
        }
    }

    @Override
    public void saveOrUpdatePointsBatch(List<RemoteLabelPointHistoryDto> labelPointHistoryList) {
        if (CollUtil.isEmpty(labelPointHistoryList)) {
            LogUtil.info("labelPointHistoryList is empty");
            return;
        }
        // 储存最新点位至缓存
        labelPointHistoryList.forEach(labelPointHistory -> {
            this.sendToInsertPoint(BeanUtil.copyProperties(labelPointHistory, LabelPointHistory.class));
            String redisKey = RedisConstant.LABEL_HEAD + labelPointHistory.getTagId();
            String prePoint = labelPointHistory.getPrePoint();
            if (prePoint == null
                    || DateTimeUtil.diffSeconds(labelPointHistory.getPointDt(), JSON.parseObject(prePoint, LabelPointHistory.class).getPointDt()) > 0) {
                // 如果是最新点位，则保存至redis
                labelPointHistory.setPrePoint(null);
                redisService.set(redisKey, RedisConstant.LABEL_POINT, JSON.toJSONString(labelPointHistory));
            }
        });

    }

    /**
     * 获取最新信息
     *
     * @param labels 子标签数据库id集合
     * @param tagIds 子标签id集合
     */
    @Override
    public List<LabelVo> getNewestMsg(List<String> tagIds, List<Label> labels) {
        if (CollUtil.isEmpty(labels)) {
            return new ArrayList<>();
        }
        LogUtil.info("正在获取{}的最新温湿度和电量信息", tagIds);

        // 从redis批量获取最新point
        Map<String, Map<String, String>> redisPoint = redisService.getByHashIdsSlave(
                labels.stream().map(label -> RedisConstant.LABEL_HEAD + label.getTagId()).collect(Collectors.toList()),
                Collections.singletonList(RedisConstant.LABEL_POINT)
        );

        // 拼接labelVo
        return labels.stream().map(label -> {
            String labelPoint = redisPoint.get(RedisConstant.LABEL_HEAD + label.getTagId()).get(RedisConstant.LABEL_POINT);
            LabelVo labelVo = LabelVo.builder().labelId(label.getLabelId()).tagId(label.getTagId()).tagName(label.getTagName()).build();
            if (labelPoint != null) {
                LabelPointHistory labelPointHistory = JSON.parseObject(labelPoint, LabelPointHistory.class);
                labelVo.setTemperature(labelPointHistory.getTemperature());
                labelVo.setHumidity(labelPointHistory.getHumidity());
                labelVo.setPower(labelPointHistory.getPower());
            }
            return labelVo;
        }).collect(Collectors.toList());
    }



    /**
     * 发送点位插入mq
     * @param labelPointHistory
     */
    private void sendToInsertPoint(LabelPointHistory labelPointHistory) {
        MqMsg mqMsg = new MqMsg();
        mqMsg.setMsgId(LabelConstant.MQ_ID_INSERT_POINT);
        mqMsg.setData(labelPointHistory);
        String msg = JSON.toJSONString(mqMsg);
        try {
            monitorThreadPool.submit(()->this.insertOrUpdate(labelPointHistory));
//            mqProducer.sendDataToGatewayMsgQueue(MqConstant.GATEWAY_LABEL_PATTERN, msg);
//            amqpTemplateGateWayLabel.send(MqConstant.GATEWAY_LABEL_PATTERN, new Message(msg.getBytes(StandardCharsets.UTF_8), new MessageProperties()));
        } catch (Exception e) {
            LogUtil.error("sendToInsertPoint saveOrUpdate error msg:{}", msg, e);
        }
    }

    /**
     * 插入或更新
     *
     * @param labelPointHistory
     */
    @Override
    public void insertOrUpdate(LabelPointHistory labelPointHistory) {
        if (labelPointHistory == null) {
            return;
        }
        labelPointHistoryMapper.saveOrUpdate(labelPointHistory);
    }
    
    @Override
    public TempHumidStatisticsVo position2TempHumid(List<PositionDto> positionDtos, Integer mapType, Long deviceId) {
        List<Position> positions = PositionConvertor.INSTANCE.remoteDtoListToDtoList(positionDtos);
        CarDto car = carService.getByCarId(deviceId);
        if (CollUtil.isEmpty(positions)) {
            TempHumidStatisticsVo tempHumidStatisticsVo = new TempHumidStatisticsVo();
            tempHumidStatisticsVo.setDeviceId(car.getCarId());
            tempHumidStatisticsVo.setDeviceName(car.getMachineName());
            return tempHumidStatisticsVo;
        }
        
        // 构建回参
        List<TempHumidVo> tempHumidVos = new ArrayList<>();
        calibrateService.calPosition(positions, mapType);
        // valueList = tempValueSum，tempValueMax，tempValueMin，humidValueSum，humidValueMax，humidValueMin，flag
        List<Long> valueList = Arrays.asList(0L, -12300L, 12700L, 0L, 0L, 10000L, 0L);
        
        boolean haveTemp = false;
        boolean haveHumid = false;
        
        for (int i = 0; i < positions.size(); i++) {
            // 构建最近的点位
            Position curPosition = positions.get(i);
            String prePointDt = null;
            String nextPointDt = null;
            if (i != 0) {
                prePointDt = positions.get(i - 1).getPointDt();
            }
            if (i != positions.size() - 1) {
                nextPointDt = positions.get(i + 1).getPointDt();
            }
            
            String exData = curPosition.getExData();
            Map<String, String> exDataMap = PositionUtil.exDataString2Map(exData);
            int tempCount = 0;
            
            // 构建新参数
            TempHumidVo tempHumidVo = getTempHumidVoByPosition(curPosition, exDataMap, tempCount);
            tempHumidVos.add(tempHumidVo);
            this.calculateValue(tempHumidVo, valueList, prePointDt, nextPointDt, curPosition.getPointDt());
            if (tempHumidVo.getTempCount() > 0) {
                haveTemp = true;
            }
            if (tempHumidVo.getHumidity() != null) {
                haveHumid = true;
            }
        }
        
        // 构建flag
        if (haveTemp && haveHumid) {
            valueList.set(6, 3L);
        } else if (haveHumid) {
            valueList.set(6, 2L);
        } else if (haveTemp) {
            valueList.set(6, 1L);
        }
        
        return getTempHumidStatisticsVo(tempHumidVos, valueList, car.getCarId(), car.getMachineName());
    }
    
    @Override
    public TempHumidStatisticsVo getTempHumidHis(TempHumidStatisticsDto tempHumidStatisticsDto, Label label, Integer mapType) {
        // 搜索时间段内的温湿度数据
        LambdaQueryWrapper<LabelPointHistory> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(LabelPointHistory::getTagId, label.getTagId());
        wrapper.between(LabelPointHistory::getPointDt, tempHumidStatisticsDto.getStartTime(), tempHumidStatisticsDto.getEndTime());
        wrapper.orderBy(true, true, LabelPointHistory::getPointDt);
        List<LabelPointHistory> labelPointHistories = labelPointHistoryMapper.selectList(wrapper);
        
        if (labelPointHistories.isEmpty()) {
            return new TempHumidStatisticsVo();
        }
        
        // 构造返回参数
        List<TempHumidVo> tempHumidVos = new ArrayList<>();
        // valueList = tempValueSum，tempValueMax，tempValueMin，humidValueSum，humidValueMax，humidValueMin，flag
        List<Long> valueList = Arrays.asList(0L, -12300L, 12700L, 0L, 0L, 10000L, 0L);
        
        Long interval = tempHumidStatisticsDto.getInterval();
        if (interval != null && interval > 0) {
            labelPointHistories = HistoryFilterUtil.timeIntervalFilterFast(labelPointHistories, interval, LabelPointHistory::getPointDt);
        }
        
        boolean haveTemp = false;
        boolean haveHumid = false;
        
        for (int i = 0; i < labelPointHistories.size(); i++) {
            LabelPointHistory curLabelPointHistory = labelPointHistories.get(i);
            String prePointDt = null;
            String nextPointDt = null;
            if (i != 0) {
                prePointDt = labelPointHistories.get(i - 1).getPointDt();
            }
            if (i != labelPointHistories.size() - 1) {
                nextPointDt = labelPointHistories.get(i + 1).getPointDt();
            }
            
            TempHumidVo tempHumidVo = BeanUtil.copyProperties(curLabelPointHistory, TempHumidVo.class);
            int tempCount = this.calTempCount(tempHumidVo);
            tempHumidVo.setTempCount(tempCount);
            this.calculateValue(tempHumidVo, valueList, prePointDt, nextPointDt, curLabelPointHistory.getPointDt());
            if (tempHumidVo.getLat() != null && tempHumidVo.getLon() != null) {
                CoordinateDto coordinate = calibrateService.calCoordinate(tempHumidVo.getLat(), tempHumidVo.getLon(), mapType);
                tempHumidVo.setLatc(coordinate.getLatc());
                tempHumidVo.setLonc(coordinate.getLonc());
            }
            // 去除毫秒值
            tempHumidVo.setPointDt(tempHumidVo.getPointDt().substring(0, 19));
            tempHumidVos.add(tempHumidVo);
            if (tempCount > 0) {
                haveTemp = true;
            }
            if (tempHumidVo.getHumidity() != null) {
                haveHumid = true;
            }
        }
        // 构建flag
        if (haveTemp && haveHumid) {
            valueList.set(6, 3L);
        } else if (haveHumid) {
            valueList.set(6, 2L);
        } else if (haveTemp) {
            valueList.set(6, 1L);
        }
        
        return getTempHumidStatisticsVo(tempHumidVos, valueList, null, null);
    }
    
    /**
     * 温湿度历史记录导出
     *
     * @param data
     * @param user
     * @param tempHumidStatisticsDto
     * @param response
     */
    @Override
    public void getTempHumidHisExport(TempHumidStatisticsVo data, TokenUser user, HttpServletResponse response, TempHumidStatisticsDto tempHumidStatisticsDto) {
        List<TempHumidVo> tempHumidList = data.getTempHumidList();
        String tableHeaders = excelHeaderBuilderService.getTempHumidHisHeaders(user, data, tempHumidStatisticsDto.getStartTime(), tempHumidStatisticsDto.getEndTime());
        List<List<String>> result = new ArrayList<>();
        List<String> items;
        int count = 1;
        for (TempHumidVo tempHumidVo : tempHumidList) {
            items = new ArrayList<>();
            items.add(String.valueOf(count++));
            items.add(tempHumidVo.getTemperature() == null ? "" : integer2Divide100String(tempHumidVo.getTemperature()));
            items.add(tempHumidVo.getTemperature1() == null ? "" : integer2Divide100String(tempHumidVo.getTemperature1()));
            items.add(tempHumidVo.getTemperature2() == null ? "" : integer2Divide100String(tempHumidVo.getTemperature2()));
            items.add(tempHumidVo.getTemperature3() == null ? "" : integer2Divide100String(tempHumidVo.getTemperature3()));
            items.add(tempHumidVo.getHumidity() == null ? "" : integer2Divide100String(tempHumidVo.getHumidity()));
            items.add(DateTimeUtil.convertUtc0ToLocalTime(tempHumidVo.getPointDt(), user.getTimeZone(), user.getTimeScale()));
            items.add(tempHumidVo.getLatc() == null ? "-" : MapUtils.GetURL(user.getLang(), tempHumidVo.getLonc(), tempHumidVo.getLatc()));
            result.add(items);
        }
        if (CollectionUtils.isNotEmpty(result) && result.size() > BatchLimitConstant.MAX_COUNT_10000){
            throw new BaseException(ErrorTranslateCode.EXPORT_LIMIT_10000);
        }
        ExportExcelUtils.exportExcelByList(response, tableHeaders, DateTimeUtil.getNowTimeyyyyMMdd(), result);
    }
    
    private int calTempCount(TempHumidVo tempHumidVo) {
        int tempCount = 0;
        if (tempHumidVo.getTemperature() != null) {
            tempCount++;
        }
        if (tempHumidVo.getTemperature1() != null) {
            tempCount++;
        }
        if (tempHumidVo.getTemperature2() != null) {
            tempCount++;
        }
        if (tempHumidVo.getTemperature3() != null) {
            tempCount++;
        }
        return tempCount;
    }
    
    @NotNull
    private TempHumidVo getTempHumidVoByPosition(Position position, Map<String, String> exDataMap, int tempCount) {
        TempHumidVo tempHumidVo = BeanUtil.copyProperties(position, TempHumidVo.class);
        
        // 温度参数
        if (exDataMap.containsKey(PositionEumDef.Ext_Temperature)) {
            tempHumidVo.setTemperature(this.parseDoubleString2Integer(exDataMap.get(PositionEumDef.Ext_Temperature)));
            tempCount++;
        }
        if (exDataMap.containsKey(PositionEumDef.Ext_Temperature1)) {
            tempHumidVo.setTemperature1(this.parseDoubleString2Integer(exDataMap.get(PositionEumDef.Ext_Temperature1)));
            tempCount++;
        }
        if (exDataMap.containsKey(PositionEumDef.Ext_Temperature2)) {
            tempHumidVo.setTemperature2(this.parseDoubleString2Integer(exDataMap.get(PositionEumDef.Ext_Temperature2)));
            tempCount++;
        }
        if (exDataMap.containsKey(PositionEumDef.Ext_Temperature3)) {
            tempHumidVo.setTemperature3(this.parseDoubleString2Integer(exDataMap.get(PositionEumDef.Ext_Temperature3)));
            tempCount++;
        }
        tempHumidVo.setTempCount(tempCount);
        
        // 湿度参数
        if (exDataMap.containsKey(PositionEumDef.EXT_HUMIDITY)) {
            tempHumidVo.setHumidity(this.parseDoubleString2Integer(exDataMap.get(PositionEumDef.EXT_HUMIDITY)));
        }
        return tempHumidVo;
    }
    /**
     * 将String类型的BigDecimal数据乘100转换为int类型
     *
     * @param value string值
     * @return string转为double后，转换为100倍的int类型
     */
    private Integer parseDoubleString2Integer(String value) {
        BigDecimal bigDecimal = new BigDecimal(value);
        return bigDecimal.multiply(new BigDecimal(100)).intValue();
    }
    
    /**
     * 计算过程值
     *
     * @param tempHumidVo
     * @param valueList   tempValueSum, tempValueMax, tempValueMin, humidValueSum, humidValueMax, humidValueMin
     * @param prePointDt
     * @param nextPointDt
     * @param curPointDt
     */
    private void calculateValue(TempHumidVo tempHumidVo, List<Long> valueList, String prePointDt, String nextPointDt, String curPointDt) {
        Integer curTemp = tempHumidVo.getTemperature();
        Integer curHumid = tempHumidVo.getHumidity();
        
        // 获取时间差（s）
        long preTime = prePointDt == null ? 0 : DateTimeUtil.getTime(prePointDt, curPointDt) / 2;
        long nextTime = nextPointDt == null ? 0 : DateTimeUtil.getTime(curPointDt, nextPointDt) / 2;
        
        if (curTemp != null) {
            this.calculateValue(valueList, 0, curTemp, preTime + nextTime);
        }
        if (curHumid != null) {
            this.calculateValue(valueList, 3, curHumid, preTime + nextTime);
        }
    }
    
    private void calculateValue(List<Long> valueList, int startIndex, int curValue, long duration) {
        long valueSum = valueList.get(startIndex);
        long valueMax = valueList.get(startIndex + 1);
        long valueMin = valueList.get(startIndex + 2);
        
        if (curValue > valueMax) {
            valueMax = curValue;
        }
        if (curValue < valueMin) {
            valueMin = curValue;
        }
        // 总数 = 前总数 + 当前值 * 时间差
        valueList.set(startIndex, valueSum + curValue * duration);
        valueList.set(startIndex + 1, valueMax);
        valueList.set(startIndex + 2, valueMin);
    }
    
    private TempHumidStatisticsVo getTempHumidStatisticsVo(List<TempHumidVo> tempHumidVos, List<Long> valueList, Long carId, String machineName) {
        long duration = tempHumidVos.isEmpty() || tempHumidVos.size() == 1
                ? 1 : DateTimeUtil.getTime(tempHumidVos.get(0).getPointDt(), tempHumidVos.get(tempHumidVos.size() - 1).getPointDt());
        return TempHumidStatisticsVo.builder()
                .tempHumidList(tempHumidVos)
                .tempAvg((int) (valueList.get(0) / duration))
                .tempMax(valueList.get(1).intValue())
                .tempMin(valueList.get(2).intValue())
                .humidAvg((int) (valueList.get(3) / duration))
                .humidMax(valueList.get(4).intValue())
                .humidMin(valueList.get(5).intValue())
                .flag(valueList.get(6).intValue())
                .deviceId(carId)
                .deviceName(machineName)
                .build();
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




