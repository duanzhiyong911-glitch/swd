package com.swd.ljdw.device.service.impl;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.swd.ljdw.base.core.exception.BaseException;
import com.swd.ljdw.commons.constant.MqMsgIdConstant;
import com.swd.ljdw.commons.constant.RocketMQConstant;
import com.swd.ljdw.commons.enums.DetailedErrorType;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.util.PageUtils;
import com.swd.ljdw.device.entity.dto.req.CarAllocateReq;
import com.swd.ljdw.device.entity.po.CarAllocate;
import com.swd.ljdw.device.entity.po.CarAllocateDetail;
import com.swd.ljdw.device.entity.po.CarImport;
import com.swd.ljdw.device.entity.pojo.CarChangeInfoDto;
import com.swd.ljdw.device.entity.pojo.MqMsg;
import com.swd.ljdw.device.feign.UserService;
import com.swd.ljdw.device.mapper.core.CarAllocateDao;
import com.swd.ljdw.device.mapper.core.CarAllocateDetailDao;
import com.swd.ljdw.device.service.CarAllocateService;
import com.swd.ljdw.device.service.MachineTypeService;
import com.swd.ljdw.device.service.mq.MQProducer;
import com.swd.ljdw.device.util.ListUtils;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

/**
 * @author LSY
 * @since 2024/3/26
 */
@Service
public class CarAllocateServiceImpl implements CarAllocateService {
    private static final int BATCH_SIZE = 250;
    @Autowired
    private UserService userService;
    @Autowired
    private CarAllocateDao carAllocateDao;
    @Autowired
    private MQProducer mqProducer;
    @Autowired
    private CarAllocateDetailDao carAllocateDetailDao;
    @Autowired
    private MachineTypeService machineTypeService;

    @Override
    public IPage<CarAllocate> getList(TokenUser tokenUser, CarAllocateReq req) {
        Long deptId = userService.getDeptIdByEmployeeId(tokenUser.getUserId());
        List<Long> deptIdList = userService.getDeptIdListByEmployee(tokenUser.getUserId(), deptId);
        if (Objects.nonNull(req.getTargetDeptId()) && !deptIdList.contains(req.getTargetDeptId())) {
            throw new BaseException(DetailedErrorType.NO_DATA_PERMISSION);
        }
        deptIdList = Objects.nonNull(req.getTargetDeptId()) ? Collections.singletonList(req.getTargetDeptId()) : deptIdList;
        Page<CarImport> page = Page.of(PageUtils.toCurrentPage(req.getOffset(), req.getPageSize()), req.getPageSize());
        return carAllocateDao.getPage(page, deptIdList, req.getStartTime(), req.getEndTime());
    }

    @Override
    public void asyncHandleAndSave(CarAllocate carAllocate) {
        if (carAllocate == null || CollectionUtils.isEmpty(carAllocate.getCars())) {
            return;
        }
        MqMsg<CarAllocate> mqMsg = new MqMsg<>();
        mqMsg.setMsgId(MqMsgIdConstant.MQ_MSG_ID_CAR_ALLOCATE);
        mqMsg.setData(carAllocate);
        mqProducer.sendCarBusiness(RocketMQConstant.TOPIC_CAR_BUSINESS, JSONObject.toJSONString(mqMsg));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void handleAndSave(CarAllocate carAllocate) {
        if (carAllocate == null || CollectionUtils.isEmpty(carAllocate.getCars())) {
            return;
        }

        Set<Long> deptIds = new HashSet<>();
        deptIds.add(carAllocate.getOperateDeptId());
        deptIds.add(carAllocate.getTargetDeptId());
        List<CarChangeInfoDto> cars = carAllocate.getCars();
        for (CarChangeInfoDto car : cars) {
            deptIds.add(car.getDeptId());
        }

        Map<Long, String> deptNameMap = userService.getDeptNameMap(new ArrayList<>(deptIds));
        Map<Integer, String> machineTypeNameMap = machineTypeService.getMachineTypeMapWithName();

        carAllocate.setOperateDeptName(deptNameMap.getOrDefault(carAllocate.getOperateDeptId(), StringUtils.EMPTY));
        carAllocate.setTargetDeptName(deptNameMap.getOrDefault(carAllocate.getTargetDeptId(), StringUtils.EMPTY));

        carAllocateDao.insert(carAllocate);
        Long allocateId = carAllocate.getAllocateId();

        List<CarAllocateDetail> detailList = new ArrayList<>(cars.size());
        for (CarChangeInfoDto car : cars) {
            CarAllocateDetail carAllocateDetail = new CarAllocateDetail();
            carAllocateDetail.setAllocateId(allocateId);
            carAllocateDetail.setImei(car.getImei());
            carAllocateDetail.setMachineTypeId(car.getMachineType());
            carAllocateDetail.setMachineTypeName(machineTypeNameMap.getOrDefault(car.getMachineType(), StringUtils.EMPTY));
            carAllocateDetail.setMachineName(car.getMachineName());
            carAllocateDetail.setOriginDeptId(car.getDeptId());
            carAllocateDetail.setOriginDeptName(deptNameMap.getOrDefault(car.getDeptId(), StringUtils.EMPTY));
            detailList.add(carAllocateDetail);
        }

        //分批导入
        List<List<CarAllocateDetail>> subList = ListUtils.subList(detailList, BATCH_SIZE);
        for (List<CarAllocateDetail> sub : subList) {
            carAllocateDetailDao.insertBatch(sub);
        }
    }
}
