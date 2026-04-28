package com.swd.ljdw.device.mapper.core;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.swd.ljdw.device.entity.dto.req.MachineSettingReqDto;
import com.swd.ljdw.device.entity.dto.req.MachineTypeReqDto;
import com.swd.ljdw.device.entity.dto.res.MachineSettingResDto;
import com.swd.ljdw.device.entity.po.MachineType;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * @author admin
 */
@Mapper
public interface MachineTypeDao {

    /**
     * 查询所有
     * @return
     */
    List<MachineType> getAll();

    /**
     * 获取设备类型
     * @param carId 设备id
     * @return MachineType
     */
    MachineType getByCarId(Long carId);

    /**
     * 获取设备类型
     *
     * @param machineTypeId 设备类型id
     * @return MachineType
     */
    MachineType getByMachineTypeId(@Param("machineTypeId") Integer machineTypeId);

    /**
     * 获取设备类型
     *
     * @param machineTypeIds 设备类型id列表
     * @return MachineType
     */
    List<MachineType> listByMachineTypeIds(@Param("machineTypeIds") List<Integer> machineTypeIds);

    List<MachineType> getAllByBuzType(int buzType);

    List<MachineSettingResDto> getMachineSettingAll();

    IPage<MachineSettingResDto> getMachineSetting(@Param("page") Page<MachineSettingResDto> page, @Param("param") MachineSettingReqDto machineSettingReqDto);

    void updateDeleteByMachineTypeId(@Param("machineTypeId") Integer machineTypeId);

    void insertMachineType(MachineTypeReqDto machineTypeReqDto);

    Integer selectCountByMachineTypeName(@Param("machineTypeName") String machineTypeName);

    void updateMachineType(MachineTypeReqDto machineTypeReqDto);
}
