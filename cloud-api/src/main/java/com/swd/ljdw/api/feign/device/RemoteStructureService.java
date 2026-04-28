package com.swd.ljdw.api.feign.device;

import com.swd.ljdw.api.constant.ServiceName;
import com.swd.ljdw.api.pojo.device.*;
import com.swd.ljdw.api.pojo.device.api.CarGroupDto;
import com.swd.ljdw.api.pojo.general.CarGroupStructBo;
import com.swd.ljdw.commons.pojo.User;
import com.swd.ljdw.commons.result.JsonResult;
import io.swagger.annotations.ApiOperation;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * @Description
 * @Author ZCone
 * @Since 2023/8/23 10:58
 */
@FeignClient(name = ServiceName.DEVICE_SERVICE, path = RemoteStructureService.PATH)
public interface RemoteStructureService {

    String PATH = "/structure";
    
    @GetMapping("/getCarGroupFeign")
    JsonResult getCarGroupFeign(
            @RequestParam(value = "targetUserId", required = false) Long targetUserId,
            @RequestParam(value = "format", required = false, defaultValue = "false") Boolean format);
    
    /**
     * 获取车辆分组结构和最后状态
     * @param reqDto 车辆分组入参
     * @return List<RemoteGetCarGroupResDto>
     */
    @PostMapping("/getCarGroupAndStatus")
    JsonResult<List<RemoteGetCarGroupResDto>> getCarGroupAndStatus(@RequestBody RemoteGetCarGroupReqDto reqDto);

    @ApiOperation(value = "定位监控-根据设备分组id查询分组下的设备信息")
    @PostMapping(value = "/v2/getMonitorCars")
    JsonResult<List<RemoteMonitorGroupVo>> getMonitorCars(@RequestBody RemoteMonitorCarsDto monitorCarsDto, 
                                                          @RequestHeader(value = "clientType", required = false) String clientType,
                                                          @RequestHeader(value = "appVersion", required = false) String appVersion);

    @ApiOperation(value = "定位监控-根据设备分组id查询分组下的设备信息")
    @PostMapping(value = "/v2/getMonitorCarsByObjectType")
    JsonResult<List<RemoteMonitorGroupVo>> getMonitorCarsByObjectType(@RequestBody RemotGetCarsByObjectTypeReq req);

    @PostMapping("v2/getCarGroupAndStatusV2")
    JsonResult<List<RemoteGetCarGroupResDto>> getCarGroupAndStatusV2(@RequestBody RemoteGetCarGroupReqDto reqDto);

    @PostMapping("/getCarStatusCount")
    JsonResult<RemoteUserVo> getCarStatusCount(@RequestBody RemoteCarStatusCountReqDto reqDto);

    @GetMapping("/getParentUserTreeFeign")
    JsonResult<List<User>> getParentUserTree(
            @RequestParam(value = "entId") Long entId,
            @RequestParam(value = "targetUserId") Long targetEntId);

    @PostMapping("/v2/getMonitorCarGroupsFeign")
    JsonResult<List<RemoteMonitorCarGroupVo>> getMonitorCarGroupsFeign(@RequestBody RemoteMonitorCarGroupDto monitorCarGroupDto);


    @PostMapping("/queryCarsStatusByUserFeign")
    JsonResult<List<CarGroupDto>> queryCarsStatusByUserFeign(@RequestBody CarGroupStructBo carGroupStruct);
}
