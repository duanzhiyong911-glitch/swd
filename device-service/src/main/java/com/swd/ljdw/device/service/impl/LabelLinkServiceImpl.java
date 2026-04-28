package com.swd.ljdw.device.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.google.common.collect.Maps;
import com.swd.ljdw.api.pojo.device.RemoteLabelDto;
import com.swd.ljdw.api.pojo.device.RemoteLabelListDto;
import com.swd.ljdw.api.pojo.device.RemoteProcessLabelLinkStatusDto;
import com.swd.ljdw.api.pojo.device.RemoteSaveNewLabelDto;
import com.swd.ljdw.commons.constant.RedisConstant;
import com.swd.ljdw.commons.util.DateTimeUtil;
import com.swd.ljdw.commons.constant.LabelConstant;
import com.swd.ljdw.device.entity.dto.CarDto;
import com.swd.ljdw.device.entity.dto.RemoteControl;
import com.swd.ljdw.device.entity.pojo.MqMsg;
import com.swd.ljdw.device.entity.pojo.label.Label;
import com.swd.ljdw.device.entity.pojo.label.LabelLink;
import com.swd.ljdw.device.entity.pojo.label.LabelLinkDto;
import com.swd.ljdw.device.mapper.core.LabelLinkMapper;
import com.swd.ljdw.device.mapper.core.LabelMapper;
import com.swd.ljdw.device.service.LabelLinkService;
import com.swd.ljdw.device.service.LabelLinkedHistoryService;
import com.swd.ljdw.device.service.LabelService;
import com.swd.ljdw.device.service.RedisService;
import com.swd.ljdw.device.util.LogUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;
import java.util.stream.Collectors;

/**
* @author 74023
* @description 针对表【label_link(设备与子标签连接表)】的数据库操作Service实现
* @createDate 2024-07-29 18:31:48
*/
@Service
@Slf4j
public class LabelLinkServiceImpl extends ServiceImpl<LabelLinkMapper, LabelLink> implements LabelLinkService {
    @Autowired
    private LabelMapper labelMapper;
    @Autowired
    private RedisService redisService;
    private ThreadPoolExecutor redisRefreshThreadPool = new ThreadPoolExecutor(
            5,
            10,
            100,
            TimeUnit.SECONDS,
            new ArrayBlockingQueue<>(2000)
    );
    @Autowired
    private LabelLinkMapper labelLinkMapper;
    @Autowired
    private LabelLinkedHistoryService labelLinkedHistoryService;
    @Autowired
    private LabelService labelService;
    
//    private AmqpTemplate amqpTemplateGateWayLabel;
    
    /**
     * 查询当前平台子标签关联信息
     * @return
     */
    @Override
    public List<Label> getByCarId(CarDto car) {
        // 获取数据库中记录的连接信息
//        LambdaQueryWrapper<LabelLink> wrapper = new LambdaQueryWrapper<>();
//        wrapper.eq(LabelLink::getCarId, car.getCarId());
//        List<LabelLink> mysqlLinkList = this.list(wrapper);
        List<LabelLinkDto> mysqlLinkList = labelLinkMapper.listLabelLinkByCarId(car.getCarId());
        // 解析连接的labelId集合
        List<Long> labelIdList = mysqlLinkList.stream().map(LabelLinkDto::getLabelId).collect(Collectors.toList());
        List<Label> labels = CollUtil.isEmpty(mysqlLinkList) ? Collections.emptyList() : labelMapper.selectBatchIds(labelIdList);
        
        // 异步刷新redis连接缓存
        Map<Long, String> tagIdMap = labels.stream().collect(Collectors.toMap(Label::getLabelId, Label::getTagId));
        redisRefreshThreadPool.execute(() -> this.checkRedisLinkingStatus(car, mysqlLinkList, tagIdMap));
        
        // 返回查询的子标签信息
        return labels.stream().sorted((o1, o2) -> DateTimeUtil.getTime(o1.getUpdateTime(), o2.getUpdateTime())).collect(Collectors.toList());
    }
    
    /**
     * 批量查询车辆子标签关联信息
     * @param carIds
     * @return
     */
    @Override
    public Map<Long, List<LabelLink>> getByCarIds(List<Long> carIds) {
        if (CollectionUtils.isEmpty(carIds)){
            return Maps.newHashMap();
        }
        List<LabelLinkDto> labelLinkDtos = labelLinkMapper.listLabelLinkByCarIds(carIds);
        List<LabelLink> labelLinks = BeanUtil.copyToList(labelLinkDtos, LabelLink.class);
        return labelLinks.stream().collect(Collectors.groupingBy(LabelLink::getCarId));
    }

    @Override
    public Map<Long, List<LabelLink>> getBySubFlag(Long objId, Integer subFlag, String parentLink, Integer objType) {
        List<LabelLinkDto> labelLinkDtos = labelLinkMapper.listLabelLinkBSubFlag(objId, subFlag, parentLink, objType);
        labelLinkDtos = labelLinkDtos.stream().filter(Objects::nonNull).filter(item -> Objects.nonNull(item.getId())).collect(Collectors.toList());
        List<LabelLink> labelLinks = BeanUtil.copyToList(labelLinkDtos, LabelLink.class);
        return labelLinks.stream().collect(Collectors.groupingBy(LabelLink::getCarId));
    }


    /**
     * 处理标签连接关系
     *
     * @param dto
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void processLabelLinkStatus(RemoteProcessLabelLinkStatusDto dto) {
        Long userId = dto.getUserId();
        Integer userType = dto.getUserType();
        String imei = dto.getImei();
        List<String> tagIdList = dto.getTagIdList();
        String redisKey = RedisConstant.LABEL_LINKED_HEAD + imei;
        String lockKey = String.format("%s#lock", redisKey);
        long lockTimeOut = 30L;
        String lockValue = "1";
        try {
            if (redisService.setNx(lockKey, lockValue, lockTimeOut, TimeUnit.SECONDS)) {
                Set<String> linkList = redisService.getSet(redisKey);

                // linkList的元素构成： linkId;tagId
                Map<String, Long> redisTagMap = linkList.stream().collect(Collectors.toMap(
                        value -> value.split(LabelConstant.REDIS_VALUE_SPLIT_CHAR)[1],
                        value -> Long.parseLong(value.split(LabelConstant.REDIS_VALUE_SPLIT_CHAR)[0])
                ));

                if (userId == null || userType == null) {
                    userId = Long.parseLong(redisService.get(RedisConstant.TERMINAL_IMEI_HEAD + imei, RedisConstant.REDIS_TER_ID));
                    userType = LabelConstant.CAR_USER_TYPE;
                }

                // 如果无标签，则移除所有绑定关系
                if (tagIdList.isEmpty()) {
                    if (linkList.isEmpty()) {
                        return;
                    }
                    // 移除所有标签
                    LogUtil.info("IMEI = {}, 无有效蓝牙标签数据，移除所有绑定关系", imei);
                    ArrayList<Long> linkIds = new ArrayList<>(new ArrayList<>(redisTagMap.values()));
                    this.delLinkListByLinkIds(linkIds, imei, userId, userType);
                    return;
                }

                if (linkList.isEmpty()) {
                    List<LabelLink> labelLinks = labelLinkMapper.selectByImei(imei);
                    redisTagMap = labelLinks.stream().collect(Collectors.toMap(LabelLink::getTagId, LabelLink::getId));
                    redisService.addSet(redisKey, labelLinks.stream().map(labellink -> labellink.getId() + LabelConstant.REDIS_VALUE_SPLIT_CHAR + labellink.getTagId()).collect(Collectors.toList()));
                }

                // 执行更新操作
                this.updateTagLink(imei, redisTagMap, tagIdList, userId, userType);
            } else {
                log.error("更新标签连接获取分布式锁失败,IMEI = {}, tagIdList={}", imei, tagIdList);
            }

        } catch (Exception e) {
            log.error("更新标签连接异常,IMEI = {}, tagIdList={}", imei, tagIdList, e);
            throw new RuntimeException(e);
        } finally {
            redisService.del(lockKey);
        }
    }

    @Override
    public RemoteLabelListDto saveNewLabel(RemoteSaveNewLabelDto remoteSaveNewLabelDto) {
        List<String> needSaveTagIdList = remoteSaveNewLabelDto.getNeedSaveTagIdList();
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

        RemoteLabelListDto remoteLabelListDto = new RemoteLabelListDto();
        remoteLabelListDto.setLabelDtos(BeanUtil.copyToList(labels, RemoteLabelDto.class));
        return remoteLabelListDto;
    }
    
    @Override
    public List<LabelLink> getByLabelId(Long labelId) {
        return labelMapper.listByLabelId(labelId);
    }
    
    /**
     * 更新标签连接
     *
     * @param imei
     * @param redisTagMap
     * @param tagIdList
     * @param userId
     * @param userType
     */
    private void updateTagLink(String imei, Map<String, Long> redisTagMap, List<String> tagIdList, Long userId, Integer userType) {
        LogUtil.info("更新标签连接,IMEI = {}, tagIdList={}", imei, tagIdList);
        // 需要储存和需要移除的标签id集合
        List<String> needSaveTagIdList = tagIdList.stream().filter(value -> !redisTagMap.containsKey(value)).collect(Collectors.toList());
        List<String> needRemoveTagIdList = redisTagMap.keySet().stream().filter(value -> !tagIdList.contains(value)).collect(Collectors.toList());

        if (needSaveTagIdList.isEmpty() && needRemoveTagIdList.isEmpty()) {
            LogUtil.info("IMEI = {}, redis储存的标签无误,无需储存和移除标签", imei);
            return;
        }

        String carIdStr = redisService.get(RedisConstant.TERMINAL_IMEI_HEAD + imei, RedisConstant.REDIS_TER_ID);
        // 处理删除的标签
        if (!needRemoveTagIdList.isEmpty()) {
            List<Long> linkIds = needRemoveTagIdList.stream().map(redisTagMap::get).collect(Collectors.toList());

            this.delLinkListByLinkIds(linkIds, imei, userId, userType);
            LogUtil.info("IMEI = {}, 删除标签关联, tagIdList={}", imei, needRemoveTagIdList);
        }

        // 处理新增的标签
        if (!needSaveTagIdList.isEmpty()) {
            // 保存新增的标签
            List<Label> newLabels = labelService.saveNewLabel(needSaveTagIdList);

            // 获得新增连接的link对象集合
            List<LabelLink> labelLinks = newLabels.stream().map(label ->
                            LabelLink.builder()
                                    .labelId(label.getLabelId())
                                    .carId(Long.parseLong(carIdStr))
                                    .createTime(DateTimeUtil.getUTCNowTime())
                                    .tagId(label.getTagId())
                                    .build())
                    .collect(Collectors.toList());

            // 批量储存
            labelLinkMapper.saveBatch(labelLinks);
            labelLinkedHistoryService.saveHis(labelLinks, newLabels, userId, userType);

            // 合并最新连接列表
            List<LabelLink> newLabelLinkList = redisTagMap.entrySet().stream().filter(entry -> !needRemoveTagIdList.contains(entry.getKey())).map(entry ->
                    LabelLink.builder().tagId(entry.getKey()).id(entry.getValue()).build()
            ).collect(Collectors.toList());
            newLabelLinkList.addAll(labelLinks);

            // 更新redis
            List<String> redisValueList = newLabelLinkList.stream().map(labellink -> labellink.getId() + LabelConstant.REDIS_VALUE_SPLIT_CHAR + labellink.getTagId()).collect(Collectors.toList());
            redisService.addSet(RedisConstant.LABEL_LINKED_HEAD + imei, redisValueList);
        }
    }

    /**
     * 处理子标签指令回复
     *
     * @param remoteControl
     * @param controlRespData
     * @param controlRespData
     */
    @Override
    public void handleLabelOrderRecord(RemoteControl remoteControl, String controlRespData) {
        String paramName = remoteControl.getParamName();
        String imei = remoteControl.getImei();
        Long userId = remoteControl.getFkId();
        Integer userType = remoteControl.getFkIdType();
        if (StringUtils.isBlank(paramName) || !paramName.startsWith(LabelConstant.BASE_ORDER_NAME)) {
            log.debug("paramName={} 非子标签指令回复，无需处理", paramName);
            return;
        }
        if (paramName.startsWith(LabelConstant.WHITELIST_ON) || paramName.startsWith(LabelConstant.WHITELIST_OFF)) {
            // 子标签绑定清单指令
            if (controlRespData.startsWith(LabelConstant.OK)) {
                // 发送MQ消息，更新绑定关系
                this.sendLabelMq(userId, userType, imei, paramName);
            }
            return;
        }
        if (paramName.equals(LabelConstant.INQUIRE_ORDER_NAME)) {
            // 子标签查询指令
            if (controlRespData.startsWith(LabelConstant.WHITELIST_RESPONSE)) {
                this.sendLabelMq(userId, userType, imei, controlRespData);
            }
            return;
        }
        log.info("paramName={} 子标签指令回复未识别", paramName);
    }

    /**
     * 发送至consumer进行绑定关系更新
     *
     * @param userId
     * @param userType
     * @param imei
     * @param param
     */
    private void sendLabelMq(Long userId, Integer userType, String imei, String param) {
        // 子标签绑定成功，掐头去尾得到子标签id集合
        String substring = param.substring(13, param.length() - 1);
        List<String> tagIdList = Arrays.asList(substring.split(","));
        // 过滤不合规的子标签id（子标签id为12位）
        tagIdList = tagIdList.stream().filter(string -> string.length() == 12).collect(Collectors.toList());
        log.info("设备回应子标签绑定/清除指令成功，掐头去尾得到子标签id结果集合: {}, 结果数量为:{}", tagIdList, tagIdList.size());

        // 发送MQ消息，更新绑定关系
        MqMsg mqMsg = new MqMsg();
        mqMsg.setMsgId(LabelConstant.MQ_ID_CHECK_LABEL_LINK);
        Map<String, Object> params = new HashMap<>();
        params.put("imei", imei);
        params.put("tagIdList", tagIdList);
        params.put("userId", userId);
        params.put("userType", userType);
        mqMsg.setData(params);
        String msg = JSON.toJSONString(mqMsg);
        try {
            log.info("发送MQ消息, 校验子标签绑定关系: {}", msg);
            RemoteProcessLabelLinkStatusDto remoteProcessLabelLinkStatusDto = new RemoteProcessLabelLinkStatusDto();
            remoteProcessLabelLinkStatusDto.setUserId(userId);
            remoteProcessLabelLinkStatusDto.setUserType(userType);
            remoteProcessLabelLinkStatusDto.setImei(imei);
            remoteProcessLabelLinkStatusDto.setTagIdList(tagIdList);
            this.processLabelLinkStatus(remoteProcessLabelLinkStatusDto);
//            amqpTemplateGateWayLabel.send(MqConstant.GATEWAY_LABEL_PATTERN
//                    , new Message(msg.getBytes(StandardCharsets.UTF_8), new MessageProperties()));
        } catch (Exception e) {
            log.error("发送MQ消息失败: {}",msg, e);
        }
    }

    private void delLinkListByLinkIds(List<Long> linkIds, String imei, Long userId, Integer userType) {
        if (CollUtil.isEmpty(linkIds)) {
            LogUtil.info("无法删除关联记录，linkIds为空");
            return;
        }
        // 删除绑定表格
        LogUtil.info("删除绑定表格,ids={}", linkIds);
        labelLinkMapper.deleteBatchIds(linkIds);
        // 更新历史绑定历史表
        labelLinkedHistoryService.cancelStatusByLinkIds(linkIds, userId, userType);
        // 删除redis记录
        redisService.del(RedisConstant.LABEL_LINKED_HEAD + imei);
    }
    
    /**
     * 发送至consumer进行绑定关系更新
     *
     * @param userId
     * @param userType
     * @param imei
     * @param param
     */
//    private void sendLabelMq(Long userId, Integer userType, String imei, String param) {
//        // 子标签绑定成功，掐头去尾得到子标签id集合
//        String substring = param.substring(13, param.length() - 1);
//        List<String> tagIdList = Arrays.asList(substring.split(","));
//        // 过滤不合规的子标签id（子标签id为12位）
//        tagIdList = tagIdList.stream().filter(string -> string.length() == 12).collect(Collectors.toList());
//        log.info("设备回应子标签绑定/清除指令成功，掐头去尾得到子标签id结果集合: {}, 结果数量为:{}", tagIdList, tagIdList.size());
//
//        // 发送MQ消息，更新绑定关系
//        MqMsg mqMsg = new MqMsg();
//        mqMsg.setMsgId(LabelConstant.MQ_ID_CHECK_LABEL_LINK);
//        Map<String, Object> params = new HashMap<>();
//        params.put("imei", imei);
//        params.put("tagIdList", tagIdList);
//        params.put("userId", userId);
//        params.put("userType", userType);
//        mqMsg.setData(params);
//        String msg = JSON.toJSONString(mqMsg);
//        try {
//            log.info("发送MQ消息, 校验子标签绑定关系: {}", msg);
//            amqpTemplateGateWayLabel.send(MqConstant.GATEWAY_LABEL_PATTERN
//                    , new Message(msg.getBytes(StandardCharsets.UTF_8), new MessageProperties()));
//        } catch (Exception e) {
//            log.error("发送MQ消息失败: {}", msg, e);
//        }
//    }
    
    /**
     * 检查redis中子标签连接信息是否正确
     * @param car
     * @param mysqlLinkList
     * @param tagIdMap
     */
    private void checkRedisLinkingStatus(CarDto car, List<LabelLinkDto> mysqlLinkList, Map<Long, String> tagIdMap) {
        String imei = car.getImei();
        String redisKey = RedisConstant.LABEL_LINKED_HEAD + imei;
        // 如果关联信息为空，直接删除即可，无需校验
        if (CollUtil.isEmpty(mysqlLinkList) || CollUtil.isEmpty(tagIdMap)) {
            redisService.del(redisKey);
            return;
        }
        List<Long> linkId = mysqlLinkList.stream().map(LabelLinkDto::getId).collect(Collectors.toList());
        // 获取redis中记录的连接信息
        Set<String> redisStringSet = redisService.getSet(redisKey);
        // 数据无需刷新的标记
        AtomicReference<Boolean> isRightRedis = new AtomicReference<>(true);
        if (linkId.size() != redisStringSet.size()) {
            // 数量不等则需要刷新
            isRightRedis.set(false);
        } else {
            // 数量相等，则校验redis中的记录是否正确
            for (String redisString : redisStringSet) {
                String[] split = redisString.split(LabelConstant.REDIS_VALUE_SPLIT_CHAR);
                // 格式错误，或者redis连接id不存在，则需要更新
                if (split.length != 2 || !linkId.contains(Long.parseLong(split[0]))) {
                    isRightRedis.set(false);
                    break;
                }
            }
        }
        if (Boolean.TRUE.equals(isRightRedis.get())) {
            log.info("redis缓存关联子标签信息与mysql一致,无需刷新");
            return;
        }
        // 刷新redis
        redisStringSet = mysqlLinkList.stream().map(labelLink ->
                        labelLink.getId() + LabelConstant.REDIS_VALUE_SPLIT_CHAR + tagIdMap.get(labelLink.getLabelId()))
                .collect(Collectors.toSet());
        redisService.del(redisKey);
        redisService.addSet(redisKey, redisStringSet);
        log.info("imei={} 需更新关联子标签信息缓存, 刷新redis缓存连接信息成功");
    }
}




