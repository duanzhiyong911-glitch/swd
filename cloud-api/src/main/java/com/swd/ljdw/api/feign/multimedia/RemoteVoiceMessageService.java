package com.swd.ljdw.api.feign.multimedia;

import com.swd.ljdw.api.constant.ServiceName;
import com.swd.ljdw.api.pojo.multimedia.RemoteVoiceMessageReqDto;
import com.swd.ljdw.api.pojo.multimedia.RemoteVoiceMessageDto;
import com.swd.ljdw.commons.result.JsonResult;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * 录音消息
 */
@FeignClient(name = ServiceName.MULTIMEDIA_SERVICE, path = RemoteVoiceMessageService.PATH)
public interface RemoteVoiceMessageService {

    String PATH = "/voice/message";

    /**
     * 根据车辆id集合清空录音消息
     * @param remoteVoiceMessageReqDto 入参，获取carIds
     *
     * @return
     */
    @PostMapping("/deleteByCarIdIsNotUserId")
    JsonResult<Void> deleteByCarIdIsNotUserId(@RequestBody RemoteVoiceMessageReqDto remoteVoiceMessageReqDto);

    /**
     * 获取上一次的自动录音数据
     * remoteVoiceMessageReqDto入参，传入carId
     */
    @PostMapping("/getLastTimeAutoRecordByCarId")
    JsonResult<RemoteVoiceMessageDto> getLastTimeAutoRecordByCarId(@RequestBody RemoteVoiceMessageReqDto remoteVoiceMessageReqDto);


    /**
     * 获取上一次的手动录音数据
     * remoteVoiceMessageReqDto入参，传入carId
     */
    @PostMapping("/getLastTimeManualRecordByCarId")
    JsonResult<RemoteVoiceMessageDto> getLastTimeManualRecordByCarId(@RequestBody RemoteVoiceMessageReqDto remoteVoiceMessageReqDto);

    /**
     * 更新录音消息（独立事务）
     * @param remoteVoiceMessageDto 入参
     * @return
     */
    @PostMapping("/syncUpdateById")
    JsonResult<Void> syncUpdateById(@RequestBody RemoteVoiceMessageDto remoteVoiceMessageDto);


    /**
     * 更新录音消息
      * @param remoteVoiceMessageDto
     * @return
     */
    @PostMapping("/updateById")
    JsonResult<Void> updateById(@RequestBody RemoteVoiceMessageDto remoteVoiceMessageDto);


    /**
     * 添加录音消息（独立事务）
     * @param remoteVoiceMessageDto
     * @return
     */
    @PostMapping("/saveIndependent")
    JsonResult<Void> saveIndependent(@RequestBody RemoteVoiceMessageDto remoteVoiceMessageDto);


    /**
     * 根据序列号获取录音消息
     * @param serNo
     * @return
     */
    @PostMapping("/getVoiceRecordResultByMap")
    JsonResult<RemoteVoiceMessageDto> getVoiceRecordResultByMap(@RequestParam("serNo") String serNo);

    @GetMapping("/getLastMessage")
    JsonResult<RemoteVoiceMessageDto> getLastMessage(@RequestParam("imei") String imei, @RequestParam("msgType") Integer msgType);

    @GetMapping("/updateVoiceMessageByMap")
    Integer updateVoiceMessageByMap(@RequestParam("msgType") Integer msgType, @RequestParam("serNo") String serNo, @RequestParam("state") Integer state);
}
