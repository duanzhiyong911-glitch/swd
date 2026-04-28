package com.swd.ljdw.user.controller.cocr;


import com.swd.ljdw.api.feign.user.RemoteCustomizeUserCarBoundService;
import com.swd.ljdw.api.pojo.user.cocr.RemoteCustomizeUserCarBoundVo;
import com.swd.ljdw.base.core.exception.BaseException;
import com.swd.ljdw.base.core.util.Assert;
import com.swd.ljdw.commons.enums.DetailedErrorType;
import com.swd.ljdw.commons.enums.ErrorTranslateCode;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.commons.util.JsonResponseUtil;
import com.swd.ljdw.user.controller.AbstractController;
import com.swd.ljdw.user.convertor.CustomizeUserConvertor;
import com.swd.ljdw.user.entity.dto.mid.CarDto;
import com.swd.ljdw.user.entity.pojo.cocr.CustomizeUserCarBoundDTO;
import com.swd.ljdw.user.entity.pojo.cocr.CustomizeUserCarBoundVO;
import com.swd.ljdw.user.service.cocr.CustomizeUserCarBoundService;
import com.swd.ljdw.user.util.ImeiUtil;
import io.swagger.annotations.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;


/**
 * 定制用户设备绑定表 接口
 *
 * @author : icxx
 * @version 1.0
 * @since 2023-08-22
 */
@Api(tags = "定制用户设备绑定")
@RestController
@RequestMapping("/customer/carBound")
public class CustomizeUserCarBoundController extends AbstractController implements RemoteCustomizeUserCarBoundService {

    @Autowired
    private CustomizeUserCarBoundService customizeUserCarBoundService;

    /**
     * 根据carId查询
     */
    @ApiImplicitParams(value = {@ApiImplicitParam(name = "carId", value = "carId", dataType = "java.lang.Long")})
    @ApiOperation("根据carId查询")
    @GetMapping("/getCustomizeUser")
    public JsonResult<List<CustomizeUserCarBoundVO>> selectById(Long carId) {
        List<CustomizeUserCarBoundVO> customizeUserCarBoundVOList = customizeUserCarBoundService.selectListById(carId);
        return JsonResponseUtil.succ(customizeUserCarBoundVOList);
    }

    /**
     * 解绑
     */
    @ApiOperation("解绑设备")
    @PostMapping("/batchDelete")
    public JsonResult<Void> deleteBatchIds(@RequestBody CustomizeUserCarBoundDTO carBoundDTO) {
        customizeUserCarBoundService.deleteBatchIds(carBoundDTO.getUserIdList(), carBoundDTO.getCarId());
        return JsonResponseUtil.succ();
    }

    /**
     * 批量绑定-App
     */
    @ApiOperation("批量绑定账号")
    @PostMapping("/insertBatch")
    public JsonResult<CarDto> insertBatch(@ApiParam(name = "customizeUserCarBoundDTO", value = "实体列表") @RequestBody CustomizeUserCarBoundDTO carBoundDTO) {
        String imei = carBoundDTO.getImei();
        Assert.notNull(imei, DetailedErrorType.PARAM_IS_NULL);
        // 非法imei
        if (!ImeiUtil.isImei(imei)) {
            throw new BaseException(ErrorTranslateCode.IMEI_ILLEGAL);
        }
        CarDto car = customizeUserCarBoundService.insertBatch(carBoundDTO);
        return JsonResponseUtil.succ(car);
    }

    /**
     * 批量绑定-PC
     */
    @ApiOperation("批量绑定账号-PC")
    @PostMapping("/insertBatchPc")
    public JsonResult<List<String>> insertBatchPc(@ApiParam(name = "customizeUserCarBoundDTO", value = "实体列表") @RequestBody CustomizeUserCarBoundDTO carBoundDTO) {
        String imei = carBoundDTO.getImei();
        Assert.notNull(imei, DetailedErrorType.PARAM_IS_NULL);
        // 非法imei
        if (!ImeiUtil.isImei(imei)) {
            throw new BaseException(ErrorTranslateCode.IMEI_ILLEGAL);
        }
        return customizeUserCarBoundService.insertBatchPc(carBoundDTO);
    }

    @GetMapping("/selectListByUserId")
    @Override
    public JsonResult<List<RemoteCustomizeUserCarBoundVo>> selectListByUserId(Long userId) {
        List<CustomizeUserCarBoundVO> userCarBoundVOList = customizeUserCarBoundService.selectListByUserId(userId);
        return JsonResponseUtil.succ(CustomizeUserConvertor.INSTANCE.carBoundVoListToRemoteCarBoundVoList(userCarBoundVOList));
    }
}
