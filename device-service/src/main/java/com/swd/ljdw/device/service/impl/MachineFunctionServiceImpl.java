package com.swd.ljdw.device.service.impl;

import com.swd.ljdw.api.pojo.device.VideoChannelFunctionIdRes;
import com.swd.ljdw.device.config.VideoChannelFunctionIdConfig;
import com.swd.ljdw.device.entity.dto.req.MachineFunctionReqDto;
import com.swd.ljdw.device.entity.dto.req.MachineTypeReqDto;
import com.swd.ljdw.device.entity.dto.res.MachineFunctionResDto;
import com.swd.ljdw.device.entity.dto.res.MachineSettingResDto;
import com.swd.ljdw.device.entity.dto.res.MachineTypeFunctionResDto;
import com.swd.ljdw.device.mapper.core.MachineFunctionDao;
import com.swd.ljdw.device.mapper.core.MachineTypeDao;
import com.swd.ljdw.device.service.MachineFunctionService;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;


@Service
public class MachineFunctionServiceImpl implements MachineFunctionService {

    @Autowired
    private VideoChannelFunctionIdConfig videoChannelFunctionIdConfig;

    @Autowired
    private MachineFunctionDao machineFunctionDao;

    @Autowired
    private MachineTypeDao machineTypeDao;

    @Override
    public List<MachineFunctionResDto> getMachineFunction(Integer machineTypeId) {

        //判断是否传型号id,不传型号id则返回所有功能菜单列表
        List<MachineFunctionResDto> machineFunctionResDtoList;
        if (machineTypeId != null) {
            //返回型号对应的功能列表
            List<Long> functionIdList = machineFunctionDao.selectFunctionRelated(machineTypeId);
            if (CollectionUtils.isEmpty(functionIdList)) {
                return Collections.emptyList();
            }

            machineFunctionResDtoList = machineFunctionDao.selectMachineFunction(functionIdList);

        } else {
            //返回当前支持的型号功能列表
            machineFunctionResDtoList = machineFunctionDao.selectMachineFunction(null);
        }

        return machineFunctionResDtoList;
    }

    @Override
    public List<MachineTypeFunctionResDto> getMachineTypeFunction() {
        List<MachineSettingResDto> allMachineType = machineTypeDao.getMachineSettingAll();

        ArrayList<MachineTypeFunctionResDto> machineTypeFunctionResDtoList = new ArrayList<>();

        for (MachineSettingResDto machineType : allMachineType) {
            //返回型号对应的功能列表
            List<Long> functionIdList = machineFunctionDao.selectFunctionRelated(machineType.getMachineTypeId());
            if (CollectionUtils.isNotEmpty(functionIdList)) {
                List<MachineFunctionResDto> machineFunctionResDtoList = machineFunctionDao.selectMachineFunction(functionIdList);
                if (CollectionUtils.isNotEmpty(machineFunctionResDtoList)) {
                    MachineTypeFunctionResDto machineTypeFunctionResDtoList1 = new MachineTypeFunctionResDto();
                    machineTypeFunctionResDtoList1.setMachineTypeId(machineType.getMachineTypeId());
                    machineTypeFunctionResDtoList1.setFunctionList(machineFunctionResDtoList);
                    machineTypeFunctionResDtoList.add(machineTypeFunctionResDtoList1);
                }
            }
        }
        return machineTypeFunctionResDtoList;
    }

    /**
     * 插入相关功能表
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void insertFunctionInfo(MachineTypeReqDto machineTypeReqDto, Integer machineTypeId) {
        if (CollectionUtils.isEmpty(machineTypeReqDto.getFunctionIdList())) {
            return;
        }
        //插入功能表
        List<MachineFunctionReqDto> machineFunctionReqDtoList = new ArrayList<>();
        for (Long functionId : machineTypeReqDto.getFunctionIdList()) {
            MachineFunctionReqDto machineFunctionDto = new MachineFunctionReqDto();
            machineFunctionDto.setMachineTypeId(machineTypeId);
            machineFunctionDto.setFunctionId(functionId);
            machineFunctionReqDtoList.add(machineFunctionDto);
        }
        machineFunctionDao.insertMachineFunctionRelated(machineFunctionReqDtoList);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteMachineFunctionByMachineTypeId(Integer machineTypeId) {
        machineFunctionDao.deleteMachineFunctionByMachineTypeId(machineTypeId);
    }

    @Override
    public List<Integer> getAllMachineTypeByFunctionId(Integer functionId) {
        return machineFunctionDao.getAllMachineTypeByFunctionId(functionId);
    }

    @Override
    public Integer getLiveVideoChannelConfigByMachineTypeId(Long machineTypeId) {
        return machineFunctionDao.getChannelConfigByMachineTypeIdAndFunctionIds(machineTypeId, videoChannelFunctionIdConfig.getLiveVideoFunctionIds());
    }

    @Override
    public Integer getVideoPlaybackChannelConfigByMachineTypeId(Long machineTypeId) {
        return machineFunctionDao.getChannelConfigByMachineTypeIdAndFunctionIds(machineTypeId, videoChannelFunctionIdConfig.getPlaybackFunctionIds());
    }


    @Override
    public List<VideoChannelFunctionIdRes> getLiveVideoChannelByMachineTypeIdsAndFunctionIds(List<Integer> machineTypeIds) {
        if (CollectionUtils.isEmpty(machineTypeIds)){
            return Collections.emptyList();
        }
        return machineFunctionDao.getChannelConfigByMachineTypeIdsAndFunctionIds(machineTypeIds, videoChannelFunctionIdConfig.getLiveVideoFunctionIds());
    }
}
