package com.swd.ljdw.api.feign.device;

import com.swd.ljdw.api.constant.ServiceName;
import com.swd.ljdw.api.pojo.device.RemoteCarRemindMsgDeleteReqDto;
import com.swd.ljdw.api.pojo.device.RemoteCarRemindMsgReqDto;
import com.swd.ljdw.api.pojo.device.RemoteCarRemindMsgResDto;
import com.swd.ljdw.api.pojo.device.RemoteCarRemindMsgUpdateReqDto;
import com.swd.ljdw.commons.result.JsonResult;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * @Description
 * @Author ZCone
 * @Since 2023/8/17 11:52
 */
@FeignClient(name = ServiceName.DEVICE_SERVICE, path = RemoteCarRemindMsgService.PATH)
public interface RemoteCarRemindMsgService {

    String PATH = "/carRemindMsg";

    /**
     * 统计车辆提醒消息数量
     *
     * @param carRemindMsgReqDto 车辆提醒消息入参
     * @return RemoteCarRemindMsgResDto
     */
    @PostMapping(value = "/getRemindMsgPageCount")
    JsonResult<RemoteCarRemindMsgResDto> getRemindMsgPageCount(@RequestBody RemoteCarRemindMsgReqDto carRemindMsgReqDto);

    /**
     * 车辆提醒消息全部删除
     *
     * @param carRemindMsgReqDto 请求实体
     * @return JsonResult<Integer>
     */
    @PostMapping(value = "/deleteAllByUser")
    JsonResult<Integer> deleteAllByUser(@RequestBody RemoteCarRemindMsgReqDto carRemindMsgReqDto);

    /**
     * 车辆提醒消息批量删除
     *
     * @param reqDto 请求实体
     * @return JsonResult<Integer>
     */
    @PostMapping(value = "deleteByIdsBatch")
    JsonResult<Integer> deleteByIdsBatch(@RequestBody RemoteCarRemindMsgDeleteReqDto reqDto);

    /**
     * 车辆提醒消息全部已读
     *
     * @param userId   用户id
     * @param userType 用户类型
     * @return JsonResult<Integer>
     */
    @GetMapping(value = "/updateAllReadByUser")
    JsonResult<Integer> updateAllReadByUser(@RequestParam("userId") Long userId,@RequestParam("userType") Integer userType);

    /**
     * 车辆提醒消息批量更新已读
     * @param reqDto 请求实体
     * @return JsonResult<Integer>
     */
    @PostMapping("/updateReadByIdsBatch")
    JsonResult<Integer> updateReadByIdsBatch(@RequestBody RemoteCarRemindMsgUpdateReqDto reqDto);

}
