package com.swd.ljdw.device.controller;

import com.swd.ljdw.api.pojo.general.RemoteGetLanguageByCodeReqDto;
import com.swd.ljdw.base.core.annotation.FunctionVersionCheck;
import com.swd.ljdw.base.core.constant.ColumnKeyType;
import com.swd.ljdw.base.core.exception.BaseException;
import com.swd.ljdw.commons.constant.SaasFunctionIdConstant;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.commons.util.JsonResponseUtil;
import com.swd.ljdw.device.entity.dto.CarWorkTimerDto;
import com.swd.ljdw.device.entity.dto.WorkBatchVerifyDto;
import com.swd.ljdw.device.entity.pojo.vo.CarWorkTimerVo;
import com.swd.ljdw.device.entity.pojo.vo.WorkBatchVerifyVo;
import com.swd.ljdw.device.entity.pojo.vo.WorkVerifyListVo;
import com.swd.ljdw.device.enums.ResultMsgEnum;
import com.swd.ljdw.device.service.CarWorkTimerService;
import com.swd.ljdw.device.service.LanguageService;
import groovy.util.logging.Slf4j;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 车辆定时任务管理接口
 */
@RestController
@Slf4j
@Api(tags = "车辆定时任务管理")
@RequestMapping("/carWorkTimer")
public class CarWorkController extends AbstractController{
    @Autowired
    private CarWorkTimerService carWorkTimerService;

    @Autowired
    private LanguageService languageService;

    /**
     * 获取设备定时任务信息
     * @param imei 设备唯一标识
     * @return 返回该设备定时任务信息
     */
    @ApiOperation("根据imei获取定时任务信息")
    @GetMapping("/getWorkTimerByImei")
    @ApiImplicitParam(name = "imei", value = "设备imei")
    @FunctionVersionCheck(functionId = SaasFunctionIdConstant.SAAS_FUNCTION_TIMER_SETTING, columnKey = "imei", columnKeyType = ColumnKeyType.IMEI)
    public JsonResult<CarWorkTimerVo> getWorkTimerByImei(@RequestParam("imei") String imei) {
        TokenUser userToken = getTokenUser();
        return JsonResponseUtil.succ(carWorkTimerService.getWorkTimerByImei(imei, userToken));
    }

    /**
     * 批量校验传入的设备是否合规
     * @param workBatchVerifyDto 批量传入的设备imei和验证类型
     * @return 返回设备合规性集合
     */
    @ApiOperation("批量校验传入的设备是否合规")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "imei", value = "设备imei"),
            @ApiImplicitParam(name = "imeis", value = "设备imei"),
            @ApiImplicitParam(name = "workTypes", value = "工作类型"),
    })
    @PutMapping("/checkWorkPermission")
    public JsonResult<List<WorkBatchVerifyVo>> checkWorkBatchVerify(@RequestBody WorkBatchVerifyDto workBatchVerifyDto) {
        TokenUser userToken = getTokenUser();
        List<WorkBatchVerifyVo> workBatchVerifyVoList = carWorkTimerService.checkWorkBatchVerify(workBatchVerifyDto, userToken);
        if (CollectionUtils.isNotEmpty(workBatchVerifyVoList)){
            return JsonResponseUtil.succ(workBatchVerifyVoList);
        } else {
            throw new BaseException(
                    ResultMsgEnum.UNSURPORTED_MACHINE_TYPE.getCode(),
                    ResultMsgEnum.UNSURPORTED_MACHINE_TYPE.getCode(),
                    ResultMsgEnum.UNSURPORTED_MACHINE_TYPE.getMsg(),
                    null
            );
        }
    }

    /**
     * 批量新增或更新定时任务
     * @param carWorkTimerDto 定时任务信息
     * @return Map<String, String> 返回新增或更新结果，key为设备imei，value为新增或更新结果
     */
    @ApiOperation("批量新增或更新定时任务")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "imei", value = "设备imei"),
            @ApiImplicitParam(name = "imeis", value = "批量设备标识"),
            @ApiImplicitParam(name = "status", value = "是否开启"),
            @ApiImplicitParam(name = "controlType", value = "执行类型（1.每天  2.固定日期）"),
            @ApiImplicitParam(name = "workType", value = "工作类型（0.无工作  1.断油电）"),
            @ApiImplicitParam(name = "startDate", value = "开始日期"),
            @ApiImplicitParam(name = "endDate", value = "结束日期"),
            @ApiImplicitParam(name = "startTime", value = "开始时间"),
            @ApiImplicitParam(name = "endTime", value = "结束时间"),
        })
    @PostMapping("/saveOrUpdateWorkBatch")
    public JsonResult<WorkVerifyListVo> saveOrUpdateWorkBatch(@RequestBody CarWorkTimerDto carWorkTimerDto) {
        TokenUser userToken = getTokenUser();
        return JsonResponseUtil.succ(carWorkTimerService.saveOrUpdateWorkBatch(carWorkTimerDto, userToken));
    }
}
