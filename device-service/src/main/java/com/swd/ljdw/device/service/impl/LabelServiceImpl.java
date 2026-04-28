package com.swd.ljdw.device.service.impl;

import cn.hutool.core.collection.CollUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.google.common.collect.Lists;
import com.swd.ljdw.api.pojo.device.RemoteProcessLabelLinkStatusDto;
import com.swd.ljdw.base.core.exception.BaseException;
import com.swd.ljdw.base.core.util.Assert;
import com.swd.ljdw.base.core.util.UserContextHolder;
import com.swd.ljdw.commons.constant.LabelConstant;
import com.swd.ljdw.commons.constant.ObjectTypeEnum;
import com.swd.ljdw.commons.constant.PositionEumDef;
import com.swd.ljdw.commons.constant.RedisConstant;
import com.swd.ljdw.commons.enums.DetailedErrorType;
import com.swd.ljdw.commons.pojo.DataPermissions;
import com.swd.ljdw.commons.pojo.ObjectDto;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.util.DateTimeUtil;
import com.swd.ljdw.commons.util.UserUtils;
import com.swd.ljdw.device.entity.dto.CarDto;
import com.swd.ljdw.device.entity.dto.EnterpriseDto;
import com.swd.ljdw.device.entity.dto.LabelAlarmSwitchDto;
import com.swd.ljdw.device.entity.dto.RemoteControl;
import com.swd.ljdw.device.entity.pojo.MqMsg;
import com.swd.ljdw.device.entity.pojo.Position;
import com.swd.ljdw.device.entity.pojo.label.Label;
import com.swd.ljdw.device.entity.pojo.label.LabelDto;
import com.swd.ljdw.device.entity.pojo.label.LabelLink;
import com.swd.ljdw.device.entity.pojo.vo.label.LabelAlarmSwitchVo;
import com.swd.ljdw.device.entity.pojo.vo.label.LabelMsgVo;
import com.swd.ljdw.device.entity.pojo.vo.label.LabelVo;
import com.swd.ljdw.device.feign.EnterpriseService;
import com.swd.ljdw.device.feign.UserService;
import com.swd.ljdw.device.mapper.core.LabelMapper;
import com.swd.ljdw.device.service.*;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.stream.Collectors;

/**
* @author 74023
* @description 针对表【label(温度设备子标签)】的数据库操作Service实现
* @createDate 2024-07-29 17:12:08
*/
@Service
@Slf4j
public class LabelServiceImpl extends ServiceImpl<LabelMapper, Label> implements LabelService {

    @Autowired
    private LabelPointHistoryService labelPointHistoryService;
    @Autowired
    private LabelLinkService labelLinkService;
    @Autowired
    private LabelMapper labelMapper;
    @Autowired
    private CarService carService;
    @Autowired
    private RedisService redisService;
    @Autowired
    private UserService userService;
    @Autowired
    private EnterpriseService enterpriseService;
    
    
    /**
     * 获取最新主设备和子标签数据
     * @param car       主设备信息
     * @param labels 子标签信息
     * @return 子标签信息集合
     */
    @Override
    public LabelMsgVo getNewestLabelMsg(CarDto car, List<Label> labels) {
        // 获取子标签信息
        List<LabelVo> labelVos = this.getTagMsg(labels);
        LabelMsgVo labelMsgVo = LabelMsgVo.builder().carId(car.getCarId()).machineName(car.getMachineName()).build();
        
        String prePosition = redisService.get(RedisConstant.TERMINAL_IMEI_HEAD + car.getImei(), RedisConstant.REDIS_TER_LAST_POS);
        if (StringUtils.isNotBlank(prePosition)) {
            Map<String, String> exDataMap = JSON.parseObject(prePosition, Position.class).getExDataMap();
            if (CollUtil.isNotEmpty(exDataMap)) {
                labelMsgVo.setTemperature(this.parseDoubleString2Integer(exDataMap.get(PositionEumDef.Ext_Temperature)));
                labelMsgVo.setTemperature1(this.parseDoubleString2Integer(exDataMap.get(PositionEumDef.Ext_Temperature1)));
                labelMsgVo.setTemperature2(this.parseDoubleString2Integer(exDataMap.get(PositionEumDef.Ext_Temperature2)));
                labelMsgVo.setTemperature3(this.parseDoubleString2Integer(exDataMap.get(PositionEumDef.Ext_Temperature3)));
                labelMsgVo.setHumidity(this.parseDoubleString2Integer(exDataMap.get(PositionEumDef.EXT_HUMIDITY)));
                String v = exDataMap.get(PositionEumDef.Ext_Voltage);
                labelMsgVo.setVoltage(StringUtils.isBlank(v) ? null : Integer.parseInt(v));
                String power = exDataMap.get(PositionEumDef.Ext_Power_Percent);
                labelMsgVo.setPower(StringUtils.isBlank(power) ? null : Integer.parseInt(power));
            }
        }
        // 组装数据
        labelMsgVo.setLabelList(labelVos);
        labelMsgVo.setLabelTotal(labelVos.size());
        labelMsgVo.setEntId(car.getEntId());
        return labelMsgVo;
    }
    
    /**
     * 检查label是否存在
     *
     * @param labelIds
     * @return
     */
    @Override
    public List<Label> checkLabels(List<Long> labelIds) {
        if (CollUtil.isEmpty(labelIds)) {
            throw new BaseException(DetailedErrorType.PARAM_VALUE_ERROR);
        }
        List<Label> labels = labelMapper.selectBatchIds(labelIds);
        if (CollUtil.isEmpty(labels)) {
            throw new BaseException(DetailedErrorType.PARAM_VALUE_ERROR);
        }
        return labels;
    }
    
    /**
     * 模糊搜索子标签
     *
     * @param condition
     * @return
     */
    @Override
    public List<LabelDto> getByCondition(Long targetEntId,String condition) {
        TokenUser tokenUser = UserContextHolder.getCurrentUser().get();
        if (Objects.isNull(targetEntId)){
            targetEntId = tokenUser.getEntId();
        }
        ObjectDto objectDto = UserUtils.getObjectDto(tokenUser);
        String parentLink = null;
        if (UserUtils.singleDevice(tokenUser)){
            EnterpriseDto enterprise = enterpriseService.getBaseEntById(tokenUser.getEntId());
            Assert.notNull(enterprise, DetailedErrorType.DATA_NOT_EXISTS);
            parentLink = enterprise.getParentLink();
        }
        Map<Long, List<LabelLink>> labelLinks = labelLinkService.getBySubFlag(targetEntId, 0, parentLink, objectDto.getObjectType());
        // 使用set去重，筛选出可选的labelIds
        List<Long> labelIds = labelLinks.values().stream().flatMap(Collection::stream).map(LabelLink::getLabelId).distinct().collect(Collectors.toList());
        if (CollUtil.isEmpty(labelIds)){
            return Collections.EMPTY_LIST;
        }
        return labelMapper.listLabelByTagNameAndIdLike(condition, labelIds);
    }
    
    /**
     * 根据车辆id获取子标签
     *
     * @param carIds
     * @return
     */
    @Override
    public List<Label> getByCarIds(List<Long> carIds) {
        if (CollUtil.isEmpty(carIds)) {
            return new ArrayList<>();
        }
        Map<Long, List<LabelLink>> labelLinks = labelLinkService.getByCarIds(carIds);
        // 使用set去重，筛选出可选的labelIds
        Set<Long> labelIds = labelLinks.values().stream().flatMap(Collection::stream).map(LabelLink::getLabelId).collect(Collectors.toSet());
        if (CollUtil.isEmpty(labelIds)) {
            return new ArrayList<>();
        }
        LambdaQueryWrapper<Label> wrapper = new LambdaQueryWrapper<>();
        wrapper.in(Label::getLabelId, labelIds);
        wrapper.orderByDesc(Label::getUpdateTime);
        return labelMapper.selectList(wrapper);
    }

    @Override
    public  Label getLabelByTagId(String tagId) {
        LambdaQueryWrapper<Label> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Label::getTagId, tagId);
        // 获取标签id
        Label label = this.getOne(wrapper);

        if (label == null) {
            return null;
        }
        return label;
    }


    @Override
    public List<Label> saveNewLabel(List<String> needSaveTagIdList) {
        // 获取标签id对应的子标签id
        LambdaQueryWrapper<Label> wrapper = new LambdaQueryWrapper<>();
        wrapper.in(Label::getTagId, needSaveTagIdList);
        List<Label> labels = labelMapper.selectList(wrapper);
        List<String> exitTagIds = labels.stream().map(Label::getTagId).collect(Collectors.toList());

        // 批量插入新增的标签
        List<Label> newLabelList = needSaveTagIdList.stream().filter(tagId -> !exitTagIds.contains(tagId))
                .map(tagId -> Label.builder()
                        .tagId(tagId)
                        // 名称默认为tagId的后6位
                        .tagName(tagId.substring(tagId.length() - 6))
                        .createTime(DateTimeUtil.getUTCNowTime())
                        .updateTime(DateTimeUtil.getUTCNowTime())
                        .build()).collect(Collectors.toList());
        if (!newLabelList.isEmpty()) {
            labelMapper.saveBatch(newLabelList);
            newLabelList.forEach(label -> redisService.set(RedisConstant.LABEL_HEAD + label.getTagId(), RedisConstant.LABEL_ID, label.getLabelId().toString()));
        }

        // 将原有的标签id集合与新增的标签id集合合并
        labels.addAll(newLabelList);
        return labels;
    }
    
    
    /**
     * 将String类型的BigDecimal数据乘100转换为int类型
     * @param value string值
     * @return string转为double后，转换为100倍的int类型
     */
    private Integer parseDoubleString2Integer(String value) {
        if (StringUtils.isBlank(value)) {
            return null;
        }
        BigDecimal bigDecimal = new BigDecimal(value);
        return bigDecimal.multiply(new BigDecimal(100)).intValue();
    }
    
    /**
     * 获取子标签信息
     * @param labels
     * @return
     */
    private List<LabelVo> getTagMsg(List<Label> labels) {
        if (CollUtil.isEmpty(labels)) {
            return new ArrayList<>();
        }
        // 获取最新子标签信息
        List<String> tagIds = labels.stream().map(Label::getTagId).collect(Collectors.toList());
        List<String> redisTagIds = labels.stream().map(label -> RedisConstant.LABEL_HEAD + label.getTagId()).collect(Collectors.toList());
        log.info("正在获取以下子标签的最新点位信息: {}", tagIds);
        List<LabelVo> labelVos = labelPointHistoryService.getNewestMsg(tagIds, labels);

        Map<String, Map<String, String>> redisLabel = redisService.getByHashIdsSlave(
                redisTagIds,
                Collections.singletonList(RedisConstant.LABEL_ALARM_SWITCH_HEAD));

        // 装配子标签报警开关
        labelVos.forEach(labelVo -> {
            String labelAlarmSwitchJson = redisLabel.get(RedisConstant.LABEL_HEAD + labelVo.getTagId()).get(RedisConstant.LABEL_ALARM_SWITCH_HEAD);
            LabelAlarmSwitchVo labelAlarmSwitchVo = new LabelAlarmSwitchVo();
            if (labelAlarmSwitchJson != null) {
                JSONObject labelAlarmSwitchObj = JSON.parseObject(labelAlarmSwitchJson);
                LabelAlarmSwitchDto highAlarmSwitch = labelAlarmSwitchObj.getObject(RedisConstant.LABEL_HIGH_TEMPERATURE_SWITCH, LabelAlarmSwitchDto.class);
                LabelAlarmSwitchDto lowAlarmSwitch = labelAlarmSwitchObj.getObject(RedisConstant.LABEL_LOW_TEMPERATURE_SWITCH, LabelAlarmSwitchDto.class);
                labelAlarmSwitchVo = LabelAlarmSwitchVo.builder()
                        .valueHigh(highAlarmSwitch.getValue())
                        .isOpenHigh(highAlarmSwitch.getIsOpen())
                        .valueLow(lowAlarmSwitch.getValue())
                        .isOpenLow(lowAlarmSwitch.getIsOpen())
                        .bufferTime(highAlarmSwitch.getDuration())
                        .build();
            }
            labelVo.setLabelAlarmSwitch(labelAlarmSwitchVo);
            log.info("{}拼装完成子标签报警开关,拼装结果: {}", labelVo.getTagId(), labelAlarmSwitchVo);
        });
        return labelVos;
    }
}




