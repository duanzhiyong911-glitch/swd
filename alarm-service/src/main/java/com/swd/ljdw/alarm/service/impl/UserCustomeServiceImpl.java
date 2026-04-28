package com.swd.ljdw.alarm.service.impl;

import com.google.common.collect.Maps;
import com.swd.ljdw.alarm.entity.dto.mid.EnterpriseDto;
import com.swd.ljdw.alarm.entity.dto.res.CarVo;
import com.swd.ljdw.alarm.feign.DepartmentService;
import com.swd.ljdw.alarm.feign.EnterpriseService;
import com.swd.ljdw.alarm.service.DeviceService;
import com.swd.ljdw.alarm.service.UserCustomeService;
import com.swd.ljdw.api.pojo.user.department.RemoteDepartmentDto;
import com.swd.ljdw.commons.constant.EntType;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.util.UserUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

@Slf4j
@Service
public class UserCustomeServiceImpl implements UserCustomeService {

    @Autowired
    private DeviceService deviceService;
    @Autowired
    private DepartmentService departmentService;
    @Autowired
    private EnterpriseService enterpriseService;


    @Override
    /**
     * 查询所属客户名称
     * @param carIdDeptIdMap
     * @param userToken
     * @return
     */
    public Map<Long, String> getCustomeName(Map<Long, Long> carIdEntdMap, TokenUser userToken) {
        HashMap<Long, String> resultMap = Maps.newHashMap();
        if (UserUtils.singleDevice(userToken)){
            Long carId = carIdEntdMap.keySet().stream().findFirst().orElse(userToken.getUserId());
            CarVo carVo = deviceService.getByCarId(carId);
            resultMap.put(carVo.getCarId(), carVo.getMachineName());
            return resultMap;
        }
        List<Long> entIds = carIdEntdMap.values().stream().collect(Collectors.toList());
        List<EnterpriseDto> enterpriseDtoList = enterpriseService.getEnterpriseByIds(entIds);
        for (Map.Entry<Long, Long> longLongEntry : carIdEntdMap.entrySet()) {
            Long carId = longLongEntry.getKey();
            Long entId = longLongEntry.getValue();
            EnterpriseDto enterpriseDto = enterpriseDtoList.stream().filter(de -> de.getEntId().equals(entId)).findFirst().orElse(null);
            resultMap.put(carId, Objects.isNull(enterpriseDto)?"":enterpriseDto.getEntName());
        }
        return resultMap;
    }

}
