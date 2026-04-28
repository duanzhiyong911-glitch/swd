package com.swd.ljdw.device.mapper.core;

import com.swd.ljdw.device.entity.dto.CarMaintenanceMsgDto;
import com.swd.ljdw.device.entity.pojo.CarMaintenance;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

/**
 * 里程保养消息
 * 
 * @author saiuna
 * @date 2021-04-27 09:55:31
 */
@Mapper
public interface CarMaintenanceMsgDao {

    /**
     * 获取列表
     * @param params 筛选参数
     * @return List<CarMaintenanceMsgDto>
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
     * @param params 筛选参数
     * @return 数量
     */
    Integer getListCount(Map<String, Object> params);

    void update(CarMaintenanceMsgDto carMaintenanceMsg);

    CarMaintenanceMsgDto selectById(@Param("maintainMsgId") String maintainMsgId);

    void removeByIds(@Param("ids") List<String> maintainMsgIds);

    Integer deleteAllByUser(@Param("userId") Long userId, @Param("userType") Integer userType, @Param("readFlag") Boolean readFlag);


    Integer updateReadByIdsBatch(@Param("ids") List<String> ids, @Param("userId") Long userId, @Param("userType") Integer userType);

    Integer updateAllReadByUser(@Param("userId") Long userId, @Param("userType") Integer userType);

    Integer deleteByIdsBatch(Map<String,Object> params);

    void insertBatch(List<CarMaintenanceMsgDto> carMaintenanceMsgDtos);

}
