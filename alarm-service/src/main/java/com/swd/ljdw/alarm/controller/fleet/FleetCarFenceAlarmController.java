package com.swd.ljdw.alarm.controller.fleet;

import com.swd.ljdw.alarm.controller.AbstractController;
import com.swd.ljdw.alarm.entity.dto.req.FleetCarFenceAlarmDetailReq;
import com.swd.ljdw.alarm.entity.dto.res.CarFenceAlarmVo;
import com.swd.ljdw.alarm.service.CarFenceAlarmService;
import com.swd.ljdw.base.core.annotation.FunctionVersionCheck;
import com.swd.ljdw.base.core.constant.ColumnKeyType;
import com.swd.ljdw.commons.constant.SaasFunctionIdConstant;
import com.swd.ljdw.commons.pojo.business.PageVO;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.commons.util.JsonResponseUtil;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.servlet.http.HttpServletResponse;
import java.util.List;

@Api(tags = "车队围栏报警")
@RestController
@RequestMapping("/fleet/carFenceAlarm")
public class FleetCarFenceAlarmController extends AbstractController {


    @Autowired
    private CarFenceAlarmService carFenceAlarmService;

    /**
     * 围栏报警详单
     * */
    @ApiOperation(value = "围栏报警详单")
    @ApiImplicitParam(name = "CarFenceAlarmDetailDto", value = "电子围栏报警详情dto")
    @PostMapping("/fenceAlarmDetail")
    @FunctionVersionCheck(functionId = SaasFunctionIdConstant.SAAS_FUNCTION_FENCE_ALARM_DETAIL, columnKey = "carId", columnKeyType = ColumnKeyType.CARID)
    public JsonResult<List<CarFenceAlarmVo>> fenceAlarmDetail(@RequestBody FleetCarFenceAlarmDetailReq req){
        PageVO<CarFenceAlarmVo> statistic = carFenceAlarmService.fleetFenceDetail(req,getTokenUser());
        return JsonResponseUtil.succ(statistic.getData(), (int) statistic.getTotal());
    }

}
