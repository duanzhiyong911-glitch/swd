package com.swd.ljdw.user.controller.fleet;

import cn.hutool.core.util.StrUtil;
import com.swd.ljdw.base.core.exception.BaseException;
import com.swd.ljdw.commons.enums.DetailedErrorType;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.commons.util.JsonResponseUtil;
import com.swd.ljdw.user.controller.AbstractController;
import com.swd.ljdw.user.entity.dto.fleet.DriveGetRequestDto;
import com.swd.ljdw.user.entity.dto.fleet.FleetDriverDto;
import com.swd.ljdw.user.service.fleet.FleetDriverService;
import com.swd.ljdw.user.util.LogUtil;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * @author huangjd
 * @date 2024/7/5 16:27
 */
@Api(tags = "车队用户司机列表")
@RestController
@RequestMapping("/fleet/user")
public class FleetDriverInfoController extends AbstractController {
    @Autowired
    private FleetDriverService fleetDriverService;

    @ApiOperation(value = "新增司机列表")
    @PostMapping(value = "/driveAdd")
    public JsonResult driveAdd(@RequestBody FleetDriverDto fleetDriverDto) {
        TokenUser user = getTokenUser();
        fleetDriverDto.setEntId(user.getEntId());
        String licenseNo = fleetDriverDto.getLicenseNo();
        String aadharNo = fleetDriverDto.getAadharNo();
        if (StrUtil.length(licenseNo) > 255){
            LogUtil.error("驾驶证编号字符长度不能超过255");
            throw new BaseException(DetailedErrorType.PARAM_LENGTH_ERROR);
        }
        if (StrUtil.length(aadharNo) > 255){
            LogUtil.error("身份证编号字符长度不能超过255");
            throw new BaseException(DetailedErrorType.PARAM_LENGTH_ERROR);
        }
        fleetDriverService.insertFleetDriverInfo(fleetDriverDto);
        return JsonResponseUtil.succ();
    }


    @ApiOperation(value = "获取司机列表")
    @PostMapping(value = "/driveGet")
    public JsonResult driveGet(@RequestBody DriveGetRequestDto driveGetRequestDto) {

        if (driveGetRequestDto.getEntId() == null){
            driveGetRequestDto.setEntId(getTokenUser().getEntId());
        }

        List<FleetDriverDto> fleetDriverDtos = fleetDriverService.selectFleetDriverListInfo(driveGetRequestDto);

        JsonResult<List<FleetDriverDto>> succ = JsonResponseUtil.succ(fleetDriverDtos);
        int count = fleetDriverService.getAllFleetDriverListInfocCount(driveGetRequestDto);
        succ.setTotal(count);
        return succ;
    }

    @ApiOperation(value = "编辑司机列表")
    @PostMapping(value = "/driveEdit")
    public JsonResult driveEdit(@RequestBody FleetDriverDto fleetDriverDto) {
        String licenseNo = fleetDriverDto.getLicenseNo();
        String aadharNo = fleetDriverDto.getAadharNo();
        if (StrUtil.length(licenseNo) > 255){
            LogUtil.error("驾驶证编号字符长度不能超过255");
            throw new BaseException(DetailedErrorType.PARAM_LENGTH_ERROR);
        }
        if (StrUtil.length(aadharNo) > 255){
            LogUtil.error("身份证编号字符长度不能超过255");
            throw new BaseException(DetailedErrorType.PARAM_LENGTH_ERROR);
        }
        fleetDriverService.updateFleetDriverInfo(fleetDriverDto);
        return JsonResponseUtil.succ();
    }


    @ApiOperation(value = "删除司机")
    @PostMapping(value = "/driveDel")
    public JsonResult driveDel(@RequestBody FleetDriverDto fleetDriverDto) {
        fleetDriverService.delFleetDriverInfo(fleetDriverDto.getId());
        return JsonResponseUtil.succ();
    }
}
