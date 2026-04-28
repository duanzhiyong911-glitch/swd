package com.swd.ljdw.location.controller;

import com.swd.ljdw.api.feign.general.RemoteTestGeneralService;
import com.swd.ljdw.api.pojo.location.business.OverViewMileageReqDto;
import com.swd.ljdw.api.pojo.location.third.CarDto;
import com.swd.ljdw.base.core.util.Assert;
import com.swd.ljdw.commons.enums.DetailedErrorType;
import com.swd.ljdw.commons.enums.ErrorTranslateCode;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.commons.util.JsonResponseUtil;
import com.swd.ljdw.location.entity.po.CarPowerStatistics;
import com.swd.ljdw.location.feign.dto.CarAlarmSwitchDto;
import com.swd.ljdw.location.feign.dto.CarGroupReqDto;
import com.swd.ljdw.location.feign.service.*;
import com.swd.ljdw.location.mapper.loc.CarPowerStatisticsDao;
import com.swd.ljdw.location.service.GenPositionService;
import io.seata.spring.annotation.GlobalTransactional;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.wildfly.common.Branch;

import java.util.*;

@Api(tags = "服务间内部调用测试")
@RestController
@RequestMapping("/feignTest")
@Slf4j
public class FeignTestController extends AbstractController {

    @Autowired
    private CarAlarmSwitchService carAlarmSwitchService;

    @Autowired
    private CarOilService carOilService;

    @Autowired
    private CarService carService;

    @Autowired
    private CarStatusService carStatusService;
    @Autowired
    private DeviceService deviceService;

    @Autowired
    private MachineAlarmService machineAlarmService;
    @Autowired
    private CarPowerStatisticsDao carPowerStatisticsDao;
    @Autowired
    private RemoteTestGeneralService testGeneralService;
    @Autowired
    private GenPositionService genPositionService;

    @GetMapping("getByCarIdAndType")
    public CarAlarmSwitchDto getByCarIdAndType() {
        Long carId = 102501L;
        Integer type = 1;
        CarAlarmSwitchDto byCarIdAndType = carAlarmSwitchService.getByCarIdAndType(carId, type);
        return byCarIdAndType;
    }

    @GetMapping("getByCarId")
    public CarDto getByCarId() {
        Long carId = 102535L;
        return carService.getByCarId(carId);
    }

    @GetMapping("getImei")
    public String getImei() {
        Long carId = 102535L;
        return carService.getImei(carId);
    }

    @GetMapping("queryByUserIdAndGroupIdPage")
    public List<CarDto> queryByUserIdAndGroupIdPage() {
        Long userId = 2349L;
        Long carGroupId = 0L;
        List<CarDto> carDtos = carService.queryByUserIdAndGroupIdPage(userId, carGroupId);
        return carDtos;
    }

    @GetMapping("getCarByUserAndGroupId")
    public List<CarDto> getCarByUserAndGroupId() {
        Long userId = 2349L;
        Integer userType = 7;
        Long groupId = 0L;
        return carService.getCarByUserAndGroupId(userId, userType, groupId, null);
    }

    @GetMapping("getBasebyImei")
    public CarDto getBasebyImei() {
        String imei = "863014531257141";
        return carService.getBasebyImei(imei);
    }

    @GetMapping("getBasebyCarId")
    public CarDto getBasebyCarId() {
        Long carId = 102535L;
        return carService.getBasebyCarId(carId);
    }

    @GetMapping("getByImei")
    public CarDto getByImei() {
        String imei = "863014531257141";
        return carService.getByImei(imei);
    }

    @GetMapping("getActiveImeisByUser")
    public List<String> getActiveImeisByUser() {
        Long userId = 2349L;
        return carService.getActiveImeisByUser(userId);
    }

    @GetMapping("getByUserId")
    public List<CarDto> getByUserId() {
        Long userId = 2349L;
        return carService.getByUserId(userId);
    }

    @GetMapping("getByUserIds")
    public List<CarDto> getByUserIds() {
        List<Long> userIds = new ArrayList<>();
        Long userId = 2349L;
        userIds.add(userId);
        userIds.add(2289L);
        return carService.getByUserId(userId);
    }

    @GetMapping("getCarsWithSub")
    public List<CarDto> getCarsWithSub() {
        Long userId = 2349L;
        return carService.getCarsWithSub(userId);
    }

    @GetMapping("getCarsByBaseCndition")
    public List<CarDto> getCarsByBaseCndition() {
        CarGroupReqDto req = new CarGroupReqDto();
        req.setImei("860014142840573");
        req.setUserId(2349L);
        return carService.getCarsByBaseCndition(req);
    }

    @GetMapping("getNewCarbyUser")
    public CarDto getNewCarbyUser() {
        Long userId = 2349L;
        return carService.getNewCarbyUser(userId);
    }

    @GetMapping("getActiveCountByUserId")
    public Integer getActiveCountByUserId() {
        Long userId = 2349L;
        return carService.getActiveCountByUserId(userId);
    }

    @GetMapping("getActiveByUserId")
    public List<CarDto> getActiveByUserId() {
        Long userId = 2349L;
        int pageIndex = 1;
        int pageSize = 16;
        return carService.getActiveByUserId(userId, pageIndex, pageSize);
    }


    @GetMapping("getCarUserByCarIds")
    public List<CarDto> getCarUserByCarIds() {
        List<Long> carIds = new ArrayList<>();
        carIds.add(102555L);
        carIds.add(102556L);
        carIds.add(102557L);
        carIds.add(102558L);
        return carService.getCarUserByCarIds(carIds);
    }

    @GetMapping("getImeisByUser")
    public List<String> getImeisByUser() {
        Long userId = 2289L;
        Boolean isActice = true;
        return carService.getImeisByUser(userId, isActice);
    }
    
    
    @GetMapping("/testSeata")
    @GlobalTransactional
    public void testSeata() {
        testGeneralService.testSeata();
        carPowerStatisticsDao.insert(CarPowerStatistics.builder()
                .imei("123456789012345")
                .chargingStatus(1)
                .startPowerPercent(0)
                .chargingStartTime(new Date())
                .endPowerPercent(100)
                .chargingEndTime(new Date())
                .lon(0D)
                .lat(0D)
                .createTime(new Date())
                .updateTime(new Date())
                .build());
        log.info("测试seata分布式事务");
        throw new RuntimeException("测试seata分布式事务");
    }
    
    @ApiOperation(value = "批量插入模拟点位数据")
    @PostMapping("/testCreatePosition")
    public JsonResult<Void> testCreatePosition(@RequestBody OverViewMileageReqDto reqDto) {
        Assert.notNull(reqDto, DetailedErrorType.PARAM_IS_NULL);
        Assert.notEmptyCollect(reqDto.getImeis(), DetailedErrorType.PARAM_IS_NULL);
        Assert.notNull(reqDto.getStartTime(), DetailedErrorType.PARAM_IS_NULL);
        Assert.notNull(reqDto.getEndTime(), DetailedErrorType.PARAM_IS_NULL);
        genPositionService.createPosition(reqDto);
        return JsonResponseUtil.succ();
    }

}
