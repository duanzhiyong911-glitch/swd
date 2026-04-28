package com.swd.ljdw.device.service.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.swd.ljdw.base.core.exception.BaseException;
import com.swd.ljdw.commons.constant.UserConstant;
import com.swd.ljdw.commons.enums.DetailedErrorType;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.util.DateTimeUtil;
import com.swd.ljdw.device.convertor.MachineTypeAliasConvertor;
import com.swd.ljdw.device.entity.dto.mid.MachineManageAliasSearchDto;
import com.swd.ljdw.device.entity.dto.req.MachineManageAliasInsertReqDto;
import com.swd.ljdw.device.entity.dto.req.MachineManageAliasSearchReqDto;
import com.swd.ljdw.device.entity.dto.req.MachineManageAliasUpdateReqDto;
import com.swd.ljdw.device.entity.dto.req.MachineTypeAlias;
import com.swd.ljdw.device.entity.dto.res.MachineAliasRes;
import com.swd.ljdw.device.entity.po.Car;
import com.swd.ljdw.device.feign.UserService;
import com.swd.ljdw.device.mapper.core.CarDao;
import com.swd.ljdw.device.mapper.core.MachineManageAliasDao;
import com.swd.ljdw.device.service.MachineManageAliasService;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 型号配置目标用户相关服务
 */
@Service
public class MachineManageAliasServiceImpl implements MachineManageAliasService {

    @Autowired
    private MachineManageAliasDao machineManageAliasDao;

    @Autowired
    private UserService userService;

    @Autowired
    private CarDao carDao;

    @Override
    public IPage<MachineAliasRes> selectMachineAlias(Long entId, MachineManageAliasSearchReqDto machineManageAliasSearchReqDto) {
        Page<MachineAliasRes> page = Page.of(machineManageAliasSearchReqDto.getPageIndex(), machineManageAliasSearchReqDto.getPageSize());
        MachineManageAliasSearchDto machineManageAliasSearchDto = MachineTypeAliasConvertor.INSTANCE.machineManageAliasSearchDtofromMachineManageAliasSearchReqDto(entId, machineManageAliasSearchReqDto);
        return machineManageAliasDao.selectMachineAliasList(page, machineManageAliasSearchDto);
    }

    @Override
    public void insertMachineAlias(Long entId, MachineManageAliasInsertReqDto machineManageAliasInsertReqDto) {
        MachineTypeAlias machineTypeAlias = MachineTypeAliasConvertor.INSTANCE.fromMachineManageAliasInsertReqDto(machineManageAliasInsertReqDto);
        machineTypeAlias.setCreateTime(DateTimeUtil.getUTCNowTime());
        machineTypeAlias.setEntId(entId);
        checkInsertAlias(machineTypeAlias);
        machineManageAliasDao.insertMachineAliasInfo(machineTypeAlias);
    }

    private void checkInsertAlias(MachineTypeAlias machineTypeAlias){
        Integer machineTypeCount = machineManageAliasDao.selectAliasByEntIdAndMachineTypeId(machineTypeAlias);
        if (machineTypeCount > 0){
            throw new BaseException(DetailedErrorType.DATA_ALREADY_EXISTS);
        }

        machineTypeCount = machineManageAliasDao.selectAliasByEntIdAndAlias(machineTypeAlias);
        if (machineTypeCount > 0){
            throw new BaseException(DetailedErrorType.DATA_ALREADY_EXISTS);
        }
    }


    @Override
    public void updateMachineAlias(Long entId, MachineManageAliasUpdateReqDto machineManageAliasUpdateReqDto) {
        MachineTypeAlias machineTypeAlias = MachineTypeAliasConvertor.INSTANCE.fromMachineManageAliasUpdateReqDto(machineManageAliasUpdateReqDto);
        machineTypeAlias.setEntId(entId);
        checkAlias(machineTypeAlias);
        machineManageAliasDao.updateMachineAliasInfo(machineTypeAlias);
    }

    private void checkAlias(MachineTypeAlias machineTypeAlias){
        Integer count = machineManageAliasDao.selectAliasByEntIdAndAlias(machineTypeAlias);
        if (count > 0){
            throw new BaseException(DetailedErrorType.DATA_ALREADY_EXISTS);
        }
    }

    @Override
    public void deleteMachineAlias(Long id) {
        machineManageAliasDao.deleteMachineAliasInfo(id);
    }

    /**
     * 根据用户上下级关系返回关系链路最近的一个别名设置值
     * @param user
     * @param machineTypeId
     * @return
     */
    @Override
    public String selectMachineAliasByMachineTypeId(TokenUser user, Integer machineTypeId) {
        Map<Integer/* machineTypeId */, String/* machineAlias */> machineNameMap = selectMachineAliasByMachineTypeIdWitnMap(user, Collections.singletonList(machineTypeId));
        return machineNameMap.get(machineTypeId);
    }

    @Override
    public Map<Integer/* machineTypeId */, String/* machineAlias */>  selectMachineAliasByMachineTypeIdWitnMap(TokenUser user, List<Integer> machineTypeIdList) {
        if (CollectionUtils.isEmpty(machineTypeIdList)) {
            return Collections.emptyMap();
        }

        Long deviceOwnerEntId;
        if (Objects.equals(UserConstant.USER_TYPE_SAAS, user.getUserType())
                || Objects.equals(UserConstant.USER_TYPE_EMAIL, user.getUserType())) {
            deviceOwnerEntId = user.getEntId();
        } else if (Objects.equals(UserConstant.USER_TYPE_CAR, user.getUserType())) {
            Car car = carDao.getByCarId(user.getUserId());
            deviceOwnerEntId = car.getEntId();
        } else {
            throw new BaseException(DetailedErrorType.NO_OPERATING_PERMISSION);
        }
        List<Long> entIds = userService.getEntIdListParentLink(deviceOwnerEntId);
        if (CollectionUtils.isEmpty(entIds)) {
            throw new BaseException(DetailedErrorType.DATA_NOT_EXISTS);
        }

        //型号id和用户，批量查询录入的别名信息
        List<MachineTypeAlias> machineTypeAliasList = machineManageAliasDao.selectMachineTypeAliasList(entIds, machineTypeIdList);
        if (CollectionUtils.isEmpty(machineTypeAliasList)){
            return Collections.emptyMap();
        }

        Map<Integer/* machineTypeId */, Map<Long/* entId */, String/* machineName or machineAlias */>> machineTypeMap = new HashMap<>(machineTypeAliasList.size());
        for (MachineTypeAlias machineTypeAlias : machineTypeAliasList) {
            machineTypeMap.computeIfAbsent(machineTypeAlias.getMachineTypeId(), machineTypeId -> new HashMap<>())
                    .put(machineTypeAlias.getEntId(), machineTypeAlias.getAlias());
        }

        Collections.reverse(entIds);
        return machineTypeMap.entrySet().stream()
                .collect(Collectors.toMap(Map.Entry<Integer, Map<Long, String>>::getKey,
                        entry -> getNameOrAlias(entry, entIds),
                        (oldVal, newVal) -> oldVal));
    }

    private static String getNameOrAlias(Map.Entry<Integer/* machineTypeId */, Map<Long/* entId */, String/* machineName or machineAlias */>> entry, List<Long> entIds) {
        Map<Long/* entId */, String/* machineName or machineAlias */> entIdMap = entry.getValue();
        String nameOrAlias;
        for (Long entId : entIds) {
            nameOrAlias = entIdMap.get(entId);
            if (StringUtils.isNotBlank(nameOrAlias)) {
                return nameOrAlias;
            }
        }
        return StringUtils.EMPTY;
    }
}
