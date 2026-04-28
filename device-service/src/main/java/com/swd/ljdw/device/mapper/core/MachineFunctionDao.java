package com.swd.ljdw.device.mapper.core;

import com.swd.ljdw.api.pojo.device.VideoChannelFunctionIdRes;
import com.swd.ljdw.device.entity.dto.req.MachineFunctionReqDto;
import com.swd.ljdw.device.entity.dto.res.MachineFunctionResDto;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;


@Mapper
public interface MachineFunctionDao {

    /**
     * 插入型号 功能关联表
     * @param machineFunctionDtos
     */
    void insertMachineFunctionRelated(List<MachineFunctionReqDto> machineFunctionDtos);

    /**
     * 根据型号id删除型号功能关联表
     * @param machineTypeId
     */
    void deleteMachineFunctionByMachineTypeId(@Param("machineTypeId")Integer machineTypeId);

    List<Long> selectFunctionRelated(@Param("machineTypeId") Integer machineTypeId);

    List<MachineFunctionResDto> selectMachineFunction(@Param("functionIdList") List<Long> functionIdList);

    List<Integer> getAllMachineTypeByFunctionId(@Param("functionId") Integer functionId);

    Integer getChannelConfigByMachineTypeIdAndFunctionIds(@Param("machineTypeId")Long machineTypeId,
                                                          @Param("functionIds") List<Integer> functionIds);

    List<VideoChannelFunctionIdRes> getChannelConfigByMachineTypeIdsAndFunctionIds(@Param("machineTypeIds")List<Integer> machineTypeIds,
                                                                                 @Param("functionIds") List<Integer> functionIds);
}
