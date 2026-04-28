package com.swd.ljdw.device.controller;


import com.swd.ljdw.api.feign.device.RemoteExpirePoolService;
import com.swd.ljdw.base.core.exception.BaseException;
import com.swd.ljdw.commons.enums.DetailedErrorType;
import com.swd.ljdw.commons.pojo.CommonBaseReq;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.pojo.User;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.commons.util.JsonResponseUtil;
import com.swd.ljdw.device.entity.dto.CarBaseResDto;
import com.swd.ljdw.device.entity.pojo.vo.MachineDataViewVo;
import com.swd.ljdw.device.service.ExpirePoolService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * 车辆设备过期提醒池
 *
 * @author admin
 */
@Api(tags = "车辆设备过期提醒池")
@RestController
@RequestMapping(RemoteExpirePoolService.PATH)
public class ExpirePoolController extends AbstractController implements RemoteExpirePoolService {
    @Autowired
    private ExpirePoolService expirePoolService;

    @ApiOperation(value = "列表查询")
    @ApiImplicitParam(name = "req", value = "基本请求参数", dataType = "CommonBaseReq", dataTypeClass = CommonBaseReq.class)
    @GetMapping("/list")
    public JsonResult<List<CarBaseResDto>> expireRemind(CommonBaseReq req) {
        User user = getUser();
        req.setUserId(user.getUserId());
        Integer count = expirePoolService.getExpireCarsCount(user.getUserId());
        List<CarBaseResDto> carBaseResDtos = new ArrayList<>();
        if (count > 0) {
            carBaseResDtos = expirePoolService.selectExpireCars(req);
        }
        return JsonResponseUtil.succ(carBaseResDtos, count, req);
    }

    @ApiOperation("首页设备概况（过期，即将过期）")
    @ApiImplicitParams({
        @ApiImplicitParam(name = "targetEntId", value = "目标用户id。为空默认登录用户"),
        @ApiImplicitParam(name = "expiredType", value = "到期类型，1：全部、2：用户到期、3：平台到期。默认值为1")
    })
    @GetMapping("/machineDataView")
    public JsonResult<MachineDataViewVo> machineDataView(Long targetEntId, Integer expiredType){
        TokenUser tokenUser = getTokenUser();
        if(targetEntId == null){
            targetEntId = tokenUser.getEntId();
        }
        if (Objects.isNull(expiredType)) {
            expiredType = 1;
        }
        if (expiredType < 1 || expiredType > 3) {
            throw new BaseException(DetailedErrorType.PARAM_VALUE_ERROR);
        }
        MachineDataViewVo machineDataViewVo = expirePoolService.machineDataView(tokenUser, targetEntId, expiredType);
        return JsonResponseUtil.succ(machineDataViewVo);
    }

    @Override
    @PostMapping(value = "/deleteById")
    public JsonResult<Void> deleteById(Long carId) {
        expirePoolService.deleteById(carId);
        return JsonResponseUtil.succ();
    }


}
