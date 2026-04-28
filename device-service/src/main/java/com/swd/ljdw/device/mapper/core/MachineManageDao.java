package com.swd.ljdw.device.mapper.core;


import com.swd.ljdw.device.entity.dto.MachineManageDto;
import com.swd.ljdw.device.entity.po.MachineManage;
import org.apache.ibatis.annotations.Mapper;
import java.util.List;
import java.util.Map;

/**
 * @Description
 * @Author ZCone
 * @Since 2022/5/13 11:47
 */
@Mapper
public interface MachineManageDao {

    /**
     * 新增设备管理
     * @param dto 入参
     */
    void addMachineManage(MachineManageDto dto);

    /**
     * 根据主键id查询
     * @param id 主键id
     * @return machineManage
     */
    MachineManage getById(Long id);

    /**
     * 更新设备管理
     * @param machineManage 设备管理
     */
    void updateMachineManage(MachineManage machineManage);

    /**
     * 分页查询所有设备管理数量
     * @param params 参数
     * @return Integer
     */
    Integer countAll(Map<String, Object> params);

    /**
     * 分页查询所有设备管理
     * @param params 参数
     * @return list
     */
    List<MachineManage> getAll(Map<String, Object> params);

    /**
     * 删除单个设备管理
     * @param id 主键id
     */
    void deleteMachineManage(Long id);
}
