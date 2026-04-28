package com.swd.ljdw.general.service.impl;

import cn.hutool.json.JSONUtil;
import com.swd.ljdw.api.pojo.device.RemoteCarDto;
import com.swd.ljdw.api.pojo.user.enterprise.RemoteEnterprise;
import com.swd.ljdw.commons.pojo.sync.CarJoin;
import com.swd.ljdw.commons.pojo.sync.EnterpriseJoin;
import com.swd.ljdw.commons.pojo.sync.SyncCarJoinMsg;
import com.swd.ljdw.commons.pojo.sync.SyncEnterpriseJoinMsg;
import com.swd.ljdw.general.constant.CanalTypeConstant;
import com.swd.ljdw.general.entity.dto.mq.CanalMsgDto;
import com.swd.ljdw.general.service.CanalService;
import com.swd.ljdw.general.service.mq.MQProducer;
import com.swd.ljdw.general.util.StringUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * @Description EnterpriseCanalServiceImpl
 * @Author wangyi
 * @Date 2025-01-23
 */
@Service
@Slf4j
public class EnterpriseCanalServiceImpl implements CanalService {
    @Autowired
    private MQProducer mqProducer;
    
    @Override
    public void produceMsg(CanalMsgDto canalMsgDto) {
        String type = canalMsgDto.getType();
        if (StringUtil.isBlank(type)) {
            log.warn("canal消息的sql类型为空");
            return;
        }
        List<EnterpriseJoin> insertData = new ArrayList<>();
        List<EnterpriseJoin> updateData = new ArrayList<>();
        List<EnterpriseJoin> deleteData = new ArrayList<>();
        List<RemoteEnterprise> enterpriseDtoList = JSONUtil.toList(canalMsgDto.getData(), RemoteEnterprise.class);
        switch (type) {
            case CanalTypeConstant.INSERT:
                log.info("enterprise表新增数据");
                insertData = createEnterpriseJoin(enterpriseDtoList);
                break;
            case CanalTypeConstant.UPDATE:
                log.info("enterprise表更新数据");
                produceUpdateData(canalMsgDto, enterpriseDtoList, insertData, updateData, deleteData);
                break;
            case CanalTypeConstant.DELETE:
                log.info("enterprise表删除数据");
                deleteData = createEnterpriseJoin(enterpriseDtoList);
                break;
            default:
                log.warn("canal消息的sql类型不适用, 不做处理, 类型为{}", type);
                return;
        }
        if (CollectionUtils.isEmpty(insertData) && CollectionUtils.isEmpty(updateData) && CollectionUtils.isEmpty(deleteData)) {
            log.debug("canal消息无需处理, 类型为{}", type);
            return;
        }
        mqProducer.sendSyncEnterpriseJoinMsg(new SyncEnterpriseJoinMsg(insertData, updateData, deleteData));
    }
    
    /**
     * 特殊处理update类型，因为存在逻辑删除的情况
     * @param canalMsgDto
     * @param enterpriseDtoList
     * @param insertData
     * @param updateData
     * @param deleteData
     */
    private void produceUpdateData(CanalMsgDto canalMsgDto, List<RemoteEnterprise> enterpriseDtoList, List<EnterpriseJoin> insertData, List<EnterpriseJoin> updateData, List<EnterpriseJoin> deleteData) {
        if (canalMsgDto.getOld() == null) {
            return;
        }
        List<RemoteEnterprise> oldList = JSONUtil.toList(canalMsgDto.getOld(), RemoteEnterprise.class);
        for (int i = 0; i < oldList.size(); i++) {
            RemoteEnterprise oldEnterprise = oldList.get(i);
            RemoteEnterprise newEnterprise = enterpriseDtoList.get(i);
            if (oldEnterprise.getDeleted() == null || oldEnterprise.getDeleted().equals(newEnterprise.getDeleted())) {
                // 非逻辑删除的修改，属于正常更新
                updateData.add(new EnterpriseJoin(
                        newEnterprise.getEntId(),
                        newEnterprise.getParentLink(),
                        newEnterprise.getCreateTime(),
                        newEnterprise.getUpdateTime()
                ));
            } else if (oldEnterprise.getDeleted()) {
                // 之前是删除状态，改为未删除，属于新增
                insertData.add(new EnterpriseJoin(
                        newEnterprise.getEntId(),
                        newEnterprise.getParentLink(),
                        newEnterprise.getCreateTime(),
                        newEnterprise.getUpdateTime()
                ));
            } else {
                // 之前是未删除状态，改为删除，属于删除
                deleteData.add(new EnterpriseJoin(
                        newEnterprise.getEntId(),
                        newEnterprise.getParentLink(),
                        newEnterprise.getCreateTime(),
                        newEnterprise.getUpdateTime()
                ));
            }
        }
    }
    
    private List<EnterpriseJoin> createEnterpriseJoin(List<RemoteEnterprise> enterpriseDtoList) {
        return enterpriseDtoList.stream().map(enterprise -> new EnterpriseJoin(
                enterprise.getEntId(),
                enterprise.getParentLink(),
                enterprise.getCreateTime(),
                enterprise.getUpdateTime()
        )).collect(Collectors.toList());
    }
    
    @Override
    public String getTableName() {
        return CanalTypeConstant.TABLE_ENTERPRISE;
    }
}
