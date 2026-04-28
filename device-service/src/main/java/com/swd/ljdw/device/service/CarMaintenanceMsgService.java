package com.swd.ljdw.device.service;

import com.swd.ljdw.device.entity.dto.CarMaintenanceMsgDto;
import com.swd.ljdw.device.entity.pojo.CarMaintenance;

import java.util.List;
import java.util.Map;

/**
 * 里程保养消息
 *
 * @author saiuna
 * @date 2021-04-27 09:55:31
 */
public interface CarMaintenanceMsgService {

    /**
     * 获取 里程保养消息 列表
     *
     * @param params 参数
     * @return List<CarMaintenanceMsgDto>
     * @author saiuna
     */
    List<CarMaintenanceMsgDto> getList(Map<String, Object> params);

    /**
     * 获取里程保养信息
     * @param maintainMsgId 里程保养消息id
     * @return CarMaintenance
     */
    CarMaintenance getInfoByMaintainMsgId(String maintainMsgId);

    /**
     * 获取数量
     *
     * @param params 筛选参数
     * @return 数量
     */
    Integer getListCount(Map<String, Object> params);

    void update(CarMaintenanceMsgDto carMaintenanceMsg);

    CarMaintenanceMsgDto selectById(String maintainMsgId);

    /**
     * 批量删除
     * @author saiuna
     * @date 2021-04-27 09:55:31
     */
    void removeByIds(List<String> maintainMsgIds, Long userId, Integer userType);

    void deleteAll(Long userId, Integer userType, Boolean readFlag);

    void updateAllReadByUser(Long userId, Integer userType);

    void updateReadAll(Long userId, Integer userType, Integer minorKind);

    void updateReadBatch(String ids, Long userId, Integer userType);

    void updateReadByIdsBatch(List<String> ids, Long userId, Integer userType);

    /**
     * 批量插入
     * @param carMaintenanceMsgDtos 里程保养信息
     */
    void insertBatch(List<CarMaintenanceMsgDto> carMaintenanceMsgDtos);

}

