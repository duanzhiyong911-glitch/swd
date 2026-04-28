package com.swd.ljdw.function.pack.service.impl;

import cn.hutool.core.bean.BeanUtil;
import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.google.common.collect.Lists;
import com.swd.ljdw.api.pojo.function.pack.RemoteSaasMachineRespDto;
import com.swd.ljdw.base.core.exception.BaseException;
import com.swd.ljdw.commons.constant.YesOrNoConstant;
import com.swd.ljdw.commons.enums.ErrorTranslateCode;
import com.swd.ljdw.function.pack.entity.dto.version.DeleteVersionMachineDTO;
import com.swd.ljdw.function.pack.entity.dto.version.SaveVersionMachineDTO;
import com.swd.ljdw.function.pack.entity.po.VersionMachinetype;
import com.swd.ljdw.function.pack.mapper.core.VersionMachinetypeMapper;
import com.swd.ljdw.function.pack.service.VersionMachinetypeService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * @author zcone
 */
@Slf4j
@Service
public class VersionMachinetypeServiceImpl extends ServiceImpl<VersionMachinetypeMapper, VersionMachinetype> implements VersionMachinetypeService {

    @Override
    public List<RemoteSaasMachineRespDto> getBoundMachineTypeByVersionId(List<Long> versionIds) {
        LambdaQueryWrapper<VersionMachinetype> agentConfigDetailQuery = Wrappers.lambdaQuery(VersionMachinetype.class)
                .in(VersionMachinetype::getVersionId, versionIds);
//                .eq(VersionMachinetype::getDeleted, YesOrNoConstant.NO);

        List<VersionMachinetype> versionMachinetypeList = this.list(agentConfigDetailQuery);
        return BeanUtil.copyToList(versionMachinetypeList, RemoteSaasMachineRespDto.class);
    }

    @Override
    public List<Long> getVersionIdByMachineTypeId(Integer machineTypeId){
        LambdaQueryWrapper<VersionMachinetype> agentConfigDetailQuery = Wrappers.lambdaQuery(VersionMachinetype.class)
                .in(VersionMachinetype::getMachineTypeId, machineTypeId);
//                .eq(VersionMachinetype::getDeleted, YesOrNoConstant.NO);

        List<VersionMachinetype> versionMachinetypeList = this.list(agentConfigDetailQuery);
        return versionMachinetypeList
                .stream()
                .map(VersionMachinetype::getVersionId)
                .distinct()
                .collect(Collectors.toList());
    }

    @Override
    public void deleteVersionMachine(DeleteVersionMachineDTO reqDto) {

//        LambdaUpdateWrapper<VersionMachinetype> versionMachinetypeLambdaUpdateWrapper = Wrappers.query(VersionMachinetype.class);
//
//        versionMachinetypeLambdaUpdateWrapper.set(VersionMachinetype::getDeleted, YesOrNoConstant.YES)
//                .eq(VersionMachinetype::getVersionId, reqDto.getVersionId())
//                .eq(VersionMachinetype::getMachineTypeId, reqDto.getMachineTypeId());
//
//        this.update(versionMachinetypeLambdaUpdateWrapper);
        this.remove(
                Wrappers.<VersionMachinetype>query().lambda()
                        .eq(VersionMachinetype::getVersionId, reqDto.getVersionId())
                        .eq(VersionMachinetype::getMachineTypeId, reqDto.getMachineTypeId())
        );
    }

    @Override
    public void saveVersionMachine(SaveVersionMachineDTO reqDto) {
        List<VersionMachinetype> versionMachinetypeList = Lists.newArrayList();
        for (Integer machineTypeId : reqDto.getMachineTypeIds()) {
            VersionMachinetype versionMachinetype = new VersionMachinetype();
            versionMachinetype.setVersionId(reqDto.getVersionId());
            versionMachinetype.setMachineTypeId(machineTypeId);
//            versionMachinetype.setDeleted(YesOrNoConstant.NO);
            versionMachinetypeList.add(versionMachinetype);
        }
        try {
            this.saveBatch(versionMachinetypeList);
        } catch (DuplicateKeyException e){
            log.warn("saveVersionMachine warn,versionMachinetypeList:{}", JSON.toJSONString(versionMachinetypeList), e);
            throw new BaseException(ErrorTranslateCode.VERSION_MACHINETYPE_ERRROR);
        } catch (Exception e){
            log.error("saveVersionMachine error,versionMachinetypeList:{}", JSON.toJSONString(versionMachinetypeList), e);
            throw new BaseException(ErrorTranslateCode.VERSION_MACHINETYPE_INSERT_ERRROR);
        }

    }
}