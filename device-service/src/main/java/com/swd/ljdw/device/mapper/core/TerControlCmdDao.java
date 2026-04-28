package com.swd.ljdw.device.mapper.core;


import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.swd.ljdw.device.entity.pojo.TerControlCmdTable;
import com.swd.ljdw.device.entity.pojo.carTask.TCarWorkTimerStatus;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface TerControlCmdDao{

    TerControlCmdTable getByMachineTypeId(Long machineTypeId);

    void insert(TerControlCmdTable terControlCmd);

    void update(TerControlCmdTable terControlCmd);

    void delete(Long machineTypeId);
}
