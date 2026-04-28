package com.swd.ljdw.device.controller;

import com.swd.ljdw.api.feign.device.RemoteCarOilService;
import com.swd.ljdw.api.pojo.device.RemoteCarOilResDto;
import com.swd.ljdw.base.core.annotation.FunctionVersionCheck;
import com.swd.ljdw.base.core.constant.ColumnKeyType;
import com.swd.ljdw.base.core.exception.BaseException;
import com.swd.ljdw.base.core.util.Assert;
import com.swd.ljdw.commons.constant.PositionEumDef;
import com.swd.ljdw.commons.constant.RedisConstant;
import com.swd.ljdw.commons.enums.DetailedErrorType;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.pojo.User;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.commons.util.JsonResponseUtil;
import com.swd.ljdw.device.entity.dto.CarDto;
import com.swd.ljdw.device.entity.dto.CarOilDto;
import com.swd.ljdw.device.entity.dto.CarStatusDto;
import com.swd.ljdw.device.entity.dto.OilConfigVo;
import com.swd.ljdw.device.entity.dto.mid.UserDto;
import com.swd.ljdw.device.entity.dto.req.CarOilBluetoothConfigReq;
import com.swd.ljdw.device.feign.UserService;
import com.swd.ljdw.device.service.AuthService;
import com.swd.ljdw.device.service.CarBluetoothService;
import com.swd.ljdw.device.service.CarOilService;
import com.swd.ljdw.device.service.CarService;
import com.swd.ljdw.device.service.CarStatusService;
import com.swd.ljdw.device.service.RedisService;
import com.swd.ljdw.device.util.BeanUtil;
import com.swd.ljdw.device.util.RedisUtil;
import com.swd.ljdw.device.util.StringUtil;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * 车辆油量
 *
 * @author Leon
 * 2017年2月24日 下午5:51:05
 */
@Slf4j
@Api(tags = "车辆油量")
@RestController
@RequestMapping(RemoteCarOilService.PATH)
public class CarOilController extends AbstractController implements RemoteCarOilService {
    @Autowired
    private CarOilService carOilService;
    @Autowired
    private CarStatusService carStateService;
    @Autowired
    private UserService userService;
    @Autowired
    private AuthService authService;
    @Autowired
    private CarService carService;
    @Autowired
    private RedisService redisService;
    @Autowired
    private CarBluetoothService carBluetoothService;

    @ApiOperation("根据车辆id查询")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "carId", required = true, value = "车辆id", dataType = "Long", dataTypeClass = Long.class),
            @ApiImplicitParam(name = "oilTankGrade", value = "油量排行等级", dataType = "Integer", dataTypeClass = Integer.class),
            @ApiImplicitParam(name = "version", value = "版本", dataType = "Integer", dataTypeClass = Integer.class)
    })
    @RequestMapping(value = "/getByCarId", method = {RequestMethod.GET, RequestMethod.POST})
    public JsonResult<OilConfigVo> getByCarId(@RequestParam Long carId, Integer oilTankGrade, Integer version) {
        TokenUser tokenUser = getTokenUser();

        Assert.notNull(carId, DetailedErrorType.PARAM_IS_NULL);

        // 权限判断
        authService.checkDeviceAuth(tokenUser, carId);
        
        CarDto car = carService.getByCarId(carId);
        Integer auxTankSwitch = null;
        String auxTankSwitchStr = redisService.get(RedisUtil.getTerHashId(car.getImei()), RedisConstant.AUXILIARY_TANK_SWITCH);
        
        if (StringUtil.isBlank(auxTankSwitchStr)){
            auxTankSwitch = PositionEumDef.EXT_AUXILIARY_TANK_SWITCH_OFF_VAL;
        } else {
            auxTankSwitch = Integer.parseInt(auxTankSwitchStr);
        }
        List<CarOilDto> carOils = new ArrayList<>();
        
        if (version == null) {
            CarOilDto carOilDto = carOilService.getByCarId(carId);
            carOils.add(carOilDto);
            OilConfigVo res = OilConfigVo.builder()
                    .carOils(carOils)
                    .auxTankSwitch(auxTankSwitch)
                    .build();
            return JsonResponseUtil.succ(res);
        }

        if (version.equals(1)) {
            carOils = carOilService.listCarOils(carId, oilTankGrade);
        }
        // 状态
        List<Long> carIds = new ArrayList<>();
        carIds.add(carId);
        // 加扩展字段
        List<CarStatusDto> carStatus = carStateService.getStatusByCarIds(carIds, 1);
        if (!carStatus.isEmpty()) {
            for (CarOilDto carOilDto : carOils) {
                carOilDto.setExData(carStatus.get(0).getExData());
            }
        }

        carOilService.fillDeviceBluetoothInfo(car, carOils);
        OilConfigVo res = OilConfigVo.builder()
                .carOils(carOils)
                .auxTankSwitch(auxTankSwitch)
                .build();
        return JsonResponseUtil.succ(res);
    }

    @ApiOperation("车辆油量修改")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "carOilDto", value = "油量参数"),
            @ApiImplicitParam(name = "auxTankSwitch", value = "副油箱开关")
    })
    @RequestMapping(value = "/edit", method = {RequestMethod.GET, RequestMethod.POST})
    @FunctionVersionCheck(functionId = 1017, columnKey = "carId", columnKeyType = ColumnKeyType.CARID)
    public JsonResult<Void> edit(CarOilDto carOilDto, Integer auxTankSwitch) {
        //校验
        Long carId = carOilDto.getCarId();
        Integer oilTankGrade = carOilDto.getOilTankGrade();
        Assert.notNull(carId, DetailedErrorType.PARAM_IS_NULL);
        Assert.notNull(oilTankGrade, DetailedErrorType.PARAM_IS_NULL);

        if (carOilDto.getFullCapacity() != null && carOilDto.getFullCapacity() == 0) {
            return JsonResponseUtil.fail(DetailedErrorType.PARAM_VALUE_ERROR);
        }

        authService.checkDeviceAuth(getTokenUser(), carId);

        // 0 开 1 关
        if (Objects.isNull(auxTankSwitch)){
            auxTankSwitch = PositionEumDef.EXT_AUXILIARY_TANK_SWITCH_OFF_VAL;
        }
        if (carOilDto.getEmptyRule() == null) {
            //满箱最大
            carOilDto.setEmptyRule(1);
        }
        if (carOilDto.getDetectMethod() == null) {
            carOilDto.setDetectMethod(0);
        }

        formatReq(carOilDto);
        carOilService.editSyn(carOilDto, auxTankSwitch);
        return JsonResponseUtil.succ();
    }

    @ApiOperation("车辆油量蓝牙模块设置修改")
    @ApiImplicitParam(name = "bluetoothConfigReq", value = "蓝牙设备设置参数")
    @RequestMapping(value = "/editBluetooth", method = {RequestMethod.GET, RequestMethod.POST})
    @FunctionVersionCheck(functionId = 1017, columnKey = "carId", columnKeyType = ColumnKeyType.CARID)
    public JsonResult<Void> editBluetooth(@RequestBody @Validated CarOilBluetoothConfigReq bluetoothConfigReq) {
        bluetoothConfigReq.setMac(bluetoothConfigReq.getMac().toLowerCase());
        carOilService.editBluetooth(bluetoothConfigReq);
        return JsonResponseUtil.succ();
    }

    /**
     * 暂不使用
     * @param carId 车辆ID
     * @param oilTankGrade 油量等级
     * @return JsonResult<Integer>
     */
    @ApiOperation(value = "删除油量信息")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "carId", value = "车辆ID", required = true, dataType = "Long", dataTypeClass = Long.class),
            @ApiImplicitParam(name = "oilTankGrade", value = "油量等级", required = true, dataType = "Integer", dataTypeClass = Integer.class)
    })
    @RequestMapping(value = "/deleteOilTank", method = {RequestMethod.GET, RequestMethod.POST})
    public JsonResult<Integer> deleteOilTank(Long carId, Integer oilTankGrade) {
        User userToken = getUser();

        //  体验用户判断 
        userService.demoCheck(BeanUtil.copyToEntity(userToken, UserDto.class));

        //校验
        Assert.notNull(carId, DetailedErrorType.PARAM_IS_NULL);
        Assert.notNull(oilTankGrade, DetailedErrorType.PARAM_IS_NULL);
        if (oilTankGrade.equals(0)) {
            throw new BaseException(DetailedErrorType.PARAM_VALUE_ERROR);
        }

        carOilService.deleteCarOil(carId, oilTankGrade);
        return JsonResponseUtil.succ();
    }

    @Override
    @PostMapping(value = "/getByCarIdFeign")
    public JsonResult<RemoteCarOilResDto> getByCarIdFeign(@RequestParam("carId") Long carId) {
        CarOilDto carOilDto = carOilService.getByCarId(carId);
        return JsonResponseUtil.succ(BeanUtil.copyToEntity(carOilDto, RemoteCarOilResDto.class));
    }

    private void formatReq(CarOilDto req) {
        if (StringUtils.isNotBlank(req.getMac())) {
            req.setMac(req.getMac().toLowerCase());
        }
    }

}