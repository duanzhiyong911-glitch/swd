package com.swd.ljdw.device.controller.userCarBound;

import com.swd.ljdw.api.feign.device.RemoteClientUserCarBoundService;
import com.swd.ljdw.api.pojo.device.RemoteClientUserCarBoundQueryDto;
import com.swd.ljdw.api.pojo.device.RemoteClientUserCarBoundUpdateDto;
import com.swd.ljdw.api.pojo.device.RemoteClientUserCarBoundVo;
import com.swd.ljdw.base.core.exception.BaseException;
import com.swd.ljdw.base.core.util.Assert;
import com.swd.ljdw.commons.constant.UserConstant;
import com.swd.ljdw.commons.enums.DetailedErrorType;
import com.swd.ljdw.commons.enums.SourceErrorType;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.commons.util.JsonResponseUtil;
import com.swd.ljdw.device.controller.AbstractController;
import com.swd.ljdw.device.entity.dto.ClientServiceProviderCarUnboundDto;
import com.swd.ljdw.device.entity.dto.RelateUserDto;
import com.swd.ljdw.device.entity.dto.ToClientRelateUserDto;
import com.swd.ljdw.device.entity.po.ToClientUser;
import com.swd.ljdw.device.entity.pojo.userCarBound.ToClientUserCarBound;
import com.swd.ljdw.device.entity.pojo.userCarBound.ToClientUserCarBoundDto;
import com.swd.ljdw.device.entity.pojo.userCarBound.ToClientUserCarUnboundDto;
import com.swd.ljdw.device.entity.pojo.userCarBound.UserCarBoundForNickNameDto;
import com.swd.ljdw.device.entity.pojo.vo.ValidBoundCarVO;
import com.swd.ljdw.device.entity.pojo.vo.ValidCar;
import com.swd.ljdw.device.entity.pojo.vo.ValidImeiVo;
import com.swd.ljdw.device.service.ToClientUserCarBoundService;
import com.swd.ljdw.device.util.BeanUtil;
import com.swd.ljdw.device.util.StringUtil;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * @Description C端APP-用户绑定设备
 * @Author ZCone
 * @Since 2023/1/18 9:16
 */
@Api(tags = "C端APP-用户绑定设备")
@RestController
@RequestMapping(RemoteClientUserCarBoundService.PATH)
@SuppressWarnings("AlibabaServiceOrDaoClassShouldEndWithImpl")
@Slf4j
public class ToClientUserCarBoundController extends AbstractController implements RemoteClientUserCarBoundService {

    @Autowired
    private ToClientUserCarBoundService toClientUserCarBoundService;

    @ApiOperation(value = "用户绑定设备（v1.7修改）")
    @PostMapping(value = "/boundCar", produces = MediaType.APPLICATION_JSON_VALUE)
    public JsonResult<Object> boundCar(@RequestBody ToClientUserCarBoundDto boundDto) {
        ToClientUser tokenUser = getToClientUser();
        Assert.notNull(boundDto.getImei(), DetailedErrorType.PARAM_IS_NULL);

        //不属于C端手机用户无法绑定设备
        if (!tokenUser.getUserType().equals(UserConstant.ACCOUNT_CLIENT_USER)) {
            throw new BaseException(DetailedErrorType.NO_DATA_PERMISSION);
        }
        boundDto.setUserId(boundDto.getUserId() == null ? tokenUser.getUserId() : boundDto.getUserId());
        toClientUserCarBoundService.boundCar(boundDto, tokenUser);
        return JsonResponseUtil.succ();
    }

    @ApiOperation(value = "用户绑定设备-国际版（v1.7修改）")
    @PostMapping(value = "/v1/boundCarAbroad", produces = MediaType.APPLICATION_JSON_VALUE)
    public JsonResult<Object> abroadBoundCar(@RequestBody ToClientUserCarBoundDto boundDto) {
        ToClientUser tokenUser = getToClientUser();
        Assert.notNull(boundDto.getImei(), DetailedErrorType.PARAM_IS_NULL);

        //不属于C端手机用户无法绑定设备
        if (!tokenUser.getUserType().equals(UserConstant.ACCOUNT_CLIENT_USER)) {
            throw new BaseException(DetailedErrorType.NO_DATA_PERMISSION);
        }
        boundDto.setUserId(boundDto.getUserId() == null ? tokenUser.getUserId() : boundDto.getUserId());
        toClientUserCarBoundService.abroadBoundCar(boundDto, tokenUser);
        return JsonResponseUtil.succ();
    }

    @ApiOperation(value = "用户解绑设备（v1.7修改）")
    @PostMapping(value = "/unboundCar", produces = MediaType.APPLICATION_JSON_VALUE)
    public JsonResult<Object> unboundCar(@RequestBody ToClientUserCarUnboundDto unboundDto) {
        ToClientUser tokenUser = getToClientUser();
        // 判断是用手机号还是邮箱解绑设备
        boolean phoneNotBlank = StringUtil.isNotBlank(unboundDto.getPhone());
        boolean emailNotBlank = StringUtil.isNotBlank(unboundDto.getEmail());
        // 非空校验
        Assert.notNull(unboundDto.getVerificationCode(), DetailedErrorType.PARAM_IS_NULL);
        Assert.notNull(unboundDto.getImei(), DetailedErrorType.PARAM_IS_NULL);
        Assert.notNull(unboundDto.getUuid(), DetailedErrorType.PARAM_IS_NULL);
        // 手机号和邮箱同时为空
        if (!phoneNotBlank && !emailNotBlank){
            throw new BaseException(DetailedErrorType.PARAM_IS_NULL);
        }
        //不属于C端手机用户无法绑定设备
        if (!tokenUser.getUserType().equals(UserConstant.ACCOUNT_CLIENT_USER)) {
            throw new BaseException(DetailedErrorType.NO_DATA_PERMISSION);
        }
        toClientUserCarBoundService.unboundCar(unboundDto, tokenUser);
        return JsonResponseUtil.succ();
    }

    @ApiOperation(value = "服务商解绑设备（v1.7修改）")
    @PostMapping(value = "/unboundCarByServiceProvider", produces = MediaType.APPLICATION_JSON_VALUE)
    public JsonResult<Object> unboundCarByServiceProvider(@RequestBody ClientServiceProviderCarUnboundDto carUnboundDto) {
        ToClientUser tokenUser = getToClientUser();
        Assert.notNull(carUnboundDto.getClientUserName(), DetailedErrorType.PARAM_IS_NULL);
        Assert.notNull(carUnboundDto.getImei(), DetailedErrorType.PARAM_IS_NULL);
        Assert.notNull(carUnboundDto.getServiceProviderId(), DetailedErrorType.PARAM_IS_NULL);
        toClientUserCarBoundService.unboundCarByServiceProvider(carUnboundDto, tokenUser);
        return JsonResponseUtil.succ();
    }

    @ApiOperation(value = "设备关联用户（v1.7修改）")
    @PostMapping(value = "/relateUser", produces = MediaType.APPLICATION_JSON_VALUE)
    public JsonResult<Object> relateUser(@RequestBody ToClientRelateUserDto boundDto) {
        ToClientUser carUser = getToClientUser();
        Assert.notNull(boundDto.getPhone(), DetailedErrorType.PARAM_IS_NULL);
        Assert.notNull(boundDto.getVerificationCode(), DetailedErrorType.PARAM_IS_NULL);
        //不是设备登录无法关联用户
        if (!carUser.getUserType().equals(UserConstant.ACCOUNT_CAR)) {
            throw new BaseException(DetailedErrorType.NO_DATA_PERMISSION);
        }
        RelateUserDto user = toClientUserCarBoundService.relateUser(boundDto, carUser);
        return JsonResponseUtil.succ(user);
    }
    @ApiOperation(value = "设备编辑")
    @PostMapping("/updateBoundCarInfo")
    public JsonResult updateBoundCarInfo(@RequestBody UserCarBoundForNickNameDto carBoundForNickNameDto){
        ToClientUser toClientUser = getToClientUser();
        Assert.notNull(carBoundForNickNameDto.getCarId(), DetailedErrorType.PARAM_IS_NULL);
        Assert.notNull(carBoundForNickNameDto.getNickName(), DetailedErrorType.PARAM_IS_NULL);
        Integer res = toClientUserCarBoundService.updateByUserIdAndCarId(toClientUser.getUserId(),carBoundForNickNameDto.getCarId(),carBoundForNickNameDto.getNickName() );
        if(res == 0){
            return JsonResponseUtil.fail(SourceErrorType.SERVICE);
        }
        if(res != 1){
            log.warn("userId:{}, carId:{},存在多条绑定关系，请检查！", toClientUser.getUserId(), carBoundForNickNameDto.getCarId());
        }
        return JsonResponseUtil.succ();
    }

    @ApiOperation(value = "校验登录账号是否绑定设备(国际1.0)")
    @PostMapping("/validBoundCar")
    public JsonResult<ValidBoundCarVO> validBoundCar(){
        ToClientUser toClientUser = getToClientUser();
        ValidBoundCarVO validBoundCarVO = new ValidBoundCarVO();
        validBoundCarVO.setBoundFlag(toClientUserCarBoundService.validBoundCar(toClientUser.getUserId()));
        return JsonResponseUtil.succ(validBoundCarVO);
    }


    @ApiOperation(value = "校验imei号")
    @GetMapping("/validImei")
    public JsonResult<ValidImeiVo> validImei(String imei){
        return JsonResponseUtil.succ(toClientUserCarBoundService.validImei(imei));
    }

    @ApiOperation(value = "校验设备是否被绑定")
    @GetMapping("/validCarBound")
    public JsonResult<ValidCar> validBoundCar(String imei){
        return JsonResponseUtil.succ(toClientUserCarBoundService.validCarId(imei));
    }

    @Override
    @GetMapping("/getCarIdsByUserId")
    public JsonResult<List<Long>> getCarIdsByUserId(@RequestParam("userId") Long userId) {
        List<Long> carIds = toClientUserCarBoundService.getCarIdsByUserId(userId);
        return JsonResponseUtil.succ(carIds);
    }

    @Override
    @GetMapping("/getBoundUserIdByCarId")
    public JsonResult<Long> getBoundUserIdByCarId(@RequestParam("carId") Long carId) {
        Long userId = toClientUserCarBoundService.getBoundUserIdByCarId(carId);
        return JsonResponseUtil.succ(userId);
    }

    @Override
    @PostMapping("/batchUpdate")
    public JsonResult<Integer> batchUpdate(@RequestBody RemoteClientUserCarBoundUpdateDto updateDto) {
        int i = toClientUserCarBoundService.batchUpdate(updateDto.getBoundCarIds(), updateDto.getUserId(), updateDto.getIsBound(), updateDto.getUpdateTime());
        return JsonResponseUtil.succ(i);
    }

    @Override
    @PostMapping("/getBoundList")
    public JsonResult<List<RemoteClientUserCarBoundVo>> getBoundList(@RequestBody RemoteClientUserCarBoundQueryDto queryDto) {
        List<ToClientUserCarBound> boundList = toClientUserCarBoundService.getBoundList(queryDto);
        return JsonResponseUtil.succ(BeanUtil.copyToList(boundList, RemoteClientUserCarBoundVo.class));
    }

}
