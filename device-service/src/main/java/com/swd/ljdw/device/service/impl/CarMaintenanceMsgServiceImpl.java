package com.swd.ljdw.device.service.impl;

import com.google.common.collect.Lists;
import com.swd.ljdw.device.constant.UserMsgDigestKindConstant;
import com.swd.ljdw.device.entity.dto.mid.UserMsgDigestDto;
import com.swd.ljdw.device.entity.pojo.CarMaintenance;
import com.swd.ljdw.device.mapper.core.CarMaintenanceMsgDao;
import com.swd.ljdw.device.service.CarMaintenanceMsgService;
import com.swd.ljdw.device.entity.dto.CarMaintenanceMsgDto;
import com.swd.ljdw.device.feign.UserMsgDigestService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.util.HashMap;
import java.util.List;
import java.util.Map;


/**
 * 里程保养消息
 *
 * @author saiuna
 * @date 2021-04-27 09:55:31
 */
@Service("carMaintenanceMsgService")
public class CarMaintenanceMsgServiceImpl implements CarMaintenanceMsgService {

    @Autowired
    private CarMaintenanceMsgDao carMaintenanceMsgDao;
    @Autowired
    private UserMsgDigestService userMsgDigestService;



    @Override
    public List<CarMaintenanceMsgDto> getList(Map<String, Object> params){
        return carMaintenanceMsgDao.getList(params);
    }

    @Override
    public CarMaintenance getInfoByMaintainMsgId(String maintainMsgId) {
        return carMaintenanceMsgDao.getInfoByMaintainMsgId(maintainMsgId);
    }

    @Override
    public Integer getListCount(Map<String, Object> params){
        return carMaintenanceMsgDao.getListCount(params);
    }

    @Override
    public void update(CarMaintenanceMsgDto carMaintenanceMsg){
        carMaintenanceMsgDao.update(carMaintenanceMsg);
    }

    @Override
    public CarMaintenanceMsgDto selectById(String maintainMsgId){
        return carMaintenanceMsgDao.selectById(maintainMsgId);
    }

    @Override
    public void removeByIds(List<String> maintainMsgIds, Long userId, Integer userType){
        if (CollectionUtils.isEmpty(maintainMsgIds)) {
            return;
        }
        carMaintenanceMsgDao.removeByIds(maintainMsgIds);
        userMsgDigestService.deleteByDetailIds(maintainMsgIds, userId, userType);
    }

    @Override
    public void deleteAll(Long userId, Integer userType, Boolean readFlag) {
        carMaintenanceMsgDao.deleteAllByUser(userId, userType, readFlag);
        userMsgDigestService.deleteAllByUserAndKind(UserMsgDigestKindConstant.MAINTENANCE, userId, userType, readFlag, null);
    }

    @Override
    public void updateAllReadByUser(Long userId, Integer userType) {
        carMaintenanceMsgDao.updateAllReadByUser(userId, userType);
    }

    @Override
    public void updateReadAll(Long userId, Integer userType, Integer minorKind) {
        List<Integer> primaryKinds = Lists.newArrayList(UserMsgDigestKindConstant.REMIND);
        userMsgDigestService.updateReadAll(primaryKinds, userId, userType, null);
    }

    @Override
    public void updateReadBatch(String ids, Long userId, Integer userType) {
        List<UserMsgDigestDto> msgDigestes = userMsgDigestService.listByDetailIds(ids, userId, userType);
        StringBuilder digestIds = new StringBuilder();
        for(int i=0;i<msgDigestes.size();i++) {
            if(i==msgDigestes.size()-1) {
                digestIds.append(msgDigestes.get(i).getDigestId());
                break;
            }
            digestIds.append(msgDigestes.get(i).getDigestId()+",");
        }
        Map<Integer,String> kindAndIds = new HashMap<>();
        kindAndIds.put(UserMsgDigestKindConstant.MAINTENANCE, ids);
        userMsgDigestService.updateReadBatch(digestIds.toString(), kindAndIds, userId, userType);
    }

    @Override
    public void updateReadByIdsBatch(List<String> ids, Long userId, Integer userType) {
        carMaintenanceMsgDao.updateReadByIdsBatch(ids, userId, userType);
    }

    @Override
    public void insertBatch(List<CarMaintenanceMsgDto> carMaintenanceMsgDtos) {
        if (CollectionUtils.isEmpty(carMaintenanceMsgDtos)) {
            return;
        }
        carMaintenanceMsgDao.insertBatch(carMaintenanceMsgDtos);
    }
}