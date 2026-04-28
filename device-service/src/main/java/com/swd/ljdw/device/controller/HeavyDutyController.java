package com.swd.ljdw.device.controller;


import com.swd.ljdw.base.core.util.Assert;
import com.swd.ljdw.commons.enums.DataTransmissionType;
import com.swd.ljdw.commons.enums.ErrorTranslateCode;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.commons.util.JsonResponseUtil;
import com.swd.ljdw.device.entity.heavyDuty.HeavyDutyBluetoothConfigReq;
import com.swd.ljdw.device.entity.heavyDuty.HeavyDutyConfigReq;
import com.swd.ljdw.device.entity.heavyDuty.HeavyDutyConfigVO;
import com.swd.ljdw.device.entity.heavyDuty.HeavyDutyPageReq;
import com.swd.ljdw.device.entity.heavyDuty.HeavyDutyPageVO;
import com.swd.ljdw.device.entity.heavyDuty.LatestVoltageVO;
import com.swd.ljdw.device.service.CarBluetoothService;
import com.swd.ljdw.device.service.HeavyDutyService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.apache.commons.lang3.StringUtils;
import org.apache.shiro.authz.annotation.RequiresPermissions;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.servlet.http.HttpServletResponse;
import javax.validation.Valid;
import java.util.List;
import java.util.Objects;

@Api(tags = "载重配置")
@RestController
@RequestMapping("/heavyDuty")
public class HeavyDutyController extends AbstractController {

    @Autowired
    private HeavyDutyService heavyDutyService;
    @Autowired
    private CarBluetoothService carBluetoothService;

    @ApiOperation(value = "设备载重标定数据配置")
    @PostMapping("/setLoadConfiguration")
    @RequiresPermissions("device:report:profession:weightStat")
    public JsonResult setLoadConfiguration(@RequestBody @Valid HeavyDutyConfigReq req) {
        TokenUser user = getTokenUser();
        String lang = user.getLang();
        Assert.notNull(req.getCarId(), ErrorTranslateCode.CAR_ID_ISNULL);

        // 校验两个电压值不能相等
        if (req.getHdVoltageOne().equals(req.getHdVoltageTwo())) {
            return JsonResponseUtil.fail(ErrorTranslateCode.CALIBRATION_PARAMETERS_ARE_INCORRECT);
        }
        // 校验两个标定载重不能相等
        if (req.getHeavyDutyOne().equals(req.getHeavyDutyTwo())) {
            return JsonResponseUtil.fail(ErrorTranslateCode.CALIBRATION_PARAMETERS_ARE_INCORRECT);
        }

        if (DataTransmissionType.BLUETOOTH.getType().equals(req.getDataTransmissionType()) && StringUtils.isBlank(req.getMac())) {
            return JsonResponseUtil.fail(ErrorTranslateCode.PARAMETER_ERROR);
        }

        formatReq(req);
        heavyDutyService.setLoadConfiguration(req, user);
        return JsonResponseUtil.succ();
    }

    @ApiOperation(value = "设备载重蓝牙设备配置")
    @PostMapping("/setLoadBluetoothConfiguration")
    @RequiresPermissions("device:report:profession:weightStat")
    public JsonResult<Void> setLoadBluetoothConfiguration(@RequestBody @Valid HeavyDutyBluetoothConfigReq req) {
        TokenUser user = getTokenUser();
        req.setMac(req.getMac().toLowerCase());
        heavyDutyService.setLoadBluetoothConfiguration(req, user);
        return JsonResponseUtil.succ();
    }

    @ApiOperation(value = "设备载重标定数据查询")
    @GetMapping("/getLoadConfiguration")
    @RequiresPermissions("device:report:profession:weightStat")
    public JsonResult<HeavyDutyConfigVO> getLoadConfiguration(@RequestParam Long carId) {
        TokenUser user = getTokenUser();
        HeavyDutyConfigVO res = heavyDutyService.getLoadConfiguration(carId, user);
        return JsonResponseUtil.succ(res);
    }

    @ApiOperation(value = "查询设备上报的最新电压值")
    @GetMapping("/getLatestVoltage")
    @RequiresPermissions("device:report:profession:weightStat")
    public JsonResult<LatestVoltageVO> getLatestVoltage(@RequestParam Long carId, @RequestParam Integer dataTransmissionType) {
        TokenUser user = getTokenUser();
        String lang = user.getLang();
        LatestVoltageVO res = heavyDutyService.getLatestVoltage(carId, user, dataTransmissionType);
        if (Objects.isNull(res)) {
            return JsonResponseUtil.fail(ErrorTranslateCode.DEVICE_IS_NOT_REPORTED);
        }
        return JsonResponseUtil.succ(res);
    }


    @ApiOperation(value = "载重分析数据条件查询")
    @PostMapping("/getList")
    @RequiresPermissions("device:report:profession:weightStat")
    public JsonResult<List<HeavyDutyPageVO>> getList(@RequestBody HeavyDutyPageReq req) {
        TokenUser user = getTokenUser();
        List<HeavyDutyPageVO> res = heavyDutyService.getList(req, user);
        return JsonResponseUtil.succ(res);
    }

    @ApiOperation(value = "载重分析数据导出")
    @GetMapping("/export")
    @RequiresPermissions("device:report:profession:weightStat")
    public void export(HeavyDutyPageReq req, HttpServletResponse response) {
        TokenUser user = getTokenUser();
        heavyDutyService.export(req, user, response);
    }

    private void formatReq(HeavyDutyConfigReq req) {
        if (StringUtils.isNotBlank(req.getMac())) {
            req.setMac(req.getMac().toLowerCase());
        }
    }

}
