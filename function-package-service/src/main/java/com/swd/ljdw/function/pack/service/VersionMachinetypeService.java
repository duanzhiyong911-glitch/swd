package com.swd.ljdw.function.pack.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.swd.ljdw.api.pojo.function.pack.RemoteSaasMachineRespDto;
import com.swd.ljdw.function.pack.entity.dto.version.DeleteVersionMachineDTO;
import com.swd.ljdw.function.pack.entity.dto.version.SaveVersionMachineDTO;
import com.swd.ljdw.function.pack.entity.po.VersionMachinetype;

import java.util.List;

/**
 * @author zcone
 */
public interface VersionMachinetypeService extends IService<VersionMachinetype> {


    List<RemoteSaasMachineRespDto> getBoundMachineTypeByVersionId(List<Long> versionIds);

    List<Long> getVersionIdByMachineTypeId(Integer machineTypeId);

    void deleteVersionMachine(DeleteVersionMachineDTO reqDto);

    void saveVersionMachine(SaveVersionMachineDTO reqDto);
}