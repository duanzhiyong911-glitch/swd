package com.swd.ljdw.alarm.service.impl;

import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.swd.ljdw.alarm.entity.po.LabelAlarmSwitch;
import com.swd.ljdw.alarm.feign.LabelService;
import com.swd.ljdw.alarm.mapper.core.LabelAlarmSwitchMapper;
import com.swd.ljdw.alarm.service.LabelAlarmSwitchService;
import com.swd.ljdw.alarm.service.RedisService;
import com.swd.ljdw.api.pojo.device.RemoteLabelResDto;
import com.swd.ljdw.base.core.exception.BaseException;
import com.swd.ljdw.commons.constant.AlarmTypeConstant;
import com.swd.ljdw.commons.constant.RedisConstant;
import com.swd.ljdw.commons.enums.DetailedErrorType;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

/**
* @author 74023
* @description 针对表【label_alarm_switch(子标签报警开关)】的数据库操作Service实现
* @createDate 2024-07-29 18:10:44
*/
@Service
@Slf4j
public class LabelAlarmSwitchServiceImpl extends ServiceImpl<LabelAlarmSwitchMapper, LabelAlarmSwitch> implements LabelAlarmSwitchService {

    @Autowired
    private LabelAlarmSwitchMapper labelAlarmSwitchMapper;
    @Autowired
    private RedisService redisService;
    @Autowired
    private LabelService labelService;
    
    /**
     * 批量插入或更新报警开关
     * @param labelAlarmSwitchList
     */
    @Override
    public void insertBatch(List<LabelAlarmSwitch> labelAlarmSwitchList) {
        List<Long> tempLabelIds = labelAlarmSwitchList.stream().map(LabelAlarmSwitch::getLabelId).collect(Collectors.toList());
        List<RemoteLabelResDto> labels = labelService.checkLabels(tempLabelIds);
        // 根据子标签id过滤数据库已有的标签
        Map<Long, String> labelIds = labels.stream().collect(Collectors.toMap(RemoteLabelResDto::getLabelId, RemoteLabelResDto::getTagId));
        labelAlarmSwitchList = labelAlarmSwitchList.stream().filter(labelAlarmSwitch -> labelIds.containsKey(labelAlarmSwitch.getLabelId()))
                .peek(this::checkSwitch)
                .collect(Collectors.toList());
        
        // 合并数据库记载的参数
        LambdaQueryWrapper<LabelAlarmSwitch> wrapper = new LambdaQueryWrapper<>();
        wrapper.in(LabelAlarmSwitch::getLabelId, labelIds.keySet());
        List<LabelAlarmSwitch> mysqlList = labelAlarmSwitchMapper.selectList(wrapper);
        mysqlList.addAll(labelAlarmSwitchList);
        
        // 构建需要储存的map，key为子标签tagId，field为报警类型，value为报警开关对象
        Map<String, Map<String, LabelAlarmSwitch>> redisMap = new HashMap<>();
        
        // 构建redis缓存
        mysqlList.forEach(labelAlarmSwitch -> {
            String tagId = labelIds.get(labelAlarmSwitch.getLabelId());
            Map<String, LabelAlarmSwitch> params = redisMap.computeIfAbsent(tagId, k -> new HashMap<>());
            String typeString;
            switch (labelAlarmSwitch.getType()) {
                case 1:
                    typeString = RedisConstant.LABEL_HIGH_TEMPERATURE_SWITCH;
                    if (labelAlarmSwitch.getIsOpen() == 0) {
                        this.delRedisAlarm(tagId, AlarmTypeConstant.LABEL_TEMPERATURE_HIGH);
                    }
                    break;
                case 2:
                    typeString = RedisConstant.LABEL_LOW_TEMPERATURE_SWITCH;
                    if (labelAlarmSwitch.getIsOpen() == 0) {
                        this.delRedisAlarm(tagId, AlarmTypeConstant.LABEL_TEMPERATURE_LOW);
                    }
                    break;
                case 3:
                    typeString = RedisConstant.LABEL_HUMIDITY_SWITCH;
                    break;
                default:
                    typeString = "other";
            }
            params.put(typeString, labelAlarmSwitch);
        });
        this.checkRang(redisMap);
        List<Long> labelIdList = labelAlarmSwitchList.stream().map(LabelAlarmSwitch::getLabelId).collect(Collectors.toList());
        List<LabelAlarmSwitch> oldList = labelAlarmSwitchMapper.listByLabelId(labelIdList);
        for (LabelAlarmSwitch labelAlarmSwitch : labelAlarmSwitchList) {
            LabelAlarmSwitch old = oldList.stream().filter(alarmSwitch ->
                            alarmSwitch.getLabelId().equals(labelAlarmSwitch.getLabelId()) &&
                                    alarmSwitch.getType().equals(labelAlarmSwitch.getType()))
                    .findFirst()
                    .orElse(null);
            if (Objects.isNull(old)){
                labelAlarmSwitchMapper.insertLabelAlarmSwitch(labelAlarmSwitch);
            } else {
                if (Objects.nonNull(labelAlarmSwitch.getIsOpen())){
                    old.setIsOpen(labelAlarmSwitch.getIsOpen());
                }
                if (Objects.nonNull(labelAlarmSwitch.getValue())){
                    old.setValue(labelAlarmSwitch.getValue());
                }
                if (Objects.nonNull(labelAlarmSwitch.getDuration())){
                    old.setDuration(labelAlarmSwitch.getDuration());
                }
                labelAlarmSwitchMapper.updateByLabelIdAndType(old);
            }
        }
//        labelAlarmSwitchMapper.insertOrUpdateBatch(labelAlarmSwitchList);
        // 设置redis缓存
        redisMap.forEach((k, v) -> redisService.set(RedisConstant.LABEL_HEAD + k, RedisConstant.LABEL_ALARM_SWITCH_HEAD, JSON.toJSONString(v)));
        log.info("插入或更新报警开关成功");
    }
    
    /**
     * 开关关闭后，删除redis中的报警
     * @param tagId
     * @param alarmTypeId
     */
    private void delRedisAlarm(String tagId, Integer alarmTypeId) {
        redisService.del(RedisConstant.LABEL_ALARM_HEAD + tagId + "#" + alarmTypeId);
    }
    
    private void checkRang(Map<String, Map<String, LabelAlarmSwitch>> redisMap) {
        redisMap.forEach((k, v) -> {
            LabelAlarmSwitch highSwitch = v.get(RedisConstant.LABEL_HIGH_TEMPERATURE_SWITCH);
            LabelAlarmSwitch lowSwitch = v.get(RedisConstant.LABEL_LOW_TEMPERATURE_SWITCH);
            if (highSwitch == null || lowSwitch == null || highSwitch.getIsOpen() != 1 || lowSwitch.getIsOpen() != 1) {
                // 如果设置不冲突，直接返回
                return;
            }
            // 如果设置有冲突，则校验value值是否异常
            if (lowSwitch.getValue() >= highSwitch.getValue()) {
                throw new BaseException(DetailedErrorType.PARAM_VALUE_ERROR);
            }
        });
    }
    
    /**
     * 校验报警开关是否合规
     * @param labelAlarmSwitch
     */
    private void checkSwitch(LabelAlarmSwitch labelAlarmSwitch) {
        if (labelAlarmSwitch.getIsOpen() == 1
                && (labelAlarmSwitch.getValue() == null
                || labelAlarmSwitch.getValue() < -12300
                || labelAlarmSwitch.getValue() > 12700)) {
                throw new BaseException(DetailedErrorType.PARAM_VALUE_ERROR);
        }
        Long duration = labelAlarmSwitch.getDuration();
        if (duration == null || duration < 30 * 60L) {
            labelAlarmSwitch.setDuration(30 * 60L);
            return;
        }
        if (duration > 180 * 60L) {
            throw new BaseException(DetailedErrorType.PARAM_VALUE_ERROR);
        }
    }
}




