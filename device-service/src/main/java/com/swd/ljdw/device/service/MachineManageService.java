package com.swd.ljdw.device.service;

import com.swd.ljdw.device.entity.dto.MachineManageDto;
import com.swd.ljdw.device.entity.po.MachineManage;

import java.util.List;

/**
 * @Description
 * @Author ZCone
 * @Since 2022/5/13 11:48
 */
public interface MachineManageService {

    /**
     * 新增设备管理
     *
     * @param dto 入参
     */
    void addMachineManage(MachineManageDto dto);

    /**
     * 更新设备管理
     *
     * @param dto 入参
     */
    void updateMachineManage(MachineManageDto dto);

    /**
     * 获取所有设备管理信息数量
     *
     * @param dto 入参
     * @return Integer
     */
    Integer countAll(MachineManageDto dto);

    /**
     * 获取所有设备管理信息
     *
     * @param dto 入参
     * @return list
     */
    List<MachineManage> getAll(MachineManageDto dto);

    /**
     * 根据id查询
     *
     * @param id 主键id
     * @return machineManage
     */
    MachineManage getById(Long id);

    /**
     * 删除单个设备管理
     *
     * @param id 主键id
     */
    void deleteMachineManage(Long id);
}
