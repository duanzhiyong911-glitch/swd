package com.swd.ljdw.device.service.impl;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.swd.ljdw.api.pojo.user.employee.RemoteEmployeeBriefInfoDto;
import com.swd.ljdw.commons.constant.MqMsgIdConstant;
import com.swd.ljdw.commons.constant.RocketMQConstant;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.util.PageUtils;
import com.swd.ljdw.device.entity.dto.CarSaleDetailDto;
import com.swd.ljdw.device.entity.po.CarImport;
import com.swd.ljdw.device.entity.po.CarSale;
import com.swd.ljdw.device.entity.pojo.CarChangeInfoDto;
import com.swd.ljdw.device.entity.pojo.MqMsg;
import com.swd.ljdw.device.entity.pojo.query.CarSaleReq;
import com.swd.ljdw.device.feign.UserService;
import com.swd.ljdw.device.mapper.core.CarSaleDao;
import com.swd.ljdw.device.service.AuthService;
import com.swd.ljdw.device.service.CarSaleDetailService;
import com.swd.ljdw.device.service.CarSaleService;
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
 *
 * @author saiuna
 * @date 2021-01-29 21:51:02
 */
@Service("carSaleService")
public class CarSaleServiceImpl implements CarSaleService {
    private static final int BATCH_SIZE = 280;
    @Autowired
    private CarSaleDao carSaleDao;
    @Autowired
    private MQProducer mQProducer;
    @Autowired
    private CarSaleDetailService carSaleDetailService;
    @Autowired
    private UserService userService;
    @Autowired
    private MachineTypeService machineTypeService;
    @Autowired
    private AuthService authService;

    /**
     * 获取列表
     *
     * @author saiuna
     * @date 2021-01-29 21:51:02
     */
    @Override
    public List<CarSale> getList(Map<String, Object> params){
        return  carSaleDao.getList(params);
    }

    @Override
    public Integer getListCount(Map<String, Object> params){
        return  carSaleDao.getListCount(params);
    }

    @Override
    public void update(CarSale carSale){
        carSaleDao.update(carSale);
    }

    @Override
    public CarSale selectById(Long saleId){
        return carSaleDao.selectById(saleId);
    }

    @Override
    public void insert(CarSale carSale){
         carSaleDao.insert(carSale);
    }

    @Override
    public void removeByIds(List<Long> saleIds){
         carSaleDao.removeByIds(saleIds);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void handleAndSave(CarSale carSale) {
        if (carSale == null || CollectionUtils.isEmpty(carSale.getCars())) {
            return;
        }

        Set<Long> entIds = new HashSet<>();
        entIds.add(carSale.getOperateEntId());
        entIds.add(carSale.getTargetEntId());
        List<CarChangeInfoDto> cars = carSale.getCars();
        for (CarChangeInfoDto car : cars) {
            entIds.add(car.getEntId());
        }

        Map<Long, String> entNameMap = userService.getEntNameMap(entIds);
        Map<Long, RemoteEmployeeBriefInfoDto> adminMap = userService.getSupperAdminOfEntMap(entIds);
        Map<Integer, String> machineTypeNameMap = machineTypeService.getMachineTypeMapWithName();

        carSale.setOperateEntName(entNameMap.getOrDefault(carSale.getOperateEntId(), StringUtils.EMPTY));
        carSale.setTargetEntName(entNameMap.getOrDefault(carSale.getTargetEntId(), StringUtils.EMPTY));

        carSaleDao.insert(carSale);
        Long saleId = carSale.getSaleId();

        List<CarSaleDetailDto> detailList = new ArrayList<>(cars.size());
        for (CarChangeInfoDto car : cars) {
            CarSaleDetailDto carSaleDetail = new CarSaleDetailDto();
            carSaleDetail.setSaleId(saleId);
            carSaleDetail.setImei(car.getImei());
            carSaleDetail.setMachineTypeId(car.getMachineType());
            carSaleDetail.setMachineTypeName(machineTypeNameMap.getOrDefault(car.getMachineType(), StringUtils.EMPTY));
            carSaleDetail.setMachineName(car.getMachineName());
            carSaleDetail.setOriginEntId(car.getEntId());
            carSaleDetail.setOriginEntName(entNameMap.getOrDefault(car.getEntId(), StringUtils.EMPTY));
            RemoteEmployeeBriefInfoDto remoteEmployeeBriefInfoDto = adminMap.get(car.getEntId());
            if (Objects.nonNull(remoteEmployeeBriefInfoDto)) {
                carSaleDetail.setOriginAdminId(remoteEmployeeBriefInfoDto.getEmployeeId());
                carSaleDetail.setOriginAdminName(remoteEmployeeBriefInfoDto.getUserName());
            }
            detailList.add(carSaleDetail);
        }

        //分批导入
        List<List<CarSaleDetailDto>> subList = ListUtils.subList(detailList, BATCH_SIZE);
        for (List<CarSaleDetailDto> sub : subList) {
            carSaleDetailService.insertBatch(sub);
        }
    }

    @Override
    public void asyncHandleAndSave(CarSale carSale) {
        if (carSale == null || CollectionUtils.isEmpty(carSale.getCars())) {
            return;
        }
        MqMsg<CarSale> mqMsg = new MqMsg<>();
        mqMsg.setMsgId(MqMsgIdConstant.MQ_MSG_ID_CAR_SALE);
        mqMsg.setData(carSale);
        mQProducer.sendCarBusiness(RocketMQConstant.TOPIC_CAR_BUSINESS, JSONObject.toJSONString(mqMsg));
    }

    @Override
    public IPage<CarSale> getList(TokenUser tokenUser, CarSaleReq req) {
        if (Objects.nonNull(req.getOperateEntId())) {
            authService.checkEntAuth(tokenUser, req.getOperateEntId());
        }
        if (Objects.nonNull(req.getTargetEntId())) {
            authService.checkEntAuth(tokenUser, req.getTargetEntId());
        }
        Page<CarImport> page = Page.of(PageUtils.toCurrentPage(req.getOffset(), req.getPageSize()), req.getPageSize());
        return carSaleDao.getPage(page, Objects.isNull(req.getOperateEntId()) ? tokenUser.getEntId() : req.getOperateEntId(), req.getTargetEntId(), req.getStartTime(), req.getEndTime(), req.getSubFlag());
    }

    @Override
    public Long getSaleCount(TokenUser tokenUser, CarSaleReq req) {
        if (Objects.nonNull(req.getOperateEntId())) {
            authService.checkEntAuth(tokenUser, req.getOperateEntId());
        }
        if (Objects.nonNull(req.getTargetEntId())) {
            authService.checkEntAuth(tokenUser, req.getTargetEntId());
        }
        Long saleCount = carSaleDao.getSaleCount(Objects.isNull(req.getOperateEntId()) ? tokenUser.getEntId() : req.getOperateEntId(), req.getTargetEntId(), req.getStartTime(), req.getEndTime(), req.getSubFlag());
        return Objects.isNull(saleCount) ? 0L : saleCount;
    }

}