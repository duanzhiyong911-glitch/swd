package com.swd.ljdw.device.controller;

import com.swd.ljdw.base.core.exception.BaseException;
import com.swd.ljdw.base.core.util.Assert;
import com.swd.ljdw.base.core.annotation.OperationLog;
import com.swd.ljdw.commons.constant.BusinessType;
import com.swd.ljdw.commons.constant.VersionConstant;
import com.swd.ljdw.commons.enums.ErrorTranslateCode;
import com.swd.ljdw.commons.constant.OperationType;
import com.swd.ljdw.commons.enums.DetailedErrorType;
import com.swd.ljdw.commons.enums.SourceErrorType;
import com.swd.ljdw.commons.pojo.CommonBaseReq;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.pojo.User;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.commons.util.DateTimeUtil;
import com.swd.ljdw.commons.util.JsonResponseUtil;
import com.swd.ljdw.commons.util.MD5PasswordUtil;
import com.swd.ljdw.device.entity.dto.CarDto;
import com.swd.ljdw.device.entity.po.MachineType;
import com.swd.ljdw.device.entity.po.ServiceTranfer;
import com.swd.ljdw.device.service.CarService;
import com.swd.ljdw.device.service.MachineTypeService;
import com.swd.ljdw.device.service.ServiceTranferService;
import com.swd.ljdw.device.util.CarStatusUtil;
import com.swd.ljdw.device.util.ImeiUtil;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.text.SimpleDateFormat;
import java.util.List;

@Api(tags = "服务转移")
@RestController
@RequestMapping("/service/tranfer")
public class ServiceTranferController extends AbstractController {
    @Autowired
    private ServiceTranferService serviceTranferService;
    @Autowired
    private CarService carService;
    @Autowired
    private MachineTypeService machineTypeService;

    @ApiOperation("获取服务转交列表")
    @GetMapping("/list")
    public JsonResult<List<ServiceTranfer>> list(CommonBaseReq req) {
        TokenUser user = getTokenUser();
        req.setUserId(user.getUserId());
        req.setUserType(user.getUserType());
        return serviceTranferService.getList(req, user);
    }

    @ApiOperation(value = "获取服务转移详情", notes = "根据服务转移ID获取服务转移详情")
    @ApiImplicitParam(name = "transferId", value = "服务转移ID", required = true, dataType = "Long", paramType = "query", dataTypeClass = Long.class)
    @GetMapping("/info")
    public JsonResult<ServiceTranfer> info(@RequestParam("transferId") Long transferId) {
        return JsonResponseUtil.succ(serviceTranferService.selectById(transferId));
    }

    @ApiOperation(value = "设备服务转移校验")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "imei", value = "设备IMEI号", required = true, dataType = "String", dataTypeClass = String.class),
            @ApiImplicitParam(name = "type", value = "设备IMEI号类型，1表示旧IMEI号，2表示新IMEI号", required = true, dataType = "Integer", dataTypeClass = Integer.class)
    })
    @OperationLog(module = BusinessType.SYSTEM_MANAGEMENT, action = OperationType.UPDATE)
    @PostMapping("/verify")
    public JsonResult verify(@RequestParam Integer type, @RequestParam String imei) {
        if (!ImeiUtil.isImei(imei)) {
            throw new BaseException(ErrorTranslateCode.IMEI_ILLEGAL);
        }
        CarDto carDto = carService.getByImei(imei);
        if (carDto == null) {
            throw new BaseException(ErrorTranslateCode.CAR_NO_EXIST);
        } else {
            //是否转移过
            Boolean existByImei = serviceTranferService.isExistByImei(imei);
            if (existByImei) {
                throw new BaseException(ErrorTranslateCode.IMEI_HAVE_EXCHANGE);
            }
        }
        Boolean isLifeCard = DateTimeUtil.compare_date(new SimpleDateFormat(DateTimeUtil.YMD_FORMAT), CarStatusUtil.comparelifeLongFreeTime, carDto.getServiceTime());
        //  1表示旧IMEI号
        if (type == 1 && !isLifeCard) {
            throw new BaseException(ErrorTranslateCode.NOT_LIFE_CARD);
        }
        //新imei不能是终身
        if (type == 2 && isLifeCard) {
            throw new BaseException(ErrorTranslateCode.NO_TRANSFER_BETWEEN_LIFE_CARD);
        }
        return JsonResponseUtil.succ(carDto);
    }


    @ApiOperation("设备间服务日期转移")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "sourceImei", value = "源IMEI号", required = true, dataType = "String", dataTypeClass = String.class),
            @ApiImplicitParam(name = "targetImei", value = "目标IMEI号", required = true, dataType = "String", dataTypeClass = String.class),
            @ApiImplicitParam(name = "machineType", value = "设备类型", dataType = "int", dataTypeClass = Integer.class),
            @ApiImplicitParam(name = "remark", value = "备注", dataType = "String", dataTypeClass = String.class)
    })
    @OperationLog(module = BusinessType.DEVICE, action = OperationType.OTHER)
    @PostMapping("/save")
    public JsonResult save(@RequestParam String sourceImei, @RequestParam String targetImei, Integer machineType, String remark) {
        TokenUser user = getTokenUser();
        if (!ImeiUtil.isImei(sourceImei)) {
            throw new BaseException(ErrorTranslateCode.IMEI_ILLEGAL);
        }
        if (!ImeiUtil.isImei(targetImei)) {
            throw new BaseException(ErrorTranslateCode.IMEI_ILLEGAL);
        }
        CarDto sourceCarDto = carService.getBasebyImei(sourceImei);
        if (sourceCarDto == null) {
            throw new BaseException(ErrorTranslateCode.CAR_NO_EXIST);
        }
        //鉴权
        authUserOperaCar(user, sourceCarDto.getCarId());
        //不存在则新插入 平台时间为当天到期
        CarDto targetCarDto = carService.getBasebyImei(targetImei);
        Boolean sourceIsLifeCard = DateTimeUtil.compare_date(CarStatusUtil.comparelifeLongFreeTime, sourceCarDto.getServiceTime());
        if (Boolean.FALSE.equals(sourceIsLifeCard)) {
            throw new BaseException(ErrorTranslateCode.NOT_LIFE_CARD);
        }
        boolean targetImeiNotExit = false;
        if (targetCarDto == null) {
            targetImeiNotExit = true;
            targetCarDto = this.addCar(user.getUserId(), targetImei, machineType, sourceCarDto.getEntId(), sourceCarDto.getVersionId());
            if (targetCarDto == null) {
                //添加新车辆失败
                return JsonResponseUtil.fail(SourceErrorType.SERVICE);
            }
        } else {
            //鉴权
            authUserOperaCar(user, targetCarDto.getCarId());
            Boolean targetIsLifeCard = DateTimeUtil.compare_date(CarStatusUtil.comparelifeLongFreeTime, targetCarDto.getServiceTime());
            // 平台存在的imei，target必须是年卡。不能为终身
            if (Boolean.TRUE.equals(targetIsLifeCard)) {
                throw new BaseException(ErrorTranslateCode.NO_TRANSFER_BETWEEN_LIFE_CARD);
            }
        }
        serviceTranferService.tranfer(user.getUserId(), user.getUserName(), sourceCarDto, targetCarDto, remark, targetImeiNotExit);
        return JsonResponseUtil.succ();
    }


    /**
     * 添加车辆 （到期时间为当前）
     *
     * @param userId      用户id
     * @param imei        imei
     * @param machineType 设备类型
     * @return 成功则返回car, 否则返回null
     */
    private CarDto addCar(Long userId, String imei, Integer machineType, Long entId, Long versionId) {
        Assert.notNull(machineType, DetailedErrorType.PARAM_FORMAT_ERROR);
        // 判断对应的序号是否存在
        MachineType machineTypeDb = machineTypeService.getByMachineTypeId(machineType);
        if (machineTypeDb == null) {
            throw new BaseException(DetailedErrorType.DATA_NOT_EXISTS);
        }
        CarDto carDto = new CarDto();
        carDto.setUserId(userId);
        carDto.setImei(imei);
        //密码默认为IMEI号后6位
        carDto.setPassword(MD5PasswordUtil.MD5(carDto.getImei().substring(9, 15)));
        carDto.setMachineType(machineType);
        //设置到期时间为当前
        carDto.setServiceTime(DateTimeUtil.getNowTime());
        carDto.setCustomExpireTime(DateTimeUtil.getNowTime());
        carDto.setMachineName(machineTypeDb.getMachineTypeName() + "-" + imei.substring(9, 15));
        carDto.setCarNO(carDto.getMachineName());
        carDto.setRemark("");
        carDto.setSimNO("");
        carDto.setEntId(entId);
        carDto.setPackVersion(VersionConstant.getPackVersion(versionId));
        carDto.setVersionId(versionId);
        carDto.setUpdateTime(DateTimeUtil.getUTCNowTime());
        carDto.setCreateTime(DateTimeUtil.getUTCNowTime());
        boolean isSuccess = carService.insert(carDto);
        if (isSuccess) {
            return carDto;
        } else {
            return null;
        }
    }

}
