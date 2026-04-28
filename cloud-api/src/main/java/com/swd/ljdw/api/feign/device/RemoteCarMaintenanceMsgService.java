package com.swd.ljdw.api.feign.device;

import com.swd.ljdw.api.constant.ServiceName;
import com.swd.ljdw.api.pojo.device.RemoteCarMaintenanceMsgReqDto;
import com.swd.ljdw.api.pojo.device.RemoteCarMaintenanceMsgResDto;
import com.swd.ljdw.api.pojo.device.RemoteCarMaintenanceRemoveReqDto;
import com.swd.ljdw.api.pojo.device.RemoteCarMaintenanceUpdateReqDto;
import com.swd.ljdw.commons.result.JsonResult;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

/**
 * @Description
 * @Author ZCone
 * @Since 2023/8/17 13:48
 */
@FeignClient(name = ServiceName.DEVICE_SERVICE, path = RemoteCarMaintenanceMsgService.PATH)
public interface RemoteCarMaintenanceMsgService {

    String PATH = "/carmaintenance/msg";

    /**
     * 统计车辆保养消息数量
     * @param carMaintenanceMsgReqDto 车辆保养消息入参
     * @return RemoteCarMaintenanceMsgResDto
     */
    @PostMapping(value = "/getListCount")
    JsonResult<RemoteCarMaintenanceMsgResDto> getListCount(@RequestBody RemoteCarMaintenanceMsgReqDto carMaintenanceMsgReqDto);

    /**
     * 车辆保养消息全部删除
     * @param carMaintenanceMsgReqDto 车辆保养消息入参
     * @return JsonResult
     */
    @PostMapping(value = "/deleteAll")
    JsonResult<Void> deleteAll(@RequestBody RemoteCarMaintenanceMsgReqDto carMaintenanceMsgReqDto);

    /**
     * 批量删除
     * @param reqDto 请求实体
     * @return JsonResult
     */
    @PostMapping(value = "/removeByIds")
    JsonResult<Void> removeByIds(@RequestBody RemoteCarMaintenanceRemoveReqDto reqDto);

    /**
     * 车辆保养消息全部已读
     * @param userId 用户id
     * @param userType 用户类型
     * @return JsonResult
     */
    @GetMapping(value = "/updateAllReadByUser")
    JsonResult<Void> updateAllReadByUser(@RequestParam("userId") Long userId,@RequestParam("userType") Integer userType);

    /**
     * 车辆保养消息批量更新已读
     * @param reqDto 请求实体
     * @return JsonResult
     */
    @PostMapping(value = "/updateReadByIdsBatch")
    JsonResult<Void> updateReadByIdsBatch(@RequestBody RemoteCarMaintenanceUpdateReqDto reqDto);

}
