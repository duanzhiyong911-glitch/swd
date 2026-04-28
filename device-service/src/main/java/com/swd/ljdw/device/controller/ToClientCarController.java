package com.swd.ljdw.device.controller;

import com.swd.ljdw.api.feign.device.RemoteClientCarService;
import com.swd.ljdw.base.core.util.Assert;
import com.swd.ljdw.commons.constant.UserConstant;
import com.swd.ljdw.commons.enums.DetailedErrorType;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.commons.util.JsonResponseUtil;
import com.swd.ljdw.device.entity.dto.ToClientCarDto;
import com.swd.ljdw.device.entity.dto.ToClientCarStatusDto;
import com.swd.ljdw.device.entity.dto.ToClientCarStatusListDto;
import com.swd.ljdw.device.entity.po.ToClientCarGroup;
import com.swd.ljdw.device.entity.po.ToClientUser;
import com.swd.ljdw.device.entity.pojo.vo.ClientCarServiceDetailVo;
import com.swd.ljdw.device.entity.pojo.vo.ToClientCarStatusVo;
import com.swd.ljdw.device.service.ToClientCarService;
import com.swd.ljdw.device.util.StringUtil;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

/**
 * @Description C端APP-车辆
 * @Author ZCone
 * @Since 2022/11/11 10:34
 */
@Api(tags = "C端APP-车辆")
@RestController
@RequestMapping(RemoteClientCarService.PATH)
@SuppressWarnings("AlibabaServiceOrDaoClassShouldEndWithImpl")
public class ToClientCarController extends AbstractController implements RemoteClientCarService {

    @Autowired
    private ToClientCarService toClientCarService;

    @Value("${toClient.application.open}")
    private Integer applicationOpen;

    @Value("${client.specialUserId}")
    private Long specialUserId;

    @ApiOperation("获取车辆状态")
    @PostMapping(value = "/getCarStatus", produces = MediaType.APPLICATION_JSON_VALUE)
    public JsonResult<ToClientCarStatusVo> getCarStatus(@RequestBody ToClientCarStatusDto carStatusDto) {
        ToClientUser user = getToClientUser();
        Assert.notNull(carStatusDto.getCarId(), DetailedErrorType.PARAM_IS_NULL);
        /** 权限判断 */
        authToClientUserOperaCar(user.getUserType(), user.getUserId(), UserConstant.ACCOUNT_CAR, carStatusDto.getCarId());

        ToClientCarStatusVo carStatusVo = toClientCarService.getCarStatus(carStatusDto, user);
        return JsonResponseUtil.succ(carStatusVo);
    }

    @ApiOperation("获取设备列表")
    @PostMapping(value = "/getCarStatusList", produces = MediaType.APPLICATION_JSON_VALUE)
    public JsonResult<ToClientCarGroup> getCarStatusList(@RequestBody ToClientCarStatusListDto carStatusListDto) {
        ToClientUser user = getToClientUser();
        carStatusListDto.setUserId(carStatusListDto.getUserId() == null ? user.getUserId() : carStatusListDto.getUserId());
        carStatusListDto.setUserType(carStatusListDto.getUserType() == null ? user.getUserType() : carStatusListDto.getUserType());

        ToClientCarGroup carGroup = toClientCarService.getToClientCarGroup(carStatusListDto);
        return JsonResponseUtil.succ(carGroup);
    }

    @ApiOperation("修改车辆信息详情")
    @PostMapping(value = "/updateCarInfo", produces = MediaType.APPLICATION_JSON_VALUE)
    public JsonResult updateCarInfo(@RequestBody ToClientCarDto carDto) {
        ToClientUser user = getToClientUser();
        Assert.notNull(carDto.getCarId(), DetailedErrorType.PARAM_IS_NULL);
        if(StringUtil.isEmpty(carDto.getMachineName()) || carDto.getMachineName().length() < 1 || carDto.getMachineName().length() > 15){
            return  JsonResponseUtil.fail(DetailedErrorType.PARAM_LENGTH_ERROR);
        }
        /** 权限判断 */
        authToClientUserOperaCar(user.getUserType(), user.getUserId(), UserConstant.ACCOUNT_CAR, carDto.getCarId());

        toClientCarService.updateCarInfo(carDto, user);

        return JsonResponseUtil.succ();
    }

    @ApiOperation("检查应用开关")
    @GetMapping("/checkApplicationOpen")
    public JsonResult checkApplicationOpen() {
        Map<String, Integer> openFlagMap = new HashMap<>();
        openFlagMap.put("openFlag", 0);
        if (applicationOpen == 1) {
            openFlagMap.put("openFlag", 1);
        }
        return JsonResponseUtil.succ(openFlagMap);
    }

    @ApiOperation("pc端-获取设备服务详情")
    @GetMapping("/getCarServiceDetail")
    public JsonResult<ClientCarServiceDetailVo> getCarServiceDetail(@RequestParam Long carId) {
        return JsonResponseUtil.succ(toClientCarService.getCarServiceDetail(carId));
    }

    @Override
    @GetMapping("/selectCarService")
    public JsonResult<Void> selectCarService(String time) {
        toClientCarService.selectCarService(time);
        return JsonResponseUtil.succ();
    }

}
