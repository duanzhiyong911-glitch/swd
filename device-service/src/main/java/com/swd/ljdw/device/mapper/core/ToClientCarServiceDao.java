package com.swd.ljdw.device.mapper.core;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.swd.ljdw.device.entity.pojo.ToClientCarServiceEntity;
import com.swd.ljdw.device.entity.pojo.appToClient.car.ToClientCarServiceDto;
import com.swd.ljdw.device.entity.pojo.vo.ToClientCarServiceVo;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

/**
 * @Description
 * @Author ZCone
 * @Since 2022/11/12 11:36
 */
@Mapper
public interface ToClientCarServiceDao extends BaseMapper<ToClientCarServiceEntity> {

    /**
     * 根据车辆id查找
     * @param carId 车辆id
     * @return ToClientCarServiceVo
     */
    ToClientCarServiceVo getByCarId(Long carId);

    /**
     * 批量插入
     * @param carServiceList 车辆服务信息
     */
    void batchInsert(@Param("carServiceList") List<ToClientCarServiceDto> carServiceList);


    Integer validService(@Param("carId") Long carId);

    /**
     * 更新设备服务状态
     * @param params 字段参数
     */
    void updateCarService(Map<String, Object> params);

    /**
     * 删除设备服务状态
     * @param carId 车辆id
     */
    void deleteCarServiceInfo(Long carId);



    /**
     * 获取用户绑定的且已激活未付费的车辆ids
     * @param carIds 车辆ids
     * @return carIds
     */
    List<Long> getNotOpenCarIds(@Param("carIds") List<Long> carIds);

    /**
     * 获取C端标识的车辆id
     * @param carId carId
     * @return ToClientCarServiceVo
     */
    ToClientCarServiceVo getToClientCarIdByCarId(@Param("carId") Long carId);

    List<Long> selectCarService(@Param("utcDate") String utcDate,@Param("index") Integer index);

    Integer selectCarServiceTotal(@Param("utcDate") String utcDate);

    List<ToClientCarServiceVo> getCarServiceByCarIds(List<Long> carIds);
}
