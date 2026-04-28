package com.swd.ljdw.device.service.impl;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.swd.ljdw.commons.constant.BatchLimitConstant;
import com.swd.ljdw.commons.constant.MqMsgIdConstant;
import com.swd.ljdw.commons.constant.RocketMQConstant;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.util.PageUtils;
import com.swd.ljdw.device.entity.dto.CarDto;
import com.swd.ljdw.device.entity.po.CarImport;
import com.swd.ljdw.device.entity.po.CarImportDetail;
import com.swd.ljdw.device.entity.pojo.MqMsg;
import com.swd.ljdw.device.entity.pojo.query.CarImportReq;
import com.swd.ljdw.device.mapper.core.CarImportDao;
import com.swd.ljdw.device.service.AuthService;
import com.swd.ljdw.device.service.CarImportDetailService;
import com.swd.ljdw.device.service.CarImportService;
import com.swd.ljdw.device.service.MachineTypeService;
import com.swd.ljdw.device.service.mq.MQProducer;
import com.swd.ljdw.device.util.ListUtils;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 *
 * @author saiuna
 * @date 2021-01-29 21:51:02
 */
@Service("carImportService")
public class CarImportServiceImpl implements CarImportService {

    @Autowired
    private CarImportDao carImportDao;
    @Autowired
    private MQProducer mQProducer;
    @Autowired
    private MachineTypeService machineTypeService;
    @Autowired
    private CarImportDetailService carImportDetailService;
    @Autowired
    private AuthService authService;

    /**
     * 获取列表
     *
     * @author saiuna
     * @date 2021-01-29 21:51:02
     */
    @Override
    public List<CarImport> getList(Map<String, Object> params){
        return  carImportDao.getList(params);
    }

    @Override
    public Integer getListCount(Map<String, Object> params){
        return  carImportDao.getListCount(params);
    }

    @Override
    public void update(CarImport carImport){
        update(carImport);
    }

    @Override
    public CarImport selectById(Long importId){
        return carImportDao.selectById(importId);
    }

    @Override
    public void insert(CarImport carImport){
         carImportDao.insert(carImport);
    }

    @Override
    public void removeByIds(List<Long> importIds){
         carImportDao.removeByIds(importIds);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void handleAndSave(CarImport carImport) {
        if (carImport == null || CollectionUtils.isEmpty(carImport.getCars())) {
            return;
        }
        Map<Integer, String> machineTypeNameMap = machineTypeService.getMachineTypeMapWithName();

        carImportDao.insert(carImport);
        Long importId = carImport.getImportId();

        List<CarImportDetail> list = new ArrayList<>();
        for (CarDto car : carImport.getCars()) {
            CarImportDetail carImportDetail = new CarImportDetail();
            carImportDetail.setImportId(importId);
            carImportDetail.setImei(car.getImei());
            carImportDetail.setMachineTypeId(car.getMachineType());
            carImportDetail.setMachineTypeName(machineTypeNameMap.getOrDefault(car.getMachineType(), StringUtils.EMPTY));
            carImportDetail.setMachineName(car.getMachineName());
            list.add(carImportDetail);
        }

        //分批导入
        List<List<CarImportDetail>> subList = ListUtils.subList(list, BatchLimitConstant.MAX_COUNT_1000);
        for (List<CarImportDetail> sub : subList) {
            carImportDetailService.insertBatch(sub);
        }
    }

    @Override
    public void asyncHandleAndSave(CarImport carImport) {
        if (carImport == null || CollectionUtils.isEmpty(carImport.getCars())) {
            return;
        }
        MqMsg<CarImport> mqMsg = new MqMsg<>();
        mqMsg.setMsgId(MqMsgIdConstant.MQ_MSG_ID_CAR_IMPORT);
        mqMsg.setData(carImport);
        mQProducer.sendCarBusiness(RocketMQConstant.TOPIC_CAR_BUSINESS, JSONObject.toJSONString(mqMsg));
    }

    @Override
    public IPage<CarImport> getList(TokenUser tokenUser, CarImportReq req) {
        if (Objects.nonNull(req.getOperateEntId())) {
            authService.checkEntAuth(tokenUser, req.getOperateEntId());
        }
        if (Objects.nonNull(req.getTargetEntId())) {
            authService.checkEntAuth(tokenUser, req.getTargetEntId());
        }
        Page<CarImport> page = Page.of(PageUtils.toCurrentPage(req.getOffset(), req.getPageSize()), req.getPageSize());
        return carImportDao.getPage(page, Objects.isNull(req.getOperateEntId()) ? tokenUser.getEntId() : req.getOperateEntId(), req.getTargetEntId(), req.getStartTime(), req.getEndTime(), req.getSubFlag(), req.getPackVersion());
    }

    @Override
    public Long getImportCount(TokenUser tokenUser, CarImportReq req) {
        if (Objects.nonNull(req.getOperateEntId())) {
            authService.checkEntAuth(tokenUser, req.getOperateEntId());
        }
        if (Objects.nonNull(req.getTargetEntId())) {
            authService.checkEntAuth(tokenUser, req.getTargetEntId());
        }
        Long importCount = carImportDao.getImportCount(Objects.isNull(req.getOperateEntId()) ? tokenUser.getEntId() : req.getOperateEntId(), req.getTargetEntId(), req.getStartTime(), req.getEndTime(), req.getSubFlag());
        return Objects.isNull(importCount) ? 0L : importCount;
    }

    @Override
    public CarImport get(Long importId) {
        return carImportDao.get(importId);
    }
}