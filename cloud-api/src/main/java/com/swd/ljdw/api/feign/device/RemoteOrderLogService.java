package com.swd.ljdw.api.feign.device;

import com.swd.ljdw.api.constant.ServiceName;
import com.swd.ljdw.api.pojo.device.*;
import com.swd.ljdw.commons.result.JsonResult;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.data.repository.query.Param;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

/**
 * @Description
 * @Author ZCone
 * @Since 2023/8/28 19:05
 */
@FeignClient(name = ServiceName.DEVICE_SERVICE, path = RemoteOrderLogService.PATH)
public interface RemoteOrderLogService {

    String PATH = "/orderLog";

    /**
     * 根据用户获取指令日志列表(分页，需要返回总数)
     *
     * @param orderLogReqDto 指令入参
     * @return com.swd.ljdw.commons.result.JsonResult<List<com.swd.ljdw.api.pojo.device.RemoteOrderLogResDto>>
     */
    @PostMapping("/queryByUserPage")
    JsonResult<List<RemoteOrderLogResDto>> queryByUserPage(@RequestBody RemoteOrderLogReqDto orderLogReqDto);

    /**
     * 根据类型获取用户最新一条
     *
     * @param orderLogReqDto 指令入参
     * @return com.swd.ljdw.commons.result.JsonResult<RemoteOrderLogResDto>
     */
    @PostMapping("/getTop1ByType")
    JsonResult<RemoteOrderLogResDto> getTop1ByType(@RequestBody RemoteOrderLogReqDto orderLogReqDto);

    /**
     * 根据指令id查询指令记录
     *
     * @param serNo 指令id
     * @return com.swd.ljdw.commons.result.JsonResult<RemoteOrderLogResDto>
     */
    @GetMapping("/getBySerNO")
    JsonResult<RemoteOrderLogResDto> getBySerNO(@Param("serNo") String serNo);

    /**
     * 插入在线指令
     * @param remoteVoiceControlReqDto 录音指令入参
     */
    @PostMapping("/insertOnlineByRemote")
    JsonResult<Void> insertOnlineByRemote(@RequestBody RemoteVoiceControlReqDto remoteVoiceControlReqDto);

    /**
     * 获取最新一条录音指令记录
     * @param carId 车辆id
     * @param state 状态
     * @return RemoteOrderLogResDto
     */
    @PostMapping(value = "/getVoiceLastLog")
    JsonResult<RemoteOrderLogResDto> getVoiceLastLog(@RequestParam("carId") Long carId, @RequestParam("state") Integer state);

    /**
     * 更新附件批次id
     * @param remoteAttachmentReqDto 附件入参
     */
    @PostMapping("/updateAttachmentBatchId")
    JsonResult<Void> updateAttachmentBatchId(@RequestBody RemoteAttachmentReqDto remoteAttachmentReqDto);

    /**
     * 更新附件批次id
     * @param RemoteOrderLogReq 附件入参
     */
    @PostMapping("/getOpenApiList")
    JsonResult<List<RemoteOrderLogDto>> getOpenApiList(@RequestBody RemoteOrderLogReq params);

}
