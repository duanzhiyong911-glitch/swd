package com.swd.ljdw.general.service.impl;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.json.JSONUtil;
import com.swd.ljdw.api.pojo.device.RemoteCarDto;
import com.swd.ljdw.commons.pojo.sync.CarJoin;
import com.swd.ljdw.commons.pojo.sync.SyncCarJoinMsg;
import com.swd.ljdw.commons.util.DateTimeUtil;
import com.swd.ljdw.general.constant.CanalTypeConstant;
import com.swd.ljdw.general.entity.dto.mid.CarDto;
import com.swd.ljdw.general.entity.dto.mq.CanalMsgDto;
import com.swd.ljdw.general.service.CanalService;
import com.swd.ljdw.general.service.mq.MQProducer;
import com.swd.ljdw.general.util.StringUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * @Description CarCanalServciceImpl
 * @Author wangyi
 * @Date 2025-01-23
 */
@Slf4j
@Service
public class CarCanalServciceImpl implements CanalService {
    @Autowired
    private MQProducer mqProducer;
    
    @Override
    public void produceMsg(CanalMsgDto canalMsgDto) {
        String type = canalMsgDto.getType();
        if (StringUtil.isBlank(type)) {
            log.warn("canal消息的sql类型为空");
            return;
        }
        List<CarJoin> insertData = new ArrayList<>();
        List<CarJoin> updateData = new ArrayList<>();
        List<CarJoin> deleteData = new ArrayList<>();
        List<RemoteCarDto> carDtoList = JSONUtil.toList(canalMsgDto.getData(), RemoteCarDto.class);
        switch (type) {
            case CanalTypeConstant.INSERT:
                log.info("car表新增数据");
                insertData = createCarJoin(carDtoList);
                break;
            case CanalTypeConstant.UPDATE:
                log.info("car表更新数据");
                updateData = createCarJoin(carDtoList);
                break;
            case CanalTypeConstant.DELETE:
                log.info("car表删除数据");
                deleteData = createCarJoin(carDtoList);
                break;
            default:
                log.warn("canal消息的sql类型不适用, 不做处理, 类型为{}", type);
                return;
        }
        if (CollectionUtils.isEmpty(insertData) && CollectionUtils.isEmpty(updateData) && CollectionUtils.isEmpty(deleteData)) {
            log.debug("canal消息无需处理, 类型为{}", type);
            return;
        }
        mqProducer.sendSyncCarJoinMsg(new SyncCarJoinMsg(insertData, updateData, deleteData));
    }
    
    private List<CarJoin> createCarJoin(List<RemoteCarDto> carDtoList) {
        return carDtoList.stream().map(carDto -> new CarJoin(
                carDto.getCarId(),
                carDto.getEntId(),
                carDto.getImei(),
                carDto.getCarGroupId().longValue(),
                carDto.getVersionId(),
                carDto.getMachineType(),
                LocalDateTime.parse(carDto.getServiceTime(), DateTimeUtil.FULL_DATE_TIME_FORMATTER),
                LocalDateTime.parse(carDto.getCreateTime(), DateTimeUtil.FULL_DATE_TIME_FORMATTER),
                LocalDateTime.parse(carDto.getUpdateTime(), DateTimeUtil.FULL_DATE_TIME_FORMATTER)
        )).collect(Collectors.toList());
    }
    
    @Override
    public String getTableName() {
        return CanalTypeConstant.TABLE_CAR;
    }
}
