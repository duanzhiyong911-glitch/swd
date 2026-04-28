package com.swd.ljdw.location.service.impl;

import cn.hutool.core.bean.BeanUtil;
import com.alibaba.fastjson.JSON;
import com.swd.ljdw.api.pojo.device.RemoteLabelListDto;
import com.swd.ljdw.commons.constant.LabelConstant;
import com.swd.ljdw.commons.constant.MachineTypeID;
import com.swd.ljdw.location.consumer.service.TerminalCacheService;
import com.swd.ljdw.location.entity.dto.comsumer.GwPosition;
import com.swd.ljdw.location.entity.dto.comsumer.Terminal;
import com.swd.ljdw.location.entity.dto.label.LabelDto;
import com.swd.ljdw.location.entity.dto.label.LabelPointHistoryDto;
import com.swd.ljdw.location.entity.vo.CarInfoVo;
import com.swd.ljdw.location.feign.dto.MqMsg;
import com.swd.ljdw.location.feign.service.LabelFeignService;
import com.swd.ljdw.location.service.LabelService;
import com.swd.ljdw.location.service.RedisService;
import com.swd.ljdw.location.util.LogUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.*;
import java.util.concurrent.Future;
import java.util.stream.Collectors;

/**
* @author 74023
* @description 针对表【label(温度设备子标签)】的数据库操作Service实现
* @createDate 2024-07-29 17:12:08
*/
@Slf4j
@Service
public class LabelServiceImpl implements LabelService {

    @Autowired
    private RedisService redisService;
    @Autowired
    private TerminalCacheService terminalCacheService;
    @Autowired
    private LabelFeignService labelFeignService;
    @Autowired
    @Qualifier("locationThreadPool")
    private ThreadPoolTaskExecutor threadPoolTaskExecutor;
    
    /**
     * 处理标签exDataMap
     * @param position 当前点位数据
     */
    @Override
    public void processLabelStatus(GwPosition position, CarInfoVo carInfoVo) {
        // 校验是否需要处理标签状态
        if (position == null || !this.effectiveExDataMap(position, carInfoVo)) {
            return;
        }
        String imei = position.getImei();
        Map<String, String> exDataMap = position.getExDataMap();
        String pointDt = exDataMap.get(LabelConstant.EXT_POINT_DATE_BLUETOOTH);
        
        position.setPointDt(pointDt);
        LogUtil.info("imei = {}, 收到蓝牙标签数据: {}", imei, exDataMap);
        
        // 遍历解析子标签数据
        List<LabelPointHistoryDto> labelPointHistoryList = new ArrayList<>();
        List<String> tagIdList = new ArrayList<>();
        this.parseTag(position, tagIdList, labelPointHistoryList);
        LogUtil.info("IMEI = {}, 解析出有效蓝牙标签数据为: {} \n设备绑定标签id为: {}", imei, labelPointHistoryList, tagIdList);
        
        // 异步校验子标签绑定关系
        this.sendGateWayLabelMQ(imei, tagIdList);
        
        // 蓝牙子标签有效数据为空，则不保存标签点位数据
        if (labelPointHistoryList.isEmpty()) {
            return;
        }
        position.setLabelPointHistoryList(labelPointHistoryList);
        threadPoolTaskExecutor.submit(()->{
            try {
                labelFeignService.saveOrUpdatePoints(labelPointHistoryList);
            } catch (Exception e) {
                LogUtil.error("saveOrUpdatePoints error: labelPointHistoryList:{}",JSON.toJSON(labelPointHistoryList), e);
            }
        });

        // 储存蓝牙子标签点位数据
//        labelPointHistoryService.saveOrUpdatePoints(labelPointHistoryList);

    }
    
    /**
     * 发送MQ异步校验子标签绑定关系
     * @param imei
     * @param tagIdList
     */
    private void sendGateWayLabelMQ(String imei, List<String> tagIdList) {
        MqMsg mqMsg = new MqMsg();
        mqMsg.setMsgId(LabelConstant.MQ_ID_CHECK_LABEL_LINK);
        Map<String, Object> params = new HashMap<>();
        params.put("imei", imei);
        params.put("tagIdList", tagIdList);
        mqMsg.setData(params);
        String msg = JSON.toJSONString(mqMsg);
        LogUtil.info("发送MQ消息, 校验子标签绑定关系: {}", msg);
//            amqpTemplateGateWayLabel.send(RabbitBindingConfig.GATEWAY_LABEL_PATTERN
//                    , new Message(msg.getBytes(StandardCharsets.UTF_8), new MessageProperties()));
        threadPoolTaskExecutor.submit(()->{
            try {
                labelFeignService.processLabelLinkStatus(null, null, imei, tagIdList);
            } catch (Exception e) {
                LogUtil.error("processLabelLinkStatus error: imei:{},tagIdList:{}",imei, tagIdList, e);
            }
        });

    }
    
    
    /**
     * 校验exDataMap是否有效
     * @param position 当前点位信息
     * @return 是否有效
     */
    private boolean effectiveExDataMap(GwPosition position,CarInfoVo carInfoVo) {
        Map<String, String> exDataMap = position.getExDataMap();
        // 如果exDataMap为空，则直接返回
        if (exDataMap.isEmpty()) {
            return false;
        }
        // 获取position的设备类型
//        Terminal terminal = terminalCacheService.getTypeByImei(position.getImei());
        Integer machineTypeId = carInfoVo.getMachineTypeId();
        if (Objects.isNull(machineTypeId)) {
            return false;
        }
        // 不支持蓝牙标签的设备不处理标签状态
        if (!MachineTypeID.supportLabelMachineIds.contains(machineTypeId)) {
            return false;
        }
        // 无状态扩展包时间信息，则不保存标签状态
        String pointDt = exDataMap.get(LabelConstant.EXT_POINT_DATE_BLUETOOTH);
        return !StringUtils.isBlank(pointDt);
    }
    
    /**
     * 解析子标签数据
     * @param position 当前点位数据
     * @param tagIdList 子标签id集合
     * @param labelPointHistoryList 子标签点位数据集合
     */
    private void parseTag(GwPosition position, List<String> tagIdList, List<LabelPointHistoryDto> labelPointHistoryList) {
        Map<String, String> exDataMap = position.getExDataMap();
        String pointDt = exDataMap.get(LabelConstant.EXT_POINT_DATE_BLUETOOTH);
        
        // 使用迭代器遍历集合
        Iterator<Map.Entry<String, String>> iterator = exDataMap.entrySet().iterator();
        int i = 1;
        while (iterator.hasNext() && i <= 10){
            Map.Entry<String, String> exDataEntry = iterator.next();
            if (!exDataEntry.getKey().startsWith(LabelConstant.EXT_BLUETOOTH_TAG)) {
                continue;
            }
            // 获取子标签id
            String tagId = exDataEntry.getKey().substring(LabelConstant.EXT_BLUETOOTH_TAG.length());
            tagIdList.add(tagId);
            // 获取子标签数据 temperature,humidity,power
            String[] split = exDataEntry.getValue().split(LabelConstant.EXDATAMAP_VALUE_SPLIT_CHAR);
            
            String invalidParam = LabelConstant.INVALID_PARAM;
            // 如果所有数据都为-32767，则说明蓝牙数据无效
            if (!invalidParam.equals(split[0]) || Integer.parseInt(split[1]) <= 10000 || Integer.parseInt(split[2]) <= 100) {
                LabelPointHistoryDto labelPointHistory = LabelPointHistoryDto.builder()
                        .tagId(tagId)
                        .pointDt(pointDt)
                        .temperature(split[0].equals(invalidParam) ? null : Integer.parseInt(split[0]))
                        .humidity(Integer.parseInt(split[1]) > 10000 ? null : Integer.parseInt(split[1]))
                        .power(Integer.parseInt(split[2]) > 100 ? null : Integer.parseInt(split[2]))
                        .lat(position.getLat())
                        .lon(position.getLon())
                        .build();
                labelPointHistoryList.add(labelPointHistory);
            }
            // 移除子标签数据
            iterator.remove();
            i++;
        }
    }
    
    @Override
    public List<LabelDto> saveNewLabel(List<String> needSaveTagIdList) {
        RemoteLabelListDto listDto = labelFeignService.saveNewLabel(needSaveTagIdList);
        return BeanUtil.copyToList(listDto.getLabelDtos(), LabelDto.class);
    }
}




