package com.swd.ljdw.device.service;

import com.swd.ljdw.api.pojo.device.VideoChannelFunctionIdRes;
import com.swd.ljdw.device.entity.dto.req.MachineTypeReqDto;
import com.swd.ljdw.device.entity.dto.res.MachineFunctionResDto;
import com.swd.ljdw.device.entity.dto.res.MachineTypeFunctionResDto;

import java.util.List;

/**
 * 型号配置目标客户相关服务
 */
public interface MachineFunctionService {
    /**
     * 获取型号配置信息
     */
    List<MachineFunctionResDto> getMachineFunction(Integer machineTypeId);

    /**
     * 获取全部型号的配置信息
     */
    List<MachineTypeFunctionResDto> getMachineTypeFunction();

    void insertFunctionInfo(MachineTypeReqDto machineTypeReqDto, Integer machineTypeId);

    void deleteMachineFunctionByMachineTypeId(Integer machineTypeId);

    List<Integer> getAllMachineTypeByFunctionId(Integer functionId);

    Integer getLiveVideoChannelConfigByMachineTypeId(Long machineTypeId);

    Integer getVideoPlaybackChannelConfigByMachineTypeId(Long machineTypeId);

    List<VideoChannelFunctionIdRes> getLiveVideoChannelByMachineTypeIdsAndFunctionIds(List<Integer> machineTypeIds);
}
