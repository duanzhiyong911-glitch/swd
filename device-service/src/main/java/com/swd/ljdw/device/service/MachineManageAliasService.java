package com.swd.ljdw.device.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.device.entity.dto.req.MachineManageAliasInsertReqDto;
import com.swd.ljdw.device.entity.dto.req.MachineManageAliasSearchReqDto;
import com.swd.ljdw.device.entity.dto.req.MachineManageAliasUpdateReqDto;
import com.swd.ljdw.device.entity.dto.res.MachineAliasRes;

import java.util.List;
import java.util.Map;

/**
 * 型号配置目标用户相关服务
 */
public interface MachineManageAliasService {


    /**
     * 分页获取型号管理信息
     */
    IPage<MachineAliasRes> selectMachineAlias(Long entId, MachineManageAliasSearchReqDto machineManageAliasSearchReqDto);

    /**
     * 新增型号管理信息
     */
    void insertMachineAlias(Long entId, MachineManageAliasInsertReqDto machineManageAliasReq);

    /**
     * 编辑型号管理信息
     */
    void updateMachineAlias(Long entId, MachineManageAliasUpdateReqDto machineManageAliasUpdateReqDto);


    /**
     * 删除型号管理信息
     */
    void deleteMachineAlias(Long id);

    /**
     * 根据型号id获取经销商设置的别名,上下级链路
     */
    String selectMachineAliasByMachineTypeId(TokenUser user, Integer machineTypeId);

    /**
     * 根据型号id获取经销商设置的别名,上下级链路,返回型号id对应的map
     */
    Map<Integer/* machineTypeId */, String/* machineAlias */>  selectMachineAliasByMachineTypeIdWitnMap(TokenUser user, List<Integer> machineTypeId);



}
