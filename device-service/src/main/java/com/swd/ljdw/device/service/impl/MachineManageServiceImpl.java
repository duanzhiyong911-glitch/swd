package com.swd.ljdw.device.service.impl;

import com.swd.ljdw.base.core.exception.BaseException;
import com.swd.ljdw.commons.enums.DetailedErrorType;
import com.swd.ljdw.commons.util.DateTimeUtil;
import com.swd.ljdw.device.entity.dto.MachineManageDto;
import com.swd.ljdw.device.entity.po.MachineManage;
import com.swd.ljdw.device.mapper.core.MachineManageDao;
import com.swd.ljdw.device.service.MachineManageService;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @Description
 * @Author ZCone
 * @Since 2022/5/13 11:48
 */
@Service
public class MachineManageServiceImpl implements MachineManageService {

    @Resource
    private MachineManageDao machineManageDao;

    @Override
    public void addMachineManage(MachineManageDto dto) {
        dto.setRemark(dto.getRemark() == null ? "" : dto.getRemark());
        dto.setCreateTime(DateTimeUtil.getUTCNowTime());
        dto.setUpdateTime(DateTimeUtil.getUTCNowTime());
        machineManageDao.addMachineManage(dto);
    }

    @Override
    public void updateMachineManage(MachineManageDto dto) {
        MachineManage machineManage = machineManageDao.getById(dto.getId());
        machineManage.setMachineName(dto.getMachineName());
        machineManage.setAgreement(dto.getAgreement());
        machineManage.setServer(dto.getServer());
        machineManage.setImageUrl(dto.getImageUrl());
        machineManage.setRemark(dto.getRemark());
        machineManage.setSort(dto.getSort());
        machineManage.setUpdateTime(DateTimeUtil.getUTCNowTime());
        machineManageDao.updateMachineManage(machineManage);
    }

    @Override
    public Integer countAll(MachineManageDto dto) {
        Map<String, Object> params = new HashMap<>();
        params.put("machineName", dto.getMachineName());
        return machineManageDao.countAll(params);
    }

    @Override
    public List<MachineManage> getAll(MachineManageDto dto) {
        Map<String, Object> params = new HashMap<>();
        params.put("machineName", dto.getMachineName());
        params.put("offset", dto.getOffset());
        params.put("pageSize", dto.getPageSize());
        return machineManageDao.getAll(params);
    }

    @Override
    public MachineManage getById(Long id) {
        return machineManageDao.getById(id);
    }

    @Override
    public void deleteMachineManage(Long id) {
        MachineManage machineManage = machineManageDao.getById(id);
        if (machineManage == null) {
            throw new BaseException(DetailedErrorType.DATA_NOT_EXISTS);
        }
        machineManageDao.deleteMachineManage(id);
    }
}
