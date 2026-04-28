package com.swd.ljdw.alarm.controller;

import com.swd.ljdw.alarm.entity.dto.req.CarPowerStatisticsDto;
import com.swd.ljdw.alarm.entity.dto.res.CarPowerStatisticsVo;
import com.swd.ljdw.alarm.service.CarPowerStatisticsService;
import com.swd.ljdw.base.core.annotation.CommonRepeatRequestChecker;
import com.swd.ljdw.base.core.util.ValidatorUtils;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.result.JsonResult;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.servlet.http.HttpServletResponse;
import java.util.List;
import java.util.Objects;

/**
 * @author LSY
 * @since 2023/9/5
 */
@Api(tags = "定位")
@RestController
@RequestMapping("/position")
public class PositionController extends AbstractController {
    @Autowired
    private CarPowerStatisticsService carPowerStatisticsService;

    @ApiOperation(value = "充电统计")
    @ApiImplicitParam(name = "carChargingStaDto", value = "充电统计dto")
    @GetMapping(value = "/getChargingSta")
    public JsonResult<List<CarPowerStatisticsVo>> getChargingSta(CarPowerStatisticsDto carPowerStatisticsDto) {
        TokenUser user = getTokenUser();
        if(carPowerStatisticsDto.getEntId()==null ||carPowerStatisticsDto.getEntId()==0){
            carPowerStatisticsDto.setEntId(user.getEntId());
        }
        ValidatorUtils.validParmsOfTime(carPowerStatisticsDto.getStartTime(), carPowerStatisticsDto.getEndTime());
        JsonResult<List<CarPowerStatisticsVo>> jsonResult = carPowerStatisticsService.getChargingSta(user, carPowerStatisticsDto);
        jsonResult.setPageIndex(carPowerStatisticsDto.getPageIndex());
        jsonResult.setPageSize(carPowerStatisticsDto.getPageSize());
        return jsonResult;
    }

    @ApiOperation(value = "充电统计导出")
    @ApiImplicitParam(name = "carChargingStaDto", value = "充电统计dto")
    @GetMapping(value = "/getChargingStaExport")
    @CommonRepeatRequestChecker
    public void getChargingStaExport(CarPowerStatisticsDto carPowerStatisticsDto, HttpServletResponse response) {
        TokenUser user = getTokenUser();
        setUserPerfence(user);
        ValidatorUtils.validParmsOfTime(carPowerStatisticsDto.getStartTime(), carPowerStatisticsDto.getEndTime());
        if(Objects.isNull(carPowerStatisticsDto.getEntId())){
            carPowerStatisticsDto.setEntId(user.getEntId());
        }
        carPowerStatisticsService.getChargingStaExport(carPowerStatisticsDto, response,user);
    }
}
