package com.swd.ljdw.device.mapper.core;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.swd.ljdw.device.entity.dto.MaintainDeviceDetail;
import com.swd.ljdw.device.entity.dto.MaintainDeviceDetailDTO;
import com.swd.ljdw.device.entity.dto.MaintainDeviceDetailReqDTO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 运维-设备详情 Mapper 接口
 *
 * @author : icxx
 * @since 2023-10-13
 * @version 1.0
 */
@Mapper
public interface MaintainDeviceDetailMapper extends BaseMapper<MaintainDeviceDetail> {

    List<MaintainDeviceDetailDTO> findByPage(@Param("param") MaintainDeviceDetailReqDTO param);

    Integer findPageCount(@Param("param")  MaintainDeviceDetailReqDTO param);

    List<MaintainDeviceDetailDTO> selectList(@Param("param")  MaintainDeviceDetailReqDTO param);

    /**
     * 联表查询待更新手机号、绑定时间
     * @param updateTime
     * @return
     */
    List<MaintainDeviceDetailDTO> listPhoneAndBoundTimeToUpdate(String updateTime);

    /**
     * 联表查询待更新服务激活时间
     * @param updateTime
     * @return
     */
    List<MaintainDeviceDetailDTO> listServiceTimeToUpdate(String updateTime);

    /**
     * 联表查询待更新取消订单时间
     * @param updateTime
     * @return
     */
    List<MaintainDeviceDetailDTO> listCancelStatusToUpdate(String updateTime);

    /**
     * 根据carId更新Core库相关字段
     * @param maintainDeviceDetailList
     */
    void updateBatchCoreByCarId(List<MaintainDeviceDetail> maintainDeviceDetailList);

    /**
     * 根据carId更新Client库相关字段
     * @param maintainDeviceDetailList
     */
    int updateBatchClientByCarId(List<MaintainDeviceDetail> maintainDeviceDetailList);

    /**
     * 查询数据库所有carId和userId
     * @return
     */
    List<MaintainDeviceDetailDTO> listCarIdAndUserId(@Param("list") List<Long> carId);

    /**
     * 查询手机号、绑定时间
     * @param updateTime
     * @return
     */
    List<MaintainDeviceDetailDTO> listPhoneAndBoundTime(String updateTime);

    /**
     * 查询服务激活时间
     * @param updateTime
     * @return
     */
    List<MaintainDeviceDetailDTO> listServiceTime(String updateTime);


    /**
     * 查询取消订单时间
     * @param updateTime
     * @return
     */
    List<MaintainDeviceDetailDTO> listCancelStatus(String updateTime);


}
