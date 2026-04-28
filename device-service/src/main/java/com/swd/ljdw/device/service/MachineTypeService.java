package com.swd.ljdw.device.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.device.entity.dto.req.MachineSettingReqDto;
import com.swd.ljdw.device.entity.dto.req.MachineTypeImportRes;
import com.swd.ljdw.device.entity.dto.req.MachineTypeReqDto;
import com.swd.ljdw.device.entity.dto.res.MachineSettingResDto;
import com.swd.ljdw.device.entity.po.MachineType;

import java.util.List;
import java.util.Map;

/**
 * @author admin
 */
public interface MachineTypeService {
    /**
     * 根据设备类型id查询
     * @param machineTypeId
     * @return
     */
    MachineType getByMachineTypeId(Integer machineTypeId);

    /**
     * 查询所有
     * @return
     */
    List<MachineType> getAllByUserBuzType();

    /**
     * 查询所有
     * @return
     */
    Map<Integer, MachineType> getAllMap();

    /**
     * <pre>return 所有设备名称
     * key： machineTypeId
     * value： machineTypeName
     * </pre>
     */
    Map<Integer, String> getMachineTypeMapWithName();

    /**
     * 获取设备类型
     * @param carId 设备id
     * @return MachineType
     */
    MachineType getByCarId(Long carId);

    List<MachineType> getByMachineTypeIds(List<Integer> machineTypeIds);

    List<MachineType> getAllByUserBuzType(TokenUser tokenUser);

    List<MachineType> getAllByBuzType(Integer buzType);

    String getMachineTypeName(TokenUser tokenUser, Integer machineType);

    MachineType getByMachineTypeId(TokenUser tokenUser, Integer machineTypeId);

    IPage<MachineSettingResDto> getMachineSettingPage(MachineSettingReqDto machineSettingReqDto);

    IPage<MachineSettingResDto> getMachineAliasSettingPage(TokenUser tokenUser, MachineSettingReqDto machineSettingReqDto);

    MachineType info(Integer machineTypeId);

    void updateDeleteByMachineType(Integer machineTypeId);

    void insertMachineType(MachineTypeReqDto machineTypeReqDto);

    void updateMachineType(MachineTypeReqDto machineTypeReqDto);

    List<MachineTypeImportRes> getAllByUser(TokenUser user);
}
