package com.swd.ljdw.device.service.impl;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.swd.ljdw.api.pojo.user.employee.RemoteEmployeeBriefInfoDto;
import com.swd.ljdw.commons.constant.MqMsgIdConstant;
import com.swd.ljdw.commons.constant.RocketMQConstant;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.util.PageUtils;
import com.swd.ljdw.device.entity.po.CarTransfer;
import com.swd.ljdw.device.entity.po.CarTransferDetail;
import com.swd.ljdw.device.entity.pojo.CarChangeInfoDto;
import com.swd.ljdw.device.entity.pojo.MqMsg;
import com.swd.ljdw.device.entity.pojo.query.CarTransferReq;
import com.swd.ljdw.device.feign.UserService;
import com.swd.ljdw.device.mapper.core.CarTransferDao;
import com.swd.ljdw.device.service.CarTransferDetailService;
import com.swd.ljdw.device.service.CarTransferService;
import com.swd.ljdw.device.service.MachineTypeService;
import com.swd.ljdw.device.service.mq.MQProducer;
import com.swd.ljdw.device.util.ListUtils;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

/**
 *
 *
 * @author saiuna
 * @date 2021-01-22 20:33:20
 */
@Service("carTransferService")
public class CarTransferServiceImpl implements CarTransferService {

    private static final int BATCH_SIZE = 250;
    private static final Logger log = LoggerFactory.getLogger(CarTransferServiceImpl.class);
    @Autowired
    private CarTransferDao carTransferDao;
    @Autowired
    private CarTransferDetailService carTransferDetailService;
    @Autowired
    private MQProducer mQProducer;
    @Autowired
    private MachineTypeService machineTypeService;
    @Autowired
    private UserService userService;
    @Autowired
    private AuthServiceImpl authService;

    /**
     * 获取列表
     *
     * @author saiuna
     * @date 2021-01-22 20:33:20
     */
    @Override
    public List<CarTransfer> getList(Map<String, Object> params){
        return  carTransferDao.getList(params);
    }

    @Override
    public Integer getListCount(Map<String, Object> params){
        return  carTransferDao.getListCount(params);
    }

    @Override
    public void update(CarTransfer carTransfer){
        carTransferDao.update(carTransfer);
    }

    @Override
    public CarTransfer selectById(Long tranferId){
        return carTransferDao.selectById(tranferId);
    }

    @Override
    public void insert(CarTransfer carTransfer){
         carTransferDao.insert(carTransfer);
    }

    @Override
    public void removeByIds(List<Long> tranferIds){
         carTransferDao.removeByIds(tranferIds);
    }

    @Override
    public void asyncHandleAndSave(CarTransfer carTransfer) {
        if (carTransfer == null || CollectionUtils.isEmpty(carTransfer.getCars())) {
            return;
        }
        MqMsg<CarTransfer> mqMsg = new MqMsg<>();
        mqMsg.setMsgId(MqMsgIdConstant.MQ_MSG_ID_CAR_TRANSFER);
        mqMsg.setData(carTransfer);
        mQProducer.sendCarBusiness(RocketMQConstant.TOPIC_CAR_BUSINESS, JSONObject.toJSONString(mqMsg));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void handleAndSave(CarTransfer carTransfer) {
        if (carTransfer == null || CollectionUtils.isEmpty(carTransfer.getCars())) {
            return;
        }

        Set<Long> entIds = new HashSet<>();
        entIds.add(carTransfer.getOperateEntId());
        entIds.add(carTransfer.getTargetEntId());
        List<CarChangeInfoDto> cars = carTransfer.getCars();
        for (CarChangeInfoDto car : cars) {
            entIds.add(car.getEntId());
        }

        Map<Long, String> entNameMap = userService.getEntNameMap(entIds);
        Map<Long, RemoteEmployeeBriefInfoDto> adminMap = userService.getSupperAdminOfEntMap(entIds);
        Map<Integer, String> machineTypeNameMap = machineTypeService.getMachineTypeMapWithName();

        carTransfer.setOperateEntName(entNameMap.getOrDefault(carTransfer.getOperateEntId(), StringUtils.EMPTY));
        carTransfer.setTargetEntName(entNameMap.getOrDefault(carTransfer.getTargetEntId(), StringUtils.EMPTY));

        carTransferDao.insert(carTransfer);
        Long transferId = carTransfer.getTransferId();

        List<CarTransferDetail> detailList = new ArrayList<>(cars.size());
        for (CarChangeInfoDto car : cars) {
            CarTransferDetail carTransferDetail = new CarTransferDetail();
            carTransferDetail.setTransferId(transferId);
            carTransferDetail.setImei(car.getImei());
            carTransferDetail.setMachineTypeId(car.getMachineType());
            carTransferDetail.setMachineTypeName(machineTypeNameMap.getOrDefault(car.getMachineType(), StringUtils.EMPTY));
            carTransferDetail.setMachineName(car.getMachineName());
            carTransferDetail.setOriginEntId(car.getEntId());
            carTransferDetail.setOriginEntName(entNameMap.getOrDefault(car.getEntId(), StringUtils.EMPTY));
            RemoteEmployeeBriefInfoDto remoteEmployeeBriefInfoDto = adminMap.get(car.getEntId());
            if (Objects.nonNull(remoteEmployeeBriefInfoDto)) {
                carTransferDetail.setOriginAdminId(remoteEmployeeBriefInfoDto.getEmployeeId());
                carTransferDetail.setOriginAdminName(remoteEmployeeBriefInfoDto.getUserName());
            }
            detailList.add(carTransferDetail);
        }

        //分批导入
        List<List<CarTransferDetail>> subList = ListUtils.subList(detailList, BATCH_SIZE);
        for (List<CarTransferDetail> sub : subList) {
            carTransferDetailService.insertBatch(sub);
        }
    }

    @Override
    public IPage<CarTransfer> getList(TokenUser tokenUser, CarTransferReq req) {
        if (Objects.nonNull(req.getOperateEntId())) {
            authService.checkEntAuth(tokenUser, req.getOperateEntId());
        }
        if (Objects.nonNull(req.getTargetEntId())) {
            authService.checkEntAuth(tokenUser, req.getTargetEntId());
        }
        Long operateEntId = Objects.nonNull(req.getOperateEntId()) ? req.getOperateEntId() : tokenUser.getEntId();
        Page<CarTransfer> page = Page.of(PageUtils.toCurrentPage(req.getOffset(), req.getPageSize()), req.getPageSize());
        return carTransferDao.getPage(page, operateEntId, req.getTargetEntId(), req.getStartTime(), req.getEndTime(), req.getSubFlag());
    }

    @Override
    public CarTransfer get(Long transferId) {
        return carTransferDao.get(transferId);
    }
}