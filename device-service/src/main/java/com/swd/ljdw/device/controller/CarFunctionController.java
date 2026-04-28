package com.swd.ljdw.device.controller;

import com.swd.ljdw.api.feign.device.RemoteCarFunctionService;
import com.swd.ljdw.api.pojo.device.RemoteValidCarVersionReqDto;
import com.swd.ljdw.api.pojo.device.RemoteValidCarVersionRespDto;
import com.swd.ljdw.api.pojo.location.third.CarDto;
import com.swd.ljdw.base.core.exception.BaseException;
import com.swd.ljdw.commons.enums.DetailedErrorType;
import com.swd.ljdw.commons.enums.ErrorTranslateCode;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.commons.util.JsonResponseUtil;
import com.swd.ljdw.device.service.*;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.util.*;


/**
 * @author admin
 */
@Api(tags = "车辆版本功能")
@Slf4j
@RestController
@RequestMapping(RemoteCarFunctionService.PATH)
public class CarFunctionController extends AbstractController implements RemoteCarFunctionService {

    @Autowired
    private CarFuntionService carFuntionService;
    
    @Override
    @ApiOperation("获取符合功能管控车辆")
    @GetMapping("/listCarByVersion")
    public JsonResult<List<CarDto>> listCarByVersion(@RequestParam("functionId") Long functionId,
                                                     @RequestParam(value = "entId") Long entId,
                                                     @RequestParam(value = "subFlag", required = false, defaultValue = "0") Integer subFlag,
                                                     @RequestParam(value = "groupId", required = false, defaultValue = "-1") Long groupId) {

       return this.listCarByVersionByActive(functionId, entId, subFlag, groupId, null, null);
    }
    
    @Override
    public JsonResult<List<CarDto>> listCarByVersionByActive(@RequestParam("functionId") Long functionId,
                                                             @RequestParam(value = "entId", required = false) Long entId,
                                                             @RequestParam(value = "subFlag", required = false, defaultValue = "0") Integer subFlag,
                                                             @RequestParam(value = "groupId", required = false, defaultValue = "-1") Long groupId,
                                                             @RequestParam(value = "active", required = false) Boolean active,
                                                             @RequestParam(value = "machineTypeIds", required = false) List<Integer> machineTypeIds) {
        return this.listCarByVersionByMachineTypes(functionId, entId, subFlag, groupId, active, machineTypeIds, null, null, null);
    }
    
    
    @Override
    @ApiOperation("获取符合功能管控车辆")
    @GetMapping("/listCarByVersionByMachineTypes")
    public JsonResult<List<CarDto>> listCarByVersionByMachineTypes(@RequestParam("functionId") Long functionId,
                                                     @RequestParam(value = "entId") Long entId,
                                                     @RequestParam(value = "subFlag", required = false, defaultValue = "0") Integer subFlag,
                                                     @RequestParam(value = "groupId", required = false, defaultValue = "-1") Long groupId,
                                                     @RequestParam(value = "active", required = false) Boolean active,
                                                     @RequestParam(value = "machineTypes", required = false) List<Integer> machineTypes,
                                                     @RequestParam(value = "searchContent", required = false) String searchContent,
                                                                   @RequestParam(value = "pageIndex", required = false) Integer pageIndex,
                                                                   @RequestParam(value = "pageSize", required = false) Integer pageSize) {

       return JsonResponseUtil.succ(carFuntionService.listCarByVersionByMachineTypes(functionId, entId, subFlag, groupId, active, machineTypes, searchContent, pageIndex, pageSize));
    }

    @Override
    @ApiOperation("获取符合功能管控车辆")
    @GetMapping("/listCarByVersionByMachineTypesPage")
    public JsonResult<List<CarDto>> listCarByVersionByMachineTypesPage(@RequestParam("functionId") Long functionId,
                                                                   @RequestParam(value = "entId") Long entId,
                                                                   @RequestParam(value = "subFlag", required = false, defaultValue = "0") Integer subFlag,
                                                                   @RequestParam(value = "groupId", required = false, defaultValue = "-1") Long groupId,
                                                                   @RequestParam(value = "active", required = false) Boolean active,
                                                                   @RequestParam(value = "machineTypes", required = false) List<Integer> machineTypes,
                                                                   @RequestParam(value = "searchContent", required = false) String searchContent,
                                                                   @RequestParam(value = "pageIndex", required = false) Integer pageIndex,
                                                                   @RequestParam(value = "pageSize", required = false) Integer pageSize) {

        return carFuntionService.listCarByVersionByMachineTypesPage(functionId, entId, subFlag, groupId, active, machineTypes, searchContent, pageIndex, pageSize);
    }
    
    @Override
    public JsonResult<Boolean> checkEntVersionCar(Long functionId, Long entId, Integer subFlag, Long groupId) {
        subFlag = subFlag == null ? 0 : subFlag;
        groupId = groupId == null ? -1L : groupId;
        // 补充查询用户旗下是否有对应功能的设备，true是有，false是没有
        return JsonResponseUtil.succ(carFuntionService.checkEntVersionCar(functionId, entId, subFlag, groupId));
    }
    
    @Override
    @ApiOperation("获取符合功能管控车辆")
    @PostMapping("/checkCarVersion")
    public Boolean checkCarVersion(@RequestParam("carId")Long carId,@RequestParam("functionId") Long functionId) {
        if (carId == null || functionId == null) {
            throw new BaseException(DetailedErrorType.PARAM_IS_NULL);
        }
        List<RemoteValidCarVersionRespDto> data = this.validCarVersion(new RemoteValidCarVersionReqDto(Collections.singletonList(carId), functionId)).getData();
        if (data.isEmpty()) {
            return true;
        }
        return false;
    }
    
    @Override
    @PostMapping("/validCarVersion")
    public JsonResult<List<RemoteValidCarVersionRespDto>> validCarVersion(@RequestBody RemoteValidCarVersionReqDto remoteValidCarVersionReqDto) {
        return JsonResponseUtil.succ(carFuntionService.validCarVersion(remoteValidCarVersionReqDto));
    }

    @Override
    @PostMapping("/filterCarVersion")
    public JsonResult<List<Long>> filterCarVersion(@RequestBody RemoteValidCarVersionReqDto remoteValidCarVersionReqDto) {
        return JsonResponseUtil.succ(carFuntionService.filterCarVersion(remoteValidCarVersionReqDto));
    }


}
