package com.swd.ljdw.api.feign.device;

import com.swd.ljdw.api.constant.ServiceName;
import com.swd.ljdw.api.pojo.device.*;
import com.swd.ljdw.commons.result.JsonResult;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * @author Jaffer
 */
@FeignClient(name = ServiceName.DEVICE_SERVICE, path = RemoteRemoteControlService.PATH)
public interface RemoteRemoteControlService {

    String PATH = "/remoteControl";
    
    
    @PostMapping("/controlFeign")
    JsonResult<RemoteControlVo> control(@RequestBody RemoteRemoteControlReqDto remoteControl);

    @PostMapping("/openApiControlPoil")
    JsonResult<RemoteControlVo> openApiControlPoil(@RequestBody RemoteControlPoilVo remoteControl);
    
    /**
     * 根据车辆id查找
     * @param reqDto 远程控制
     * @return RemoteRemoteControlResDto
     */
    @PostMapping("/controlResFeign")
    JsonResult<RemoteRemoteControlResDto> controlResFeign(@RequestBody RemoteRemoteControlReqDto reqDto);

    /**
     * 发送远程控制指令，不需要token值
     * @param remoteControl 远程控制实体
     * @return RemoteControlResDto
     */
    @PostMapping(value = "/controlResWithoutToken")
    JsonResult<RemoteRemoteControlResDto> controlsVideo(@RequestBody RemoteRemoteControlReqDto remoteControl);

    /**
     * 查询控制结果
     * @param serNO 序列号
     * @param controlType 控制类型
     * @return RemoteRemoteControlResDto
     */
    @PostMapping("/getRes")
    JsonResult<RemoteRemoteControlReqDto> getRes(@RequestParam("serNO") String serNO, @RequestParam("controlType") Integer controlType);

    /**
     * 获取设备视频列表
     * @param serNO 序列号
     * @return RemoteVideoResDto
     */
    @PostMapping("/getVideoListRes")
    JsonResult<RemoteVideoResDto> getVideoListRes(@RequestParam("serNO") String serNO);

    @PostMapping("/openApiControlCustom")
    JsonResult<String> openApiControlCustom(@RequestBody RemoteRemoteControlCustomDto customDto);

}
