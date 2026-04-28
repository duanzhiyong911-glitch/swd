package com.swd.ljdw.device.mapper.core;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.swd.ljdw.device.entity.dto.mid.MachineManageAliasSearchDto;
import com.swd.ljdw.device.entity.dto.req.MachineTypeAlias;
import com.swd.ljdw.device.entity.dto.res.MachineAliasRes;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;


@Mapper
public interface MachineManageAliasDao {

    /**
     * 获取型号管理列表
     */
    IPage<MachineAliasRes> selectMachineAliasList(@Param("page") Page<MachineAliasRes> page, @Param("param") MachineManageAliasSearchDto machineManageAliasSearchDto);

    /**
     * 插入型号别名
     */
    void insertMachineAliasInfo(MachineTypeAlias machineTypeAlias);

    /**
     * 更新型号别名信息
     * @param machineTypeAlias
     */
    void updateMachineAliasInfo(MachineTypeAlias machineTypeAlias);

    /**
     * 删除型号别名信息
     * @param machineTypeAlias
     */
    void deleteMachineAliasInfo(Long id);

    /**
     * 根据用户id和型号别名查询
     */
    Integer selectAliasByEntIdAndAlias(MachineTypeAlias machineTypeAlias);

    /**
     * 根据型号id查询型号别名
     */
    Integer selectAliasByEntIdAndMachineTypeId(MachineTypeAlias machineTypeAlias);

    /**
     * 根据用户id列表查询别名
     * @return
     */
    List<MachineTypeAlias> selectMachineTypeAliasList(@Param("entIdList") List<Long> entIdList, @Param("machineTypeIdList") List<Integer> machineTypeIdList);

}
